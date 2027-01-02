package com.wingedsheep.gameserver.protocol

import com.wingedsheep.gameserver.lobby.DraftSelections
import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.engine.legalactions.OwnStackStop
import com.wingedsheep.engine.view.ClientCommanderDamage
import com.wingedsheep.engine.view.ClientEvent
import com.wingedsheep.engine.view.ClientGameState
import com.wingedsheep.engine.view.StateDelta
import com.wingedsheep.engine.view.LegalActionInfo
import com.wingedsheep.engine.view.ManaSourceInfo
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PendingDecision
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Messages sent from server to client.
 */
@Serializable
sealed interface ServerMessage {
    /**
     * Connection confirmed with assigned player ID.
     */
    @Serializable
    @SerialName("connected")
    data class Connected(
        val playerId: String,
        val token: String,
        val aiEnabled: Boolean = false,
        val availableSets: List<AvailableSet> = emptyList()
    ) : ServerMessage

    /**
     * Reconnection confirmed — client's previous session has been restored.
     */
    @Serializable
    @SerialName("reconnected")
    data class Reconnected(
        val playerId: String,
        val token: String,
        /** Current context: "lobby", "deckBuilding", "game", "tournament", or null */
        val context: String? = null,
        /** Session/lobby ID the player is currently in */
        val contextId: String? = null,
        val aiEnabled: Boolean = false,
        val availableSets: List<AvailableSet> = emptyList(),
        /**
         * The game's seat roster when [context] is "game". A mid-game refresh gets no second
         * [GameStarted], so this is how the client recovers per-seat facts only the roster carries
         * (account avatars).
         */
        val players: List<PlayerSeatInfo> = emptyList(),
    ) : ServerMessage

    /**
     * Game created successfully, waiting for opponent.
     */
    @Serializable
    @SerialName("gameCreated")
    data class GameCreated(val sessionId: String) : ServerMessage

    /**
     * One seat in a game, from the perspective of a specific recipient. The seat list is the
     * single N-player source of truth for "who is at this table" — a 2-player game is the
     * degenerate case (one [isYou] seat + one opponent). [seatIndex] drives stable UI ordering
     * and seat colors; it is the player's index in the engine's turn order.
     */
    @Serializable
    data class PlayerSeatInfo(
        val playerId: String,
        val name: String,
        /** The seat's avatar id: the account's portrait, an AI persona's preset, or null for guests. */
        val avatar: String? = null,
        val seatIndex: Int,
        /** True for the recipient's own seat. Always false in spectator/replay rosters. */
        val isYou: Boolean = false,
        val isAi: Boolean = false,
        /**
         * Team membership for team variants (Two-Headed Giant — CR 810; Team vs. Team — CR 808).
         * Seats sharing a [teamIndex] are teammates. Null in non-team games (every seat plays
         * alone), so the 2-player / Free-for-All clients are unaffected; a team client groups and
         * colors the rail by this index and treats the recipient's same-team, non-[isYou] seat as
         * an ally.
         */
        val teamIndex: Int? = null,
        /**
         * True when teammates share one life total (2HG — CR 810.4). False for Team vs. Team
         * (CR 808.5), where each player has their own life despite being on a team. Game-level (the
         * same on every seat); lets the client render a shared-life team header vs. per-player life.
         */
        val teamSharedLife: Boolean = false,
        /**
         * True when the team takes one shared turn and holds priority as a unit (CR 805 / 810.2),
         * so any member may act while their team has priority (CR 805.5a). False for Team vs. Team,
         * whose teammates take individual turns (CR 808.4). Game-level, like [teamSharedLife].
         */
        val teamSharedTurns: Boolean = false,
    )

    /**
     * Game is starting. Carries the full seat roster (turn order) from this recipient's
     * perspective; the client derives "the opponent(s)" from the non-[PlayerSeatInfo.isYou] seats.
     */
    @Serializable
    @SerialName("gameStarted")
    data class GameStarted(val players: List<PlayerSeatInfo>) : ServerMessage

    /**
     * The player's unfinished games, oldest first. Sent whole to every one of their tabs when a tab
     * connects and whenever a game starts, ends, or is opened or left, so any tab can offer to open
     * one with [ClientMessage.ViewGame].
     */
    @Serializable
    @SerialName("activeGames")
    data class ActiveGames(
        val games: List<ActiveGame>,
        /** Whether the receiving tab is the player's home tab, the one their lobby and tournament go to. */
        val isHome: Boolean,
    ) : ServerMessage

    @Serializable
    data class ActiveGame(
        val gameSessionId: String,
        val opponentNames: List<String>,
        /** The lobby the game belongs to, when it has one. */
        val lobbyId: String? = null,
        /** Seconds left to open a game no tab is showing before its seat concedes; null while one is. */
        val secondsToOpen: Int? = null,
    )

    /**
     * Answers [ClientMessage.ViewGame]: this tab is now showing [gameSessionId], with its seat
     * roster from the recipient's perspective. The game's current state follows.
     */
    @Serializable
    @SerialName("gameOpened")
    data class GameOpened(val gameSessionId: String, val players: List<PlayerSeatInfo>) : ServerMessage

    /** The player opened [gameSessionId] in another tab; this one no longer receives it. */
    @Serializable
    @SerialName("gameOpenedElsewhere")
    data class GameOpenedElsewhere(val gameSessionId: String) : ServerMessage

    /** The game a tab asked for is over, doesn't exist, or has no seat for this player. */
    @Serializable
    @SerialName("gameUnavailable")
    data class GameUnavailable(val gameSessionId: String) : ServerMessage

    /**
     * Game was cancelled before it started (by the creator).
     */
    @Serializable
    @SerialName("gameCancelled")
    data object GameCancelled : ServerMessage

    /**
     * Summary of opponent's pending decision (masked for privacy).
     * Sent to the non-deciding player so they know the opponent is making a choice.
     */
    @Serializable
    data class OpponentDecisionStatus(
        /** The seat that is actually deciding. Lets the client attribute the decision in an
         *  N-player pod (whose spinner to show); for 2-player it's simply "the opponent". */
        val playerId: String,
        val decisionType: String,
        val displayText: String,
        val sourceName: String? = null,
        /** The spell/ability source entity, so the client can show its card from its own
         *  (already viewer-masked) game state. */
        val sourceId: String? = null,
        /** The source's art, for when the viewer's game state has no entry for it — a spell
         *  being cast from its controller's hand is announced (its name is already shown) but
         *  isn't in the viewer's masked state yet. Null when the viewer may not see the source. */
        val sourceImageUri: String? = null
    )

    /**
     * Game state update after an action is executed.
     */
    @Serializable
    @SerialName("stateUpdate")
    data class StateUpdate(
        val state: ClientGameState,
        val events: List<ClientEvent>,
        val legalActions: List<LegalActionInfo>,
        /** Pending decision that requires player input (e.g., discard to hand size) */
        val pendingDecision: PendingDecision? = null,
        /** Where passing priority will take the player (e.g., "Combat", "End Step", "My turn") */
        val nextStopPoint: String? = null,
        /** Summary of opponent's pending decision (null if opponent has no decision) */
        val opponentDecisionStatus: OpponentDecisionStatus? = null,
        /** Per-step stop overrides for this player (echoed back for client sync) */
        val stopOverrides: StopOverrideInfo? = null,
        /** Whether the player can undo their last action */
        val undoAvailable: Boolean = false,
        /** Current priority mode for this player (auto, stops, fullControl, fast) */
        val priorityMode: String? = null,
        /** Monotonically increasing version — clients use this to detect missed messages */
        val stateVersion: Long = 0,
        /** Originating live timeline for browser and asynchronous AI action submissions. */
        val interactionEpoch: String? = null,
        /**
         * The only legal answer to [pendingDecision], when it has exactly one (see
         * `ForcedDecisionAutoAnswer`). The client may submit it unchanged instead of asking the
         * player. Browser seats only; null whenever the question is a real choice.
         */
        val autoAnswer: com.wingedsheep.engine.core.DecisionResponse? = null,
        /**
         * True when everyone at the table can already see that [pendingDecision] has only
         * [autoAnswer] (`ForcedDecisionAutoAnswer.isPublic`), so answering it at once gives
         * nothing away. False whenever that is unknown, or could depend on a hidden card.
         */
        val autoAnswerPublic: Boolean = false,
        val nextResponseArmed: Boolean = false,
    ) : ServerMessage

    /**
     * Delta game state update — sends only changes since the last state update.
     * Used after the first full StateUpdate to reduce payload size.
     */
    @Serializable
    @SerialName("stateDeltaUpdate")
    data class StateDeltaUpdate(
        val delta: StateDelta,
        val events: List<ClientEvent>,
        val legalActions: List<LegalActionInfo>,
        /** Pending decision that requires player input */
        val pendingDecision: PendingDecision? = null,
        /** Where passing priority will take the player */
        val nextStopPoint: String? = null,
        /** Summary of opponent's pending decision */
        val opponentDecisionStatus: OpponentDecisionStatus? = null,
        /** Per-step stop overrides for this player */
        val stopOverrides: StopOverrideInfo? = null,
        /** Whether the player can undo their last action */
        val undoAvailable: Boolean = false,
        /** Current priority mode for this player */
        val priorityMode: String? = null,
        /** Monotonically increasing version — clients use this to detect missed messages */
        val stateVersion: Long = 0,
        /** Originating live timeline for browser and asynchronous AI action submissions. */
        val interactionEpoch: String? = null,
        /**
         * The only legal answer to [pendingDecision], when it has exactly one (see
         * `ForcedDecisionAutoAnswer`). The client may submit it unchanged instead of asking the
         * player. Browser seats only; null whenever the question is a real choice.
         */
        val autoAnswer: com.wingedsheep.engine.core.DecisionResponse? = null,
        /**
         * True when everyone at the table can already see that [pendingDecision] has only
         * [autoAnswer] (`ForcedDecisionAutoAnswer.isPublic`), so answering it at once gives
         * nothing away. False whenever that is unknown, or could depend on a hidden card.
         */
        val autoAnswerPublic: Boolean = false,
        val nextResponseArmed: Boolean = false,
    ) : ServerMessage

    /**
     * Per-step stop overrides echoed back to the client.
     */
    @Serializable
    data class StopOverrideInfo(
        val myTurnStops: Set<Step>,
        val opponentTurnStops: Set<Step>,
        val ownStackStops: Set<OwnStackStop> = emptySet()
    )

    /**
     * Error response from the server.
     */
    @Serializable
    @SerialName("error")
    data class Error(
        val code: ErrorCode,
        val message: String
    ) : ServerMessage

    /**
     * Game has ended.
     */
    @Serializable
    @SerialName("gameOver")
    data class GameOver(
        val winnerId: EntityId?,
        val reason: GameOverReason,
        val message: String? = null,
        val gameId: String? = null,
        /**
         * Every seat that won — the winning team in a team game (CR 810.8a), else just [winnerId].
         * Clients decide "did I win?" from this; [winnerId] is one representative and stays for
         * the spectator / replay readers that predate teams. Empty for a draw.
         */
        val winnerIds: List<EntityId> = emptyList(),
        /** What changed hands in a game played for ante (CR 407); null when it wasn't. */
        val ante: AnteOutcome? = null,
        /**
         * A vs-AI quick game the player can replay at once with the same two decks — their own and
         * the AI's, exactly as dealt, random pools included — by sending
         * [ClientMessage.PlayAgainVsAi].
         */
        val canPlayAgain: Boolean = false,
    ) : ServerMessage

    /**
     * Opponent has the game open in no tab: they disconnected, closed it, or haven't opened it yet.
     * A countdown timer is running and they will auto-concede if they don't open it in time.
     */
    @Serializable
    @SerialName("opponentDisconnected")
    data class OpponentDisconnected(
        val secondsRemaining: Int
    ) : ServerMessage

    /**
     * Opponent has reconnected to the game. Cancels the disconnect countdown.
     */
    @Serializable
    @SerialName("opponentReconnected")
    data object OpponentReconnected : ServerMessage

    /**
     * A tournament player has disconnected. Shown to all players in the lobby
     * so they can optionally add time.
     */
    @Serializable
    @SerialName("tournamentPlayerDisconnected")
    data class TournamentPlayerDisconnected(
        val playerId: String,
        val playerName: String,
        val secondsRemaining: Int
    ) : ServerMessage

    /**
     * A disconnected tournament player has reconnected.
     */
    @Serializable
    @SerialName("tournamentPlayerReconnected")
    data class TournamentPlayerReconnected(
        val playerId: String,
        val playerName: String
    ) : ServerMessage

    /**
     * Basic card info for display in mulligan UI.
     */
    @Serializable
    data class MulliganCardInfo(
        val name: String,
        val imageUri: String? = null,
        val manaCost: String? = null,
        val typeLine: String? = null,
        val power: Int? = null,
        val toughness: Int? = null,
        val oracleText: String? = null
    )

    /**
     * Mulligan decision required. Sent when player must choose to keep or mulligan.
     */
    @Serializable
    @SerialName("mulliganDecision")
    data class MulliganDecision(
        /** The player's current hand card IDs */
        val hand: List<EntityId>,
        /** How many times this player has mulliganed (0 = first look at opening hand) */
        val mulliganCount: Int,
        /** Remaining free redraws, or Format.UNLIMITED_MULLIGANS. */
        val freeMulligansRemaining: Int = 0,
        val canMulligan: Boolean = true,
        val canExileAndRedraw: Boolean = false,
        val extraHands: Int = 0,
        val pregameReveals: List<String> = emptyList(),
        val startingHandSize: Int = 7,
        /** If keeping, how many cards must be put on bottom */
        val cardsToPutOnBottom: Int,
        /** Card info for display (entity ID -> card info) */
        val cards: Map<EntityId, MulliganCardInfo> = emptyMap(),
        /** Whether this player is on the play (goes first) */
        val isOnThePlay: Boolean = false,
        /** Who goes first, which at a larger table [isOnThePlay] alone doesn't tell. */
        val startingPlayerId: EntityId? = null
    ) : ServerMessage

    /**
     * Player must choose cards to put on bottom of library after a mulligan.
     */
    @Serializable
    @SerialName("chooseBottomCards")
    data class ChooseBottomCards(
        /** The player's current hand card IDs */
        val hand: List<EntityId>,
        /** How many cards must be put on bottom */
        val cardsToPutOnBottom: Int,
        /** Card info for display (entity ID -> card info) — used by AI for informed decisions */
        val cards: Map<EntityId, MulliganCardInfo> = emptyMap(),
        /** The player hasn't kept yet: a [MulliganDecision] about the smaller hand follows. */
        val beforeKeeping: Boolean = false
    ) : ServerMessage

    /**
     * Mulligan phase is complete and the game is starting.
     */
    @Serializable
    @SerialName("mulliganComplete")
    data class MulliganComplete(
        /** Player's final hand size after putting cards on bottom */
        val finalHandSize: Int
    ) : ServerMessage

    /**
     * Sent to a player when they have completed their mulligan but the opponent hasn't yet.
     */
    @Serializable
    @SerialName("waitingForOpponentMulligan")
    data object WaitingForOpponentMulligan : ServerMessage

    // =========================================================================
    // Sealed Draft Messages
    // =========================================================================

    /**
     * An official ruling for a card.
     */
    @Serializable
    data class SealedRuling(
        val date: String,
        val text: String
    )

    /**
     * Card information for sealed deck building UI.
     */
    @Serializable
    data class SealedCardInfo(
        val name: String,
        val manaCost: String?,
        val typeLine: String,
        val rarity: String,
        val imageUri: String?,
        val power: Int? = null,
        val toughness: Int? = null,
        val oracleText: String? = null,
        val rulings: List<SealedRuling> = emptyList(),
        val isDoubleFaced: Boolean = false,
        val backFaceName: String? = null,
        val backFaceTypeLine: String? = null,
        val backFaceOracleText: String? = null,
        val backFaceImageUri: String? = null,
        // Color identity (CR 903.4) — drives the sealed/draft deckbuilder's color filter and
        // archetype matcher. Parsing the printed mana cost would miss off-color activation
        // costs (e.g., a green-cost card with a {B}: ability has identity GB) and lands whose
        // basic-land subtypes contribute color.
        val colorIdentity: List<String> = emptyList(),
        // Specific printing this pool card was opened/drafted as — `(setCode, collectorNumber)`,
        // Scryfall's unique printing key. Lets the client preserve the exact printing when the
        // player saves a drafted/sealed deck to their library (otherwise the save falls back to
        // the card's default printing). Either may be null for test cards lacking metadata.
        val setCode: String? = null,
        val collectorNumber: String? = null,
        /**
         * Printed layout (`NORMAL`, `SPLIT`, `ADVENTURE`, …). Kept for anything that needs the raw
         * layout; orientation is [isLandscape]'s job, not this field's.
         */
        val layout: String = "NORMAL",
        /**
         * Whether this card's image is **printed sideways** and must be rotated 90° in the hover
         * preview. Straight from [com.wingedsheep.sdk.model.CardDefinition.isLandscapePrint], the
         * single place that decides what counts — split layouts (Rooms, Pain // Suffering) and
         * battles (CR 310), whose layout is `TRANSFORM` and so was invisible to the old
         * `layout == "SPLIT"` check the client used to make on its own.
         */
        val isLandscape: Boolean = false,
        /** Mana value (CR 202.3) — feeds the pool search's `cmc:` / `mv:` filter. */
        val cmc: Int = 0,
        /**
         * Keyword abilities as `Keyword` enum names (`FLYING`, `FIRST_STRIKE`, …) — the same
         * spelling the constructed deckbuilder's catalog ships, so the pool search's `kw:` filter
         * reads both alike.
         */
        val keywords: List<String> = emptyList(),
        /**
         * True when this card can be a commander on its own (CR 903.3) — the Commander Draft /
         * Sealed builder offers its crown from this. Same field as the constructed catalog's.
         */
        val canBeCommander: Boolean = false,
        /**
         * The partner abilities this card has (CR 702.124), by printed name ("Partner",
         * "Choose a Background", …) — lets the Commander Draft / Sealed builder offer a second
         * commander beside it. Whether a pair is legal is the deck validator's call.
         */
        val partnerAbilities: List<String> = emptyList(),
        /**
         * How this commander loosens the color identity rule, or null when it doesn't: "CHOOSE_COLOR"
         * (it takes one more color) or "RELAXED" (it lets in some cards outside its colors). The builder
         * stops hiding or marking cards by identity where it can't tell; the deck validator decides.
         */
        val commanderIdentityException: String? = null,
        val conspiracy: com.wingedsheep.sdk.model.Conspiracy? = null,
        val draftAbility: com.wingedsheep.sdk.model.DraftAbility? = null,
        /**
         * The draft abilities (`DraftAbility` names) that may exile this card from the pool before
         * the game, so the deck builder offers the same cards the server accepts.
         */
        val pregameExile: List<String> = emptyList(),
    )

    /**
     * Sealed game created successfully, waiting for opponent.
     */
    @Serializable
    @SerialName("sealedGameCreated")
    data class SealedGameCreated(
        val sessionId: String,
        val setCodes: List<String>,
        val setNames: List<String>
    ) : ServerMessage

    /**
     * Sealed pool has been generated for the player.
     * Sent when both players have joined and pools are ready.
     */
    @Serializable
    @SerialName("sealedPoolGenerated")
    data class SealedPoolGenerated(
        /** Set codes (e.g., ["POR", "ONS"]) */
        val setCodes: List<String>,
        /** Set names (e.g., ["Portal", "Onslaught"]) */
        val setNames: List<String>,
        /** 90 cards from 6 boosters */
        val cardPool: List<SealedCardInfo>,
        /** 5 basic land types available for deck building */
        val basicLands: List<SealedCardInfo>,
        /**
         * Cube Pool Play: [cardPool] is the entire cube and copies are unlimited (bounded only by
         * the deckbuilder's usual 4-of cap), so adding a card must not consume it from the pool.
         */
        val poolPlay: Boolean = false,
        /**
         * Per-card copy cap for the deck (basic lands exempt), or null when the pool's own copy
         * count is the only limit — Limited's default. Always set under [poolPlay].
         */
        val maxCopiesPerCard: Int? = null,
    ) : ServerMessage

    /**
     * Opponent has submitted their sealed deck.
     */
    @Serializable
    @SerialName("opponentDeckSubmitted")
    data object OpponentDeckSubmitted : ServerMessage

    /**
     * Waiting for opponent to submit their deck.
     */
    @Serializable
    @SerialName("waitingForOpponent")
    data object WaitingForOpponent : ServerMessage

    /**
     * Deck submission was successful.
     */
    @Serializable
    @SerialName("deckSubmitted")
    data class DeckSubmitted(val deckSize: Int) : ServerMessage

    // =========================================================================
    // Sealed Lobby Messages
    // =========================================================================

    /**
     * Info about a player in a lobby.
     */
    @Serializable
    data class LobbyPlayerInfo(
        val playerId: String,
        val playerName: String,
        val isHost: Boolean,
        val isConnected: Boolean,
        val deckSubmitted: Boolean = false,
        val isAi: Boolean = false,
        /**
         * For an AI seat: a summary of what the host chose for it to play, so the row re-hydrates
         * after a reconnect. Null on a human seat, and never the decklist itself — see
         * [com.wingedsheep.gameserver.lobby.AiDeckSpecView].
         */
        val aiDeck: com.wingedsheep.gameserver.lobby.AiDeckSpecView? = null,
    )

    /**
     * An available card set for selection in the lobby.
     */
    @Serializable
    data class SetProduct(
        val id: String,
        val cardCount: Int,
    )

    @Serializable
    data class AvailableSet(
        val code: String,
        val name: String,
        /**
         * True when the set isn't fully implemented for sealed/draft — i.e. not sealed-supported, or
         * flagged incomplete. The lobby set picker hides partial sets behind a default-off toggle.
         * (The engine keeps the finer-grained `incomplete` flag internally for booster generation;
         * clients only need this coarser "is it fully ready" signal.)
         */
        val partial: Boolean = false,
        /**
         * True for extension sets (bonus sheets like The Big Score): fully implemented but too thin
         * to play alone. Clients only allow them alongside at least one regular set, and the server
         * rejects a selection consisting solely of extension sets.
         */
        val extensionSet: Boolean = false,
        val block: String? = null,
        val implementedCount: Int? = null,
        val releaseDate: String? = null,
        val products: List<SetProduct> = emptyList(),
    )

    /**
     * Lobby settings.
     */
    @Serializable
    data class LobbySettings(
        val useJumpstart: Boolean = true,
        val jumpstartEligible: Boolean = false,
        val jumpstartActive: Boolean = false,
        val setCodes: List<String>,
        val setNames: List<String>,
        val availableSets: List<AvailableSet> = emptyList(),  // For UI dropdown
        val format: String = "SEALED",      // "SEALED" / "DRAFT" / "COMMANDER_DRAFT" / "COMMANDER_SEALED" / etc.
        val boosterCount: Int,
        val boosterDistribution: Map<String, Int> = emptyMap(),  // Per-set booster counts (e.g., {"ONS": 2, "LGN": 2, "SCG": 2})
        val maxPlayers: Int,
        val pickTimeSeconds: Int = 45,      // Draft only
        val picksPerRound: Int = 1,         // Draft only: 1 or 2 (Pick 2 mode)
        /** How many times each pair meets in the round-robin — each meeting its own match. */
        val gamesPerMatch: Int = 1,
        /** Games per match: 1, or 3 for a best-of-three (first to two game wins). */
        val bestOf: Int = 1,
        /** Whether players may change their deck between the games of a best-of-three. */
        val allowsSideboarding: Boolean = true,
        val isPublic: Boolean = false,
        /** Optional deck-construction format (Standard/Modern/Commander/...). Null = no restriction. */
        val deckFormat: String? = null,
        /**
         * Rules axis: [com.wingedsheep.sdk.core.GameRules] name — "STANDARD" or "COMMANDER". The one
         * field a client should read to answer "does this game run Commander rules?"; independent of
         * [format] (where the cards come from) and [deckFormat] (what may go in a deck).
         */
        val rules: String = "STANDARD",
        /** Commander Draft/Sealed only — minimum deck size enforced by the validator. */
        val deckSizeMin: Int = 60,
        /** Commander Draft/Sealed only — when true, drafted/sealed decks may include duplicates. */
        val allowDuplicates: Boolean = true,
        /**
         * Limited pools only — when true, decks are capped at 4 copies of any non-basic card; when
         * false (the default), every copy in the pool is playable. Pool Play always caps.
         */
        val limitedCopyLimit: Boolean = false,
        /** Commander Draft/Sealed only — "BRAWL" (25 life / 16 cmdr damage) or "COMMANDER" (30/21). */
        val commanderPreset: String = "BRAWL",
        val freeMulligans: Int? = null,
        /** When true, each booster mixes cards from the union of all selected sets. */
        val chaosBoosters: Boolean = false,
        /** Optional non-booster product ids selected per set code. */
        val includedSetProducts: Map<String, List<String>> = emptyMap(),
        /**
         * Host ban list: oracle card names excluded from generated boosters. Sorted for a stable
         * UI order. Empty = no exclusions. Ignored by [TournamentFormat.PREMADE_DECKS].
         */
        val bannedCardNames: List<String> = emptyList(),
        /** Per-lobby cube summary. Null fields mean catalogued sets are the pack source. */
        val cubeName: String? = null,
        val cubeCardCount: Int? = null,
        /** Cards per pack — the cube's own size when shuffled, the booster layout's otherwise. */
        val packSize: Int? = null,
        /** `CubeBoosterStyle` name of the lobby's cube; null without one. */
        val cubeBoosterStyle: String? = null,
        /**
         * Cube Pool Play: no draft, every player deckbuilds from the whole cube with copies limited
         * only by the 4-of cap. Cube Sealed lobbies only; ignored (and hidden) elsewhere.
         */
        val cubePoolPlay: Boolean = false,
        /**
         * Master switch for in-app AI assistance (draft "Suggest Pick" + deckbuild "Auto-build").
         * When false the client hides the controls and the server rejects assist requests.
         */
        val aiAssistEnabled: Boolean = true,
        /** Lobby mode axis: "TOURNAMENT" (bracket of 2-player matches) or "FREE_FOR_ALL" (one multiplayer game). */
        val gameMode: String = "TOURNAMENT",
        /** Free-for-All attack rule (CR 802/803): "LEFT" (default), "RIGHT", or "MULTIPLE". Ignored in tournament mode. */
        val attackMode: String = "LEFT",
        /**
         * Two-Headed Giant only (CR 810): true = random teams each game (the default); false = host
         * sets the teams via [teamAssignments]. Ignored outside Two-Headed Giant mode.
         */
        val randomTeams: Boolean = true,
        /**
         * Two-Headed Giant manual team assignment: playerId -> team index (0 or 1). Only meaningful
         * when [randomTeams] is false. Empty = unset (host hasn't picked teams yet).
         */
        val teamAssignments: Map<String, Int> = emptyMap(),
        /** True when ranked play is toggled on (only possible when [rankedEligible]). */
        val ranked: Boolean = false,
        /** Whether ranked may be enabled: a TOURNAMENT-mode bracket (1v1 matches). */
        val rankedEligible: Boolean = false,
        /** Whether the lobby's games are played for ante (CR 407). Never true together with [ranked]. */
        val playingForAnte: Boolean = false,
        /**
         * True when the packs include Commander Masters boosters: while building from them, every
         * commander of one or fewer colours has partner (CR 903.13f).
         */
        val monoColoredPartners: Boolean = false,
    )

    /**
     * Sealed lobby created successfully.
     */
    @Serializable
    @SerialName("lobbyCreated")
    data class LobbyCreated(val lobbyId: String) : ServerMessage

    /**
     * Lobby state update — sent whenever lobby state changes.
     */
    @Serializable
    @SerialName("lobbyUpdate")
    data class LobbyUpdate(
        val jumpstart: JumpstartState? = null,
        val lobbyId: String,
        val state: String,
        val players: List<LobbyPlayerInfo>,
        val settings: LobbySettings,
        val isHost: Boolean
    ) : ServerMessage

    @Serializable
    data class JumpstartOffer(val id: String, val theme: String, val cards: List<SealedCardInfo>)

    @Serializable
    data class JumpstartState(
        val selectedPacks: List<String>,
        /** The packs the first half of the deck is chosen from. */
        val offers: List<JumpstartOffer>,
        /** The packs the second half is chosen from, offered alongside so the pair is chosen together. */
        val secondOffers: List<JumpstartOffer> = emptyList(),
        /** Full contents of the chosen packs. */
        val selected: List<JumpstartOffer> = emptyList(),
    )

    /**
     * Lobby was stopped/disbanded by the host.
     */
    @Serializable
    @SerialName("lobbyStopped")
    data object LobbyStopped : ServerMessage

    // =========================================================================
    // Draft Messages
    // =========================================================================

    /**
     * Draft pack received - sent to each player with their current pack to pick from.
     */
    @Serializable
    @SerialName("draftPackReceived")
    data class DraftPackReceived(
        val packNumber: Int,           // 1, 2, or 3
        val pickNumber: Int,           // 1-15
        val cards: List<SealedCardInfo>,
        /** Seconds left to pick, or `null` when the draft has no time limit. */
        val timeRemainingSeconds: Int?,
        val passDirection: String,     // "LEFT" or "RIGHT"
        val picksPerRound: Int = 1,    // Cards to pick this round (1 or 2)
        val pickedCards: List<SealedCardInfo> = emptyList(),  // Cards already picked (for reconnect)
        val queuedPacks: Int = 0,      // Number of additional packs queued behind this one
        val podSize: Int = 0,          // Drafters at the table (0 = unknown)
        val draftTable: com.wingedsheep.gameserver.lobby.DraftTableView? = null,
    ) : ServerMessage

    /**
     * Another player made a pick - broadcast with per-player pack counts.
     */
    @Serializable
    @SerialName("draftPickMade")
    data class DraftPickMade(
        val playerId: String,
        val playerName: String,
        val playerPackCounts: Map<String, Int>  // playerName → total packs held (current + queue)
    ) : ServerMessage

    /**
     * Confirmation that the player's pick was successful.
     */
    @Serializable
    @SerialName("draftPickConfirmed")
    data class DraftPickConfirmed(
        val cardNames: List<String>,
        val totalPicked: Int
    ) : ServerMessage

    /**
     * Draft is complete - sent with the final pool.
     */
    @Serializable
    @SerialName("draftComplete")
    data class DraftComplete(
        val pickedCards: List<SealedCardInfo>,
        val basicLands: List<SealedCardInfo>
    ) : ServerMessage

    /**
     * Timer update during draft - sent periodically.
     */
    @Serializable
    @SerialName("draftTimerUpdate")
    data class DraftTimerUpdate(
        val secondsRemaining: Int
    ) : ServerMessage

    // =========================================================================
    // Winston Draft Messages
    // =========================================================================

    /**
     * Winston Draft state update - sent to both players after each action.
     * Active player sees pile contents, opponent sees pile sizes only.
     */
    @Serializable
    @SerialName("winstonDraftState")
    data class WinstonDraftState(
        val activePlayerName: String,
        val isYourTurn: Boolean,
        val currentPileIndex: Int,
        val pileSizes: List<Int>,
        val mainDeckRemaining: Int,
        /** Only sent to active player when looking at the current pile */
        val currentPileCards: List<SealedCardInfo>? = null,
        /** Cards this player has picked so far */
        val pickedCards: List<SealedCardInfo>,
        /** Number of cards opponent has picked */
        val totalPickedByOpponent: Int,
        /** Opponent cards this player has seen (examined in piles) */
        val knownOpponentCards: List<SealedCardInfo> = emptyList(),
        /** Number of opponent cards this player has NOT seen */
        val unknownOpponentCardCount: Int = 0,
        /** Description of the last action */
        val lastAction: String? = null,
        /** Seconds remaining on the turn timer, or `null` when there is no time limit. */
        val timeRemainingSeconds: Int? = 0,
        /** Cards from the last opponent pick (empty if no pick yet or it was your pick) */
        val lastPickedCards: List<SealedCardInfo> = emptyList()
    ) : ServerMessage

    // =========================================================================
    // Grid Draft Messages
    // =========================================================================

    /**
     * Grid draft state update - sent to each player with personalized isYourTurn.
     */
    @Serializable
    @SerialName("gridDraftState")
    data class GridDraftState(
        /** 9 elements (row-major), null = empty slot */
        val grid: List<SealedCardInfo?>,
        val activePlayerName: String,
        val isYourTurn: Boolean,
        val mainDeckRemaining: Int,
        val pickedCards: List<SealedCardInfo>,
        /** Other players' pick counts: playerName -> count */
        val totalPickedByOthers: Map<String, Int>,
        /** Other players' picked cards: playerName -> cards */
        val pickedCardsByOthers: Map<String, List<SealedCardInfo>> = emptyMap(),
        val lastAction: String?,
        /** Seconds left to pick, or `null` when the draft has no time limit. */
        val timeRemainingSeconds: Int?,
        /** Available row/column selections (e.g., ["ROW_0", "COL_1"]) */
        val availableSelections: List<String>,
        /** Player names in pick order */
        val playerOrder: List<String>,
        /** Index of current picker in playerOrder */
        val currentPickerIndex: Int,
        /** Current grid number (1-based) */
        val gridNumber: Int,
        /** Cards from the last opponent pick (empty if no pick yet or it was your pick) */
        val lastPickedCards: List<SealedCardInfo> = emptyList()
    ) : ServerMessage

    // =========================================================================
    // Tournament Messages
    // =========================================================================

    /**
     * Player standing in the tournament.
     */
    @Serializable
    data class PlayerStandingInfo(
        val playerId: String,
        val playerName: String,
        val wins: Int,
        val losses: Int,
        val draws: Int,
        val points: Int,
        val isConnected: Boolean = true,
        val gamesWon: Int = 0,
        val gamesLost: Int = 0,
        val lifeDifferential: Int = 0,
        /** Opponents' match-win % (0..1), the first Magic Tournament Rules tiebreaker after points. */
        val omwPercent: Double = 0.0,
        /** This player's own game-win % (0..1), the second tiebreaker. */
        val gwPercent: Double = 0.0,
        /** Opponents' game-win % (0..1), the third tiebreaker. */
        val ogwPercent: Double = 0.0,
        val rank: Int = 0,
        /** Tiebreaker reason: "OMW", "GW", "OGW", "TIED", or null if separated on match points. */
        val tiebreakerReason: String? = null
    )

    /**
     * Match result info.
     */
    @Serializable
    data class MatchResultInfo(
        val player1Name: String,
        val player2Name: String,
        val player1Id: String,
        val player2Id: String?,
        val winnerId: String?,
        val isDraw: Boolean = false,
        val isBye: Boolean = false,
        /** True when the result was simulated rather than played — an AI-vs-AI match on a server that
         *  has `game.tournament.simulate-ai-matches` on. Such a match has no replay to open. */
        val isSimulated: Boolean = false,
        /** Game wins in this match — 1–0 for a single game, up to 2 in a best-of-three. */
        val player1GameWins: Int = 0,
        val player2GameWins: Int = 0,
    )

    /**
     * Tournament has started.
     */
    @Serializable
    @SerialName("tournamentStarted")
    data class TournamentStarted(
        val lobbyId: String,
        val totalRounds: Int,
        val standings: List<PlayerStandingInfo>,
        /** Name of first opponent (null if BYE) */
        val nextOpponentName: String? = null,
        /** True if player has a BYE in the first round */
        val nextRoundHasBye: Boolean = false
    ) : ServerMessage

    /**
     * A tournament match is starting for this player.
     */
    @Serializable
    @SerialName("tournamentMatchStarting")
    data class TournamentMatchStarting(
        val lobbyId: String,
        val round: Int,
        val gameSessionId: String,
        val opponentName: String,
        /** Which game of the match this is (1-based). */
        val gameNumber: Int = 1,
        /** Games per match — 1, or 3 for a best-of-three. */
        val bestOf: Int = 1,
        /** Match score going into this game, from this player's seat. */
        val yourGameWins: Int = 0,
        val opponentGameWins: Int = 0,
        /** Whether the game is in this tab. When not, it waits in [ActiveGames] for the player to open it. */
        val opened: Boolean = true,
    ) : ServerMessage

    /**
     * A best-of-three match is between two of its games. Sent to each seat when a game ends without
     * deciding the match, again whenever either seat's sideboarding state changes, and on reconnect —
     * always the whole picture, so the client replaces rather than merges.
     *
     * The seat changes its deck for the rest of the match with `submitMatchDeck` (which also readies
     * it), and the next game starts once both seats are ready.
     */
    @Serializable
    @SerialName("betweenGames")
    data class BetweenGames(
        val lobbyId: String,
        val round: Int,
        val opponentName: String,
        val bestOf: Int,
        /** The game about to be played (2 or 3). */
        val nextGameNumber: Int,
        val yourGameWins: Int,
        val opponentGameWins: Int,
        val drawnGames: Int = 0,
        /** The game that just ended, from this seat: "WIN", "LOSS" or "DRAW". */
        val lastGameResult: String,
        /** Whether this format lets the deck change between games; false shows a plain "next game" step. */
        val canSideboard: Boolean,
        /** The deck for the next game — the registered deck until this seat sideboards. */
        val deck: Map<String, Int>,
        /** What the seat could bring in: pool − deck in Limited, the brought sideboard otherwise. */
        val sideboard: Map<String, Int>,
        /** The deck registered for the tournament — what "Reset" returns to. */
        val registeredDeck: Map<String, Int>,
        /** Card details for every name in [deck], [sideboard] and [registeredDeck]. */
        val cards: List<SealedCardInfo>,
        /** Basic lands the seat may add freely (Limited); empty when basics come from the sideboard. */
        val basicLands: List<SealedCardInfo> = emptyList(),
        val minDeckSize: Int = 40,
        val draftSelections: DraftSelections? = null,
        /** True when this seat lost the last game and so picks who takes the first turn (CR 103.1). */
        val youChoosePlayDraw: Boolean,
        /** Once the chooser has decided: "YOU" or "OPPONENT" take the first turn; null until then. */
        val startingPlayer: String? = null,
        val youAreReady: Boolean,
        val opponentReady: Boolean,
    ) : ServerMessage

    /**
     * A tournament match is a bye for this player.
     */
    @Serializable
    @SerialName("tournamentBye")
    data class TournamentBye(
        val lobbyId: String,
        val round: Int
    ) : ServerMessage

    /**
     * A tournament round has completed.
     */
    @Serializable
    @SerialName("roundComplete")
    data class RoundComplete(
        val lobbyId: String,
        val round: Int,
        val results: List<MatchResultInfo>,
        val standings: List<PlayerStandingInfo>,
        /** Name of next opponent (null if BYE or tournament complete) */
        val nextOpponentName: String? = null,
        /** True if player has a BYE in the next round */
        val nextRoundHasBye: Boolean = false,
        /** True if the tournament is complete (no more rounds) */
        val isTournamentComplete: Boolean = false
    ) : ServerMessage

    /**
     * A match has completed. Sent immediately to both players in the match
     * with their next opponent info, allowing them to ready up without
     * waiting for the entire round to finish.
     */
    @Serializable
    @SerialName("matchComplete")
    data class MatchComplete(
        val lobbyId: String,
        val round: Int,
        val results: List<MatchResultInfo>,
        val standings: List<PlayerStandingInfo>,
        /** Name of next opponent (null if BYE or tournament complete) */
        val nextOpponentName: String? = null,
        /** True if player has a BYE in the next round */
        val nextRoundHasBye: Boolean = false,
        /** True if the tournament is complete (no more rounds) */
        val isTournamentComplete: Boolean = false,
        /**
         * True when every match in [round] is finished. False means this player finished early and
         * [round] is still running — the client must keep showing it as in progress instead of
         * advertising the next one, and a `RoundComplete` for it is still to come.
         *
         * Named for [round], not for the tournament's current round: eager starting means a later
         * round's match can finish while an earlier round is still the current one.
         */
        val roundComplete: Boolean = false,
    ) : ServerMessage

    /**
     * A player is ready for the next round.
     * Broadcast to all players in the lobby so they can see who is ready.
     */
    @Serializable
    @SerialName("playerReadyForRound")
    data class PlayerReadyForRound(
        val lobbyId: String,
        /** The player whose ready flag just went up; null when this is a plain snapshot re-broadcast. */
        val playerId: String? = null,
        /** Name of [playerId]; null on a snapshot re-broadcast. */
        val playerName: String? = null,
        /** The authoritative ready set — clients replace their own copy with this, they don't merge. */
        val readyPlayerIds: List<String>,
        val totalConnectedPlayers: Int
    ) : ServerMessage

    /**
     * Tournament is complete with final standings.
     */
    @Serializable
    @SerialName("tournamentComplete")
    data class TournamentComplete(
        val lobbyId: String,
        val finalStandings: List<PlayerStandingInfo>
    ) : ServerMessage

    /**
     * Tournament has been resumed with extra rounds added.
     */
    @Serializable
    @SerialName("tournamentResumed")
    data class TournamentResumed(
        val lobbyId: String,
        val totalRounds: Int,
        val standings: List<PlayerStandingInfo>,
        /** Name of next opponent (null if BYE) */
        val nextOpponentName: String? = null,
        /** True if player has a BYE in the next round */
        val nextRoundHasBye: Boolean = false
    ) : ServerMessage

    // =========================================================================
    // Free-for-All Mode Messages
    // =========================================================================

    /**
     * One player's final placement in a Free-for-All game. Placement is 1-based: the winner is 1,
     * the last player eliminated is 2, and so on back to the first elimination.
     */
    @Serializable
    data class FfaStandingInfo(
        val playerId: String,
        val playerName: String,
        val placement: Int,
        val isConnected: Boolean = true,
    )

    /**
     * A Free-for-All game is starting — the FFA-mode counterpart of [TournamentMatchStarting].
     * Sent to every seated player (and lobby spectators, who can spectate via [gameSessionId]).
     */
    @Serializable
    @SerialName("freeForAllGameStarting")
    data class FreeForAllGameStarting(
        val lobbyId: String,
        val gameSessionId: String,
        /** Number of this game within the pod's play-again loop (1-based). */
        val gameNumber: Int,
        /** Seat roster from the recipient's perspective (spectators get an all-`isYou=false` roster). */
        val players: List<PlayerSeatInfo>,
    ) : ServerMessage

    /**
     * A Free-for-All game finished. Standings are the elimination order (winner first). The pod
     * stays open: readying up ([com.wingedsheep.gameserver.protocol.ClientMessage.ReadyForNextRound])
     * starts a new game with the same players ("play again").
     */
    @Serializable
    @SerialName("freeForAllGameComplete")
    data class FreeForAllGameComplete(
        val lobbyId: String,
        val standings: List<FfaStandingInfo>,
        val gamesPlayed: Int,
    ) : ServerMessage

    /**
     * Personal notice that the recipient was eliminated from a multiplayer game that continues
     * without them (e.g. they conceded a 4-player pod). The game-wide [GameOver] only arrives when
     * the whole game ends; this lets the eliminated player's client show its defeat overlay and
     * return to the lobby while the table plays on.
     */
    @Serializable
    @SerialName("playerEliminated")
    data class PlayerEliminated(
        val gameId: String,
        val reason: GameOverReason,
    ) : ServerMessage

    // =========================================================================
    // Spectating Messages
    // =========================================================================

    /**
     * Information about an active match that can be spectated.
     */
    @Serializable
    data class ActiveMatchInfo(
        val gameSessionId: String,
        val player1Name: String,
        val player2Name: String,
        val player1Life: Int,
        val player2Life: Int
    )

    /**
     * List of active matches in the current tournament round.
     * Sent to players with a bye so they can spectate.
     */
    @Serializable
    @SerialName("activeMatches")
    data class ActiveMatches(
        val lobbyId: String,
        val round: Int,
        val matches: List<ActiveMatchInfo>,
        val standings: List<PlayerStandingInfo>
    ) : ServerMessage

    /**
     * Summary of a pending decision for spectators.
     * Includes player name since spectators need to know who is deciding.
     */
    @Serializable
    data class SpectatorDecisionStatus(
        val playerName: String,
        val playerId: String,
        val decisionType: String,
        val displayText: String,
        val sourceName: String? = null,
        /** The spell/ability source entity; the client resolves its card from the masked spectator state. */
        val sourceId: String? = null,
        /** The source's art, for a source the spectator state has no entry for (a spell still
         *  being cast from hand). Null when spectators may not see the source. */
        val sourceImageUri: String? = null
    )

    /**
     * Game state update for spectators (shows both players' perspectives).
     */
    @Serializable
    @SerialName("spectatorStateUpdate")
    data class SpectatorStateUpdate(
        val gameSessionId: String,
        /** Full ClientGameState for reusing GameBoard component (both hands masked) */
        val gameState: ClientGameState? = null,
        /**
         * N-player seat roster (turn order). The authoritative "who is at this table" list for
         * spectators/replay; the per-player board state lives in [gameState] (already N-player).
         * The [player1Id]/[player2Id]/[player1]/[player2] fields below are the legacy 2-player
         * projection (first two seats), retained for the current spectator board, replay viewer,
         * and the external `tournament-newspaper` tooling until the Phase 3 client migration.
         */
        val players: List<PlayerSeatInfo> = emptyList(),
        /** Player 1's entity ID */
        val player1Id: String? = null,
        /** Player 2's entity ID */
        val player2Id: String? = null,
        /** Player 1 name (for display when gameState not yet loaded) */
        val player1Name: String? = null,
        /** Player 2 name (for display when gameState not yet loaded) */
        val player2Name: String? = null,
        // Legacy fields for backward compatibility
        val player1: SpectatorPlayerState,
        val player2: SpectatorPlayerState,
        val currentPhase: String,
        val activePlayerId: String?,
        val priorityPlayerId: String?,
        val combat: SpectatorCombatState? = null,
        /** Pending decision status (null if no decision in progress) */
        val decisionStatus: SpectatorDecisionStatus? = null,
        /**
         * What happened to reach this state, as someone without a seat may see it, so spectators and
         * replays show the same animations as the players. Empty for a state nothing led up to.
         */
        val events: List<ClientEvent> = emptyList()
    ) : ServerMessage

    /**
     * Combat state for spectators.
     */
    @Serializable
    data class SpectatorCombatState(
        val attackingPlayerId: String,
        val defendingPlayerId: String,
        val attackers: List<SpectatorAttacker>
    )

    /**
     * Attacker info for spectators.
     */
    @Serializable
    data class SpectatorAttacker(
        val creatureId: String,
        val blockedBy: List<String> = emptyList(),
        /** Stays true after every blocker leaves combat (CR 509.1h); mirrors `ClientAttacker.isBlocked`. */
        val isBlocked: Boolean = false
    )

    /**
     * Target info for spectators (for spell/ability targeting arrows).
     */
    @Serializable
    sealed interface SpectatorTarget {
        @Serializable
        @SerialName("Player")
        data class Player(val playerId: String) : SpectatorTarget

        @Serializable
        @SerialName("Permanent")
        data class Permanent(val entityId: String) : SpectatorTarget

        @Serializable
        @SerialName("Spell")
        data class Spell(val spellEntityId: String) : SpectatorTarget
    }

    /**
     * Player state as seen by spectators.
     */
    @Serializable
    data class SpectatorPlayerState(
        val playerId: String,
        val playerName: String,
        val life: Int,
        val poisonCounters: Int = 0,
        val radCounters: Int = 0,
        val handSize: Int,
        val librarySize: Int,
        val battlefield: List<SpectatorCardInfo>,
        val graveyard: List<SpectatorCardInfo>,
        val stack: List<SpectatorCardInfo> = emptyList(),
        /**
         * Per-commander combat damage dealt to this player (CR 903.10a). Empty outside
         * `Format.Commander`. Reuses the engine DTO so the spectator badge renders identically
         * to the player-facing badge.
         */
        val commanderDamage: List<ClientCommanderDamage> = emptyList()
    )

    /**
     * Card info for spectators.
     */
    @Serializable
    data class SpectatorCardInfo(
        val entityId: String,
        val name: String,
        val imageUri: String?,
        val isTapped: Boolean = false,
        val power: Int? = null,
        val toughness: Int? = null,
        val damage: Int = 0,
        val cardTypes: List<String> = emptyList(),
        val isAttacking: Boolean = false,
        val targets: List<SpectatorTarget> = emptyList()
    )

    /**
     * Confirmation that spectating has started.
     */
    @Serializable
    @SerialName("spectatingStarted")
    data class SpectatingStarted(
        val gameSessionId: String,
        val player1Name: String,
        val player2Name: String
    ) : ServerMessage

    /**
     * Confirmation that spectating has stopped.
     */
    @Serializable
    @SerialName("spectatingStopped")
    data object SpectatingStopped : ServerMessage

    /**
     * Number of active spectators on a game session has changed.
     * Sent to both players in the game (not to spectators themselves).
     */
    @Serializable
    @SerialName("spectatorCountChanged")
    data class SpectatorCountChanged(
        val gameSessionId: String,
        val count: Int,
        /** Names of currently-active spectators, for hover/tooltip display. */
        val spectatorNames: List<String> = emptyList()
    ) : ServerMessage

    // =========================================================================
    // Combat UI Messages
    // =========================================================================

    /**
     * Opponent's tentative attacker targets during declare attackers phase.
     * Sent to the defending player in real-time.
     */
    @Serializable
    @SerialName("opponentAttackerTargets")
    data class OpponentAttackerTargets(
        /** List of selected attacker creature IDs */
        val selectedAttackers: List<EntityId>,
        /** Map of attacker creature ID to target entity ID (player or planeswalker) */
        val attackerTargets: Map<EntityId, EntityId>
    ) : ServerMessage

    /**
     * Opponent's tentative blocker assignments during declare blockers phase.
     * Sent to the attacking player in real-time.
     */
    @Serializable
    @SerialName("opponentBlockerAssignments")
    data class OpponentBlockerAssignments(
        /** Map of blocker creature ID to attacker creature IDs */
        val assignments: Map<EntityId, List<EntityId>>
    ) : ServerMessage

    // =========================================================================
    // Quick Game Lobby Messages
    // =========================================================================

    /**
     * Snapshot of a quick-game lobby. Sent on every state change (player joined, deck submitted,
     * ready toggled). The opponent's actual deck list is NEVER included here — only a
     * "deck-selected" boolean — so neither player learns the other's list before the game starts.
     */
    @Serializable
    @SerialName("quickGameLobbyState")
    data class QuickGameLobbyState(
        val lobbyId: String,
        val vsAi: Boolean,
        val setCode: String?,
        val players: List<QuickGameLobbyPlayerView>,
        val youPlayerId: EntityId,
        val canStart: Boolean,
        val isPublic: Boolean = false,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        /**
         * Rules axis: [com.wingedsheep.sdk.core.GameRules] name — "STANDARD" or "COMMANDER". Derived
         * from [format] on this lobby kind (it has no separate Rules control), but sent so the client
         * reads commander-ness from one field on either lobby kind.
         */
        val rules: String = "STANDARD",
        /** True for a Momir Basic lobby: fixed 60-basic decks, no deckbuilding, [setCode] scopes the creature pool. */
        val momirBasic: Boolean = false,
        /** True for a Two-Headed Giant lobby (CR 810): four seats, two teams (see [QuickGameLobbyPlayerView.teamIndex]). */
        val twoHeadedGiant: Boolean = false,
        /** How many seats this lobby fills before it can start: 4 for Two-Headed Giant, else 2. */
        val maxPlayers: Int = 2,
        /** True when the host has toggled ranked play on (only possible when [rankedEligible]). */
        val ranked: Boolean = false,
        /** Whether ranked is even offered for this lobby: a standard 1v1 human-vs-human lobby. */
        val rankedEligible: Boolean = false,
        /**
         * What the AI seat will play, when [vsAi]. A summary rather than the spec itself — the
         * decklist behind a "deck" choice never rides the lobby broadcast. Null in a human lobby.
         */
        val aiDeck: com.wingedsheep.gameserver.lobby.AiDeckSpecView? = null,
        /**
         * True when matchmaking made this lobby. Its format and ranked flag were agreed in the queue,
         * so nobody can change them, and it can't be made public or given an AI seat.
         */
        val matchmade: Boolean = false,
        /** Whether the game is played for ante (CR 407). Never true together with [ranked]. */
        val playingForAnte: Boolean = false,
        val commanderVariant: CommanderVariant = CommanderVariant.NONE,
        val freeMulligans: Int? = null,
    ) : ServerMessage

    /**
     * Per-player view of a lobby member. The opponent only sees aggregate info ([deckSelected],
     * [deckCardCount]); the recipient sees the same fields about themselves but can derive their
     * own deck from local state.
     */
    @Serializable
    data class QuickGameLobbyPlayerView(
        val playerId: EntityId,
        val playerName: String,
        val isAi: Boolean,
        val ready: Boolean,
        val deckSelected: Boolean,
        val deckCardCount: Int,
        /** "random" if the player chose to defer to the server's random sealed pool. */
        val deckLabel: String,
        /** Per-player set choice for Random pools; null = "any set". */
        val setCode: String? = null,
        /** All set choices for Random decks; empty = "any set". */
        val setCodes: List<String> = listOfNotNull(setCode),
        /**
         * True when this seat asked the server to roll its deck (the Random tab). Lets a guest who
         * joins a "Random deck" game default to the same thing instead of being asked for a deck.
         */
        val randomDeck: Boolean = false,
        /**
         * Team membership in a Two-Headed Giant lobby (CR 810): seats sharing a [teamIndex] are
         * teammates. Derived from the seat's join order (0+1 = team 0, 2+3 = team 1). Null in a
         * non-2HG lobby, so the existing 2-player overlay is unaffected.
         */
        val teamIndex: Int? = null,
    )

    /**
     * The lobby has been closed (host left, AI failed to spin up, etc.), for [reason] — or null when it
     * closed because its game started, sent to a home tab the game didn't open in.
     */
    @Serializable
    @SerialName("quickGameLobbyClosed")
    data class QuickGameLobbyClosed(val reason: String?) : ServerMessage

    /**
     * This player's matchmaking state: searching in [mode]/[format]/[ranked], or idle when [searching]
     * is false. Sent on every change. [notice] explains a change the player didn't cause (the opponent
     * didn't accept, they missed the accept window). [searchingSince] is the epoch-millis join time,
     * kept across a requeue so the client's wait timer doesn't reset. [matched] marks the idle status
     * sent once a confirmed pair has been seated — the client's cue to bring the player to their game.
     */
    @Serializable
    @SerialName("matchmakingStatus")
    data class MatchmakingStatus(
        val searching: Boolean,
        val mode: com.wingedsheep.gameserver.matchmaking.MatchmakingMode? = null,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        val ranked: Boolean = false,
        val searchingSince: Long? = null,
        val notice: String? = null,
        val matched: Boolean = false,
    ) : ServerMessage

    /**
     * The queue paired this player with [opponentName]. Answer with [ClientMessage.RespondToMatch]
     * within [acceptWindowMs]; once both accept they are seated: a Constructed match opens a
     * quick-game lobby to pick decks in, Jump In a two-seat Jump In lobby on its pack choice, and
     * Random deck and Momir Basic — which have nothing to prepare — start the game outright.
     * [opponentRating] is shown for ranked matches only.
     */
    @Serializable
    @SerialName("matchFound")
    data class MatchFound(
        val matchId: String,
        val opponentName: String,
        val mode: com.wingedsheep.gameserver.matchmaking.MatchmakingMode,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        val ranked: Boolean = false,
        val opponentRating: Int? = null,
        val acceptWindowMs: Long,
        val youAccepted: Boolean = false,
    ) : ServerMessage

    /** How many players are searching in each queue. Broadcast to every connected player on change. */
    @Serializable
    @SerialName("matchmakingQueues")
    data class MatchmakingQueues(val queues: List<MatchmakingQueueCount>) : ServerMessage

    @Serializable
    data class MatchmakingQueueCount(
        val mode: com.wingedsheep.gameserver.matchmaking.MatchmakingMode,
        val format: com.wingedsheep.sdk.core.DeckFormat? = null,
        val ranked: Boolean,
        val searching: Int,
    )

    /** Broadcast number of human players currently connected via WebSocket. */
    @Serializable
    @SerialName("onlinePlayersCount")
    data class OnlinePlayersCount(val count: Int) : ServerMessage

    /**
     * A friend's visible online status changed (they connected, disconnected, or toggled their
     * presence visibility). Pushed only to that friend's accepted friends who are currently connected.
     */
    @Serializable
    @SerialName("friendPresence")
    data class FriendPresence(val accountId: String, val online: Boolean) : ServerMessage

    /** Someone sent you a friend request. Pushed live so the incoming-requests list updates at once. */
    @Serializable
    @SerialName("friendRequestReceived")
    data class FriendRequestReceived(val fromAccountId: String, val fromName: String) : ServerMessage

    /** One direct message, as pushed live and as listed over REST. */
    @Serializable
    data class DirectMessageInfo(val id: String, val senderId: String, val body: String, val createdAt: String)

    /**
     * A direct message in your conversation with [withAccountId] — one you received, or one you sent
     * from another tab. [request] is true when, for you, the conversation is a message request you
     * haven't accepted yet.
     */
    @Serializable
    @SerialName("directMessage")
    data class DirectMessage(
        val withAccountId: String,
        val withName: String,
        val message: DirectMessageInfo,
        val request: Boolean,
    ) : ServerMessage

    /**
     * Your conversation with [withAccountId] changed in a way other than a new message — read, accepted,
     * deleted or blocked, possibly from another tab. Refetch it.
     */
    @Serializable
    @SerialName("directMessagesChanged")
    data class DirectMessagesChanged(val withAccountId: String) : ServerMessage

    /** [playerId] sent the table an [emote]. Not delivered to anyone who has blocked the sender. */
    @Serializable
    @SerialName("emote")
    data class EmoteReceived(val playerId: EntityId, val emote: Emote) : ServerMessage

    /**
     * What you can do with your opponent after a human 1v1 game, and where each of those stands.
     * Sent when the game ends and again whenever anything in it changes; the client renders it as-is.
     *
     * - [canRematch]: the game can be replayed with the same decks and settings.
     * - [rematch]: who has asked for one. When both have, the new game starts.
     * - [opponentLeft]: they left the result screen, so a rematch is off.
     * - [friendship]: [FriendshipState.UNAVAILABLE] when either seat is a guest (or accounts are off).
     * - [blocked]: you have blocked them.
     */
    @Serializable
    @SerialName("postGame")
    data class PostGame(
        val gameId: String,
        val opponentName: String,
        val canRematch: Boolean,
        val rematch: RematchState,
        val opponentLeft: Boolean = false,
        val friendship: FriendshipState,
        val blocked: Boolean = false,
        val notice: String? = null,
    ) : ServerMessage

    @Serializable
    data class RematchState(val you: Boolean = false, val opponent: Boolean = false, val starting: Boolean = false)

    @Serializable
    enum class FriendshipState { UNAVAILABLE, NONE, REQUEST_SENT, REQUEST_RECEIVED, FRIENDS }

    /** Reply to [ClientMessage.Ping] — always sent, regardless of auth or game state. */
    @Serializable
    @SerialName("pong")
    data object Pong : ServerMessage

    /**
     * Sent to a socket another one of the same player took over from: a second home tab was
     * opened, or the same tab reconnected. Tabs showing a game are left alone. The receiving
     * client must stop auto-reconnecting — winning the session back is an explicit
     * user action — and the server closes this socket right after sending.
     */
    @Serializable
    @SerialName("sessionReplaced")
    data object SessionReplaced : ServerMessage

    /**
     * The server is shutting down for a restart (normally a deploy); the socket closes right
     * after this. Games and lobbies survive the restart, so the client keeps the player's screen,
     * tells them to wait, and reconnects on a short fixed interval until the new server answers.
     */
    @Serializable
    @SerialName("serverRestarting")
    data class ServerRestarting(
        /** Rough downtime to quote to the player — a hint for the copy, not a deadline. */
        val expectedDowntimeSeconds: Int,
    ) : ServerMessage
}

@Serializable
enum class ErrorCode {
    NOT_CONNECTED,
    ALREADY_CONNECTED,
    GAME_NOT_FOUND,
    GAME_FULL,
    NOT_YOUR_TURN,
    INVALID_ACTION,
    INVALID_DECK,
    INTERNAL_ERROR
}

@Serializable
enum class GameOverReason {
    LIFE_ZERO,
    DECK_OUT,
    CONCESSION,
    POISON_COUNTERS,
    DISCONNECTION,
    CARD_EFFECT,
    DRAW,
    /** Commander format: 21+ combat damage from a single commander (CR 903.10a). */
    COMMANDER_DAMAGE,
}

/**
 * The settlement of a game played for ante, on [ServerMessage.GameOver]. Ante is "for keeps"
 * (CR 407.1); [scope] says what keeping means here.
 */
@Serializable
data class AnteOutcome(
    val scope: AnteScope,
    /** Every card that ended the game owned by someone other than the player who brought it. Empty for a draw. */
    val transfers: List<AnteTransferInfo>,
)

@Serializable
enum class AnteScope {
    /** A Limited tournament: the cards moved between the players' pools for the rest of the event. */
    EVENT,

    /** Anywhere else: the cards are a trophy, recorded on the winner's profile as spoils. */
    SPOILS,
}

@Serializable
data class AnteTransferInfo(
    val cardName: String,
    val imageUri: String?,
    val fromPlayerId: EntityId,
    val fromPlayerName: String,
    val toPlayerId: EntityId,
    val toPlayerName: String,
    /** ANTE = won from the ante (CR 407.2); OWNERSHIP = changed hands by an ante card's effect (CR 407.3). */
    val cause: String,
    /** EVENT scope only: the basic land that topped the loser's deck back up to 40, if one was added. */
    val refilledWith: String? = null,
)

