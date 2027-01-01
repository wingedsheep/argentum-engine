# Data Interfaces & Contracts

This document defines the JSON payloads exchanged between `web-client` and `game-server`.

## 1. Core Philosophy

* **Server -> Client:** The Server pushes the **Truth**. The Client renders it.
* **Client -> Server:** The Client pushes **Intent**. The Server validates it.

## 2. Gameplay Payload (WebSocket)

A resolution consent decision may include `context.targetIds`: an ordered list of the
validated targets the effect will use. The client displays these through its masked `state.cards`
or `state.players` data, including player targets and multiple targets. This is independent of
`context.subjectEntityId`, which identifies a per-object iteration subject.

### A. State Update (Server -> Client)

Sent whenever the game state changes.

```json
{
  "type": "stateUpdate",
  // 1. The Visual State (Masked)
  "state": {
    "activePlayerId": "player-1",
    "phase": "MAIN_1",
    "zones": [
      {
        "name": "BATTLEFIELD",
        "cards": [
          {
            "id": "ent-1",
            "name": "Grizzly Bears",
            "tapped": true,
            "pt": "2/2"
          }
        ]
      },
      {
        "name": "HAND",
        "ownerId": "player-1",
        "cards": [
          {
            "id": "ent-2",
            "name": "Generous Gift"
          }
          // Visible to owner. An opponent receives no entry at all, only the zone's size:
          // a hidden card is never referenced by ID, since an ID is enough to follow the card.
          // For the same reason a browser seat that loses track of a card it saw (a revealed
          // hand card cast face down, a card shuffled away and manifested) gets it under a new,
          // seat-specific ID ("h1", "h2", …). The client echoes IDs back as received; a stale
          // one is rejected ("Refers to a card by a name you no longer have").
        ]
      },
      {
        "name": "LIBRARY",
        "ownerId": "player-1",
        "size": 53,
        "cards": [],
        "positions": []
        // Only cards the viewer may identify are listed, each with its index from the top.
      }
    ]
  },
  // 2. The Animation Stream (What just happened?)
  "events": [
    {
      "type": "Tapped",
      "entityId": "ent-1"
    },
    {
      "type": "DamageDealt",
      "targetId": "player-2",
      "amount": 2
    }
  ],
  // 3. The Legal Actions (What can I do now?)
  // The ENGINE calculates this. The Client just renders it.
  "legalActions": [
    {
      "actionId": "act-1",
      "type": "PlayLand",
      "description": "Play Forest",
      "sourceId": "ent-5"
    },
    {
      "actionId": "act-2",
      "type": "CastSpell",
      "description": "Cast Shock",
      "sourceId": "ent-6",
      // If targeting is needed, the engine provides the Valid Candidates
      "targeting": {
        "required": true,
        "validTargets": [
          "ent-1",
          "player-2",
          "player-1"
        ]
      }
    },
    {
      "actionId": "act-3",
      "type": "PassPriority",
      "description": "Pass Turn"
    }
  ]
}
```

### B. Action Submission (Client -> Server)

Sent when the user interacts with the UI.

**Simple Action (No targets):**

```json
{
  "type": "submitAction",
  "action": {
    "type": "PlayLand",
    "cardId": "ent-5"
  }
}
```

**Complex Action (With targets):**

```json
{
  "type": "submitAction",
  "action": {
    "type": "CastSpell",
    "cardId": "ent-6",
    "targets": [
      {
        "id": "ent-1",
        "type": "Creature"
      }
    ]
  }
}
```

Preserve the server's replicate counts when submitting a cast. For example, a spell with
printed replicate and two granted instances can pay its printed cost twice and one granted
cost once. These action fields produce two triggers that make three copies in total.

```json
{
  "declaredCostSlot": "REPLICATED",
  "declaredCostTimes": 3,
  "additionalCostPayment": { "replicatePayments": [2, 1, 0] }
}
```

With just two instances, the server sends the second count as `declaredSecondCostTimes`.
The first count is the total minus that second count.

For an escape cast, the legal action includes `alternativeCostType: "ESCAPE"` and
`escapeAbility`, the selected ability's mana cost and additional payment. Echo this payload
unchanged when submitting the action: two escape abilities on the same card can carry different
costs. The engine checks that the selected ability is currently available.

### B2. Persistent Yields (Client -> Server)

MTGO-style per-ability yields (backlog §C). Keyed by the ability's **AbilityIdentity**
(`cardDefinitionId` + `abilityId`), so a preference set once follows every current and future
copy/instance of that card ability. The server applies the change to the immutable `GameState`
(`yieldsByPlayer`), so it survives serialization and replays deterministically.

```json
{ "type": "setAbilityYield", "cardDefinitionId": "Soul Warden#ALA-25", "abilityId": "ability_42",
  "kind": "ALWAYS_ANSWER_YES" }
```

`kind` ∈ `YIELD_UNTIL_END_OF_TURN` (auto-pass priority on this ability's stack objects until end of
turn), `YIELD_WHOLE_GAME` (same, rest of game), `ALWAYS_ANSWER_YES` / `ALWAYS_ANSWER_NO`
(auto-resolve the ability's optional "you may" may-question). Revoke with
`{ "type": "clearAbilityYield", "cardDefinitionId": …, "abilityId": … }` or clear everything with
`{ "type": "clearAllYields" }`.

The viewer's own yields come back in the state update as `activeYields` (masked — a player never sees
another player's yields), each `{ cardDefinitionId, abilityId, displayName, untilEndOfTurn,
wholeGame, autoAnswer }`. A triggered/activated ability on the stack carries its `abilityIdentity`
in its `ClientCard`, so the stack-item context menu can target it. When a yield auto-answers a
may-question, the server emits an `abilityAutoAnswered` log event (shown only to the controller).

Trigger ordering (CR 603.3b): `{ "type": "setTriggerOrdering", "manual": true }` asks the server to
let this player order their own simultaneous triggers (an `OrderTriggersDecision`). A player in Full
Control is asked regardless of this setting. When automatic ordering places several of a player's
triggers in an order they could have chosen, the server emits a `triggersOrderedAutomatically` event
(`{ count }`, shown only to that player); the client turns the first one into a one-time tip.

### B3. Deck Tracker (`deck` on the client state)

The state update carries the viewer's own decklist as `deck` — one entry per distinct card,
`{ cardName, copies, remaining, cmc, cardTypes, colors, imageUri }`. It drives the in-game deck
panel behind the Deck pile (also `D`), which renders it through the same `DeckCardBody` component
as the recorded-deck viewer — hence the field names matching `GameDeckCard`.

The server builds it in `ClientStateTransformer` from live *ownership* rather than a stored
decklist, which is what keeps it honest: a permanent an opponent stole is still in its owner's deck
(CR 108.3), a token copy of one never is, and a permanent copying something else counts as the card
it was printed as. The sideboard is excluded as outside the game (CR 400.11a); the command zone is
included so a commander doesn't flicker in and out as it's cast and returns.

Two masking rules matter:

- **`deck` describes only `viewingPlayerId`, and is empty for spectators.** No player, spectator or
  replay viewer ever receives another player's decklist.
- **`remaining` is "copies you can't currently see", not "copies in your library."** Those are the
  same number in an ordinary game, but a card of yours hidden elsewhere — exiled face down, or a
  face-down permanent an opponent controls — stays counted as `remaining`. Publishing an exact
  library count would let the panel be read backwards to learn *which* card got exiled face down.

Aggregate counts only: library *order* is never exposed here. (The Library-order tab in the same
panel is the pre-existing view, and shows card backs for everything not revealed to the viewer.)

`StateDelta.deck` is sent only when a count actually moved (a draw, a mill, a tutor), so the
many updates that just shuffle the battlefield around don't re-send the list. Absent from a delta
means unchanged — the client carries the previous value forward.

`StateDelta.activeYields` and `StateDelta.voidActive` follow the same rule: present only when
they changed. `StateDeltaTest` fails when a new `ClientGameState` field is left off `StateDelta`.

### C. Connection Liveness (Client <-> Server)

`{"type": "ping"}` (client) is always answered with `{"type": "pong"}` (server), regardless of
authentication or game state. The client sends it when a backgrounded tab becomes visible while
the socket still claims to be open: a socket can sit half-open after OS sleep without ever firing
`close`, and a silent server (no message within 5s) tells the client to tear the socket down and
reconnect. Any inbound message counts as proof of life, not just the pong.

Related recovery contracts:

- `{"type": "requestResync"}` (client) asks for a full `stateUpdate` instead of deltas — sent on
  tab return and when a `stateVersion` gap is detected.
- A `NOT_CONNECTED` error (server) means the socket is open but not associated with an
  authenticated session (e.g. the server restarted). The client recovers by re-sending `connect`
  with its stored token rather than surfacing the error.
- `{"type": "connect", "playerName", "token", "authToken", "connectionId", "gameSessionId"}` (client)
  opens a tab. `connectionId` identifies the browser tab and `gameSessionId` the game its URL names,
  if any. A tab with a `gameSessionId` shows that game and leaves the player's other tabs alone; one
  without is their *home* tab, which follows their lobby and tournament. Without a `connectionId` the
  player gets a single connection, resumed into their current game.
- `{"type": "viewGame", "gameSessionId"}` (client) switches a connected tab to one of the player's own
  unfinished games: answered with `{"type": "gameOpened", "gameSessionId", "players"}` and the game's
  state, or `{"type": "gameUnavailable", "gameSessionId"}`. `{"type": "viewHome"}` makes the tab the
  home tab: answered with `reconnected` and the lobby's state.
- `{"type": "gameOpenedElsewhere", "gameSessionId"}` (server) tells a tab that another one now shows
  its game. The socket stays open.
- `{"type": "activeGames", "games": [{"gameSessionId", "opponentNames", "lobbyId", "secondsToOpen"}],
  "isHome"}` (server) is the player's whole list of unfinished games, sent to each of their tabs when
  one connects and whenever a game starts, ends, or is opened or left. `secondsToOpen` is set for a game
  no tab shows: the seat concedes unless one sends `viewGame` in time. `isHome` says whether the
  receiving tab is the home tab; one that isn't sends `viewHome` when the player uses its home screen.
- `{"type": "quickGameLobbyClosed", "reason": null}` (server) tells a home tab its lobby's game started
  somewhere else: in another tab, or in none because this one is busy. A non-null `reason` is shown.
- `{"type": "sessionReplaced"}` (server) is sent to a socket another one of the same player took over
  from: a second home tab, or the same tab reconnecting. A home tab showing an unfinished game is left
  alone. The server closes the socket right after; the client must not auto-reconnect.
- `{"type": "serverRestarting", "expectedDowntimeSeconds": 60}` (server) is sent to every connected
  socket when the server shuts down (SIGTERM, i.e. a deploy), and each socket is then closed with
  code **1012** (Service Restart). While shutting down the server skips its disconnect reactions —
  no `opponentDisconnected` countdowns, no abandonment timers — and turns away new sockets with the
  same 1012. Games and lobbies are persisted, so the client keeps the player's screen, shows the
  update notice, and reconnects every 3s (instead of the exponential backoff) until the new server
  answers `connected`/`reconnected`. A 1012 close without the message opens the same window. The
  quoted downtime is `app.restart-expected-downtime-seconds` (`RESTART_EXPECTED_DOWNTIME_SECONDS`).

---

## 3. Drafting Payload (REST / HTTP)

Drafting is lower frequency, so standard HTTP JSON is used.

**Request: Pick a Card**
`POST /api/draft/pick`

```json
{
  "draftSessionId": "sess_draft_0912",
  "packId": "pack_88",
  "cardId": "uuid-shivan-dragon"
}
```

**Response: Updated State**

```json
{
  "status": "PickRecorded",
  "waitingForOthers": true,
  // Or, if the next pack is ready:
  "nextPack": {
    "packId": "pack_89",
    "cards": [
      ...
    ]
  }
}

## 3a. Set Catalog & Coverage (REST / HTTP)

Set-level metadata for the deckbuilder, pickers, and the **Set Completion** view. Low frequency,
plain HTTP JSON.

**List sets** — `GET /api/sets` → `[{ "code", "name", "releaseDate" }]` (every catalogued set).
**Booster-ready** — `GET /api/sets/booster-ready` → `[{ "setCode", "setName", "implementedCount", "incomplete", "releaseDate", "extensionSet" }]` (the Set guide reads this list)
(subset draftable for sealed/draft).

**Set coverage** — `GET /api/sets/coverage` → per-set card-implementation coverage, newest release
first. Powers the Set Completion grid (`/set-completion`). The headline `percent` is over the
**booster (draft)** cards only — a set reads 100% once every boosterable card is implemented; the
completionist extras are reported separately.

```json
[
  { "code": "BLB", "name": "Bloomburrow", "releaseDate": "2024-08-02", "setType": "expansion",
    "block": null, "implemented": 261, "total": 261, "extraImplemented": 18, "extraTotal": 18,
    "notPlanned": 0, "extraNotPlanned": 0, "percent": 100.0, "inStandard": true, "assayReady": 0 }
]
```

**Set detail** — `GET /api/sets/{code}/coverage` → one set's full canonical card list: the `draft`
pool plus the extras split into `extraGroups`, each card marked. 404 if the code isn't a catalogued
set with baked totals. Drives the click-through detail view.

```json
{ "code": "ELD", "name": "Throne of Eldraine", "releaseDate": "2019-10-04", "block": null,
  "implemented": 254, "total": 254, "extraImplemented": 0, "extraTotal": 31,
  "notPlanned": 0, "extraNotPlanned": 0, "percent": 100.0, "assayReady": 0,
  "draft": [{ "name": "Acclaimed Contender", "implemented": true,
              "imageUri": "https://cards.scryfall.io/normal/front/…jpg", "notPlanned": null,
              "assay": { "readsWhole": false, "kind": "LINE_DECLINED",
                         "line": "When Acclaimed Contender enters, if you control…" } }, ...],
  "extraGroups": [
    { "label": "Planeswalker Decks", "implemented": 0, "total": 10, "notPlanned": 0,
      "cards": [{ "name": "...", "implemented": false, "imageUri": "…", "notPlanned": null,
                  "assay": { "readsWhole": true, "kind": null, "line": null } }, ...] },
    { "label": "Brawl Decks", "implemented": 0, "total": 20, "notPlanned": 0, "cards": [...] },
    { "label": "Promos", "implemented": 0, "total": 1, "notPlanned": 0, "cards": [...] }] }
```

**Assay verdicts.** Every card carries `assay` — Argentum Assay's reading of it — and every set
carries `assayReady`, the count of booster cards *still to build* that Assay reads whole. That's the
free-to-implement number: such a card needs no new grammar and no new SDK vocabulary, so the view
badges it, filters to it, and can sort the whole grid by it. `null` means **unknown**, never "no":
either the ledger has no row for that card, or none is baked. The view distinguishes the two, since
"this set has no cheap work left" is a finding and "nobody baked the ledger" is a missing input.

Baked for the same reason the denominator is — production has no Scryfall cache, and computing a
verdict means running the grammar over Oracle text. `just assay-bake` writes
`game-server/.../resources/coverage/assay-verdicts.json`: one sorted line per card, `{ name }` when
[`CardCompiler`](../oracle-assay/README.md#the-verdict-ledger) reads it whole and
`{ name, kind, line }` when it doesn't, naming the decline and the printed line it points at.
`AssayVerdictService` joins it by front-face name; a missing or malformed resource degrades to no
badges rather than a server that won't boot. Re-bless it in its own commit after a grammar change —
the file doubles as Assay's per-card regression ledger, so the diff is the list of cards whose
reading moved.

**Assay Explorer** — `GET /api/assay/explorer` (+ `/{route}`) → the live Argentum Assay explorer,
mounted inside the app so the Set Completion view can offer it as a second tab. It is the *same*
page and the same handlers `just assay-explore` serves: `ExploreApi` in `:oracle-assay` owns every
route, both servers only move bytes, and the page's request prefix is substituted at serve time. The
client frames it in an `<iframe>` rather than reimplementing the views, which would be free to drift
from the gates they display.

Ungated: it is a read over public card text, holds no state a request can mutate, and touches no
game, account or corpus. The cost is resources, not exposure, and the sweep is lazy for exactly that
reason — `ExploreApi` is constructed and its corpus sweep started on the **first request**, so a
server nobody opens the tool on fetches nothing. Where `~/.cache/scryfall` is absent (a production
container) that first sweep downloads the 24 MB Oracle bulk; if it can't, the page stays up with its
live parser and rule tree and reports the failure through `status`. The differential decodes
`mtg-sets` *test* resources, which aren't in the bootJar, so in production that one page answers
"no goldens found" and the rest is unaffected.

**Extras are sectioned like a Scryfall set page.** scryfall.com/sets/`<code>` splits a set into
"Draft Cards" plus named runs of non-booster printings, and `extraGroups` mirrors the ones that
matter here — "Starter Decks", "Planeswalker Decks", "Brawl Decks", "Starter Collection",
"Beginner Box", "Set Extension", "Promos", "Special Art", and an "Other Cards" catch-all — so the
view can say *which product* a completionist card comes from. `scripts/gen-set-totals` derives each
label from the printings' Scryfall `promo_types` (see `EXTRA_GROUPS` there) and emits `extra`
pre-sorted into those sections; the server groups by label in encounter order. Scryfall's remaining
headings are art-variant runs (Borderless, Showcase, Extended Art, Raised Foil) — those are
alternate *printings* of cards already in the draft pool, so against this card-name denominator they
contain nothing new and never appear. Sectioning only partitions the extras: it never moves a card
in or out of `extraTotal` / `extraImplemented`. Sets with no booster at all have no extras and so no
sections.

**Cards we won't implement.** A card needing a mechanic the engine will never carry (ante,
physical dexterity) is listed in the repo-root `coverage/card-exclusions.json` manifest, keyed by name
so one entry covers every set that prints it. `scripts/gen-set-totals` bakes the flag onto the card as
`"notPlanned": { "kind": "ante", "why": "…" }` — exclusion is carried *as* its reason, so a not-planned
card can never render as an unexplained gap. Those cards stay in `draft` / `extraGroups` (the detail
view lists them with a badge) but drop out of `total` / `extraTotal` while unimplemented and are counted in
`notPlanned` / `extraNotPlanned` instead, so "complete" means *everything we intend to build is built*.
Implementing one silently un-excludes it: the flag only ever moves a card out of the still-to-do
bucket. `scripts/card-status` applies the same manifest in its `Skip` column.

**Implementation progress** — `GET /api/sets/progress` → the distinct-implemented-cards-over-time
series (one cumulative point per calendar day since the project began), `[{ date, added, total }]`.
Drives the chart behind the Set Completion overall-progress element. Git history isn't reachable at
runtime, so `scripts/card-progress-graph` bakes the series (alongside the root
`card-implementation-progress.html` + README SVG) into
`game-server/.../resources/coverage/implementation-history.json`.

The denominator (canonical booster + extra front-face card names) isn't knowable at runtime — it
lives only in the local Scryfall cache. `scripts/gen-set-totals` bakes those canonical cards, split
into `draft` (some printing of the card in that set is Scryfall `booster: true`) and `extra`, each
`{ name, img }` (direct CDN art URL) plus `{ products, group }` on the extras, into
the committed `game-server/.../resources/coverage/set-totals.json` resource (same partitioning as
`scripts/card-status`, so the numbers match its report). Baking the art URL lets the
detail view render set-specific images for *missing* cards too, without hammering the rate-limited
Scryfall name-lookup API. At request time `SetCoverageService` joins that static denominator with the
*live* card catalog: `implemented` is the count of a set's canonical names we've actually authored
(`card` + `basicLand` + reprint `Printing` rows, front-faces) — an intersection, so it can never
exceed the canonical count. A set with no booster (Commander / supplemental, every card
`booster: false`) uses the whole set as the main pool, so its headline isn't a useless 0/0. Re-run
`scripts/gen-set-totals` (after `scripts/card-status --refresh`) to refresh totals for new/spoiler
sets.

## 3b. AI Assistance Payload (REST / HTTP)

In-app AI help for the player at the wheel: **Suggest Pick** (draft) and **Auto-build** (deckbuild).
Stateless w.r.t. the draft/deckbuild flow — the client sends card **names** (it already holds the
pack/pool) and the server re-resolves them against the card registry. The actual engines live behind
a pluggable SPI in the `ai` module (`AdvisorCatalog`). Two engines ship: **`heuristic`** (the
default, effect-tree heuristic) and **`draftsim`** (a port of the Draftsim ratings/archetype model;
loads per-set ratings/removal/archetype tables, falling back to a rarity ladder for sets it has no
table for). The client picks the engine via the per-player dropdown; `advisorId` omitted ⇒ default.

**Gating.** When a `lobbyId` is supplied and that tournament has `aiAssistEnabled = false` (a
`LobbySettings` field, host-toggled), every endpoint below returns **403**. The client also hides the
controls. Requests with no `lobbyId` (practice) are allowed. This gate is **advisory, not
anti-cheat**: it trusts the client-supplied `lobbyId` (as do the other REST endpoints), so a modified
client could still reach the engines. The toggle signals that assistance is unwelcome for an event;
it does not hard-enforce it.

**List engines** — `GET /api/ai-advisors` → `{ "draft": [{ "id", "name" }], "deckbuild": [...] }`.
Populates the per-player engine dropdowns.

**Suggest a pick** — `POST /api/draft/suggest-pick`

```json
{ "lobbyId": "lob_1", "advisorId": "draftsim", "pack": ["Shivan Dragon", "..."],
  "pickedSoFar": ["..."], "packNumber": 1, "pickNumber": 3, "picksRequired": 1,
  "setCodes": ["LTR"] }
```
Response: `{ "advisorId", "scores": [{ "cardName", "score": 0-100, "reason" }], "recommended": ["..."] }`.
`setCodes` lets a set-specific engine (Draftsim) load the right tables; when a known `lobbyId` is
supplied the server overrides it with the lobby's authoritative set codes (the body value is the
practice / no-lobby fallback). The heuristic engine ignores it.

**Auto-build / complete a deck** — `POST /api/deckbuild/auto-build`

```json
{ "lobbyId": "lob_1", "advisorId": "draftsim", "pool": ["Bear", "Bear", "..."],
  "basics": ["Plains", "Island", "Swamp", "Mountain", "Forest"],
  "lockedDeck": { "Bear": 2 }, "targetSize": 40, "setCodes": ["LTR"] }
```
Response: `{ "advisorId", "deckList": { "<name>": <count> }, "score": <number|null>, "archetype": <string|null> }`.
The client splits `deckList` into non-land cards + basic-land counts and applies it via the
deckbuilder's `setDeck`. `lockedDeck` empty = build fresh; non-empty = keep those cards and only fill
the rest (**heuristic** engine). The **draftsim** engine ignores `lockedDeck`/`targetSize` and always
returns a fresh 40-card limited build (23 nonland + 17 lands), matching the original Auto-Build.

## 3c. Cube Pack Source (WebSocket)

`UpdateLobbySettings` may replace the lobby's normal set source with a cube by sending the full
`cubeCards` name list plus `cubeName`, `packSize`, and `cubeBasicLandSetCode`. Duplicate names are
duplicate physical cards. The server resolves the entire list atomically; an unresolved card rejects
the update, and `cubeCards: []` clears cube mode. While a cube is active, `setCodes` changes,
`boosterDistribution`, and `chaosBoosters` are inert.

`LobbySettings` broadcasts only the public summary: `cubeName`, `cubeCardCount`, `packSize`,
`cubeBoosterStyle`, and `cubePoolPlay`. The synthetic `CUBE` set is deliberately absent from
`availableSets`. The server rejects starting a shuffled cube when the selected format would need more
cards than the cube contains.

`cubeBoosterStyle` (sent with `cubeCards`; absent = `SHUFFLED`) picks how the cube becomes packs:

| Style | Packs |
|-------|-------|
| `SHUFFLED` | The classic cube: shuffled once and dealt in packs of `packSize`; each physical card opens at most once, so capacity applies. |
| `PLAY_BOOSTER` | Printed like a set's Play Booster: 7 commons, 3 uncommons, a rare/mythic, two any-rarity wildcards (13 cards). |
| `DRAFT_BOOSTER` | Printed like a mythic-era Draft Booster: 10 commons, 3 uncommons, a rare/mythic (14 cards). |

The booster styles print with replacement across packs (never a repeat within one), so they have no
capacity limit and a card's count is its weight within its rarity. `cubeRarities` (card name →
`COMMON`…`MYTHIC`) carries each card's rarity *in the cube* where it differs from the card's own — a
cube built from a set carries the set's rarities, since a reprint's own rarity is its first printing's.
Special and bonus rarities print as rares. `LobbySettings.packSize` reports the layout's size (13/14).

Saved cubes are account data, not lobby data: `/api/account/cubes` (see
[`accounts-and-persistence.md`](accounts-and-persistence.md)) stores them, and the lobby only ever
sees the expanded `cubeCards` list — which is what lets a guest, or a cube that was never saved
anywhere, play exactly the same way.

### Pool Play

`UpdateLobbySettings.cubePoolPlay` turns a **cube `SEALED`** lobby into Pool Play: nothing is dealt,
every player's `cardPool` is the entire cube, and copies are unlimited up to the 4-of cap. It is
rejected on a lobby with no cube or a non-`SEALED` format (rather than accepted and ignored), and
cleared automatically when the cube is cleared or the format changes away from `SEALED`.

`SealedPoolGenerated.poolPlay` tells the deckbuilder which pool semantics apply: with `poolPlay: true`
`cardPool` is the whole cube and adding a card must not consume it, so the client shows copies-in-deck
rather than copies-remaining. Consequences on the server side: the capacity check does not apply, the
"copies available in pool" validation is skipped (membership + the 4-of cap still hold), and the
sideboard is **not** derived from the pool — a Pool Play deck submits an empty sideboard, because
deriving `pool − maindeck` would seed the entire cube into the SIDEBOARD zone.

## 3d. Free-for-All Lobby Mode (WebSocket)

A lobby carries two orthogonal axes: the **format** (`SEALED` / `DRAFT` / `PREMADE_DECKS` / …,
how the card pool is built) and a new **mode** (`gameMode`: `TOURNAMENT` or `FREE_FOR_ALL`, what
happens once decks are in). `TOURNAMENT` runs the existing round-robin bracket of 2-player matches.
`FREE_FOR_ALL` (CR 806) seats **every** lobby player (2–6) in **one** multiplayer `GameSession` —
no rounds, no matches, no bracket. The two axes compose: any pool-building format + FFA = "draft (or
sealed, or premade), then one N-player game".

- **`CreateTournamentLobby` / `UpdateLobbySettings`** gain an optional `gameMode` (default
  `TOURNAMENT`). `LobbySettings.gameMode` echoes it. Switching a lobby to `FREE_FOR_ALL` caps
  `maxPlayers` at 6. `TWO_HEADED_GIANT` and `TEAM_VS_TEAM` are the two **team** modes (see below);
  both share the single-pod FFA lifecycle (one `GameSession`, play-again, standings).
- **AI seats at a pod.** `AddAiToLobby` works in every mode and every format: an AI is an ordinary
  seat, counted by the mode's own cap, and the engine AI reads a pod as N opposing sides
  (`ai/engine/Sides.kt`) and a 2HG team's pooled life as one total. `FreeForAllHandler` wires each AI
  seat to the pod's `GameSession` when the game starts and marks them ready between games, so only
  the humans are ever waited on. Where the AI's deck comes from follows the format: a generated pool
  is built by `buildAiPoolDeck`, and `PREMADE_DECKS` — which generates no pool — has one rolled by
  `RandomDeckResolver` at the moment the AI sits down, the same component and the same rule the quick
  lobby's `vsAi` seat has always used. Changing the lobby's format or `deckFormat` afterwards
  re-rolls it, since both decide what may be in it.
- **`SetLobbyAiDeck { playerId, spec }`** is the per-seat twin of `SetQuickGameAiDeck`: the host picks
  what *one* AI brings, in the same `AiDeckSpec` vocabulary (`auto` / `sets` / `deck`). Held per seat
  on `LobbyPlayerState.aiDeckSpec` and echoed back as `LobbyPlayerInfo.aiDeck` — an `AiDeckSpecView`
  summary (kind, sets, label, card count, designated commanders), never the decklist itself, since
  lobby state re-broadcasts on every change. A `deck` spec carries an optional `commander`, and
  `secondCommander` for a partner pair (CR 702.124) — both kept out of `deckList`; the list
  is validated against the lobby's `deckFormat` on arrival, and the
  seat's deck is re-rolled immediately rather than at game start: the premade start gate wants every
  seat to have submitted, so the deck has to exist while the host is still looking at the lobby.
  Rejected outside `PREMADE_DECKS`, where the AI builds from the pool it was dealt. Without Commander
  rules a deck's commanders, a player's or an AI's, are ordinary cards of its library.
- **Commander AI.** Every source picks its own commander. `auto` / `sets` build a singleton deck to
  the lobby's commander-shaped `deckFormat` — or to paper Commander when the Rules axis says Commander
  and no legality was set — and a limited pool is built from with `CommanderDeckGenerator.generateFromPool`.
  A generated commander with a partner ability is paired with a partner from the same cards. With
  Commander Masters boosters in the packs (`LobbySettings.monoColoredPartners`) every commander of one
  or fewer colours has partner for deck building (CR 903.13f), for players and the AI alike.
  A `deck` spec is the one source that can be *missing* a commander, since the host chose the list; the
  server validates the full Commander deck on arrival and the lobby holds at its normal deck-submission
  gate until the choice exists. A seat whose pool holds no legal commander at all stays un-submitted
  rather than seating a deck the engine would refuse at init.
- **Attack rule.** The same two messages also carry an optional `attackMode` (default `LEFT`),
  echoed by `LobbySettings.attackMode`, choosing which opponents creatures may attack in the FFA
  game (CR 802 / 803; CR 806.2b requires exactly one): `MULTIPLE` (any opponent), `LEFT`, or
  `RIGHT` (only the neighbour in that seat direction). It threads to the engine via
  `GameConfig.attackMode` → `GameState.attackMode`; the legal-action enumerator filters
  `validAttackTargets` and the engine rejects an out-of-seat declaration. Ignored in `TOURNAMENT`
  mode and in any two-player game (all three modes permit the sole opponent). In game,
  `ClientGameState.attackMode` repeats it (`LEFT` / `RIGHT`; null for `MULTIPLE`) — fixed for the
  game, so only the full state carries it, never a delta — for the rail's direction header and
  seat tags; `validAttackTargets` stays the authority on what a declaration may name. Per-defender
  restrictions narrow it per attacker (CR 508.1b–c — Goblin Rock Sled, Blazing Archon): the sparse
  `attackTargetsByAttacker` map lists the legal targets of each attacker that may not attack all of
  `validAttackTargets`; an attacker absent from it may attack any of them, and a creature with no
  legal target at all is left out of `validAttackers`.
- **Team modes — Two-Headed Giant (CR 810) and Team vs. Team (CR 808).** Both split the pod into two
  even teams and share the same controls: an optional `randomTeams` (default **`true`**) and
  `teamAssignments` (playerId → team index `0`/`1`, full map), echoed by `LobbySettings`.
  `randomTeams = true` shuffles the seats into two even teams at game start, re-rolled each game;
  `false` uses the host's `teamAssignments`. At start the server resolves the partition
  (`EvenTeams.partition`): random, or the manual map balanced into even teams, falling back to
  seat-order grouping if the manual assignment can't form two equal teams. The result flows to
  `GameSession.teams` → `GameConfig.teams`. The two modes differ only in the engine `Format` chosen:
  - `TWO_HEADED_GIANT` — exactly four players (`Format.TwoHeadedGiant`): teams share one 30-life
    total, take shared turns, fight combined combat, and win/lose together. A single
    `DeclareBlockers` submission covers both teammates: `validBlockers` includes eligible
    creatures across their boards, and `blockableAttackers` names attacks that this declaration
    may block. The client uses these lists directly rather than inferring eligibility from
    card ownership or the attacked seat; confirming completes the whole team's declaration.
    If effects assign teammates' choices to different input actors, each owner submits separately
    and `proposedBlockerAssignments` carries the prior choices for display only. The engine applies
    the declaration atomically after validating the combined map; an illegal aggregate restarts
    the choices with an explanatory action description, without firing block triggers.
  - `TEAM_VS_TEAM` — an even pod of 4/6/8 (`Format.TeamVsTeam`, i.e. 2v2/3v3/4v4): **nothing is
    shared** (CR 808.5). Each player keeps their own 20 life and their own turn, is eliminated
    individually (CR 104.3b), and a team loses only once all its members have left (CR 104.2c).
    `maxPlayers` caps at 8.

  Both facts reach the client twice. The seat roster (`PlayerSeatInfo`) carries `teamIndex` for
  grouping and a game-level `teamSharedLife` flag (`true` for 2HG, `false` for Team vs. Team), and
  **`ClientPlayer` carries the same two fields on every state update**. The roster alone is not
  enough: it rides a one-shot game-start message, so a client that joins by *reconnecting*
  (hotseat, scenario, a dropped connection resuming) never sees it and would render a team game as
  a free-for-all. The client re-derives its seat → team map from the state on each update, which
  covers every entry path into live play; spectate and replay still seed theirs from their own
  rosters. Both `ClientPlayer` fields are additive with defaults (`null` / `false`), so they
  serialize away entirely outside a team mode.
- **Free mulligans.** By default a game that begins with more than two players (any FFA pod) uses the
  CR 103.5c multiplayer mulligan: a player's *first* mulligan is free — it bottoms 0 cards and doesn't
  count toward the mulligan limit. Two-player games have none. The host of a casual Commander lobby can
  override the allowance with `freeMulligans`: a nonnegative count, `-1` for unlimited, or omitted for
  the default. It is sent on `createQuickGameLobby` / `updateLobbySettings`, changed in a quick lobby
  by `setQuickGameFreeMulligans { count }`, and echoed on both lobby state messages. Turning on ranked or
  leaving Commander rules clears it. `mulliganDecision` carries `freeMulligansRemaining` (`-1` =
  unlimited) and `canMulligan`; its `cardsToPutOnBottom` counts only mulligans beyond the allowance.
- **Start.** When the last deck is submitted (or the host starts a premade FFA lobby), the server
  creates one `GameSession` seating all players and broadcasts **`freeForAllGameStarting`**
  `{ lobbyId, gameSessionId, gameNumber, players: PlayerSeatInfo[] }` — the FFA counterpart of
  `tournamentMatchStarting`. Each recipient's roster flags its own seat (`isYou`); spectators get an
  all-`isYou=false` roster. `GameStarted` + the mulligan flow follow exactly as in any game.
- **Mid-game elimination.** Conceding (or a disconnect-forfeit) in a >2 pod concedes that seat and
  the game **continues** for the rest (CR 800.4a). The conceding player gets a personal
  **`playerEliminated`** `{ gameId, reason }` so their client shows defeat and returns to the pod
  standings while the table plays on; everyone else sees the seat drop out via the normal state
  rebroadcast (the eliminated player's `ClientPlayer.hasLost` is `true`). The game-wide `gameOver`
  only fires when ≤1 player remains (CR 104.2a).
- **Standings + play-again.** When the game ends, **`freeForAllGameComplete`**
  `{ lobbyId, standings: FfaStandingInfo[], gamesPlayed }` reports the **elimination order** as
  placements (`placement` 1 = winner, then last-eliminated, … back to first-eliminated). The pod
  stays open: each player sends `readyForNextRound` ("Play Again") and, when all connected players
  are ready, a new game (`gameNumber + 1`) starts with the same seats. Replays are saved per game as
  usual and browsable via the lobby's replay endpoint.
- Quick Game stays strictly 2-player (its `QuickGameLobby.MAX_PLAYERS` is untouched); FFA lives only
  in the tournament-lobby infrastructure. Its opponent seat is mutable: the host sends
  **`AddQuickGameAi`** to fill an open 1v1 seat with the built-in AI and **`RemoveQuickGameAi`** to
  reopen that same seat to a human. `QuickGameLobbyState.vsAi` reports the current occupant rather
  than a separate lobby kind; the create message's `vsAi` remains a shortcut for initially filling
  the seat.

## 3d½. Best-of-three tournament matches (WebSocket)

A round-robin lobby's `LobbySettings.bestOf` is `1` (default) or `3`, set with
`updateLobbySettings { bestOf }`; `gamesPerMatch` stays the number of times each pair meets.
`LobbySettings.allowsSideboarding` is false for Jumpstart and Commander rules.

- **Each game** starts with `tournamentMatchStarting`, which now also carries `gameNumber`, `bestOf`
  and the score going in (`yourGameWins`, `opponentGameWins`). `opened: false` means the game isn't in
  the receiving tab: it waits in `activeGames` for a `viewGame`. That is how a new match starts in an
  event of more than two players; later games of the match, and the match of a two-player lobby, open
  in the home tab by themselves unless it is busy with another game.
- **Between games.** A game that doesn't decide the match is followed (after `gameOver`) by
  **`betweenGames`** to each seat: the score, `lastGameResult` (`WIN`/`LOSS`/`DRAW`), the seat's
  `deck` for the next game, its `sideboard` (pool − deck in Limited, CR 100.4b; the brought sideboard
  for premade decks), the `registeredDeck`, `cards` (a `SealedCardInfo` for every name), free
  `basicLands` (Limited), `youChoosePlayDraw` (the loser of the last game, or after a draw whoever chose
  last time — CR 103.1), `startingPlayer` once chosen, and both seats' ready flags. It is re-sent whole
  on every change and on reconnect (after `tournamentStarted`).
- The seat answers **`submitMatchDeck`** `{ deck, playFirst? }`: the server validates the deck like a
  submission (Limited: from the pool, basic lands free, ≥40; premade: only trades with its registered
  sideboard), stores it for the rest of the match, and readies the seat. **`editMatchDeck`** takes the
  ready back. The next game starts when both seats are ready; AI seats ready at once and always play.
- **Decided.** `matchComplete` as before; `MatchResultInfo` now carries `player1GameWins` /
  `player2GameWins`. Sideboarded decks are match-scoped: the next match starts from the registered deck.
  Between matches the player may `unsubmitDeck` to rebuild from the pool (refused mid-match).

## 3e. Playing for Ante (WebSocket / REST)

An opt-in lobby setting (CR 407), never on together with ranked. Lobby fields: `LobbySettings.playingForAnte`
(set with `updateLobbySettings { playingForAnte }`), `QuickGameLobbyState.playingForAnte` (set with
**`setQuickGameLobbyAnte`** `{ playingForAnte }`), and `playingForAnte` on both create messages. In game,
`ClientGameState.playingForAnte` is true and each player's anted cards arrive as an ordinary public zone,
`{ ownerId, zoneType: "Ante" }`. Deck submission rejects ante-only cards outside such games with error code
`REQUIRES_ANTE`.

**`gameOver.ante`** — null unless the game was for ante:
`{ scope: "EVENT" | "SPOILS", transfers: [{ cardName, imageUri, fromPlayerId, fromPlayerName, toPlayerId,
toPlayerName, cause: "ANTE" | "OWNERSHIP", refilledWith? }] }`. `EVENT` (a 1v1 Limited tournament) means the cards
moved between the players' pools for the rest of the event; `refilledWith` names the basic land added to keep the
loser's deck at 40. `SPOILS` means they were recorded on signed-in players' profiles, readable with
`GET /api/stats/me/spoils` → `{ won: Spoil[], lost: Spoil[] }`, `Spoil = { cardName, imageUri, opponentName, gameId, at }`.

**`gameOver.canPlayAgain`** — true for a vs-AI quick game. The client may then send **`playAgainVsAi`**
`{ gameId }` (any time within the recipe's 12-hour sweep) to start the same game again at once: same settings,
and both decks exactly as dealt — a Random pool and the AI's generated deck are replayed, not re-rolled. The new
game arrives as an ordinary `gameCreated`; a replay that can't start answers with an `INVALID_ACTION` error and
can be tried again. Each replay records its own recipe, so Play Again chains.

## 3f. Supplementary decks (WebSocket / REST)

`GET /api/unfinity` lists `attractions` with a name and `faces` (collector number, numbered lights,
image URI), and `stickerSheets` with a number, name and image URI. A face's collector number pins
its rules as well as its image.

A constructed deck may include either or both optional fields below alongside its sideboard.
`CreateGame`, `JoinGame`, `SubmitQuickGameLobbyDeck`, premade `SubmitSealedDeck`, the fixed AI deck
spec and `POST /api/decks/validate` accept the same fields. `POST /api/decks/legal-formats` takes
them in a separate `supplements` map keyed by the same deck IDs as `decks`.

- `attractions` is an array of at least ten different Attraction names, each in the usual
  `{"name":"Balloon Stand","printing":{"setCode":"UNF","collectorNumber":"200d"}}` entry shape.
  Omitting `printing` selects the default face. Attractions cannot be in the main deck or sideboard.
- `stickerSheets` lists at least ten different sheet numbers. The game selects three at random.

An empty list has the same effect as omitting the field. Both lists are independent of deck size.
The server retains the original lists for replay and reshuffles for a rematch. A scenario seat instead
supplies its remaining Attractions in draw order and up to three already revealed sheet numbers.

## 4. Scenario Builder Payload (REST / HTTP)

The Scenario Builder lets any player construct an arbitrary board state and play it. It is a
production feature: `POST /api/scenarios` is **not** gated behind `game.dev-endpoints.enabled`
(the older `POST /api/dev/scenarios` is the dev-only equivalent and shares the same request
shape + builder via `ScenarioBuilderService` / `ScenarioSessionFactory`).

**Request: `POST /api/scenarios`** (`ScenarioRequest`)

```json
{
  "player1Name": "Me",
  "player2Name": "Also me",
  "player1": {
    "lifeTotal": 20,
    "hand": ["Lightning Bolt"],
    "battlefield": [
      { "name": "Grizzly Bears", "tapped": true, "counters": { "PLUS_ONE_PLUS_ONE": 2 } },
      { "name": "Pacifism", "attachedTo": "Grizzly Bears" }
    ],
    "graveyard": ["Mountain"],
    "exile": ["Swamp"],
    "library": ["Forest", "Forest"],
    "sideboard": ["Boomerang Basics"],
    "commanders": []
  },
  "player2": { "lifeTotal": 20, "battlefield": [{ "name": "Hill Giant" }] },
  "phase": "PRECOMBAT_MAIN",
  "activePlayer": 1,
  "mode": "SELF"
}
```

- `mode` selects how the opponent seat is filled: `SELF` (single-client hotseat / play against
  yourself — one token controls both seats), `AI` (engine AI, requires `game.ai.enabled`;
  `aiPlayer` 1|2 picks the seat), or `TWO_PLAYER` (two tokens). When omitted it is derived from
  `aiPlayer` for back-compat.
- `sideboard` is the "outside the game" zone (CR 400.11). Without it a card that reaches outside
  the game has nothing to find, so the wish cycle and Strixhaven's **Learn** (CR 701.48) can only
  ever take their other branch — seed a Lesson here to exercise Learn's Lesson half.
- `dungeon` (`{ "name": "Undercity", "room": "Forge" }`) and `completedDungeons` (`["Tomb of
  Annihilation"]`) on a seat stage its dungeon state (CR 309); `monarch` / `initiative` (1-based
  seat) at the top level stage who holds those designations. Staged state triggers nothing — the
  board starts as if it had already happened.
- Validation rejects unknown card names and (production) enforces per-zone + total card caps,
  returning `400` with `{ "errors": ["Unknown card: …", …] }`.
- `customCards` (optional) is a list of **Scryfall(-style) card objects, as JSON strings**. Argentum
  Assay compiles each into a real `CardDefinition` and registers it in a `CardRegistry` overlay for
  that session only, so its name can be used in any zone like a corpus card. Requires
  `game.dev-endpoints.enabled`; a card any of whose printed lines Assay cannot read is refused with
  the line that stopped it. The sources travel with the scenario (JSON, file, share link) — without
  them the names do not resolve and the request fails with `Unknown card`.

**Dev-only: `POST /api/dev/scenarios/assay`** (`AssayCompileRequest` → `AssayCompileResponse`) —
compile one pasted card without starting a game. Always `200`; a card that does not compile is the
answer, not an error.

```json
// request
{ "json": "{\"name\":\"Argentum Sentinel\",\"mana_cost\":\"{2}{W}\", …}" }

// response
{
  "cardName": "Argentum Sentinel",
  "compiled": true,
  "lines": [
    { "index": 0, "text": "Flying, vigilance", "verdict": "ROUND_TRIP" },
    { "index": 1, "text": "When ~ enters, draw a card.", "verdict": "ROUND_TRIP" }
  ],
  "declines": [],
  "warnings": [],
  "definition": { "name": "Argentum Sentinel", "…": "the compiled CardDefinition" }
}
```

`verdict` is the touchstone's own vocabulary (`ROUND_TRIP` | `VARIANT` | `DECLINED` | `AMBIGUOUS` |
`MISMATCH`); `printed` carries the canonical spelling of a `VARIANT`, and `explanation` carries
`assay explain`'s caret for a line that declined. Lines are shown normalized, where `~` is the
card's own name.

**Response** (`ScenarioResponse`)

```json
{
  "sessionId": "…",
  "player1": { "name": "Me", "token": "<token>", "playerId": "player-1" },
  "player2": { "name": "Also me", "token": "<token>", "playerId": "player-2" },
  "message": "Hotseat scenario created — you control both players.",
  "mode": "SELF"
}
```

The client joins by navigating to `/?token=<token>` (token-based connect). For `SELF`/`AI` a
single human token is returned (in `SELF` both `playerX.token` echo the same value); for
`TWO_PLAYER` the two tokens differ.

### Hotseat (`hotseat` on the client state)

`SELF` mode stamps a `HotseatControlComponent(controllerId)` on every seat, so the engine's
`GameState.actorFor(playerId)` routes input authority (decision delivery, legal-action
enumeration, per-action seat authorization, and hand visibility) for both seats to the single
connection — the non-turn-scoped generalization of the Mindslaver-style hijack seam. The
client state carries a boolean **`hotseat`** so the UI can show a "controlling both players"
banner and act for whichever seat currently holds priority (board actions ride the
server-provided `legalActions`, which already carry the acting seat; `SubmitDecision` is stamped
with `pendingDecision.playerId`; combat declarations with the active/defending seat).

### Compact replays (record inputs, re-simulate)

Replays are stored as **inputs, not snapshots**. A finished game is persisted as a `CompactReplay`:
its `setup` (RNG seed, decks, seat ids, format/teams/attack-mode) plus the ordered `actions` stream
that was applied. Because the engine is a pure, deterministic function and mints every entity id
from a state-threaded counter (never a UUID), `ReplayReconstructor` rebuilds the initial
`GameState` with that seed, folds the actions back through `ActionProcessor`, and re-runs the same
`SpectatorStateBuilder`/diff the live broadcast used — regenerating the exact `{initialSnapshot,
deltas}` stream the viewer consumes. This is kilobytes per game instead of a masked snapshot + a
per-frame delta + a full unmasked `GameState` per frame.

Decision IDs now come from the serialized `GameState.nextRoutingId` counter, independently of
entity allocation and gameplay RNG. Repeating the same execution reproduces those IDs, so current
`SubmitDecision` records already address the reconstructed decision. Historical recordings used
random or clock-based IDs; reconstruction retains rebinding for those records while preserving
the recorded choice payload (entity-id targets/cards). Routing IDs are game-local correlation
tokens and must not be interpreted as globally unique identifiers or semantic action identity.

Both browser and AI adapters produce `LiveActionSubmission`: a canonical engine action and the
live `interactionEpoch` from the update that originated the choice. `GameSession.executeLiveAction`
checks that epoch and any pending-question ID under the same lock as execution, before changing
undo checkpoints, replay inputs, or message-id bookkeeping. Successful undo rotates the live
epoch without changing the restored engine checkpoint. A new session instance starts a new epoch.

Every full and delta update captures the epoch under the session lock. Browser decisions retain
an epoch-prefixed opaque ID; `executeClientAction` decodes it and verifies any explicit envelope
origin agrees. Other browser actions require the originating `interactionEpoch` in `SubmitAction`.
The client retains that origin while selecting targets, modes, or combat assignments, and clears
in-progress interaction state when a replacement epoch arrives. It never stamps an older choice
with the latest update's epoch. Older clients lacking an origin for ordinary actions fail closed.

In-process AI updates retain raw question IDs for engine simulations. The AI carries the update's
epoch through thinking and approval delays into its callback. Its adapter and every fallback action
use the same live acceptance operation. Missing or obsolete AI deliveries are discarded before
fallbacks, rejection accounting, or broadcasts. Rejection accounting and any resulting concession
also check the originating epoch atomically. Replay records only canonical engine actions.

A browser update whose `pendingDecision` has exactly one legal answer also carries that answer as
`autoAnswer` (a `DecisionResponse` already keyed to the routed decision ID). The server decides it
from the engine's own decision with `ForcedDecisionAutoAnswer`, which applies the AI's
`TrivialDecisions` and still asks when the question is how the player looks at cards. The client
never derives one: unless the player set *Choices with only one answer* to *Ask me every time*
(`gameplay.forcedChoices = 'ask'`), it keeps the question off screen and submits `autoAnswer`
unchanged as an ordinary `SubmitDecision`: at once under *Answer instantly* (`'instant'`), and under
*Answer for me* (`'delayed'`, the default) after a human-like delay drawn fresh per question
(0.8–2.5 s, skewed short; see `humanAnswerDelayMs` in
`web-client/src/store/slices/handlers/autoAnswer.ts`). The engine still always asks (#3340), and
other seats still see the decision status while it waits. AI seats get no `autoAnswer`; they answer
through `TrivialDecisions` directly.

`SelectCardsDecision.openingHand` marks the question every player gets once all hands are kept. With
no options, the client submits its `autoAnswer` after the same delay and shows no notice, whatever
`gameplay.forcedChoices` says; `gameplay.emptyOpeningHandPrompt = true` shows the question instead.

`autoAnswerPublic: true` travels with an `autoAnswer` whose forcedness everyone can already see, and
the client then sends it at once in both answering modes. `ForcedDecisionAutoAnswer.isPublic`
decides it and fails closed: only a target or card-selection question qualifies, and only when the
engine declared where its candidates came from (`DecisionContext.candidateZones`, set today by
triggered-ability targeting via `TargetCandidateZones`) and everything in those zones is visible to
a spectator, per `Visibility`: no hand, library or sideboard, and no face-down object. An unknown
source, a forced "no" (`YesNoDecision.yesAvailable = false`) and a private question are never
public.

`gameplay.forcedChoices` replaced the boolean `gameplay.autoAnswerForced`. The preferences document
is stored verbatim, so `parsePreferences` still reads the old field from a document that has no
valid new one: `true` → `'delayed'`, `false` → `'ask'`.

#### One store

Every replay — finished or still being recorded — is a row in `game_replays`, written by
`ReplayService` and nobody else. `ReplayStore` has two implementations: `JdbcReplayStore` when
accounts (and therefore a database) are enabled, and a bounded `InMemoryReplayStore` for a server
running without one. In-progress recordings are flushed to the store every few seconds by
`ReplayCheckpointFlusher` and picked back up on restart, which is what lets the Redis session blob
carry no replay data at all.

#### Bounded recordings

A recording stops after `ReplayRecordingPolicy.MAX_RECORDED_ACTIONS` (25,000) actions and the record
is flagged `truncated`. Storage isn't the reason — the input log is ~7 stored bytes per action — the
cost of *recording* is: the live log is a copy-on-write list, so a game's recording is O(n²) element
copies in its own length, and the flusher re-encodes the whole log every few seconds until the game
ends. Both are free at the few hundred actions a real game takes and ruinous at six figures.

Past the cap the log is frozen: an undo may still shorten it (leaving a valid shorter prefix) but
nothing may extend it again, or the record would have a hole in the middle and reconstruct a game
nobody played. The result is the same "keep the honest shorter prefix" outcome a lost flush already
produces, and `viewerPayload` reports it — the frames are an exact re-simulation and
`stateReproducible` stays true, so the scenario buttons keep working; only the ending is missing, and
the viewer shows a **Partial recording** badge (as against **From archive**, which means `DIVERGED`).

The cap sits deliberately *below* the game-level runaway backstop
(`GameStallGuard.MAX_ACTIONS`, 50,000 — see
[engine-server-interface.md](engine-server-interface.md) → *The server's own game over*): if a game
gets that long we would rather truncate the record than end a game somebody is playing, so the
recording gives up first and the game carries on.

The flush is on a timer, not per action, so a crash can lose the tail of a recording. Splicing the
rest of the game onto that short prefix would produce a record of a game nobody played, so each
flush also writes a `resume_fingerprint` of the live position; on restore, `GameSession` compares it
against the recovered state and stops recording if they disagree, keeping the shorter honest replay.

#### Surviving deploys

An input log only reproduces a game while the engine folding it behaves as it did on the day — and
in this engine *cards are data the engine folds through*, so editing a card rewrites the past. Three
things address that:

| | What | Cost |
|---|---|---|
| `pinnedCards` | Compiled `CardDefinition` JSON for every card in the decks, overlaid on the live corpus during reconstruction (`ReplayCardPin` → a child `CardRegistry`). Card edits stop mattering; ability ids also stay stable, so recorded yields keep matching. Stored in its own write-once `pinned_cards` column, not in `data`, so the periodic flush doesn't rewrite it. | 7 KB gzipped on POR (34 definitions) up to ~40 KB on a modern set (113) — scales with deck variety, not game length, and is usually the largest part of a record |
| `checkpoints` | A cheap position fingerprint (`ReplayFingerprint`: entity counter, clock, turn/phase, zone sizes, life) every 20 actions. Catches *silent* drift — actions that still apply but no longer produce the board that was played — instead of rendering it. | ~30 bytes each |
| `presentation` | The `{initialSnapshot, deltas}` stream, materialized just after game over (the last moment we're provably on the recording build, on a background thread so it stays off the game-over path) and stored gzipped in its own column. A result rather than a recipe, so it renders regardless of engine changes. | ~62 KB gzipped for a 357-action game, ~160 KB for a 1650-action one — this one *does* scale with game length |

`ReplayService.viewerPayload` picks between them: re-simulate first, and if that comes back faithful
serve it (current view code, and "share frame as scenario" works because a real `GameState` exists);
if it diverged, serve the archived frames instead, flagged `degraded`. `ReplayFidelity` (`EXACT` /
`UNVERIFIED` / `DIVERGED`) and `stateReproducible` ride in the endpoint metadata, and the viewer
shows a **From archive** badge and hides the scenario buttons when the position can't be rebuilt.

`CompactReplay.version` is 2. All v2 fields default to empty and `persistenceJson` ignores unknown
keys, so records round-trip in both directions across a rolling deploy. `engineVersion` (the git sha,
passed to the backend image as `COMMIT_HASH`) is stamped on every record so a replay that stops
re-simulating can be traced to the build that recorded it.

**How big are they in practice?** `CompactReplaySizeBenchmark` (game-server, disabled by default)
plays whole games with purely random actions through the real `GameSession` recording path and
measures both payloads. On POR, ~1650 actions over ~32 turns per game:

| Payload | Raw JSON | Stored (gzip+base64) |
|---|---|---|
| Input log + pins + checkpoints (`data`) | ~237 KB | **~11 KB** (~7 B/action; ~7 KB of that is the 34 pinned card definitions) |
| Archived frame stream (`presentation`) | ~8 MB | **~160 KB** — ~14× the input log |

**POR is the cheap end of the range, though — don't plan capacity from it.** Portal's cards are
simple, so its definitions are small and there are few distinct ones. The pins scale with *deck
variety and card complexity*, not with game length, and on a modern set they dominate everything
else. Measured on a real 357-action ECL game (40-card decks, human vs AI), per stored column:

| Column | Stored (gzip+base64) | Scales with |
|---|---|---|
| `data` — input log + checkpoints | **~4.8 KB** | game length |
| `pinned_cards` — 113 definitions | **~40 KB** | deck variety / card complexity (fixed per game) |
| `presentation` — archived frames | **~62 KB** | game length |

So ~107 KB per finished game, and **the pins are the single largest cost** — bigger than the input log
by an order of magnitude, and unrelated to how long the game ran. Two consequences: budget per *game*,
not per *action*; and a 20-turn concession costs nearly as much as a 40-minute grind.

The input log itself stays genuinely tiny (~4.8 KB here, ~13× smaller than the archive), which is what
keeps re-simulation the primary path. But note that the size argument is no longer the *reason* it is
the record — with the pins counted, the recipe and the result are the same order of magnitude. The real
reason is that only the input log can rebuild a real `GameState`, which is what "share frame as
scenario" needs.

This split is also why the pins live in their own column rather than inside `data`: the flush rewrites
`data` every few seconds for the length of a game, and folding 40 KB of never-changing definitions into
each of those writes cost ~12× more per flush than the action log itself. See `V11__replay_pins_write_once.sql`.

Random play is action-heavy (it passes priority constantly and rarely closes out a game), so real
AI/human games tend to have shorter action logs — but the same or larger pins. Run it with:

```bash
./gradlew :game-server:test --tests "*.CompactReplaySizeBenchmark" -Dbenchmark=true -DbenchmarkGames=40 -DbenchmarkSet=BLB
```

### Replay files (export / upload)

A finished game's `CompactReplay` can leave the server as a file and come back to be watched:

- **Export** — `GET /api/public/replays/{gameId}/export` returns the record's plain JSON
  (`ReplayCodec.encodeJson`, pins included) as an `argentum-replay-<gameId>.json` attachment.
  `FINISHED` records only: the seed plus decklists reveal every hand and library order.
- **Upload** — `POST /api/public/replays/upload` takes the raw file as the body (plain or gzipped
  JSON), re-simulates it without storing it, and answers in the same `{metadata, initialSnapshot,
  deltas}` shape as `GET /api/public/replays/{gameId}`, with `stateReproducible: false` (nothing is
  stored for the scenario endpoints to find). `ReplayFile` caps the upload size, its inflated size,
  seats, deck sizes, pinned cards and action count before anything runs; errors are `400 {error}`,
  and a server already re-simulating its quota of uploads answers `429`.

The same `FINISHED` gate covers `ReplayService.reconstructStateAt`, so neither the full-state
download nor `from-replay-frame` can read a game still in progress.

### "Share frame as scenario" (replay)

The replay viewer can also reproduce an **exact full-state snapshot** — stack, targets, floating
effects, mana, counters and all trackers, not just the public board — by re-simulating the compact
replay up to the requested frame (so no full `GameState` is stored per frame). Two entry points:

- **Share as scenario** → copies a *short* link that only references the stored frame:
  `/scenario?replay=<gameId>&frame=<n>`. Opening it `POST`s to `/api/scenarios/from-replay-frame`
  (`{gameId, frame, mode?}`), which calls `ReplayService.reconstructStateAt(gameId, frame)` and
  injects the result into a fresh hotseat session (`mode=SELF` default).
- **Download** → saves the frame's full state as a JSON file
  (`GET /api/public/replays/{gameId}/frames/{frame}/full-state`). Reload it locally from the
  builder's **Load file** button, which `POST`s the file to `/api/scenarios/from-state` (a raw
  serialized `GameState` body) and jumps in. "Load file" also accepts a **name-based** scenario
  JSON (like the `manual-scenarios/*.json`), loading it into the editable builder instead.

A snapshot is exact but **not editable** in the card-search builder; the builder's own name-based
`?s=` share remains for authoring/editing. The engine `GameState` is (de)serialized with
`persistenceJson` (`allowStructuredMapKeys` — `zones` is keyed by `ZoneKey`).

### Pile decision membership

`SplitPilesDecision` includes `allowUnassigned` (default false), `maxPileMemberships` (entity ID to
maximum distinct pile count, absent entries default to one), and `useTargetingUI` (default false).
Responses continue to use `PilesSplitResponse` with a list of piles, including empty piles. For
randomized blocker piles, the legal action's description is "Choose blocker piles"; submitting its
empty `DeclareBlockers` opens the decision instead of declaring no blockers.

For a constrained split, `pileOptions` limits the cards eligible for each pile and
`requiredAssignments` fixes the total number of memberships. `suggestedPiles` supplies one
server-validated plan for automated responders. After randomized assignment, these fields let the
player choose a legal subset on the battlefield without rerolling or enumerating every combination.
The continuation also checks the resulting combat restrictions before committing any block.

### Mana spending permissions

`ClientPlayer.manaPaymentColors` is an optional map from required pip symbols to accepted actual
mana colors, computed by the engine. For Sunglasses of Urza it includes `"R": ["R", "W"]`.
The existing mana readouts consume these server-provided options; mana source/pool colors and printed
costs remain unchanged. The field defaults to empty and is public information.

### Jumpstart pack selection

For a lobby selecting only one of `JumpstartPacks.SUPPORTED_SETS` (`J25`, `J22`, `JMP`), ordinary `SEALED` and
`DRAFT` use Jumpstart by default. The client presents this as **Jump In**; it creates a `SEALED` lobby selecting
the Jumpstart set the player chose under "Packs from" (default `J25`),
with `useJumpstart: true` and one game per matchup. It uses the existing tournament transport,
AI seats, private pack selections, reconnect and automatic deck submission.
`LobbySettings.useJumpstart` is the host's persistent preference; `jumpstartEligible` and
`jumpstartActive` are server-derived. Selecting multiple sets, a cube, Commander rules, or another
pack format disables Jumpstart. Setting `useJumpstart: false` in `updateLobbySettings` retains the
traditional draft/sealed flow, including its pack-count settings.

Starting Jumpstart enters `DECK_BUILDING`, but sends no editable sealed pool. Each player's
`lobbyUpdate.jumpstart` contains only their own `selectedPacks`, three `offers` and three
`secondOffers` (`id`, `theme`, `cards`), both rolled when Jumpstart starts so a pair is chosen on one
screen. The client sends `pickJumpstartPacks { firstPackId, secondPackId }`; the server validates
the first against `offers` and the second against `secondOffers`, adds both entire 20-card packs,
and submits the 40 cards unchanged through the normal deck submission path. Players remain on the
private pack screen until everyone has chosen, then the server readies the first matchup
automatically. Later rounds use the ordinary tournament readiness flow. AI seats select packs
server-side. Players cannot add lands, remove cards, or edit this deck. Offers, selections, and the
preference survive persistence and reconnection; a pair can be chosen only once, so a retransmit
cannot choose another.

`game-server/src/main/resources/jumpstart/j25.txt` holds the 121 paper Foundations Jumpstart variants across 46
themes, generated from MTGJSON's J25 Jumpstart deck files. The checked-in `game-server/src/main/resources/jumpstart/j22.txt` contains Wizards' 121 paper J22
variants across 46 themes, taken from the [published decklists](https://magic.wizards.com/en/news/feature/jumpstart-2022-booster-themes-and-card-lists).
`game-server/src/main/resources/jumpstart/jmp.txt` contains Wizards' 121 paper JMP
lists (including cards printed in M21). Themed basic-land labels are normalized to their printed
names. A variant is available only when every card resolves in the enabled catalog and no card is
banned; missing cards are never substituted. Start requires three complete themes. Three distinct
themes are sampled for each offer, then one available variant per theme; a theme can appear again
in the second offer. This provides Arena-style choices over paper lists, without Arena's card
substitutions or rarity-weighted offering algorithm. Initially the newly completed starter themes
are Archaeology, Goblins, and Unicorns. Other themes unlock automatically as cards are implemented.


### Dependent target choices

Target requirement metadata may also carry `exclusiveGroups`: disjoint, server-computed card-ID
lists from which the player may select at most one card each. `minTargets` / `maxTargets` specify
whether every group is required. The client uses the lists to disable incompatible picks and retains
selections across graveyard tabs; it does not calculate card ownership or group membership. Both legal
action slots and `ChooseTargetsDecision.targetRequirements` carry the same constraint. The server
validates the submitted picks against the groups as well as the target count and legal candidates.
This differs from `selectionGroups`, where *all* selected cards must belong to one compatible pool.
`SelectCardsDecision` may carry the same `selectionGroups` shape (Illuminated Folio's "reveal two
cards from your hand that share a color" sends one group per color): every pick must sit in one
group, a card may belong to several, and the server rejects a selection no single group holds.

`SelectCardsDecision.optionHints` maps a card ID to the line shown under that card, for a question whose
picks do different things (the opening-hand question carries each card's own ability text). The server
drops the hints of cards the recipient may not see. With `ordered`, the picks are used in the order sent.

A legal action's per-slot `targetRequirements` may carry `validTargetsByPrefix`.
This maps the comma-joined entity IDs selected for earlier slots, in order, to the
legal choices for this slot. IDs are UUIDs. A missing key means no legal choices;
a null/absent table means the ordinary `validTargets` list applies. The latter is
the union for dependent slots, not permission to combine arbitrary choices.
The engine excludes earlier choices with no legal completion. The web client uses
the table when advancing targeting and rebuilds that branch after Back changes an
earlier choice. No hidden-zone data is included: dependent slots currently select
players and battlefield permanents only.

A `ChooseTargetsDecision` — the "choose new targets" prompt for a copied spell or
triggered ability — carries the same shape per `TargetRequirementInfo`:
`legalTargetsByPrefix`, keyed by the first `prefixLength` slots' answers (default:
every earlier slot; the earlier slots are always single-target, so the join is
unambiguous). Each slot contributes its selected IDs comma-joined, a kept
copy target (an empty answer) contributes `""`, and slots are joined by commas, so
"keep the opponent" keys the land slot as `""` and "change it to player B" as `B`.
When present it replaces `legalTargets` for that slot (which then holds the union,
for display), and the server validates each answer against the entry its earlier
answers select. A kept target may stay even if it is already illegal (CR 707.10c),
but a changed target must not make a kept one illegal (CR 115.7d): the server
rejects that answer, and an earlier choice whose later slots then have no legal
answer is left out of the table.
