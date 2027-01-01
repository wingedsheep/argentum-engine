package com.wingedsheep.gameserver.protocol

import com.wingedsheep.gameserver.lobby.DraftSelections
import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.engine.legalactions.OwnStackStop
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.PrintingRef
import com.wingedsheep.engine.core.GameAction
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Messages sent from client to server.
 */
@Serializable
sealed interface ClientMessage {
    /**
     * Connect to the server with a player name.
     *
     * [token] is the in-memory reconnect token (anonymous session continuity). [authToken] is the
     * optional durable account auth token (from magic-link login) — when present and valid, the
     * connection's identity is linked to that account so its games count toward the account's stats.
     *
     * [connectionId] is an id the client keeps per browser tab. Tabs that send one can be open side by
     * side; a client that sends none gets one connection per player, resumed into its current game.
     * [gameSessionId] is the game this tab is for, when its URL names one: the tab then shows that
     * game and leaves the player's other tabs alone. Without it the tab is the player's home tab, unless
     * [home] is false: a tab on another page, which must not take the lobby from the tab that has it.
     */
    @Serializable
    @SerialName("connect")
    data class Connect(
        val playerName: String,
        val token: String? = null,
        val authToken: String? = null,
        val connectionId: String? = null,
        val gameSessionId: String? = null,
        val home: Boolean = true,
    ) : ClientMessage {
        /** Incoming messages are logged, and both tokens are credentials: never print them whole. */
        override fun toString(): String =
            "Connect(playerName=$playerName, token=${token?.let { "${it.take(8)}..." }}, " +
                "authToken=${authToken?.let { "<redacted>" }}, " +
                "connectionId=$connectionId, gameSessionId=$gameSessionId)"
    }

    /**
     * Show one of the player's own unfinished games in this tab, leaving any other it was showing.
     * Answered with [ServerMessage.GameOpened], or [ServerMessage.GameUnavailable].
     */
    @Serializable
    @SerialName("viewGame")
    data class ViewGame(val gameSessionId: String) : ClientMessage

    /**
     * Make this the player's home tab, the one that follows their lobby and tournament. Answered
     * with [ServerMessage.Reconnected] and the lobby's current state.
     */
    @Serializable
    @SerialName("viewHome")
    data object ViewHome : ClientMessage

    /**
     * Create a new game with a deck list.
     * Deck list maps card name to count.
     */
    @Serializable
    @SerialName("createGame")
    data class CreateGame(
        val deckList: Map<String, Int>,
        val vsAi: Boolean = false,
        val setCode: String? = null,
        /**
         * Optional per-card entries naming the printing each card shows. Art only: the deck that is
         * checked and dealt is [deckList], and a card no entry pins plays in its default printing.
         */
        val cardEntries: List<DeckEntryDTO>? = null,
        /**
         * Constructed sideboard ("outside the game", CR 100.4a), card name → count. Reachable
         * in-game only by wish effects (Burning Wish, …). Empty for almost every deck.
         */
        val sideboard: Map<String, Int> = emptyMap(),
        /**
         * Optional companion (CR 702.139): a card from outside the game this deck reveals, which
         * may be put into hand for {3} once per game. A sideboard card; added to [sideboard] when
         * it isn't listed there. The deck validator checks its condition.
         */
        val companion: String? = null,
        val attractions: List<DeckEntryDTO> = emptyList(),
        val stickerSheets: List<Int> = emptyList(),
    ) : ClientMessage

    /**
     * Join an existing game with a session ID and deck list.
     */
    @Serializable
    @SerialName("joinGame")
    data class JoinGame(
        val sessionId: String,
        val deckList: Map<String, Int>,
        /** Rich, optionally-pinned entries. See [CreateGame.cardEntries]. */
        val cardEntries: List<DeckEntryDTO>? = null,
        /** Constructed sideboard, card name → count. See [CreateGame.sideboard]. */
        val sideboard: Map<String, Int> = emptyMap(),
        /**
         * Optional companion (CR 702.139): a card from outside the game this deck reveals, which
         * may be put into hand for {3} once per game. A sideboard card; added to [sideboard] when
         * it isn't listed there. The deck validator checks its condition.
         */
        val companion: String? = null,
        val attractions: List<DeckEntryDTO> = emptyList(),
        val stickerSheets: List<Int> = emptyList(),
    ) : ClientMessage

    /**
     * Submit a game action for execution.
     */
    @Serializable
    @SerialName("submitAction")
    data class SubmitAction(
        val action: GameAction,
        val messageId: String? = null,
        val interactionEpoch: String? = null,
    ) : ClientMessage

    /**
     * Concede the current game. During a Magic subgame (CR 729), [subgameOnly] concedes just the
     * subgame and the main game resumes; otherwise the player concedes the main game too.
     */
    @Serializable
    @SerialName("concede")
    data class Concede(val subgameOnly: Boolean = false) : ClientMessage

    /**
     * Cancel a game that hasn't started yet (waiting for opponent).
     */
    @Serializable
    @SerialName("cancelGame")
    data object CancelGame : ClientMessage

    /**
     * Keep the current opening hand (end mulligan phase for this player).
     */
    @Serializable
    @SerialName("keepHand")
    data class KeepHand(val handIndex: Int = 0) : ClientMessage

    /**
     * Mulligan: shuffle hand back and draw a new hand.
     */
    @Serializable
    @SerialName("mulligan")
    data object Mulligan : ClientMessage

    @Serializable
    @SerialName("exileAndRedraw")
    data class ExileAndRedraw(val handIndex: Int = 0) : ClientMessage

    /**
     * Choose which cards to put on the bottom of the library after keeping a mulliganed hand.
     * The number of cards must equal the mulligan count (number of mulligans taken).
     */
    @Serializable
    @SerialName("chooseBottomCards")
    data class ChooseBottomCards(val cardIds: List<EntityId>) : ClientMessage

    // =========================================================================
    // Sealed Draft Messages
    // =========================================================================

    /**
     * Create a new sealed game with one or more sets.
     */
    @Serializable
    @SerialName("createSealedGame")
    data class CreateSealedGame(val setCodes: List<String>) : ClientMessage

    /**
     * Join an existing sealed game session.
     */
    @Serializable
    @SerialName("joinSealedGame")
    data class JoinSealedGame(val sessionId: String) : ClientMessage

    /**
     * Submit the built deck for a sealed game or a tournament lobby (Premade Decks format).
     * Deck list maps card name to count. The optional [commander] is honored only when the
     * tournament lobby's `deckFormat` is commander-shape (Commander / Brawl / Standard Brawl);
     * for other formats it's ignored. The commander card name MUST appear in [deckList] —
     * the validator and engine both rely on this invariant.
     */
    @Serializable
    @SerialName("submitSealedDeck")
    data class SubmitSealedDeck(
        val deckList: Map<String, Int>,
        val commander: String? = null,
        /** Rich, optionally-pinned entries. See [CreateGame.cardEntries]. */
        val cardEntries: List<DeckEntryDTO>? = null,
        /** Optional pinned printing for [commander]. Ignored when [commander] is null. */
        val commanderPrinting: PrintingRef? = null,
        /**
         * Optional second commander — the other half of a partner pair (CR 702.124). Honoured only
         * alongside [commander], and, like it, MUST appear in [deckList]. Whether the two may be
         * paired is the deck validator's call.
         */
        val secondCommander: String? = null,
        /** Optional pinned printing for [secondCommander]. */
        val secondCommanderPrinting: PrintingRef? = null,
        /**
         * Constructed sideboard ("outside the game", CR 100.4a), card name → count. Used for
         * constructed/premade lobbies; ignored for Limited lobbies, which derive the sideboard as
         * pool − maindeck server-side (CR 100.4b).
         */
        val sideboard: Map<String, Int> = emptyMap(),
        /**
         * Optional companion (CR 702.139): a card from outside the game this deck reveals, which
         * may be put into hand for {3} once per game. A sideboard card; added to [sideboard] when
         * it isn't listed there. The deck validator checks its condition.
         */
        val companion: String? = null,
        val attractions: List<DeckEntryDTO> = emptyList(),
        val stickerSheets: List<Int> = emptyList(),
        val draftSelections: DraftSelections? = null,
    ) : ClientMessage

    // =========================================================================
    // Tournament Lobby Messages
    // =========================================================================

    /**
     * Create a new tournament lobby for up to 8 players.
     * Supports both SEALED and DRAFT formats.
     */
    @Serializable
    @SerialName("createTournamentLobby")
    data class CreateTournamentLobby(
        val setCodes: List<String>,
        val format: String = "SEALED",     // "SEALED" or "DRAFT"
        val boosterCount: Int = 6,         // Sealed: boosters in pool, Draft: packs per player
        val maxPlayers: Int = 8,
        val pickTimeSeconds: Int = 45,     // Draft only
        val isPublic: Boolean = false,     // Created lobbies are private by default; host can make public in the lobby.
        /** Master switch for in-app AI assistance (Suggest Pick / Auto-build). Defaults off. */
        val aiAssistEnabled: Boolean = false,
        /** Lobby mode axis: "TOURNAMENT" (default) or "FREE_FOR_ALL" (one multiplayer game, 2-6 players). */
        val gameMode: String = "TOURNAMENT",
        /**
         * Free-for-All attack rule (CR 802/803): "LEFT", "RIGHT", or "MULTIPLE". Omitted, the lobby
         * defaults it from its rules — any opponent under Commander, attack left otherwise.
         */
        val attackMode: String? = null,
        /**
         * Ranked toggle, defaulting on for a tournament bracket. Only honored for "TOURNAMENT" mode.
         * At start, if not every seat is a signed-in human the game still runs — just unranked.
         */
        val ranked: Boolean = true,
        /**
         * Rules axis: [com.wingedsheep.sdk.core.GameRules] name. Null (an older client, or a client
         * that doesn't care) means the server derives it from [format] — a Commander pack shape
         * defaults to Commander rules.
         */
        val rules: String? = null,
        /**
         * Play the lobby's games for ante (CR 407). Ignored (forced off) when the lobby is ranked —
         * ranked games are never played for ante.
         */
        val playingForAnte: Boolean = false,
    ) : ClientMessage

    /**
     * Join an existing tournament lobby.
     */
    @Serializable
    @SerialName("joinLobby")
    data class JoinLobby(val lobbyId: String) : ClientMessage

    /**
     * Host starts the tournament lobby.
     * For Sealed: generates pools and begins deck building.
     * For Draft: distributes first packs and begins drafting.
     */
    @Serializable
    @SerialName("startTournamentLobby")
    data object StartTournamentLobby : ClientMessage

    /**
     * Make a pick during draft. Supports Pick 2 mode with multiple card names.
     */
    @Serializable
    @SerialName("makePick")
    data class MakePick(
        val cardNames: List<String>,
        val draftAction: Int? = null,
        val revision: Int? = null,
    ) : ClientMessage

    /**
     * Take the current pile during Winston Draft.
     */
    @Serializable
    @SerialName("winstonTakePile")
    data object WinstonTakePile : ClientMessage

    /**
     * Skip the current pile during Winston Draft.
     */
    @Serializable
    @SerialName("winstonSkipPile")
    data object WinstonSkipPile : ClientMessage

    /**
     * Add an AI player to the current lobby (host only, waiting state only).
     */
    @Serializable
    @SerialName("addAiToLobby")
    data object AddAiToLobby : ClientMessage

    /**
     * Remove an AI player from the current lobby (host only, waiting state only).
     */
    @Serializable
    @SerialName("removeAiFromLobby")
    data class RemoveAiFromLobby(val playerId: String) : ClientMessage

    /**
     * Host picks what one AI seat plays — the per-seat twin of [SetQuickGameAiDeck], which asks the
     * same question of a lobby that only ever has one AI. A pod has several and no reason for them
     * to bring the same thing, so the seat is named.
     *
     * Only meaningful where the AI has no pool to build from (premade decks); in a limited lobby it
     * plays the cards it was dealt, and the server refuses rather than silently ignoring the choice.
     * A [com.wingedsheep.gameserver.lobby.AiDeckSpec.Fixed] list is validated on arrival, so the
     * host finds out here rather than at game start.
     */
    @Serializable
    @SerialName("setLobbyAiDeck")
    data class SetLobbyAiDeck(
        val playerId: String,
        val spec: com.wingedsheep.gameserver.lobby.AiDeckSpec,
    ) : ClientMessage

    /**
     * Leave the current lobby.
     */
    @Serializable
    @SerialName("leaveLobby")
    data object LeaveLobby : ClientMessage

    /**
     * Stop/disband the current lobby (host only).
     * All players will be removed and the lobby will be deleted.
     */
    @Serializable
    @SerialName("stopLobby")
    data object StopLobby : ClientMessage

    /**
     * Unsubmit a previously submitted deck to continue editing.
     * Only allowed while waiting for other players to submit.
     */
    @Serializable
    @SerialName("unsubmitDeck")
    data object UnsubmitDeck : ClientMessage

    /**
     * Update lobby settings (host only).
     */
    /** Choose both Jumpstart packs at once: one from the first offers, one from the second. */
    @Serializable
    @SerialName("pickJumpstartPacks")
    data class PickJumpstartPacks(val firstPackId: String, val secondPackId: String) : ClientMessage

    @Serializable
    @SerialName("updateLobbySettings")
    data class UpdateLobbySettings(
        val useJumpstart: Boolean? = null,
        val setCodes: List<String>? = null,
        val format: String? = null,           // "SEALED" / "DRAFT" / "COMMANDER_DRAFT" / "COMMANDER_SEALED" / etc.
        val boosterCount: Int? = null,
        val boosterDistribution: Map<String, Int>? = null,  // Per-set booster counts
        val maxPlayers: Int? = null,
        val gamesPerMatch: Int? = null,
        /** Games per tournament match: 1 or 3. Null = unchanged. */
        val bestOf: Int? = null,
        val pickTimeSeconds: Int? = null,     // Draft only
        val picksPerRound: Int? = null,       // Draft only: 1 or 2
        val isPublic: Boolean? = null,
        /**
         * Deck-construction format restriction (Standard/Modern/Commander/...). String form of
         * [com.wingedsheep.sdk.core.DeckFormat]; "" or "NONE" clears the restriction.
         */
        val deckFormat: String? = null,
        /**
         * Rules axis: [com.wingedsheep.sdk.core.GameRules] name. Null leaves it unchanged — except
         * that a message which switches [format] to a Commander pack shape, or sets a
         * commander-shaped [deckFormat], defaults it to "COMMANDER" (the host can then change it).
         */
        val rules: String? = null,
        /** Commander Draft/Sealed only — minimum deck size (default 60). */
        val deckSizeMin: Int? = null,
        /** Commander Draft/Sealed only — singleton toggle (default true = duplicates allowed). */
        val allowDuplicates: Boolean? = null,
        /** Limited pools only — cap decks at 4 copies of any non-basic card (default false). */
        val limitedCopyLimit: Boolean? = null,
        /** Commander Draft/Sealed only — "BRAWL" or "COMMANDER". */
        val commanderPreset: String? = null,
        val freeMulligans: Int? = null,
        /** Toggle Chaos boosters: each pack pulls from the union of selected sets. */
        val chaosBoosters: Boolean? = null,
        /** Optional non-booster product ids selected per set code. */
        val includedSetProducts: Map<String, List<String>>? = null,
        /**
         * Replace the host ban list — oracle card names excluded from generated boosters. The
         * full list is sent each time (not a delta); null leaves the current ban list unchanged.
         */
        val bannedCardNames: List<String>? = null,
        /**
         * Replace the cube card list. Each name is one physical cube card, so duplicates represent
         * intentional duplicate entries. An empty list returns to normal set-based play.
         */
        val cubeCards: List<String>? = null,
        val cubeName: String? = null,
        val packSize: Int? = null,
        val cubeBasicLandSetCode: String? = null,
        /**
         * How the cube becomes packs — a `CubeBoosterStyle` name. Read only alongside [cubeCards];
         * null means a classic shuffled cube.
         */
        val cubeBoosterStyle: String? = null,
        /**
         * Card name → rarity (`COMMON`…`MYTHIC`) for cube cards whose rarity in this cube differs from
         * the card's own. Read only alongside [cubeCards]; what a booster-style cube prints them at.
         */
        val cubeRarities: Map<String, String>? = null,
        /**
         * Cube Pool Play: skip the draft entirely and let every player deckbuild from the whole cube
         * with copies unlimited. Only honoured on a cube Sealed lobby. Null = unchanged.
         */
        val cubePoolPlay: Boolean? = null,
        /** Master switch for in-app AI assistance (Suggest Pick / Auto-build). Null = unchanged. */
        val aiAssistEnabled: Boolean? = null,
        /** Lobby mode axis: "TOURNAMENT" or "FREE_FOR_ALL". Null = unchanged. */
        val gameMode: String? = null,
        /** Free-for-All attack rule (CR 802/803): "MULTIPLE", "LEFT", or "RIGHT". Null = unchanged. */
        val attackMode: String? = null,
        /** Two-Headed Giant: true = random teams each game, false = host-set teams. Null = unchanged. */
        val randomTeams: Boolean? = null,
        /**
         * Two-Headed Giant manual team assignment: playerId -> team index (0 or 1). The full map is
         * sent each time (not a delta). Null leaves the current assignment unchanged.
         */
        val teamAssignments: Map<String, Int>? = null,
        /** Toggle ranked play (TOURNAMENT mode only). Null = unchanged. Turning it on clears [playingForAnte]. */
        val ranked: Boolean? = null,
        /** Play for ante (CR 407). Null = unchanged. Rejected while the lobby is ranked. */
        val playingForAnte: Boolean? = null,
    ) : ClientMessage

    /**
     * Pick a row or column during grid draft.
     */
    @Serializable
    @SerialName("gridDraftPick")
    data class GridDraftPick(val selection: String) : ClientMessage

    // =========================================================================
    // Tournament Messages
    // =========================================================================

    /**
     * Player signals readiness for the next tournament round.
     */
    @Serializable
    @SerialName("readyForNextRound")
    data object ReadyForNextRound : ClientMessage

    /**
     * Between the games of a best-of-three: play [deck] for the rest of the match and mark this seat
     * ready for the next game. [playFirst] is read only from the seat that chooses who takes the
     * first turn (the loser of the last game, CR 103.1); null from them means "play".
     */
    @Serializable
    @SerialName("submitMatchDeck")
    data class SubmitMatchDeck(
        val deck: Map<String, Int>,
        val playFirst: Boolean? = null,
        val draftSelections: DraftSelections? = null,
    ) : ClientMessage

    /** Between games: take back a ready, to keep sideboarding. */
    @Serializable
    @SerialName("editMatchDeck")
    data object EditMatchDeck : ClientMessage

    /**
     * Host adds extra rounds to a completed tournament.
     */
    @Serializable
    @SerialName("addExtraRound")
    data object AddExtraRound : ClientMessage

    /**
     * Add 1 minute to a disconnected tournament player's timer.
     */
    @Serializable
    @SerialName("addDisconnectTime")
    data class AddDisconnectTime(val playerId: String) : ClientMessage

    /**
     * Kick a disconnected tournament player (available after 2+ minutes of disconnect).
     * Immediately treats them as abandoned.
     */
    @Serializable
    @SerialName("kickPlayer")
    data class KickPlayer(val playerId: String) : ClientMessage

    /**
     * Start spectating a game in the current tournament.
     */
    @Serializable
    @SerialName("spectateGame")
    data class SpectateGame(val gameSessionId: String) : ClientMessage

    /**
     * Stop spectating and return to tournament overview.
     */
    @Serializable
    @SerialName("stopSpectating")
    data object StopSpectating : ClientMessage

    // =========================================================================
    // Combat UI Messages
    // =========================================================================

    /**
     * Update tentative attacker targets during declare attackers phase.
     * Sent in real-time as the attacking player assigns targets.
     */
    @Serializable
    @SerialName("updateAttackerTargets")
    data class UpdateAttackerTargets(
        /** Map of attacker creature ID to target entity ID (player or planeswalker) */
        val selectedAttackers: List<EntityId>,
        val attackerTargets: Map<EntityId, EntityId>
    ) : ClientMessage

    /**
     * Update tentative blocker assignments during declare blockers phase.
     * Sent in real-time as the defending player assigns blockers.
     */
    @Serializable
    @SerialName("updateBlockerAssignments")
    data class UpdateBlockerAssignments(
        /** Map of blocker creature ID to attacker creature IDs */
        val assignments: Map<EntityId, List<EntityId>>
    ) : ClientMessage

    // =========================================================================
    // Game Settings Messages
    // =========================================================================

    /**
     * Toggle full control mode for the current game (backward compatibility).
     * When enabled, auto-pass is disabled and player receives priority at every possible point.
     */
    @Serializable
    @SerialName("setFullControl")
    data class SetFullControl(val enabled: Boolean) : ClientMessage

    /**
     * Set priority mode for the current game.
     * Values: "auto", "stops", "fullControl", "fast"
     */
    @Serializable
    @SerialName("setPriorityMode")
    data class SetPriorityMode(
        val mode: String,
        /** Apply saved stops atomically when starting in Fast. */
        val stops: SetStopOverrides? = null,
    ) : ClientMessage

    /** Turn stamped so a delayed tap cannot arm the following turn. */
    @Serializable
    @SerialName("setNextResponse")
    data class SetNextResponse(val enabled: Boolean, val turnNumber: Int) : ClientMessage

    /**
     * Set per-step stop overrides for the current game.
     * When a stop is set for a step, auto-pass will not skip that step (even if it normally would).
     * [ownStackStops] keeps priority over the player's own triggers / abilities / spells when they
     * can respond, instead of auto-passing them (absent from older clients: none).
     */
    @Serializable
    @SerialName("setStopOverrides")
    data class SetStopOverrides(
        val myTurnStops: Set<Step>,
        val opponentTurnStops: Set<Step>,
        val ownStackStops: Set<OwnStackStop> = emptySet()
    ) : ClientMessage

    /**
     * Set a persistent per-ability yield (MTGO right-click yields — backlog §C). Keyed by the
     * ability's [com.wingedsheep.sdk.scripting.AbilityIdentity] ([cardDefinitionId] + [abilityId]),
     * so it applies to every current and future copy/instance of that card ability.
     */
    @Serializable
    @SerialName("setAbilityYield")
    data class SetAbilityYield(
        val cardDefinitionId: String,
        val abilityId: String,
        val kind: com.wingedsheep.engine.state.YieldKind
    ) : ClientMessage

    /** Revoke every yield (auto-pass + auto-answer) the player holds against one ability. */
    @Serializable
    @SerialName("clearAbilityYield")
    data class ClearAbilityYield(
        val cardDefinitionId: String,
        val abilityId: String
    ) : ClientMessage

    /**
     * Whether the player orders their own simultaneous triggered abilities (CR 603.3b). The client
     * sends its "order my triggers automatically" preference at game start and whenever it changes;
     * until then the engine orders them automatically.
     */
    @Serializable
    @SerialName("setTriggerOrdering")
    data class SetTriggerOrdering(val manual: Boolean) : ClientMessage

    /** Clear all of the player's yields (the "Clear yields" control; MTGO `5`). */
    @Serializable
    @SerialName("clearAllYields")
    data object ClearAllYields : ClientMessage

    /**
     * Request to undo the last non-respondable action (e.g., play land, declare attackers).
     */
    @Serializable
    @SerialName("requestUndo")
    data object RequestUndo : ClientMessage

    /**
     * Request a full state resync. Sent by the client when it detects it may have missed
     * messages (e.g., tab was backgrounded, or a gap in stateVersion sequence).
     */
    @Serializable
    @SerialName("requestResync")
    data object RequestResync : ClientMessage

    /**
     * Connection liveness probe. The server always answers with [ServerMessage.Pong],
     * regardless of authentication or game state. Sent by the client when a backgrounded
     * tab becomes visible again, to detect half-open sockets (e.g. after OS sleep).
     */
    @Serializable
    @SerialName("ping")
    data object Ping : ClientMessage

    /**
     * Which top-level page the client is showing (`home`, `deckbuilder`, `profile`, …), sent on
     * every client-side route change. Admin-only telemetry for the admin Live overview: the server
     * already knows when a player is in a game, lobby, or queue, but not when they're editing decks
     * or reading the help. Never echoed to other players.
     */
    @Serializable
    @SerialName("reportActivity")
    data class ReportActivity(val page: String) : ClientMessage

    // =========================================================================
    // Quick Game Lobby Messages
    // =========================================================================

    /** Create a new quick-game lobby. If [vsAi] is true the server adds an AI opponent immediately. */
    @Serializable
    @SerialName("createQuickGameLobby")
    data class CreateQuickGameLobby(
        val vsAi: Boolean = false,
        val setCode: String? = null,
        // Created lobbies are private by default; host can make public in the lobby. AI lobbies stay private (see handler).
        val isPublic: Boolean = false,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        /**
         * When true the lobby plays the Momir Basic Vanguard format: no deckbuilding (fixed 60
         * basics), avatar in the command zone, and the per-player [setCode] scopes the random
         * creature pool. Mutually exclusive with [format] (the constructed-legality restriction).
         */
        val momirBasic: Boolean = false,
        /**
         * When true the lobby plays Two-Headed Giant (CR 810): four seats, two teams of two
         * (seats 0+1 vs 2+3 in join order), shared life / turns / combat. Human-only — the
         * built-in AI is not team-aware yet (Phase 8), so [vsAi] must be false. Mutually
         * exclusive with [momirBasic].
         */
        val twoHeadedGiant: Boolean = false,
        /**
         * Ranked toggle. A ranked quick game adjusts both players' ELO on completion, so it requires
         * a standard 1v1 human-vs-human lobby — ignored for [vsAi] or [twoHeadedGiant], and re-checked
         * (both seats logged in) at start.
         */
        val ranked: Boolean = false,
        /** Play for ante (CR 407). Forced off when the lobby ends up [ranked]. */
        val playingForAnte: Boolean = false,
        val freeMulligans: Int? = null,
    ) : ClientMessage

    /**
     * Choose what the AI opponent plays. Host-only, and only meaningful in a `vsAi` lobby.
     *
     * The spec is stored on the lobby and resolved into a decklist at game start, so re-sending it
     * is cheap and changing the lobby format afterwards still applies. A
     * [com.wingedsheep.gameserver.lobby.AiDeckSpec.Fixed] list is validated against the lobby's
     * format on arrival and rejected outright if it doesn't pass — the host finds out here rather
     * than at game start.
     */
    @Serializable
    @SerialName("setQuickGameAiDeck")
    data class SetQuickGameAiDeck(
        val spec: com.wingedsheep.gameserver.lobby.AiDeckSpec,
    ) : ClientMessage

    /** Host fills the open opponent seat in a 1v1 quick lobby with the built-in AI. */
    @Serializable
    @SerialName("addQuickGameAi")
    data object AddQuickGameAi : ClientMessage

    /** Host removes the AI opponent, reopening the seat to a human player. */
    @Serializable
    @SerialName("removeQuickGameAi")
    data object RemoveQuickGameAi : ClientMessage

    /** Join an existing quick-game lobby by its short code. */
    @Serializable
    @SerialName("joinQuickGameLobby")
    data class JoinQuickGameLobby(val lobbyId: String) : ClientMessage

    /** Leave the lobby; the host leaving closes it for everyone. */
    @Serializable
    @SerialName("leaveQuickGameLobby")
    data object LeaveQuickGameLobby : ClientMessage

    /**
     * Submit / replace this player's deck for the current lobby. An empty [deckList] means
     * "let the server pick a random sealed pool" (matches the current Quick Game default).
     */
    @Serializable
    @SerialName("submitQuickGameLobbyDeck")
    data class SubmitQuickGameLobbyDeck(
        val deckList: Map<String, Int>,
        /**
         * Optional commander card name for commander-shape lobby formats (Commander / Brawl /
         * Standard Brawl). Ignored for non-commander formats. The card name MUST appear in
         * [deckList] — the validator and engine both rely on this invariant.
         */
        val commander: String? = null,
        /** Rich, optionally-pinned entries. See [CreateGame.cardEntries]. */
        val cardEntries: List<DeckEntryDTO>? = null,
        /** Optional pinned printing for [commander]. Ignored when [commander] is null. */
        val commanderPrinting: PrintingRef? = null,
        /**
         * Optional second commander — the other half of a partner pair (CR 702.124). Honoured only
         * alongside [commander], and, like it, MUST appear in [deckList]. Whether the two may be
         * paired is the deck validator's call.
         */
        val secondCommander: String? = null,
        /** Optional pinned printing for [secondCommander]. */
        val secondCommanderPrinting: PrintingRef? = null,
        /**
         * Constructed sideboard ("outside the game", CR 400.11a), card name → count — the cards a
         * wish effect can fetch. Null / empty for a random pool, which has no constructed sideboard
         * (a Limited sideboard is derived from the pool instead; see `SideboardDerivation`).
         *
         * Names the card registry doesn't know are dropped on arrival — see `SideboardSanitizer`.
         */
        val sideboard: Map<String, Int>? = null,
        /**
         * Optional companion (CR 702.139): a card from outside the game this deck reveals, which
         * may be put into hand for {3} once per game. A sideboard card; added to [sideboard] when
         * it isn't listed there. The deck validator checks its condition.
         */
        val companion: String? = null,
        val attractions: List<DeckEntryDTO> = emptyList(),
        val stickerSheets: List<Int> = emptyList(),
        /**
         * The format the deck was built for — a saved deck's or an example's — as a
         * [com.wingedsheep.sdk.core.DeckFormat] name. A client claim: kept only when the deck is
         * legal there, and then what an AI seat on Auto builds its own deck for. A string rather
         * than the enum so a saved deck's stale or free-form value is dropped, not a decode error.
         */
        val deckFormat: String? = null,
    ) : ClientMessage

    /** Toggle this player's ready flag. The server starts the game when both players are ready. */
    @Serializable
    @SerialName("setQuickGameLobbyReady")
    data class SetQuickGameLobbyReady(val ready: Boolean) : ClientMessage

    /**
     * Update the sets used for this player's "Random" deck. An empty list means the server chooses
     * a set. [setCode] remains as a backwards-compatible input for older clients.
     */
    @Serializable
    @SerialName("setQuickGameLobbySetCode")
    data class SetQuickGameLobbySetCode(
        /** Legacy single-set client field. */
        val setCode: String? = null,
        /** Sets used to build this player's random deck; empty means any set. */
        val setCodes: List<String> = listOfNotNull(setCode),
    ) : ClientMessage

    /**
     * Toggle whether the quick-game lobby is publicly listed so other players can find it
     * without the invite code. Host-only; AI lobbies cannot be made public.
     */
    @Serializable
    @SerialName("setQuickGameLobbyPublic")
    data class SetQuickGameLobbyPublic(val isPublic: Boolean) : ClientMessage

    /**
     * Toggle ranked play for the quick-game lobby (host-only). Honored only for a standard 1v1
     * human-vs-human lobby; ignored for AI / Two-Headed Giant lobbies. Re-validated at start.
     */
    @Serializable
    @SerialName("setQuickGameLobbyRanked")
    data class SetQuickGameLobbyRanked(val ranked: Boolean) : ClientMessage

    /**
     * Toggle playing for ante (CR 407) in the quick-game lobby (host-only). Rejected while the
     * lobby is ranked. Turning it off un-readies anyone whose submitted deck holds an ante card.
     */
    @Serializable
    @SerialName("setQuickGameLobbyAnte")
    data class SetQuickGameLobbyAnte(val playingForAnte: Boolean) : ClientMessage

    @Serializable
    @SerialName("setQuickGameCommanderVariant")
    data class SetQuickGameCommanderVariant(val variant: CommanderVariant) : ClientMessage

    @Serializable
    @SerialName("setQuickGameFreeMulligans")
    data class SetQuickGameFreeMulligans(val count: Int) : ClientMessage

    /**
     * Set the deck-format restriction for the lobby (host-only). Null = no restriction.
     * Re-validates every player's submitted deck and un-readies anyone who becomes invalid.
     *
     * [momirBasic] is the "Momir Basic" entry in the same dropdown (its Custom-formats group):
     * when true the lobby switches to deckbuilding-free Vanguard mode and [format] is ignored
     * (forced null server-side); the two are mutually exclusive.
     */
    @Serializable
    @SerialName("setQuickGameLobbyFormat")
    data class SetQuickGameLobbyFormat(
        val format: com.wingedsheep.sdk.core.DeckFormat?,
        val momirBasic: Boolean = false,
    ) : ClientMessage

    /**
     * Enter the matchmaking queue for [mode] — and, for a Constructed queue, [format]. [ranked] picks
     * the ranked queue, which requires a signed-in account and a mode that has one. Joining again
     * switches queues. A null [mode] (an older client) reads [format] as before: a format is
     * Constructed, no format the Random deck queue.
     */
    @Serializable
    @SerialName("joinMatchmaking")
    data class JoinMatchmaking(
        val mode: com.wingedsheep.gameserver.matchmaking.MatchmakingMode? = null,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        val ranked: Boolean = false,
    ) : ClientMessage

    /** Leave the matchmaking queue; while a match-found prompt is open this declines it. */
    @Serializable
    @SerialName("leaveMatchmaking")
    data object LeaveMatchmaking : ClientMessage

    /** Answer a [ServerMessage.MatchFound] prompt. */
    @Serializable
    @SerialName("respondToMatch")
    data class RespondToMatch(val matchId: String, val accept: Boolean) : ClientMessage

    // =========================================================================
    // Table talk and after the game
    // =========================================================================

    /**
     * Send one of the preset [Emote]s to the table of the game you are seated in. Rate-limited
     * server-side; free text is deliberately not offered.
     */
    @Serializable
    @SerialName("sendEmote")
    data class SendEmote(val emote: Emote) : ClientMessage

    /**
     * After a human 1v1 game: ask for (or, with [want] false, withdraw) a rematch. When both seats
     * want one, the server starts a new game with the same decks and settings.
     */
    @Serializable
    @SerialName("postGameRematch")
    data class PostGameRematch(val gameId: String, val want: Boolean = true) : ClientMessage

    /** After a human 1v1 game: send your opponent a friend request, or accept theirs. */
    @Serializable
    @SerialName("postGameAddFriend")
    data class PostGameAddFriend(val gameId: String) : ClientMessage

    /**
     * After a human 1v1 game: block (or, with [block] false, unblock) your opponent. A blocked player
     * is never matched with you again, their emotes stop reaching you, and they can't send you a
     * friend request or a rematch.
     */
    @Serializable
    @SerialName("postGameBlock")
    data class PostGameBlock(val gameId: String, val block: Boolean = true) : ClientMessage

    /**
     * After a vs-AI quick game ([ServerMessage.GameOver.canPlayAgain]): start the same game again
     * straight away, with the same settings and the same two decks — a random pool or an AI deck
     * the server rolled is replayed as dealt, not re-rolled.
     */
    @Serializable
    @SerialName("playAgainVsAi")
    data class PlayAgainVsAi(val gameId: String) : ClientMessage

    /** You left the game-over screen; your opponent's rematch offer to you lapses. */
    @Serializable
    @SerialName("postGameLeave")
    data class PostGameLeave(val gameId: String) : ClientMessage
}

/**
 * The preset messages a player can send the table: the handful of things people actually say across a
 * Magic table, from "good luck, have fun" to "where are my lands?". A closed set on purpose — quick,
 * friendly, and nothing to moderate. The wording lives on the client; these are only the names.
 */
@Serializable
enum class Emote {
    // Hello & goodbye
    HELLO,
    GOOD_LUCK,
    GOOD_GAME,
    THANKS,

    // Reactions
    WELL_PLAYED,
    NICE_DECK,
    NICE_COMBO,
    NICE_TOPDECK,
    OUCH,
    NO_WAY,

    // Table talk
    THINKING,
    MY_BAD,
    MANA_SCREW,
    TAUNT,
}
