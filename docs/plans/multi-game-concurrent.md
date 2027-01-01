# Plan: Play multiple games simultaneously via deep links

## Goal
A player can have several games in progress at once, each addressable by its own URL
(`/game/:gameSessionId`). Opening a link views that game; opening two links in two tabs lets you
play both at the same time. The app stops auto-hijacking you into "the active game." Tournament
match-start *notifies + links* instead of forcing you into the board.

Decisions (locked):
- **One WebSocket per tab.** Each tab = own page load = own store + own socket, bound to one game.
- **Tournament: notify-don't-hijack.** Match-ready shows a link; you click to open.

## Core insight: most of the substrate already exists
- Inbound action routing is already per-socket: `getGameSession()` uses
  `playerSession.currentGameSessionId`, and `playerSession` is keyed by `ws.id`
  (`SessionRegistry.playerSessions`).
- Outbound game-state routing is already per-game: `broadcastStateUpdate`
  (`GamePlayHandler.kt:715-749`) sends to the socket stored *inside each `GameSession`'s*
  `PlayerSession`, set at `associatePlayer` (`GameSession.kt:1349-1352`).
- `SessionRegistry.wsToToken` is already `Map<wsId, token>` — structurally many sockets → one token.

**The only thing forcing one game per player is the identity/reconnect layer:**
- token in `localStorage` (shared across tabs) → 2nd tab triggers `handleReconnect`.
- `handleReconnect` closes the previous socket via `SessionReplaced` (`ConnectionHandler.kt:159-169`).
- `PlayerIdentity.webSocketSession` is singular; `PlayerIdentity.currentGameSessionId` is a scalar.

## Design: per-connection identity
Introduce a **per-tab `connectionId`** (stored in `sessionStorage`, which is per-tab) alongside the
durable per-player **`token`** (stays in `localStorage`, shared). A player identity holds a *map* of
connections; each connection is bound to one context (a game id) derived from the tab's URL.

- New tab (new `connectionId`) → **add** a connection, never close others.
- Same tab refresh (same `connectionId`) → swap that connection's socket, resume its bound game.
- The **URL drives context**: the tab tells the server "view game X"; the server validates the
  player is a seat (or spectator) and serves that game's state to that socket.

---

## Phases 1–4 — Server: shipped

What was built differs from the sketch above in one way: tabs are not all alike. A player has one
*home* tab, which follows their lobby, tournament, draft and matchmaking, and any number of *game*
tabs, each showing one game.

- **Identity.** `PlayerIdentity` tracks every open socket (`Tab(socket, connectionId)`), the home
  one (`webSocketSession`), and the set of games the player sits in (`joinGame` / `leaveGame`), so
  finishing one game never detaches the others.
- **Seats.** `SeatConnections` is the only place that moves a socket between games. A tab shows at
  most one game and a game is shown by at most one tab; opening it in a second tab moves it there
  and the first gets `gameOpenedElsewhere`.
- **Connecting.** `connect` carries `connectionId` (per tab) and `gameSessionId` (from the URL).
  With a game id the tab shows that game and leaves the others alone. Without one it is the home
  tab: it takes over from the previous home tab (`sessionReplaced`), unless that one is showing an
  unfinished game, which stays open. A client that sends no `connectionId` behaves as before: one
  connection, resumed into its current game.
- **On a live socket.** `viewGame` switches a tab to another game (`gameOpened` /
  `gameUnavailable`); `viewHome` makes it the home tab.
- **Away seats.** A seat no tab is showing has 2 minutes before it concedes, and the table is told.
  The timer belongs to the seat (`PlayerIdentity.awayTimers`), not the player, so closing one
  game's tab leaves the others running.
- **Starting a game** never takes over a tab that is showing an unfinished game. The seat starts
  away, and every tab of that player gets `gameReady`.
- **Limit.** A player can have 3 unfinished games at once (`game.max-games-per-player`). At the limit,
  creating or joining a game or a lobby, a rematch and Play Again are refused with an `error`.
  Tournament matches count, but always start.
- **Account-level pushes** (online count, friends, messages, matchmaking, restart notice) go to
  every open tab. Lobby, draft and tournament messages go to the home tab.

## Phase 5 — Client: deep-linkable game route + per-tab binding
- Add route `/game/:gameSessionId` (`main.tsx`) → renders the existing GameBoard for that id.
- Per-tab `connectionId`: generate once, store in `sessionStorage`; send on `Connect`. Duplicating a
  tab copies `sessionStorage`, so a duplicate must get an id of its own or the two evict each other.
- On `/game/:id` mount: ensure connected (shared `argentum-token`), send `ViewGame(id)`, set store
  `sessionId = id` from the URL (not from handlers).
- Keep URL in sync (already done for tournaments, `App.tsx:102-113`).
- `SessionReplaced`: stop treating a sibling tab as a takeover; only the same-connectionId case (if kept).

## Phase 6 — Client: home "your active games" + stop auto-hijack
- Server includes the player's `activeGameSessionIds` (+ opponent names) in `Connected`/`Reconnected`,
  or a new `ActiveGames` message.
- Home renders an "In progress" list, each row linking to `/game/:id`. Remove the implicit
  auto-open of the active game in connection/lobby handlers.

## Phase 7 — Tournament: notify-don't-hijack
- On match start (`TournamentMatchHandler.startSingleMatch` ~`:412-560`): still create the
  `GameSession` and set the match's `gameSessionId`, but **do not** auto-set the client `sessionId`.
- New `ServerMessage.TournamentMatchReady(gameSessionId, opponentName)` → tournament overlay shows
  "Your match vs X is ready → Open" linking to `/game/:id`.
- First `ViewGame` from each player associates their socket + serves state (Phase 2). State produced
  before they open is fine — `ViewGame` sends full state.

## Phase 8 — Tests
- E2E (`e2e-scenarios/`): same player opens two games in two tabs; both playable independently; an
  action in game A doesn't touch game B; refresh resumes the correct game per tab; tournament
  match-ready link opens the game.
- Server: connection-model unit coverage where feasible (game-server is E2E-heavy).

## Risks / edge cases
- **Same game opened in two tabs** — `associatePlayer` is last-writer-wins for the live socket.
  v1: accept last-wins (or guard the route to one tab per game). Fanning out to a *set* of sockets
  per seat is a possible follow-up, not v1.
- **Dev-scenario links** (`/?token=…`) rely on the server resuming the player's game. A client that
  sends a `connectionId` has to open the game itself.
- AI games (`AiWebSocketSession`) and spectating (`currentSpectatingGameId`, already separate) are
  unaffected.
- Account/auth linking happens per identity, not per connection — unchanged.
