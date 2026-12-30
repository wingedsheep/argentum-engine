package com.wingedsheep.gameserver.lobby

import com.wingedsheep.gameserver.deck.SupplementaryDecks
import com.wingedsheep.ai.engine.deck.Wishboard
import com.wingedsheep.engine.limited.SideboardDerivation
import com.wingedsheep.gameserver.cube.CubeSetConfig
import com.wingedsheep.gameserver.cube.ResolvedCube
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.engine.limited.CubeDealer
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.CommanderDraftBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CommanderEligibility
import com.wingedsheep.sdk.model.EntityId
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Job

/**
 * Tournament format.
 */
enum class TournamentFormat {
    SEALED,
    DRAFT,
    WINSTON_DRAFT,
    GRID_DRAFT,
    /**
     * Drafted 1v1 commander format using Commander-Legends-shaped 20-card boosters
     * ([com.wingedsheep.sdk.limited.CommanderDraftBooster]). After the draft, players pick a
     * commander from their pool and build a 60-card deck under their commander's colour identity.
     * Game runs as [com.wingedsheep.sdk.core.Format.Commander] using the lobby's selected
     * [com.wingedsheep.sdk.core.CommanderPreset] (Brawl life vs. classic Commander life).
     */
    COMMANDER_DRAFT,
    /**
     * Sealed-pool sibling of [COMMANDER_DRAFT]: each player opens N Commander-Legends-shaped
     * boosters, then picks a commander from their pool and builds a 60-card deck. Skips the
     * [LobbyState.DRAFTING] phase.
     */
    COMMANDER_SEALED,
    /**
     * Players bring their own pre-built decks (saved or pasted) directly in the lobby.
     * Lobby skips DECK_BUILDING / DRAFTING entirely: WAITING_FOR_PLAYERS → TOURNAMENT_ACTIVE.
     */
    PREMADE_DECKS
    ;

    /**
     * True for the two Commander-Legends-shaped pack formats — a fact about the **pool**, not about
     * the rules the game runs under. It defaults [TournamentLobby.rules] to
     * [com.wingedsheep.sdk.core.GameRules.COMMANDER] and picks the 20-card booster; it is not the
     * answer to "does this game use commanders?". Ask [TournamentLobby.usesCommanderRules] for that.
     */
    val isCommanderFormat: Boolean
        get() = this == COMMANDER_DRAFT || this == COMMANDER_SEALED

    /** True if this format opens [com.wingedsheep.sdk.limited.CommanderDraftBooster]-shaped packs. */
    val usesCommanderDraftBooster: Boolean
        get() = isCommanderFormat
}

/**
 * Why Commander rules cannot be played at this table, or null.
 *
 * The single statement of the one Rules × Table conflict there is. CR 810.4 gives a Two-Headed
 * Giant team **one shared life total** while Commander gives each player their own 40, so
 * [com.wingedsheep.sdk.core.Format.TwoHeadedGiant] deliberately exposes no commander configuration
 * and there is nothing for a commander-configured 2HG game to be. Every surface that has to refuse
 * the combination — the tournament start gate, the Free-for-All game builder, the lobby's game-mode
 * switch, and the quick lobby's start — reads this rather than restating it, which is what stopped
 * the earlier copies from drifting apart (one refused at Start, another accepted and crashed).
 *
 * Free-for-All and Team vs. Team pods are fine: CR 808.5 keeps a Team-vs-Team player's life total
 * their own, so a commander-configured [com.wingedsheep.sdk.core.Format.TeamVsTeam] is coherent.
 *
 * @param isTwoHeadedGiant whether the *prospective* table is 2HG — passed in rather than read off a
 *   lobby so a settings handler can ask about a mode it has not applied yet.
 */
fun commanderRulesTableConflict(
    rules: com.wingedsheep.sdk.core.GameRules,
    isTwoHeadedGiant: Boolean,
): String? =
    if (rules.usesCommanders && isTwoHeadedGiant) COMMANDER_NEEDS_ITS_OWN_LIFE_TOTAL else null

/** The reason behind [commanderRulesTableConflict], phrased for the host who has to act on it. */
const val COMMANDER_NEEDS_ITS_OWN_LIFE_TOTAL: String =
    "Commander can't be played as Two-Headed Giant — a 2HG team shares one life total (CR 810.4) " +
        "and Commander gives every player their own 40. Free-for-All and Team vs. Team pods work."

/**
 * What happens when the lobby's pool-building phase finishes (the *mode* axis, orthogonal to the
 * [TournamentFormat] *format* axis — any format composes with any mode).
 */
enum class LobbyGameMode {
    /** Round-robin bracket of 2-player matches (the existing tournament flow). */
    TOURNAMENT,

    /**
     * One multiplayer Free-for-All game (CR 806) seating every lobby player (2-6). No rounds, no
     * matches, no bracket — when all decks are in, a single N-player [com.wingedsheep.gameserver.session.GameSession]
     * starts. Standings are the elimination order; readying up afterwards starts a new game with
     * the same pod ("play again").
     */
    FREE_FOR_ALL,

    /**
     * One Two-Headed Giant game (CR 810): exactly four lobby players in two teams of two. Shares
     * the Free-for-All single-pod lifecycle (one [com.wingedsheep.gameserver.session.GameSession],
     * play-again, standings) but stamps team assignment (seats [0,1] vs [2,3]) and the
     * [com.wingedsheep.sdk.core.Format.TwoHeadedGiant] format at game start. Built from the same
     * sealed/draft pool-building as any other mode.
     */
    TWO_HEADED_GIANT,

    /**
     * One Team vs. Team game (CR 808): an even number of lobby players (4/6/8) split into two teams
     * of equal size — 2v2, 3v3, or 4v4. Shares the Free-for-All single-pod lifecycle and team
     * assignment plumbing with [TWO_HEADED_GIANT], but runs under
     * [com.wingedsheep.sdk.core.Format.TeamVsTeam]: each player keeps their own life total and takes
     * their own turn (CR 808.5 / 808.4), and players are eliminated individually — a team loses only
     * when all its members are out (CR 104.2c). The only thing teams share is who counts as an
     * opponent and the last-team-standing win.
     */
    TEAM_VS_TEAM;
}

/**
 * Grid draft row/column selection.
 */
enum class GridSelection {
    ROW_0, ROW_1, ROW_2, COL_0, COL_1, COL_2;

    /**
     * Get the indices into the 3x3 grid (row-major order) for this selection.
     */
    fun getIndices(): List<Int> = when (this) {
        ROW_0 -> listOf(0, 1, 2)
        ROW_1 -> listOf(3, 4, 5)
        ROW_2 -> listOf(6, 7, 8)
        COL_0 -> listOf(0, 3, 6)
        COL_1 -> listOf(1, 4, 7)
        COL_2 -> listOf(2, 5, 8)
    }
}

/**
 * Result of making a grid draft pick.
 */
sealed interface GridDraftResult {
    data class PickMade(val cards: List<CardDefinition>, val lastAction: String) : GridDraftResult
    data class GridComplete(val cards: List<CardDefinition>, val lastAction: String) : GridDraftResult
    data class DraftComplete(val cards: List<CardDefinition>, val lastAction: String) : GridDraftResult
    data class Error(val message: String) : GridDraftResult
}

/**
 * Encapsulates per-group state for grid draft.
 * 2-3 players: 1 group with all players.
 * 4 players: 2 groups with 2 randomly-paired players each.
 */
data class GridGroup(
    val mainDeck: MutableList<CardDefinition>,
    var gridCards: Array<CardDefinition?> = arrayOfNulls(9),
    var activePlayerIndex: Int = 0,
    val playerOrder: List<EntityId>,
    var picksThisGrid: Int = 0,
    var gridNumber: Int = 0,
    var gridStarterIndex: Int = 0
)

/**
 * State machine for a tournament lobby.
 */
enum class LobbyState {
    WAITING_FOR_PLAYERS,
    DRAFTING,           // Draft only - picking cards
    DECK_BUILDING,
    TOURNAMENT_ACTIVE,
    TOURNAMENT_COMPLETE
}

/** One card that changed pools after a game played for ante — see [TournamentLobby.transferAnteCard]. */
data class AntePoolChange(
    val cardName: String,
    val fromPlayerId: EntityId,
    val toPlayerId: EntityId,
    /** The basic land added to the loser's deck to keep it at 40 cards, if one was needed. */
    val refilledWith: String? = null,
)

private val BASIC_LAND_NAMES = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
private const val MIN_LIMITED_DECK_SIZE = 40

/**
 * Direction to pass packs during draft.
 */
enum class PassDirection {
    LEFT,   // Pack 1 and 3
    RIGHT   // Pack 2
}

/**
 * Per-player state within a lobby.
 */
data class LobbyPlayerState(
    val identity: PlayerIdentity,
    /** The three packs the first half of the deck is chosen from. */
    val jumpstartOffers: List<String> = emptyList(),
    /** The three packs the second half is chosen from — shown beside the first, so a pair is chosen together. */
    val jumpstartSecondOffers: List<String> = emptyList(),
    val jumpstartSelections: List<String> = emptyList(),
    /** For sealed: full pool. For draft: cards picked so far. */
    val cardPool: List<CardDefinition> = emptyList(),
    /** Draft only: current pack to pick from. */
    var currentPack: List<CardDefinition>? = null,
    /** Draft only: queued packs waiting to be picked from (async pack passing). */
    val packQueue: MutableList<List<CardDefinition>> = mutableListOf(),
    var draftNotes: com.wingedsheep.sdk.model.DraftNotes = com.wingedsheep.sdk.model.DraftNotes(),
    var draftSelections: DraftSelections = DraftSelections(),
    var matchDraftSelections: DraftSelections? = null,
    /**
     * Draft only: [cardPool] size when the current pack round started. Pick numbers are derived
     * from pool growth ((pool - this) / picksPerRound + 1), which stays correct for any booster
     * size (15-card classic, 13-card Play Booster, 20-card commander draft).
     */
    var poolSizeAtRoundStart: Int = 0,
    var submittedDeck: Map<String, Int>? = null,
    /**
     * The player's sideboard ("outside the game", CR 100.4), card name → count. In Limited it is
     * derived as `pool − maindeck` (CR 100.4b) at submission via [SideboardDerivation]; in
     * PREMADE_DECKS (constructed) it is whatever explicit sideboard the client sent. Seeds the
     * SIDEBOARD zone at game start so wish effects can fetch from it.
     */
    var submittedSideboard: Map<String, Int> = emptyMap(),
    /**
     * Commander card name when the lobby runs Commander rules ([TournamentLobby.usesCommanderRules]).
     * Null otherwise. The card name is expected to appear in [submittedDeck]; the engine and
     * validator both rely on this invariant.
     */
    var commander: String? = null,
    /**
     * The other half of a partner pair (CR 702.124), or null. Only meaningful beside [commander];
     * like it, the card is counted inside [submittedDeck].
     */
    var secondCommander: String? = null,
    /**
     * The revealed companion (CR 702.139), or null — a card outside the game, carried on
     * [submittedSideboard] (the game session adds it there when the derived sideboard lacks it).
     */
    var companion: String? = null,
    var supplementary: SupplementaryDecks = SupplementaryDecks(),
    /**
     * The printings picked for a brought deck and its commanders, card name → printing. Art only;
     * empty in Limited, where cards play in the printing they were opened as.
     */
    var printings: Map<String, com.wingedsheep.sdk.model.PrintingRef> = emptyMap(),
    /**
     * For an AI seat: what the host chose for it to play — the same [AiDeckSpec] vocabulary the
     * quick lobby's single AI seat uses, held per seat because a pod has several and there is no
     * reason they should all bring the same thing.
     *
     * Only consulted where the AI has no pool to build from ([TournamentFormat.PREMADE_DECKS]); in
     * a limited lobby the deck comes from the cards it was dealt, which is the format working as
     * intended and not something to override. Ignored entirely on a human seat.
     */
    var aiDeckSpec: AiDeckSpec = AiDeckSpec.Auto,
) {
    val currentDraftSelections: DraftSelections get() = matchDraftSelections ?: draftSelections
    val hasSubmittedDeck: Boolean get() = submittedDeck != null
    /** Total number of packs held by this player (current + queued). */
    val totalPackCount: Int get() = (if (currentPack != null) 1 else 0) + packQueue.size
}

/**
 * Result of making a pick during draft.
 */
sealed interface PickResult {
    data class Success(
        val pickedCards: List<CardDefinition>,
        val totalPicked: Int,
        /** Player ID that received the passed pack (null if pack was exhausted). */
        val passedToPlayerId: EntityId? = null,
        /** True if the recipient's currentPack was null and they got the pack directly. */
        val recipientGotNewPack: Boolean = false,
        /** True if the picker dequeued a pack from their own queue. */
        val pickerGotNewPack: Boolean = false,
        /** Per-player pack counts (playerName → total packs held). */
        val playerPackCounts: Map<String, Int> = emptyMap(),
        /** True if all packs in this round were exhausted and new boosters were distributed. */
        val newPackRound: Boolean = false,
        /** True if the draft is complete (no more packs). */
        val draftComplete: Boolean = false
    ) : PickResult

    data class Error(val message: String) : PickResult
}

/**
 * Result of taking a pile or skipping during Winston Draft.
 */
sealed interface WinstonActionResult {
    data class PileTaken(
        val cards: List<CardDefinition>,
        val lastAction: String
    ) : WinstonActionResult

    data class PileSkipped(
        val nextPileIndex: Int?,   // null if forced blind pick
        val lastAction: String
    ) : WinstonActionResult

    data class BlindPick(
        val card: CardDefinition,
        val lastAction: String
    ) : WinstonActionResult

    data class DraftComplete(
        val lastAction: String
    ) : WinstonActionResult

    data class Error(val message: String) : WinstonActionResult
}

/**
 * Multi-player tournament lobby supporting up to 8 players with host controls.
 * Supports Sealed, Draft, and Winston Draft formats.
 *
 * State machine:
 * WAITING_FOR_PLAYERS → [Sealed] DECK_BUILDING → TOURNAMENT_ACTIVE → TOURNAMENT_COMPLETE
 * WAITING_FOR_PLAYERS → [Draft]  DRAFTING → DECK_BUILDING → TOURNAMENT_ACTIVE → TOURNAMENT_COMPLETE
 */
class TournamentLobby(
    val lobbyId: String = UUID.randomUUID().toString(),
    var setCodes: List<String>,
    var setNames: List<String>,
    private val boosterGenerator: BoosterGenerator,
    var format: TournamentFormat = TournamentFormat.SEALED,
    var useJumpstart: Boolean = true,
    var boosterCount: Int = 6,        // Sealed: boosters in pool, Draft: packs per player (usually 3)
    var boosterDistribution: Map<String, Int> = emptyMap(),  // Per-set booster counts (e.g., {"ONS": 2, "LGN": 2, "SCG": 2})
    var maxPlayers: Int = 8,
    var pickTimeSeconds: Int = 45,    // Draft only; 0 = no time limit (see [hasPickTimer])
    var picksPerRound: Int = 1,       // Draft only: cards to pick each round (1 or 2); 2 is the default for new Draft / Commander Draft lobbies (see LobbyHandler.handleCreateTournamentLobby)
    var gamesPerMatch: Int = 3,
    /**
     * Games per tournament match: 1, or 3 for a best-of-three won by the first to two game wins.
     * Between the games of a best-of-three the players may sideboard ([allowsSideboarding]).
     * Independent of [gamesPerMatch], which is how many times each pair meets.
     */
    var bestOf: Int = 1,
    var isPublic: Boolean = false,
    /**
     * Optional deck-construction format (Standard, Modern, Commander, …) used to restrict which
     * cards a player may include. Currently only enforced for [TournamentFormat.PREMADE_DECKS] —
     * limited formats (Sealed/Draft) play out of the generated pool and ignore this. Null = no
     * restriction.
     */
    var deckFormat: com.wingedsheep.sdk.core.DeckFormat? = null,
    /**
     * Which rules this lobby's games run under — the Rules axis, independent of [format] (where the
     * cards come from), [deckFormat] (what may go in a deck), and [gameMode] (who is at the table).
     *
     * Host-settable, and merely *defaulted* by the other two: choosing a Commander pack shape or a
     * commander-shaped [deckFormat] sets it to `COMMANDER` unless the host said otherwise, and
     * switching the pack shape back does not reset it. Read [usesCommanderRules] rather than this
     * field wherever the question is "does this game use commanders?".
     */
    var rules: com.wingedsheep.sdk.core.GameRules = com.wingedsheep.sdk.core.GameRules.STANDARD,
    /**
     * Minimum deck size enforced by the deck validator for [TournamentFormat.COMMANDER_DRAFT] and
     * [TournamentFormat.COMMANDER_SEALED]. Defaults to 60 (Brawl shape). Has no effect on other
     * formats.
     */
    var deckSizeMin: Int = 60,
    /**
     * Singleton toggle for Commander Draft / Sealed: when true (default), the deck validator
     * accepts multiple copies of non-basic cards (drafted pools can't sustain singleton). Set
     * false to enforce paper-Commander singleton rules. Ignored by non-commander formats.
     */
    var allowDuplicates: Boolean = true,
    /**
     * Whether a Limited deck is capped at [MAX_COPIES_PER_CARD] copies of any non-basic card. Off by
     * default: in Limited you may play every copy you drafted or opened — the pool is the only
     * limit. Pool Play ([isCubePoolPlay]) always keeps the cap, since its pool has no copy count,
     * and premade decks are constructed, so they always keep it too.
     */
    var limitedCopyLimit: Boolean = false,
    /**
     * The host's 1v1 Commander life tuning (Brawl 25 vs. classic Commander 30) for Commander Draft
     * / Sealed formats. A multiplayer table ignores it — read [effectiveCommanderPreset], which is
     * what actually becomes a [com.wingedsheep.sdk.core.Format.Commander] at match start.
     */
    var commanderPreset: com.wingedsheep.sdk.core.CommanderPreset =
        com.wingedsheep.sdk.core.CommanderPreset.BRAWL,
    /**
     * When true, every booster pack (sealed pool, draft pack, Winston/Grid deck) is generated
     * from the union of all selected sets' card pools rather than from a single set per pack.
     * Has no effect when only one set is selected. [boosterDistribution] is ignored in this mode
     * — only [boosterCount] matters.
     */
    var chaosBoosters: Boolean = false,
    /**
     * Include implemented cards from the selected set codes that were not present in the paper
     * booster product (starter/beginner-box cards and promos). The default remains paper-accurate.
     */
    var includedSetProducts: Map<String, Set<String>> = emptyMap(),
    /**
     * Host-settable ban list: oracle card names excluded from every booster pack this lobby
     * generates (sealed pool, draft pack, Winston/Grid deck). Matched case-insensitively by
     * [BoosterGenerator]. Has no effect on [TournamentFormat.PREMADE_DECKS] (those bring their
     * own decks) or on basic lands. Empty = no exclusions.
     */
    var bannedCardNames: Set<String> = emptySet(),
    /**
     * Master switch for in-app AI assistance (draft "Suggest Pick" + deckbuild "Auto-build"). When
     * false, the client hides the controls and the server rejects assist requests that carry this
     * lobby's id. This is an advisory toggle, not anti-cheat: the gate trusts the client-supplied
     * lobbyId (consistent with the other REST endpoints), so a modified client could still call the
     * assist endpoints. Defaults off; a host can switch it on to allow assistance.
     */
    var aiAssistEnabled: Boolean = false,
    /**
     * Mode axis: what the lobby does once decks are in. [LobbyGameMode.TOURNAMENT] runs the
     * round-robin bracket; [LobbyGameMode.FREE_FOR_ALL] starts one multiplayer game seating
     * everyone. Orthogonal to [format] — any pool-building format composes with either mode.
     */
    var gameMode: LobbyGameMode = LobbyGameMode.TOURNAMENT,
    /**
     * The Free-for-All attack rule the host picked, or null when they haven't — then [attackMode]
     * falls back to the rules' default. Read [attackMode], not this.
     */
    var chosenAttackMode: com.wingedsheep.sdk.core.AttackMode? = null,
    /**
     * Team games only (2HG / Team vs. Team): when true (the default) the seats are split into two
     * even random teams at game start, re-rolled each game. When false the host sets the teams by
     * hand via [teamAssignments]. Ignored outside a team [gameMode] (see [isTeamGame]).
     */
    var randomTeams: Boolean = true,
    /**
     * Ranked toggle. A ranked tournament's individual 1v1 matches each adjust both players' ELO, so
     * it is only allowed in [LobbyGameMode.TOURNAMENT] (whose matches are two-player) with every seat
     * a logged-in human (no AI). Re-validated at start. Ignored for FFA / team modes.
     */
    var ranked: Boolean = false,
    /**
     * Whether this lobby's games are played for ante (CR 407): each player antes a random card
     * before the opening draw, and ante cards ([CardDefinition.requiresAnte]) become legal in decks
     * (CR 407.3). Never on together with [ranked] — the handlers clear one when the other is set.
     */
    var playingForAnte: Boolean = false,
    var freeMulligans: Int? = null,
    /** When the lobby opened, for the public list's newest-first order. Not persisted: a restored lobby restarts its clock. */
    val createdAt: Long = System.currentTimeMillis(),
) {
    var cube: ResolvedCube? = null
        private set

    val isCube: Boolean get() = cube != null
    val packSize: Int get() = cube?.packSize ?: 0

    /**
     * A cube that prints its packs by rarity like a real set ([CubeBoosterStyle.printsPacks]) rather
     * than dealing itself out. Nothing is consumed, so it has no capacity limit and no dealer.
     */
    val isCubeBoosters: Boolean get() = cube?.boosterStyle?.printsPacks == true

    /**
     * Cube Pool Play: instead of dealing packs, every player deckbuilds from the *entire* cube at
     * once with copies unlimited (up to the normal 4-of cap). Because nothing is dealt there is no
     * contention between players and no capacity constraint — a 100-card cube is a fine Pool Play
     * pool. Host-set; only meaningful for a cube [TournamentFormat.SEALED] lobby, which is what
     * [isCubePoolPlay] gates on (Commander shapes have their own singleton/identity rules and are
     * deliberately excluded).
     */
    var cubePoolPlay: Boolean = false

    /** Whether this lobby actually runs as Pool Play — the single source of that truth. */
    val isCubePoolPlay: Boolean get() = isCube && cubePoolPlay && format == TournamentFormat.SEALED

    /**
     * The per-card copy cap a pool-built deck is held to (basic lands exempt), or null when the
     * pool's own copy count is the only limit. Pool Play always caps — its pool has no count.
     */
    val limitedCopyCap: Int? get() = MAX_COPIES_PER_CARD.takeIf { isCubePoolPlay || limitedCopyLimit }

    private var cubeBoosterGenerator: BoosterGenerator? = null
    private var cubeDealer: CubeDealer? = null

    fun cubeDealerRemainingCards(): List<CardDefinition> = cubeDealer?.remainingCards().orEmpty()

    fun restoreCubeDealer(remainingCards: List<CardDefinition>) {
        val resolvedCube = requireNotNull(cube) { "Cannot restore a cube dealer without a cube" }
        cubeDealer = CubeDealer.resume(remainingCards, resolvedCube.packSize)
    }

    fun configureCube(resolvedCube: ResolvedCube?) {
        require(state == LobbyState.WAITING_FOR_PLAYERS) { "Cannot change cube after start" }
        cube = resolvedCube
        cubeDealer = null
        // Pool Play is a cube-only mode; leaving it set on a lobby that has gone back to
        // catalogued sets would be a control that silently does nothing.
        if (resolvedCube == null) cubePoolPlay = false
        cubeBoosterGenerator = resolvedCube?.let {
            boosterGenerator.withSets(mapOf(CubeSetConfig.SET_CODE to CubeSetConfig.of(it, boosterGenerator)))
        }
        if (resolvedCube != null) {
            setCodes = listOf(CubeSetConfig.SET_CODE)
            setNames = listOf(resolvedCube.name)
            boosterDistribution = emptyMap()
            chaosBoosters = false
        }
    }

    fun cubeCapacityError(): String? {
        val resolvedCube = cube ?: return null
        if (format == TournamentFormat.PREMADE_DECKS) return null
        // Pool Play hands every player the whole cube instead of dealing from it, and a booster-style
        // cube prints its packs like a set does, so no amount of players or packs can exhaust either.
        if (isCubePoolPlay || isCubeBoosters) return null
        val packsNeeded = when (format) {
            TournamentFormat.SEALED, TournamentFormat.COMMANDER_SEALED,
            TournamentFormat.DRAFT, TournamentFormat.COMMANDER_DRAFT -> players.size * boosterCount
            TournamentFormat.WINSTON_DRAFT, TournamentFormat.GRID_DRAFT -> boosterCount
            TournamentFormat.PREMADE_DECKS -> 0
        }
        val usableCards = cubeCardsAfterBans().size
        val cardsNeeded = packsNeeded * resolvedCube.packSize
        if (cardsNeeded <= usableCards) return null
        val calculation = when (format) {
            TournamentFormat.SEALED, TournamentFormat.COMMANDER_SEALED,
            TournamentFormat.DRAFT, TournamentFormat.COMMANDER_DRAFT ->
                "${players.size} players × $boosterCount packs × ${resolvedCube.packSize}"
            else -> "$boosterCount packs × ${resolvedCube.packSize}"
        }
        return "$calculation = $cardsNeeded cards needed, cube has $usableCards"
    }

    /** The cube's cards minus the host's ban list — the pack source and the Pool Play pool alike. */
    fun cubeCardsAfterBans(): List<CardDefinition> =
        cube?.cards?.filterNot { card ->
            bannedCardNames.any { it.equals(card.name, ignoreCase = true) }
        }.orEmpty()

    private fun prepareCubeDealer(): Boolean {
        val resolvedCube = cube ?: return true
        if (cubeCapacityError() != null) return false
        // Pool Play deals nothing — every player gets the whole cube (see [startDeckBuilding]) — and a
        // booster-style cube prints each pack on demand in [packsFor].
        if (isCubePoolPlay || isCubeBoosters) return true
        cubeDealer = CubeDealer(cubeCardsAfterBans(), resolvedCube.packSize, System.nanoTime())
        return true
    }

    private fun packsFor(count: Int, round: Int = currentPackNumber): List<List<CardDefinition>> {
        cubeDealer?.let { return it.deal(count) }
        if (isCubeBoosters) {
            val generator = requireNotNull(cubeBoosterGenerator) { "Booster-style cube has no generator" }
            val strategy = strategyOverrideForFormat()
            return List(count) { generator.generateBooster(CubeSetConfig.SET_CODE, strategy, bannedCardNames) }
        }

        val packGenerator = setPackGenerator()
        val strategy = strategyOverrideForFormat()
        val sequence = if (!chaosBoosters && boosterDistribution.isNotEmpty()) {
            boosterDistribution.flatMap { (code, packs) -> List(packs) { code } }
        } else {
            emptyList()
        }
        return List(count) { index ->
            val sequenceIndex =
                if (format == TournamentFormat.DRAFT || format == TournamentFormat.COMMANDER_DRAFT) {
                    round - 1
                } else {
                    index
                }
            val setCode = sequence.getOrNull(sequenceIndex)
            if (setCode != null) {
                packGenerator.generateBooster(setCode, strategy, bannedCardNames)
            } else {
                packGenerator.generateBooster(
                    setCodes,
                    strategy,
                    chaos = chaosBoosters,
                    bannedCardNames = bannedCardNames,
                )
            }
        }
    }

    /** Lobby-scoped view that opts selected catalogued sets into their non-booster extras. */
    private fun setPackGenerator(): BoosterGenerator {
        if (includedSetProducts.isEmpty() || isCube) return boosterGenerator
        val expanded = setCodes.mapNotNull { code ->
            val config = boosterGenerator.getSetConfig(code) ?: return@mapNotNull null
            val selectedProducts = includedSetProducts[code].orEmpty()
            val extras = selectedProducts.flatMap { config.extraCardsByProduct[it].orEmpty() }
            code to config.copy(cards = (config.cards + extras).distinctBy { it.name })
        }.toMap()
        return boosterGenerator.withSets(expanded)
    }

    /**
     * **The** answer to "does this lobby's game run Commander rules?" — one property, one field.
     *
     * Before the Rules axis existed the same disjunction (`PREMADE_DECKS` with a commander-shaped
     * `deckFormat`, or a Commander pack format) was written out at four call sites plus three more
     * spellings elsewhere, and the copies could not see each other: the client's Table gate asked
     * only about the pack format, so premade Commander in a pod was blocked by a rule that could not
     * even observe it. Everything now reads this.
     */
    val usesCommanderRules: Boolean get() = rules.usesCommanders

    /**
     * Whether this lobby's packs include Commander Masters boosters, which give every commander of
     * one or fewer colours the partner ability for deck building (CR 903.13f). A cube is its own
     * card list, not that set's boosters, and a brought deck comes from no packs at all.
     */
    val monoColoredPartners: Boolean
        get() = usesCommanderRules && !isCube && format != TournamentFormat.PREMADE_DECKS &&
            setCodes.any { it in CommanderEligibility.MONO_COLORED_PARTNER_SETS && boosterDistribution[it] != 0 }

    /** Both brackets and pods use the same deck shape and casual mulligan rule. */
    fun commanderGameFormat(): Format.Commander {
        val base = if (format == TournamentFormat.PREMADE_DECKS) {
            Format.Commander()
        } else {
            effectiveCommanderPreset.toFormat().copy(deckSize = deckSizeMin)
        }
        return base.copy(freeMulligans = freeMulligans.takeUnless { ranked })
    }

    /**
     * Which opponents creatures may attack in a Free-for-All game (CR 802 / 803; CR 806.2b requires
     * exactly one). Only meaningful when [gameMode] is FREE_FOR_ALL — ignored by the tournament
     * bracket (whose matches are always two-player). The host's pick wins; otherwise a Commander pod
     * attacks any opponent, the way Commander is played, and any other pod attacks left — one
     * neighbour keeps a big table from ganging up on whoever is ahead. The default follows the Rules
     * axis, so switching to Commander moves an untouched lobby with it.
     *
     * A team game (2HG / Team vs. Team) always attacks any opponent: teammates sit next to each
     * other, so under attack left/right a player's only "neighbour" can be their own teammate and
     * they could attack no one. The lobby doesn't offer the choice there either.
     */
    var attackMode: com.wingedsheep.sdk.core.AttackMode
        get() = if (isTeamGame) com.wingedsheep.sdk.core.AttackMode.MULTIPLE
            else chosenAttackMode
            ?: if (usesCommanderRules) com.wingedsheep.sdk.core.AttackMode.MULTIPLE
            else com.wingedsheep.sdk.core.AttackMode.LEFT
        set(value) { chosenAttackMode = value }

    /**
     * Why this lobby's Rules and Table contradict each other, or null. See
     * [commanderRulesTableConflict] — the reason lives there, once.
     */
    val rulesTableConflict: String? get() = commanderRulesTableConflict(rules, isTwoHeadedGiant)

    /** Whether this lobby may be ranked at all: only a TOURNAMENT-mode bracket has 1v1 matches. */
    val rankedEligible: Boolean get() = gameMode == LobbyGameMode.TOURNAMENT

    /**
     * True for a single-pod multiplayer game — Free-for-All *or* Two-Headed Giant. Both seat every
     * lobby player in one [com.wingedsheep.gameserver.session.GameSession] and share the same pod
     * lifecycle (game start, play-again, standings, reconnection, leave-conceding), so the routing
     * branches keyed on this flag cover both. Use [isTwoHeadedGiant] for the team-specific bits.
     */
    val isFreeForAll: Boolean
        get() = gameMode == LobbyGameMode.FREE_FOR_ALL ||
            gameMode == LobbyGameMode.TWO_HEADED_GIANT ||
            gameMode == LobbyGameMode.TEAM_VS_TEAM

    /** True only for a Two-Headed Giant pod (CR 810): four seats, two teams, shared life/turns/combat. */
    val isTwoHeadedGiant: Boolean get() = gameMode == LobbyGameMode.TWO_HEADED_GIANT

    /** True only for a Team vs. Team pod (CR 808): an even count ≥ 4 in two equal teams, no sharing. */
    val isTeamVsTeam: Boolean get() = gameMode == LobbyGameMode.TEAM_VS_TEAM

    /**
     * True for any team pod (2HG or Team vs. Team): seats are split into teams and team assignment
     * (the [randomTeams] / [teamAssignments] controls) applies. Free-for-All is not a team game.
     */
    val isTeamGame: Boolean get() = isTwoHeadedGiant || isTeamVsTeam

    /**
     * The Commander life/damage preset this lobby's games actually run at.
     *
     * Keyed on the *table*, not the seat count, so it is stable across a pod's play-again games even
     * if someone leaves: a bracket plays 1v1 matches and honours the host's Brawl-vs-Commander
     * choice, while every single-pod table plays [com.wingedsheep.sdk.core.CommanderPreset.POD] —
     * paper Commander's 40 life. The 25/30 tunings exist to stop a 1v1 limited game dragging, and
     * applying them to a pod was the bug: a Commander Draft pod would start at 25 life while the
     * damage it has to survive is spread over three opponents instead of one.
     *
     * Read this rather than [commanderPreset] wherever a `Format.Commander` is being built.
     */
    val effectiveCommanderPreset: com.wingedsheep.sdk.core.CommanderPreset
        get() = if (gameMode == LobbyGameMode.TOURNAMENT) {
            commanderPreset
        } else {
            com.wingedsheep.sdk.core.CommanderPreset.POD
        }

    // =========================================================================
    // Free-for-All mode state (unused in TOURNAMENT mode)
    // =========================================================================

    /** Session id of the FFA game currently in progress, or null between games. */
    @Volatile
    var ffaGameSessionId: String? = null

    /** Completed FFA games in this lobby (drives the "Game N" label in the play-again loop). */
    @Volatile
    var ffaGamesPlayed: Int = 0

    /** Final standings of the most recent FFA game (placement order), for late joiners/reconnects. */
    @Volatile
    var ffaLastStandings: List<ServerMessage.FfaStandingInfo>? = null

    /**
     * Update the sets for this lobby. Can only be changed while waiting for players.
     * Returns true if all sets were valid and changed, false otherwise.
     * Recalculates the default booster distribution for the new set selection.
     * Note: Empty list is NOT allowed via this method - handled by LobbyHandler.
     */
    fun updateSets(newSetCodes: List<String>): Boolean {
        if (state != LobbyState.WAITING_FOR_PLAYERS) return false
        if (isCube) return false
        if (newSetCodes.isEmpty()) return false

        // Validate concrete codes; random placeholders are validated only when resolved at start.
        val names = newSetCodes.map { code ->
            if (isRandomSetCode(code)) RANDOM_SET_NAME
            else (boosterGenerator.getSetConfig(code) ?: return false).setName
        }

        setCodes = newSetCodes
        setNames = names
        boosterDistribution = calculateDefaultDistribution(setCodes, boosterCount)
        return true
    }

    /**
     * Reveal any deferred [RANDOM_SET_CODE] placeholders in [setCodes] by rolling a concrete set
     * for each. Picks fully-implemented, non-extension sets that aren't already in the selection
     * (and distinct from each other), then recomputes [setNames] and remaps [boosterDistribution]
     * keys so any host-tuned per-set booster counts survive the reveal. No-op when there are no
     * placeholders. Called once at tournament start (see LobbyHandler.handleStartTournamentLobby).
     */
    fun resolveRandomSets() {
        if (setCodes.none { isRandomSetCode(it) }) return

        val used = setCodes.filterNot { isRandomSetCode(it) }.toMutableSet()
        val pool = boosterGenerator.availableSets.values
            .filter { it.fullyImplemented && !it.extensionSet }
            .map { it.setCode }

        val placeholderToConcrete = HashMap<String, String>()
        val resolved = setCodes.map { code ->
            if (!isRandomSetCode(code)) return@map code
            // Prefer an unused set; fall back to the whole pool only if it's exhausted.
            val pick = pool.filterNot { it in used }.ifEmpty { pool }.randomOrNull() ?: return@map code
            used.add(pick)
            placeholderToConcrete[code] = pick
            pick
        }

        setCodes = resolved
        setNames = resolved.map { boosterGenerator.getSetConfig(it)?.setName ?: it }
        boosterDistribution = boosterDistribution.mapKeys { (key, _) -> placeholderToConcrete[key] ?: key }
    }

    /**
     * Recalculate the booster distribution after boosterCount changes.
     */
    fun recalculateDistribution() {
        boosterDistribution = if (isCube) emptyMap() else calculateDefaultDistribution(setCodes, boosterCount)
    }

    /** Players indexed by player ID */
    val players = ConcurrentHashMap<EntityId, LobbyPlayerState>()

    /**
     * Manual team assignment for a team game (2HG / Team vs. Team): playerId -> team index (0 or 1).
     * Only consulted when [randomTeams] is false. Keyed by player id (not seat) so it survives
     * reordering, reconnects, and a player leaving/rejoining. Players missing here are balanced into
     * the open team at game start (see [EvenTeams.partition]).
     */
    @Volatile
    var teamAssignments: Map<EntityId, Int> = emptyMap()
        private set

    /** Replace the manual team assignment, keeping only current players and valid team indices. */
    fun setTeamAssignments(assignments: Map<EntityId, Int>) {
        teamAssignments = assignments.filter { (id, team) ->
            id in players.keys && team in 0 until EvenTeams.DEFAULT_TEAM_COUNT
        }
    }

    /** Tournament-level spectators (non-participants watching standings/matches) */
    val spectators = ConcurrentHashMap<EntityId, PlayerIdentity>()

    /** The host player ID (first player to create the lobby) */
    @Volatile
    var hostPlayerId: EntityId? = null
        private set

    @Volatile
    var state: LobbyState = LobbyState.WAITING_FOR_PLAYERS
        private set

    /** Timestamp (epoch millis) when the tournament was marked complete, or null if still active. */
    @Volatile
    var completedAt: Long? = null
        private set

    /**
     * Since when no human seat has been connected, or null while one is. Kept by
     * [com.wingedsheep.gameserver.session.ZombieSessionSweeper] and read by
     * [com.wingedsheep.gameserver.session.AbandonedLobbyPolicy]; not persisted — a restart restarts
     * the clock.
     */
    @Volatile
    var unattendedSince: java.time.Instant? = null

    /**
     * Basic lands available for deck building: the set's standard art, one printing per type. Shown
     * to the player while building and stamped onto the submitted deck, so both agree.
     */
    val basicLands: Map<String, CardDefinition>
        get() = if (setCodes.isEmpty()) emptyMap()
        else (cubeBoosterGenerator ?: boosterGenerator).getBasicLands(setCodes)

    /** Players who are ready for the next round */
    private val playersReadyForNextRound = mutableSetOf<EntityId>()

    /** Epoch counter incremented when ready state is cleared (prevents stale ready requests) */
    @Volatile
    var readyEpoch: Long = 0
        private set

    // =========================================================================
    // Draft-specific State
    // =========================================================================

    /** Current pack number (1, 2, or 3) */
    @Volatile
    var currentPackNumber: Int = 0
        private set

    /** Current pick number within the pack (1-based). In async mode, this is the minimum across all players. */
    @Volatile
    var currentPickNumber: Int = 0
        private set

    /** Player order for pack passing (circular) */
    private var playerOrder: List<EntityId> = emptyList()
    internal var draftTable: ConspiracyDraft? = null
    // Whispergear Sneak fixes the contents of the unopened booster it inspects.
    internal val unopened = mutableMapOf<String, List<CardDefinition>>()
    internal fun unopenedPack(id: EntityId, round: Int) =
        unopened.getOrPut("$round/${id.value}") { packsFor(1, round).single() }
    internal fun canAddBooster(): Boolean {
        val dealer = cubeDealer ?: return true
        val future = players.size * (boosterCount - currentPackNumber) - unopened.size
        return dealer.remainingCards().size >= (future + 1) * requireNotNull(cube).packSize
    }
    internal fun extraBooster() = packsFor(1).single()

    // A random Spire Phantasm pick must never reveal its booster via the list of guesses.
    internal fun draftCardNames() = (cube?.cards ?: setCodes.flatMap {
        boosterGenerator.getSetConfig(it)?.cards.orEmpty()
    }).map { it.name }.distinct().sorted()

    /** Lock for synchronizing draft pick operations (async pack passing). */
    val draftLock = Any()

    /** Timer job for pick timeout (used by Winston/Grid draft) */
    @Volatile
    var pickTimerJob: Job? = null

    /** Seconds remaining on current pick timer (used by Winston/Grid draft) */
    @Volatile
    var pickTimeRemaining: Int = 0

    /**
     * Whether this draft runs a pick timer at all. A [pickTimeSeconds] of `0` means "no time
     * limit": no timer job is started and no auto-pick ever fires, so players take as long as
     * they like. Wire messages carry `null` rather than a second count in that case, so the
     * client can't read an unlimited pick as "0 seconds left".
     */
    val hasPickTimer: Boolean
        get() = pickTimeSeconds > 0

    /** Per-player timer jobs for booster draft (async pack passing). */
    val playerTimerJobs: ConcurrentHashMap<EntityId, Job> = ConcurrentHashMap()

    /** Per-player seconds remaining for booster draft. */
    val playerTimeRemaining: ConcurrentHashMap<EntityId, Int> = ConcurrentHashMap()

    /** What is left of each pick that waits for another seat to answer a draft card. */
    val pausedPickTime: ConcurrentHashMap<EntityId, Int> = ConcurrentHashMap()

    /** The seat whose running timer is for answering a draft card rather than for a pick. */
    @Volatile
    var timedChooser: EntityId? = null

    /** Cancel all per-player draft timers. */
    fun cancelAllPlayerTimers() {
        playerTimerJobs.values.forEach { it.cancel() }
        playerTimerJobs.clear()
        playerTimeRemaining.clear()
        pausedPickTime.clear()
        timedChooser = null
    }

    // =========================================================================
    // Winston Draft-specific State
    // =========================================================================

    /** Lock for synchronizing Winston Draft operations (timer vs. player actions) */
    val winstonLock = Any()

    /** The shared face-down main deck for Winston Draft */
    val winstonMainDeck: MutableList<CardDefinition> = mutableListOf()

    /** Three face-down piles for Winston Draft */
    val winstonPiles: Array<MutableList<CardDefinition>> = arrayOf(mutableListOf(), mutableListOf(), mutableListOf())

    /** Index of the active player in playerOrder (0 or 1) */
    @Volatile
    var winstonActivePlayerIndex: Int = 0

    /** Which pile (0-2) the active player is currently examining */
    @Volatile
    var winstonCurrentPileIndex: Int = 0

    /** Card names each player has seen (examined in piles but possibly skipped). playerId -> set of card names */
    val winstonSeenCards: MutableMap<EntityId, MutableSet<String>> = mutableMapOf()

    // =========================================================================
    // Grid Draft-specific State
    // =========================================================================

    /** Grid draft groups. 2-3 players: 1 group. 4 players: 2 parallel groups. */
    var gridGroups: List<GridGroup> = emptyList()
        private set

    // Convenience accessors for backward compatibility (single-group case and multi-group)

    /** Shared card pool for the first grid group (backward compat) */
    val gridMainDeck: MutableList<CardDefinition> get() = gridGroups.firstOrNull()?.mainDeck ?: mutableListOf()

    /** 3x3 grid for the first group (backward compat) */
    val gridCards: Array<CardDefinition?> get() = gridGroups.firstOrNull()?.gridCards ?: arrayOfNulls(9)

    /** Active player index in the first group */
    val gridActivePlayerIndex: Int get() = gridGroups.firstOrNull()?.activePlayerIndex ?: 0

    /** Player order for the first group */
    val gridPlayerOrder: List<EntityId> get() = gridGroups.firstOrNull()?.playerOrder ?: emptyList()

    /** Picks this grid in the first group */
    val gridPicksThisGrid: Int get() = gridGroups.firstOrNull()?.picksThisGrid ?: 0

    /** Grid number in the first group */
    val gridNumber: Int get() = gridGroups.firstOrNull()?.gridNumber ?: 0

    val isFull: Boolean get() = players.size >= maxPlayers
    val playerCount: Int get() = players.size

    /**
     * Get the current pack pass direction based on pack number.
     */
    fun getPassDirection(): PassDirection {
        return when (currentPackNumber) {
            1, 3 -> PassDirection.LEFT
            2 -> PassDirection.RIGHT
            else -> PassDirection.LEFT
        }
    }

    /**
     * Get the next player in the pack-passing ring based on current pass direction.
     */
    fun getNextPlayerInPassDirection(playerId: EntityId): EntityId {
        val index = playerOrder.indexOf(playerId)
        if (index == -1) return playerId
        val direction = getPassDirection()
        val nextIndex = when (direction) {
            PassDirection.LEFT -> (index + 1) % playerOrder.size
            PassDirection.RIGHT -> (index - 1 + playerOrder.size) % playerOrder.size
        }
        return playerOrder[nextIndex]
    }

    /**
     * Get pack counts per player (playerName → total packs held including current + queue).
     */
    fun getPlayerPackCounts(): Map<String, Int> {
        return players.values.associate { it.identity.playerName to it.totalPackCount }
    }

    /**
     * Add a player to the lobby. First player becomes host.
     */
    fun addPlayer(identity: PlayerIdentity): EntityId {
        require(state == LobbyState.WAITING_FOR_PLAYERS) { "Lobby not accepting players" }
        require(!isFull) { "Lobby is full" }

        val playerId = identity.playerId
        players[playerId] = LobbyPlayerState(identity = identity)
        identity.currentLobbyId = lobbyId

        // A human joining a lobby whose host seat fell to an AI takes it back: an AI never
        // starts or configures a lobby, so leaving it as host strands everyone waiting.
        if (hostPlayerId == null || (!identity.isAi && !hostIsHuman)) {
            hostPlayerId = playerId
        }

        return playerId
    }

    /** True while at least one seat belongs to a human player. */
    val hasHumanPlayers: Boolean get() = players.any { (id, player) -> !player.identity.isAi && !hasLeftDraft(id) }

    /** The player quit, but their seat stays in the pack order until the draft ends. */
    private fun hasLeftDraft(playerId: EntityId) = draftTable?.hasLeft(playerId) == true

    /** True for a draft seat nobody is sitting at. Its last player may be somewhere else by now. */
    fun isSeatVacant(playerId: EntityId): Boolean = draftTable?.isAway(playerId) == true

    private val hostIsHuman: Boolean
        get() = hostPlayerId?.let { players[it] }?.identity?.isAi == false

    /**
     * Pick a new host after the current one left: a human when one remains, else any seat (an
     * AI-only tournament still needs a host id to drive it). [players] is a hash map, so "first"
     * is arbitrary — the human preference is what keeps the lobby startable.
     */
    private fun reassignHost() {
        hostPlayerId = players.entries.firstOrNull { !it.value.identity.isAi && !hasLeftDraft(it.key) }?.key
            ?: players.keys.firstOrNull()
    }

    /**
     * Hand the host seat to a human if an AI holds it while humans are seated — repairs lobbies
     * that reached that state before host transfer preferred humans. Returns true if it changed.
     */
    fun repairHost(): Boolean {
        if (hostIsHuman || !hasHumanPlayers) return false
        reassignHost()
        return true
    }

    /**
     * A lobby still gathering players that no human sits in any more. Nobody can start it, so
     * it should be closed rather than left advertising open seats behind an AI "host".
     */
    val isAbandonedByHumans: Boolean
        get() = state == LobbyState.WAITING_FOR_PLAYERS && !hasHumanPlayers

    /**
     * Release every seat's lobby pointer ahead of closing the lobby. Returns the AI identities,
     * which exist only for this lobby and should be unregistered by the caller.
     */
    fun vacateSeats(): List<PlayerIdentity> = players.values.map { it.identity }.onEach {
        if (it.currentLobbyId == lobbyId) it.currentLobbyId = null
    }.filter { it.isAi }

    /**
     * Remove a player from the lobby (for disconnection).
     * During a tournament, the player state is kept so they can rejoin later.
     */
    fun removePlayer(playerId: EntityId) {
        val playerState = players[playerId] ?: return
        playerState.identity.currentLobbyId = null

        // Only fully remove player during WAITING_FOR_PLAYERS state
        // During tournament phases, keep the state so they can rejoin
        if (state == LobbyState.WAITING_FOR_PLAYERS) {
            players.remove(playerId)
            // Transfer host if the host left
            if (hostPlayerId == playerId) reassignHost()
        }
        // During tournament, the player state remains in `players` but their identity
        // is disconnected - they can rejoin using the lobby code
    }

    /**
     * Forcefully remove a player from the lobby (for explicit "Leave Tournament" action).
     * This permanently removes the player and they cannot rejoin.
     */
    fun forceRemovePlayer(playerId: EntityId) {
        val playerState = players.remove(playerId) ?: return
        playerState.identity.currentLobbyId = null

        // Transfer host if the host left
        if (hostPlayerId == playerId) reassignHost()
    }

    /**
     * Give up a seat at a draft table. The packs and the face-up cards there still matter to the
     * other players, so the seat stays and plays itself. A [permanent] leaver's seat goes when the
     * draft ends, anyone else can come back to it. Returns null when there is no such seat to keep.
     *
     * MUST be called inside synchronized([draftLock]).
     */
    internal fun vacateDraftSeat(playerId: EntityId, permanent: Boolean): PickResult.Success? {
        val table = draftTable ?: return null
        if (state != LobbyState.DRAFTING) return null
        val identity = players[playerId]?.identity ?: return null
        if (identity.currentLobbyId == lobbyId) identity.currentLobbyId = null
        val result = table.vacate(this, playerId, permanent)
        if (permanent && hostPlayerId == playerId) reassignHost()
        return result
    }

    internal fun returnToDraftSeat(playerId: EntityId) = synchronized(draftLock) { draftTable?.rejoin(playerId) }

    /**
     * Check if a player was in this tournament (can rejoin).
     */
    fun wasPlayerInTournament(playerId: EntityId): Boolean {
        return players.containsKey(playerId) && !hasLeftDraft(playerId)
    }

    /**
     * Rejoin a player who was previously in this tournament.
     * Updates their identity to the new one while preserving their card pool and deck.
     */
    fun rejoinPlayer(identity: PlayerIdentity): Boolean = synchronized(draftLock) {
        if (hasLeftDraft(identity.playerId)) return false
        val existingState = players[identity.playerId] ?: return false
        draftTable?.rejoin(identity.playerId)

        // Update the player state with new identity but keep card pool and deck
        players[identity.playerId] = existingState.copy(
            identity = identity
        )
        identity.currentLobbyId = lobbyId
        return true
    }

    /**
     * Check if a player is the host.
     */
    fun isHost(playerId: EntityId): Boolean = hostPlayerId == playerId

    /**
     * Generate sealed pools for all players and transition to DECK_BUILDING.
     * Only the host can trigger this. Valid for SEALED and COMMANDER_SEALED formats.
     */
    /** Automatic only for a single Jumpstart set using ordinary limited rules. */
    val jumpstartEligible: Boolean get() = !isCube && setCodes.size == 1 && setCodes.single() in com.wingedsheep.gameserver.jumpstart.JumpstartPacks.SUPPORTED_SETS &&
        !usesCommanderRules && format in setOf(TournamentFormat.SEALED, TournamentFormat.DRAFT)
    val isJumpstart: Boolean get() = jumpstartEligible && useJumpstart
    // Settings can switch sets before starting; cache by set rather than freezing the first choice.
    private val jumpstartPackCatalogs = mutableMapOf<String, com.wingedsheep.gameserver.jumpstart.JumpstartPacks>()
    private val jumpstartPacks get() = jumpstartPackCatalogs.getOrPut(setCodes.single()) {
        com.wingedsheep.gameserver.jumpstart.JumpstartPacks(boosterGenerator, setCodes.single())
    }

    private fun jumpstartOffer(packId: String): ServerMessage.JumpstartOffer? =
        jumpstartPacks.packs.find { it.id == packId }?.let { pack ->
            ServerMessage.JumpstartOffer(pack.id, pack.theme, pack.cards.map {
                com.wingedsheep.gameserver.handler.ConnectionHandler.cardToSealedCardInfo(it)
            })
        }

    fun jumpstartStartError(): String? = if (isJumpstart &&
        jumpstartPacks.available(bannedCardNames).map { it.theme }.distinct().size < 3
    ) "Jumpstart needs at least three complete themes after card bans. Remove bans or choose traditional draft/sealed."
    else null

    fun startJumpstart(playerId: EntityId): Boolean {
        if (!isJumpstart || !isHost(playerId) || state != LobbyState.WAITING_FOR_PLAYERS || players.size < 2) return false
        if (jumpstartStartError() != null) return false
        players.replaceAll { _, player ->
            val (first, second) = jumpstartPacks.offerPair(bannedCardNames)
            player.copy(jumpstartOffers = first, jumpstartSecondOffers = second)
        }
        state = LobbyState.DECK_BUILDING
        return true
    }

    /**
     * Choose both halves of the deck at once: [firstPackId] from the first offers, [secondPackId]
     * from the second. Allowed once, so a retransmit can't pick a different pair.
     */
    fun pickJumpstart(playerId: EntityId, firstPackId: String, secondPackId: String): Boolean {
        if (!isJumpstart || state != LobbyState.DECK_BUILDING) return false
        val player = players[playerId] ?: return false
        if (player.hasSubmittedDeck || player.jumpstartSelections.isNotEmpty() ||
            firstPackId !in player.jumpstartOffers || secondPackId !in player.jumpstartSecondOffers) return false
        val first = jumpstartPacks.packs.find { it.id == firstPackId } ?: return false
        val second = jumpstartPacks.packs.find { it.id == secondPackId } ?: return false
        players[playerId] = player.copy(
            cardPool = first.cards + second.cards,
            jumpstartSelections = listOf(firstPackId, secondPackId),
        )
        return true
    }

    /**
     * A lobby persisted while offers were rolled one pick at a time may have no second offers, or
     * a first pack already taken. Return such a player to an untouched choice of both.
     */
    fun upgradeLegacyJumpstartPicks(legacyFirstOffers: Map<EntityId, List<String>>) {
        if (!isJumpstart || state != LobbyState.DECK_BUILDING) return
        players.replaceAll { id, player ->
            when {
                player.hasSubmittedDeck || player.jumpstartSecondOffers.isNotEmpty() -> player
                player.jumpstartSelections.size == 1 -> player.copy(
                    cardPool = emptyList(),
                    jumpstartSelections = emptyList(),
                    jumpstartOffers = legacyFirstOffers[id].orEmpty().ifEmpty { jumpstartPacks.offer(bannedCardNames) },
                    jumpstartSecondOffers = player.jumpstartOffers,
                )
                else -> player.copy(jumpstartSecondOffers = jumpstartPacks.offer(bannedCardNames))
            }
        }
    }

    fun startDeckBuilding(requestingPlayerId: EntityId): Boolean {
        if (!isHost(requestingPlayerId)) return false
        if (state != LobbyState.WAITING_FOR_PLAYERS) return false
        if (players.size < 2) return false
        if (format != TournamentFormat.SEALED && format != TournamentFormat.COMMANDER_SEALED) return false
        if (!prepareCubeDealer()) return false

        if (isCubePoolPlay) {
            // Every player builds from the same, whole cube. Nothing is consumed, so the pools are
            // identical and no player's choices constrain another's.
            val wholeCube = cubeCardsAfterBans()
            players.forEach { (playerId, playerState) ->
                players[playerId] = playerState.copy(cardPool = wholeCube)
            }
            state = LobbyState.DECK_BUILDING
            return true
        }

        if (isCube) {
            players.forEach { (playerId, playerState) ->
                players[playerId] = playerState.copy(cardPool = packsFor(boosterCount).flatten())
            }
            state = LobbyState.DECK_BUILDING
            return true
        }

        val strategy = strategyOverrideForFormat()

        // Generate unique pools for each player
        // Use explicit distribution if set, otherwise fall back to even distribution
        val effectiveDistribution = if (boosterDistribution.isNotEmpty()) boosterDistribution else null

        if (effectiveDistribution != null) {
            players.forEach { (playerId, playerState) ->
                val pool = setPackGenerator().generateSealedPool(effectiveDistribution, strategy, chaos = chaosBoosters, bannedCardNames = bannedCardNames)
                players[playerId] = playerState.copy(cardPool = pool)
            }
        } else {
            // Generate a shared distribution seed so all players get the same
            // set distribution (e.g., all get 3 Portal + 2 Onslaught boosters)
            val distributionSeed = System.currentTimeMillis()
            players.forEach { (playerId, playerState) ->
                val pool = setPackGenerator().generateSealedPool(
                    setCodes,
                    boosterCount,
                    distributionSeed,
                    strategy,
                    chaos = chaosBoosters,
                    bannedCardNames = bannedCardNames,
                )
                players[playerId] = playerState.copy(cardPool = pool)
            }
        }

        state = LobbyState.DECK_BUILDING
        return true
    }

    /**
     * Returns the booster strategy this lobby's format should use, or null to fall back to each
     * set's configured strategy. Currently only Commander Draft / Sealed override; everything
     * else uses the set's default.
     */
    private fun strategyOverrideForFormat(): BoosterStrategy? =
        if (format.usesCommanderDraftBooster) CommanderDraftBooster() else null

    /**
     * Start the draft phase. Only the host can trigger this.
     * Generates initial packs and distributes them to players.
     */
    fun startDraft(requestingPlayerId: EntityId): Boolean {
        if (!isHost(requestingPlayerId)) return false
        if (state != LobbyState.WAITING_FOR_PLAYERS) return false
        if (players.size < 2) return false
        if (format != TournamentFormat.DRAFT && format != TournamentFormat.COMMANDER_DRAFT) return false
        if (!prepareCubeDealer()) return false

        // Set up player order (for pack passing)
        playerOrder = players.keys.toList().shuffled()

        // Initialize draft state
        currentPackNumber = 1
        currentPickNumber = 1

        // A draft with draft-matters cards keeps the decisions attached to seats and packs.
        if ((setCodes + boosterDistribution.keys).any { it == "CNS" || it == "CN2" } ||
            cube?.cards?.any { it.script.draftAbility != null } == true
        ) draftTable = ConspiracyDraft()
        distributeNewPacks()

        state = LobbyState.DRAFTING
        return true
    }

    /**
     * Generate new packs for all players (called at start of each pack).
     * Uses boosterDistribution to determine which set each pack round comes from.
     * E.g., with {ONS: 1, LGN: 1, SCG: 1}, pack 1 = ONS, pack 2 = LGN, pack 3 = SCG.
     */
    private fun distributeNewPacks() {
        dealPacks()
        draftTable?.startRound(this)
    }

    internal fun closeDraftRound() {
        if (currentPackNumber < boosterCount) {
            currentPackNumber++
            currentPickNumber = 1
            distributeNewPacks()
        } else finishDraft()
    }

    private fun dealPacks() {
        if (isCube && draftTable == null) {
            players.values.zip(packsFor(players.size)).forEach { (playerState, newPack) ->
                playerState.currentPack = newPack
                playerState.packQueue.clear()
                playerState.poolSizeAtRoundStart = playerState.cardPool.size
            }
            return
        }

        players.forEach { (_, playerState) ->
            val newPack = unopened.remove("$currentPackNumber/${playerState.identity.playerId.value}")
                ?: packsFor(1).single()
            playerState.currentPack = newPack
            playerState.packQueue.clear()
            playerState.poolSizeAtRoundStart = playerState.cardPool.size
        }
    }

    /**
     * Make a pick during draft. Supports picking multiple cards (Pick 2 mode).
     * In async mode, the remaining cards are immediately passed to the next player
     * (or queued if they already have a pack). The picker dequeues their next pack.
     */
    fun makePick(
        playerId: EntityId, cardNames: List<String>, action: Int? = null, revision: Int? = null,
    ): PickResult {
        if (state != LobbyState.DRAFTING) {
            return PickResult.Error("Not in drafting phase")
        }

        val playerState = players[playerId]
            ?: return PickResult.Error("Player not in lobby")

        draftTable?.let { return it.submit(this, playerId, cardNames, action, revision) }
        val currentPack = playerState.currentPack
            ?: return PickResult.Error("No pack available")

        // Validate we have the right number of picks
        val requiredPicks = minOf(picksPerRound, currentPack.size)
        if (cardNames.size != requiredPicks) {
            return PickResult.Error("Must pick exactly $requiredPicks card(s), got ${cardNames.size}")
        }

        // Validate all cards are in the pack (use identity-based tracking to handle duplicate names)
        val pickedCards = mutableListOf<CardDefinition>()
        val remainingPack = currentPack.toMutableList()
        for (cardName in cardNames) {
            val cardIndex = remainingPack.indexOfFirst { it.name == cardName }
            if (cardIndex == -1) {
                return PickResult.Error("Card not in pack: $cardName")
            }
            pickedCards.add(remainingPack.removeAt(cardIndex))
        }

        // Pick the cards and update pool
        val newPool = playerState.cardPool + pickedCards
        players[playerId] = playerState.copy(cardPool = newPool, currentPack = null)
        val updatedPlayerState = players[playerId]!!

        // Pass remaining cards to the next player in the ring
        var passedToPlayerId: EntityId? = null
        var recipientGotNewPack = false

        if (remainingPack.isNotEmpty()) {
            val nextPlayerId = getNextPlayerInPassDirection(playerId)
            val nextPlayerState = players[nextPlayerId]
            if (nextPlayerState != null) {
                passedToPlayerId = nextPlayerId
                if (nextPlayerState.currentPack == null) {
                    // Next player is idle — give them the pack directly
                    nextPlayerState.currentPack = remainingPack.toList()
                    recipientGotNewPack = true
                } else {
                    // Next player is busy — queue it
                    nextPlayerState.packQueue.add(remainingPack.toList())
                }
            }
        }

        // Dequeue next pack for the picker if available
        val pickerGotNewPack = if (updatedPlayerState.packQueue.isNotEmpty()) {
            updatedPlayerState.currentPack = updatedPlayerState.packQueue.removeAt(0)
            true
        } else {
            false
        }

        // Check if all packs in this round are exhausted
        var newPackRound = false
        var draftComplete = false
        val allPacksExhausted = players.values.all { it.currentPack == null && it.packQueue.isEmpty() }

        if (allPacksExhausted) {
            newPackRound = currentPackNumber < boosterCount
            draftComplete = !newPackRound
            closeDraftRound()
        }

        return PickResult.Success(
            pickedCards = pickedCards,
            totalPicked = newPool.size,
            passedToPlayerId = passedToPlayerId,
            recipientGotNewPack = recipientGotNewPack,
            pickerGotNewPack = pickerGotNewPack,
            playerPackCounts = getPlayerPackCounts(),
            newPackRound = newPackRound,
            draftComplete = draftComplete
        )
    }

    /**
     * Finish the draft and transition to deck building.
     */
    private fun finishDraft() {
        // Clear pack state
        players.forEach { (_, state) ->
            state.currentPack = null
            state.packQueue.clear()
        }
        players.keys.removeAll { hasLeftDraft(it) }

        state = LobbyState.DECK_BUILDING
    }

    /**
     * Auto-pick the first card(s) in a player's pack (used for timeout).
     * Picks up to picksPerRound cards.
     */
    fun autoPickFirstCards(playerId: EntityId): PickResult {
        val playerState = players[playerId]
            ?: return PickResult.Error("Player not found")

        draftTable?.let { return it.submit(this, playerId, emptyList(), null, null, timeout = true) }
        val pack = playerState.currentPack
            ?: return PickResult.Error("No pack available")

        val cardsToPick = pack.take(minOf(picksPerRound, pack.size)).map { it.name }
        if (cardsToPick.isEmpty()) {
            return PickResult.Error("No cards available to pick")
        }

        return makePick(playerId, cardsToPick)
    }

    /**
     * Get the list of player IDs who currently have a pack to pick from.
     */
    fun getPlayersWithPacks(): List<EntityId> {
        return players.filterValues { it.currentPack != null }.keys.toList()
    }

    // =========================================================================
    // Winston Draft Methods
    // =========================================================================

    /**
     * Start Winston Draft. Shuffles 6 boosters into a single pile,
     * creates 3 face-down piles of 1 card each.
     */
    fun startWinstonDraft(requestingPlayerId: EntityId): Boolean {
        if (!isHost(requestingPlayerId)) return false
        if (state != LobbyState.WAITING_FOR_PLAYERS) return false
        if (players.size != 2) return false
        if (format != TournamentFormat.WINSTON_DRAFT) return false
        if (!prepareCubeDealer()) return false

        // Set up player order (randomize who goes first)
        playerOrder = players.keys.toList().shuffled()

        // Generate boosters and shuffle into main deck
        val allCards = packsFor(boosterCount).flatten().toMutableList()
        allCards.shuffle()

        winstonMainDeck.clear()
        winstonMainDeck.addAll(allCards)

        // Deal 1 card to each of 3 piles
        for (i in 0 until 3) {
            winstonPiles[i].clear()
            if (winstonMainDeck.isNotEmpty()) {
                winstonPiles[i].add(winstonMainDeck.removeFirst())
            }
        }

        winstonActivePlayerIndex = 0
        winstonCurrentPileIndex = 0

        state = LobbyState.DRAFTING
        return true
    }

    // =========================================================================
    // Grid Draft Methods
    // =========================================================================

    /**
     * Start the grid draft phase. Only the host can trigger this.
     * Generates a shared pool and deals the first grid.
     * - 2-3 players: 1 group with all players
     * - 4 players: 2 parallel groups, each with 2 randomly-paired players
     */
    fun startGridDraft(requestingPlayerId: EntityId): Boolean {
        if (!isHost(requestingPlayerId)) return false
        if (state != LobbyState.WAITING_FOR_PLAYERS) return false
        if (players.size < 2 || players.size > 4) return false
        if (format != TournamentFormat.GRID_DRAFT) return false
        if (!prepareCubeDealer()) return false

        val allPlayers = players.keys.toList().shuffled()

        if (players.size == 4) {
            // 4 players: 2 parallel groups, each with its own boosters
            // (ensures balanced rarity distribution per group)
            val boostersPerGroup = boosterCount / 2
            fun generateGroupPool(count: Int): MutableList<CardDefinition> {
                val pool = packsFor(count).flatten().toMutableList()
                pool.shuffle()
                return pool
            }
            gridGroups = listOf(
                GridGroup(mainDeck = generateGroupPool(boostersPerGroup), playerOrder = listOf(allPlayers[0], allPlayers[1])),
                GridGroup(mainDeck = generateGroupPool(boosterCount - boostersPerGroup), playerOrder = listOf(allPlayers[2], allPlayers[3]))
            )
        } else {
            // 2-3 players: 1 group with all players
            val pool = packsFor(boosterCount).flatten().toMutableList()
            pool.shuffle()
            gridGroups = listOf(
                GridGroup(mainDeck = pool, playerOrder = allPlayers)
            )
        }

        // Deal first grid for each group
        gridGroups.forEach { dealGrid(it) }

        state = LobbyState.DRAFTING
        return true
    }

    /**
     * Get the active player's ID for Winston Draft.
     */
    fun getWinstonActivePlayerId(): EntityId? {
        if (playerOrder.isEmpty()) return null
        return playerOrder[winstonActivePlayerIndex]
    }

    /**
     * Look at the current pile. Returns pile contents for the active player.
     */
    fun winstonLookAtPile(playerId: EntityId): List<CardDefinition>? {
        if (state != LobbyState.DRAFTING) return null
        if (format != TournamentFormat.WINSTON_DRAFT) return null
        if (getWinstonActivePlayerId() != playerId) return null

        val pile = winstonPiles[winstonCurrentPileIndex]
        return pile.toList()
    }

    /**
     * Take the current pile. Adds pile cards to player's pool,
     * replaces pile with 1 card from main deck if available.
     */
    fun winstonTakePile(playerId: EntityId): WinstonActionResult {
        if (state != LobbyState.DRAFTING) return WinstonActionResult.Error("Not in drafting phase")
        if (format != TournamentFormat.WINSTON_DRAFT) return WinstonActionResult.Error("Not Winston Draft")
        if (getWinstonActivePlayerId() != playerId) return WinstonActionResult.Error("Not your turn")

        val pile = winstonPiles[winstonCurrentPileIndex]
        if (pile.isEmpty()) return WinstonActionResult.Error("Pile is empty")

        val takenCards = pile.toList()
        val playerState = players[playerId] ?: return WinstonActionResult.Error("Player not found")
        val playerName = playerState.identity.playerName

        // Add cards to player's pool
        players[playerId] = playerState.copy(cardPool = playerState.cardPool + takenCards)

        // Clear pile and replenish with 1 card from main deck
        pile.clear()
        if (winstonMainDeck.isNotEmpty()) {
            pile.add(winstonMainDeck.removeFirst())
        }

        val lastAction = "$playerName took pile ${winstonCurrentPileIndex + 1} (${takenCards.size} card${if (takenCards.size != 1) "s" else ""})"

        // Advance to next player's turn
        advanceWinstonTurn()

        // Check if draft is complete
        if (isWinstonDraftComplete()) {
            finishDraft()
            return WinstonActionResult.DraftComplete(lastAction)
        }

        return WinstonActionResult.PileTaken(takenCards, lastAction)
    }

    /**
     * Skip the current pile. Adds 1 card from main deck to the pile,
     * then moves to next pile (or forced blind pick if pile 3 was skipped).
     */
    fun winstonSkipPile(playerId: EntityId): WinstonActionResult {
        if (state != LobbyState.DRAFTING) return WinstonActionResult.Error("Not in drafting phase")
        if (format != TournamentFormat.WINSTON_DRAFT) return WinstonActionResult.Error("Not Winston Draft")
        if (getWinstonActivePlayerId() != playerId) return WinstonActionResult.Error("Not your turn")

        val playerState = players[playerId] ?: return WinstonActionResult.Error("Player not found")
        val playerName = playerState.identity.playerName

        // Add a card from main deck to current pile
        if (winstonMainDeck.isNotEmpty()) {
            winstonPiles[winstonCurrentPileIndex].add(winstonMainDeck.removeFirst())
        }

        val skippedPileIndex = winstonCurrentPileIndex

        if (winstonCurrentPileIndex < 2) {
            // Move to next pile
            winstonCurrentPileIndex++
            val lastAction = "$playerName skipped pile ${skippedPileIndex + 1}"
            return WinstonActionResult.PileSkipped(winstonCurrentPileIndex, lastAction)
        } else {
            // Skipped pile 3 - forced blind pick from main deck
            if (winstonMainDeck.isNotEmpty()) {
                val blindCard = winstonMainDeck.removeFirst()
                players[playerId] = playerState.copy(cardPool = playerState.cardPool + blindCard)

                val lastAction = "$playerName skipped pile 3, took a card from the deck"

                // Advance to next player's turn
                advanceWinstonTurn()

                // Check if draft is complete
                if (isWinstonDraftComplete()) {
                    finishDraft()
                    return WinstonActionResult.DraftComplete(lastAction)
                }

                return WinstonActionResult.BlindPick(blindCard, lastAction)
            } else {
                // No cards left anywhere - draft is complete
                advanceWinstonTurn()
                finishDraft()
                return WinstonActionResult.DraftComplete("$playerName skipped pile 3, deck is empty")
            }
        }
    }

    /**
     * Advance to the next player's turn and reset pile index.
     */
    private fun advanceWinstonTurn() {
        winstonActivePlayerIndex = (winstonActivePlayerIndex + 1) % 2
        winstonCurrentPileIndex = 0
    }

    /**
     * Check if Winston Draft is complete (main deck empty and all piles empty).
     */
    private fun isWinstonDraftComplete(): Boolean {
        return winstonMainDeck.isEmpty() && winstonPiles.all { it.isEmpty() }
    }

    /**
     * Get the player order for Winston Draft.
     */
    fun getWinstonPlayerOrder(): List<EntityId> = playerOrder

    /**
     * Auto-pick for Winston Draft timeout: take the current pile.
     * If current pile is empty, skip to a non-empty pile and take it.
     * If all piles are empty, take a blind card from the main deck.
     */
    fun winstonAutoPickForTimeout(playerId: EntityId): WinstonActionResult {
        if (getWinstonActivePlayerId() != playerId) return WinstonActionResult.Error("Not your turn")

        // If current pile has cards, take it
        val pile = winstonPiles[winstonCurrentPileIndex]
        if (pile.isNotEmpty()) {
            return winstonTakePile(playerId)
        }

        // Current pile is empty — try to find a non-empty pile
        val nonEmptyIndex = winstonPiles.indexOfFirst { it.isNotEmpty() }
        if (nonEmptyIndex >= 0) {
            winstonCurrentPileIndex = nonEmptyIndex
            return winstonTakePile(playerId)
        }

        // All piles empty — try blind pick from main deck
        return if (winstonMainDeck.isNotEmpty()) {
            val playerState = players[playerId] ?: return WinstonActionResult.Error("Player not found")
            val blindCard = winstonMainDeck.removeFirst()
            players[playerId] = playerState.copy(cardPool = playerState.cardPool + blindCard)
            advanceWinstonTurn()
            if (isWinstonDraftComplete()) {
                finishDraft()
                WinstonActionResult.DraftComplete("${playerState.identity.playerName} auto-picked (timeout)")
            } else {
                WinstonActionResult.BlindPick(blindCard, "${playerState.identity.playerName} auto-picked (timeout)")
            }
        } else {
            // Truly nothing left
            finishDraft()
            WinstonActionResult.DraftComplete("Draft complete")
        }
    }

    /**
     * Find the grid group a player belongs to.
     */
    fun getGroupForPlayer(playerId: EntityId): GridGroup? {
        return gridGroups.find { playerId in it.playerOrder }
    }

    /**
     * Deal a new 3x3 grid from the group's main deck.
     * If fewer than 9 cards remain, deals what's available.
     */
    fun dealGrid(group: GridGroup) {
        group.gridCards = arrayOfNulls(9)
        val cardsToDeal = minOf(9, group.mainDeck.size)
        for (i in 0 until cardsToDeal) {
            group.gridCards[i] = group.mainDeck.removeFirst()
        }
        group.picksThisGrid = 0
        group.gridNumber++
    }

    /**
     * Refill empty grid slots from the group's main deck.
     * Used in 3-player mode after the first pick to restore the grid to 9 cards.
     */
    private fun refillGrid(group: GridGroup, indices: List<Int>) {
        for (idx in indices) {
            if (group.gridCards[idx] == null && group.mainDeck.isNotEmpty()) {
                group.gridCards[idx] = group.mainDeck.removeFirst()
            }
        }
    }

    /**
     * Pick a row or column from the grid.
     * Returns the cards picked and advances the turn.
     *
     * 2-player mode: 2 picks per grid, no refill.
     * 3-player mode: 3 picks per grid (all players pick every grid).
     *   After the 1st pick, refill the 3 empty slots from the main deck.
     * 4-player mode: parallel 2-player groups (2 picks per grid, no refill).
     */
    fun gridPickRowOrColumn(playerId: EntityId, selection: GridSelection): GridDraftResult {
        if (state != LobbyState.DRAFTING) {
            return GridDraftResult.Error("Not in drafting phase")
        }
        if (format != TournamentFormat.GRID_DRAFT) {
            return GridDraftResult.Error("Not in grid draft format")
        }

        val group = getGroupForPlayer(playerId)
            ?: return GridDraftResult.Error("Player not in any grid group")

        val expectedPlayer = group.playerOrder[group.activePlayerIndex]
        if (playerId != expectedPlayer) {
            return GridDraftResult.Error("Not your turn")
        }

        // Get the cards at the selected indices
        val indices = selection.getIndices()
        val cards = indices.mapNotNull { group.gridCards[it] }
        if (cards.isEmpty()) {
            return GridDraftResult.Error("Selected row/column is empty")
        }

        // Remove picked cards from grid
        val emptyIndices = mutableListOf<Int>()
        for (idx in indices) {
            if (group.gridCards[idx] != null) {
                emptyIndices.add(idx)
            }
            group.gridCards[idx] = null
        }

        // Add cards to player's pool
        val playerState = players[playerId] ?: return GridDraftResult.Error("Player not found")
        players[playerId] = playerState.copy(cardPool = playerState.cardPool + cards)

        val playerName = playerState.identity.playerName
        val selectionLabel = selection.name.replace("_", " ").lowercase().replace(Regex("\\d+")) { (it.value.toInt() + 1).toString() }
        val lastAction = "$playerName picked $selectionLabel (${cards.joinToString(", ") { it.name }})"

        group.picksThisGrid++

        // Determine picks per grid:
        // 2-player group: 2 picks per grid
        // 3-player group: 3 picks per grid (all players pick every grid)
        val picksPerGrid = group.playerOrder.size

        // 3-player refill: after the 1st pick, refill the empty slots
        if (group.playerOrder.size == 3 && group.picksThisGrid == 1) {
            refillGrid(group, emptyIndices)
        }

        if (group.picksThisGrid >= picksPerGrid) {
            // Grid exhausted — advance starting picker for the next grid
            group.gridStarterIndex = (group.gridStarterIndex + 1) % group.playerOrder.size
            group.activePlayerIndex = group.gridStarterIndex

            if (group.mainDeck.size < 9) {
                // Not enough cards for a full grid — this group is done
                if (gridGroups.all { it === group || isGroupComplete(it) }) {
                    finishGridDraft()
                    return GridDraftResult.DraftComplete(cards, lastAction)
                }
                // This group is done but others may not be
                return GridDraftResult.DraftComplete(cards, lastAction)
            }

            // Discard remaining cards and deal new grid
            dealGrid(group)
            return GridDraftResult.GridComplete(cards, lastAction)
        } else if (group.mainDeck.isEmpty() && group.gridCards.all { it == null }) {
            // Grid emptied before all players could pick (last grid had too few cards)
            if (gridGroups.all { it === group || isGroupComplete(it) }) {
                finishGridDraft()
                return GridDraftResult.DraftComplete(cards, lastAction)
            }
            return GridDraftResult.DraftComplete(cards, lastAction)
        } else {
            // Next player picks from the same grid
            group.activePlayerIndex = (group.activePlayerIndex + 1) % group.playerOrder.size
            return GridDraftResult.PickMade(cards, lastAction)
        }
    }

    /**
     * Get the active player for a specific grid group.
     */
    fun getGridActivePlayer(group: GridGroup): EntityId? {
        return group.playerOrder.getOrNull(group.activePlayerIndex)
    }

    /**
     * Get the active player for the current grid draft turn (first group, backward compat).
     */
    fun getGridActivePlayer(): EntityId? {
        return gridGroups.firstOrNull()?.let { getGridActivePlayer(it) }
    }

    /**
     * Get all active players across all groups (for multi-group timer management).
     */
    fun getAllGridActivePlayers(): List<Pair<GridGroup, EntityId>> {
        return gridGroups.filter { !isGroupComplete(it) }.mapNotNull { group ->
            getGridActivePlayer(group)?.let { group to it }
        }
    }

    /**
     * Get the available selections (non-empty rows/columns) for a group.
     */
    fun getAvailableGridSelections(group: GridGroup): List<GridSelection> {
        return GridSelection.entries.filter { selection ->
            selection.getIndices().any { group.gridCards[it] != null }
        }
    }

    /**
     * Get the available selections for the first group (backward compat).
     */
    fun getAvailableGridSelections(): List<GridSelection> {
        return gridGroups.firstOrNull()?.let { getAvailableGridSelections(it) } ?: emptyList()
    }

    /**
     * Auto-pick the first available row/column for the active player (timeout).
     */
    fun autoGridPick(playerId: EntityId): GridDraftResult {
        val group = getGroupForPlayer(playerId)
            ?: return GridDraftResult.Error("Player not in any grid group")
        val available = getAvailableGridSelections(group)
        if (available.isEmpty()) {
            return GridDraftResult.Error("No available selections")
        }
        return gridPickRowOrColumn(playerId, available.first())
    }

    /**
     * Check if a specific group's draft is complete.
     */
    private fun isGroupComplete(group: GridGroup): Boolean {
        return group.mainDeck.isEmpty() && group.gridCards.all { it == null }
    }

    /**
     * Check if the grid draft is complete (all groups).
     */
    fun isGridDraftComplete(): Boolean {
        return gridGroups.all { isGroupComplete(it) }
    }

    /**
     * Finish the grid draft and transition to deck building.
     */
    private fun finishGridDraft() {
        gridGroups.forEach { group ->
            group.gridCards = arrayOfNulls(9)
            group.mainDeck.clear()
        }
        state = LobbyState.DECK_BUILDING
    }

    /**
     * Submit a deck for a player.
     *
     * When the lobby runs Commander rules ([usesCommanderRules]), [commander] designates the
     * player's commander; it
     * MUST already be counted inside [deckList] (the wire convention — picker emits the merged
     * deck). Storage follows that convention: the merged [deckList] is kept verbatim in
     * [LobbyPlayerState.submittedDeck] and the commander is held alongside in
     * [LobbyPlayerState.commander] (and [secondCommander], for a partner pair, in
     * [LobbyPlayerState.secondCommander]). The match-start path strips one copy of each when handing the
     * deck to the engine (see TournamentMatchHandler.startSingleMatch).
     */
    fun submitDeck(
        playerId: EntityId,
        deckList: Map<String, Int>,
        commander: String? = null,
        sideboard: Map<String, Int> = emptyMap(),
        secondCommander: String? = null,
        companion: String? = null,
        printings: Map<String, com.wingedsheep.sdk.model.PrintingRef> = emptyMap(),
        draftSelections: DraftSelections = DraftSelections(),
        supplementary: SupplementaryDecks = SupplementaryDecks(),
    ): DeckSubmissionResult {
        val isPremade = format == TournamentFormat.PREMADE_DECKS
        // PREMADE_DECKS: players pick their deck while WAITING_FOR_PLAYERS, before the host starts.
        // Other formats: only DECK_BUILDING / TOURNAMENT_ACTIVE.
        val stateOk = if (isPremade) {
            state == LobbyState.WAITING_FOR_PLAYERS || state == LobbyState.TOURNAMENT_ACTIVE
        } else {
            state == LobbyState.DECK_BUILDING || state == LobbyState.TOURNAMENT_ACTIVE
        }
        if (!stateOk) {
            return DeckSubmissionResult.Error("Not accepting deck submissions in state $state")
        }

        val playerState = players[playerId]
            ?: return DeckSubmissionResult.Error("Player not in lobby")

        if (playerState.hasSubmittedDeck) {
            return DeckSubmissionResult.Error("Deck already submitted")
        }

        if ((isPremade || isJumpstart) && draftSelections != DraftSelections()) {
            return DeckSubmissionResult.Error("Draft choices require a limited card pool")
        }
        if (isJumpstart && (playerState.jumpstartSelections.size != 2 ||
            deckList != playerState.cardPool.groupingBy { it.name }.eachCount())) {
            return DeckSubmissionResult.Error("Jumpstart decks must contain exactly the two chosen packs")
        }

        if (isJumpstart) {
            // Already proven equal to the two chosen packs above. The sealed pool rules don't apply:
            // a published pack can hold seven Snow-Covered Islands, which they'd reject twice over.
        } else if (isPremade) {
            // Pool-free validation: count + 4-of rule. Card existence is checked by the
            // caller via DeckValidator (it has access to the CardRegistry).
            val premadeError = validatePremadeDeck(deckList)
            if (premadeError != null) {
                return DeckSubmissionResult.Error(premadeError)
            }
        } else {
            val validationResult = validateDeck(playerState.cardPool, deckList, draftSelections)
            if (validationResult != null) {
                return DeckSubmissionResult.Error(validationResult)
            }
        }

        // Sideboard (CR 100.4). In Limited the pool is authoritative, so the sideboard is
        // *derived* as pool − maindeck (CR 100.4b) and any client-sent value is ignored. In
        // PREMADE_DECKS (constructed) there is no pool, so the explicit client sideboard is kept.
        // Pool Play's "pool" is the whole cube, so deriving would seed a 300+ card SIDEBOARD zone
        // (and hand wish effects the entire cube) — it gets a fifteen-card wishboard of cube cards
        // the deck doesn't play instead, the constructed-sized sideboard of CR 100.4a. A Jumpstart
        // deck is exactly its two packs and plays without a sideboard, so it gets no basic-land
        // supply either.
        val effectiveSideboard = when {
            isPremade -> sideboard
            isJumpstart -> emptyMap()
            isCubePoolPlay -> Wishboard.build(playerState.cardPool, exclude = deckList.keys)
            else -> SideboardDerivation.fromPool(playerState.cardPool, deckList)
        }

        players[playerId] = playerState.copy(
            submittedDeck = deckList,
            submittedSideboard = effectiveSideboard,
            draftSelections = draftSelections,
            matchDraftSelections = null,
            // Commander is meaningful only under Commander rules; keep whatever the caller passed
            // (LobbyHandler is responsible for clearing it for non-commander submissions).
            commander = commander,
            secondCommander = secondCommander.takeIf { commander != null },
            companion = companion,
            supplementary = if (isPremade) supplementary else SupplementaryDecks(),
            printings = if (isPremade) printings else emptyMap(),
        )

        return DeckSubmissionResult.Success(allReady = allDecksSubmitted())
    }

    /**
     * Unsubmit a previously submitted deck to allow editing again.
     * Allowed during deck building or tournament active (before match starts).
     * For PREMADE_DECKS, also allowed while WAITING_FOR_PLAYERS — that's where players
     * pick their decks in that format.
     * The caller should verify the player's match hasn't started yet.
     */
    fun unsubmitDeck(playerId: EntityId): Boolean {
        if (isJumpstart) return false
        val isPremadeWaiting = format == TournamentFormat.PREMADE_DECKS && state == LobbyState.WAITING_FOR_PLAYERS
        if (state != LobbyState.DECK_BUILDING && state != LobbyState.TOURNAMENT_ACTIVE && !isPremadeWaiting) {
            return false
        }

        if (players[playerId]?.hasSubmittedDeck != true) {
            return false // Nothing to unsubmit
        }

        discardSubmittedDeck(playerId)
        return true
    }

    /**
     * Drop [playerId]'s submitted deck and ready state, whatever state the lobby is in.
     *
     * [unsubmitDeck] is the player-facing action and is gated on the lobby being at a point where
     * *they* may change their mind. This is the same clearing without that question, for a deck the
     * lobby itself has just invalidated — a generated AI deck after the host changes the format or
     * the deck-legality axis out from under it, where the gate would refuse and leave the seat
     * holding a deck built for a lobby that no longer exists.
     */
    internal fun discardSubmittedDeck(playerId: EntityId) {
        val playerState = players[playerId] ?: return
        players[playerId] = playerState.copy(
            submittedDeck = null,
            submittedSideboard = emptyMap(),
            draftSelections = DraftSelections(),
            matchDraftSelections = null,
            commander = null,
            secondCommander = null,
            companion = null,
            supplementary = SupplementaryDecks(),
            printings = emptyMap(),
        )
        playersReadyForNextRound.remove(playerId)
    }

    /**
     * Check if all players have submitted decks.
     */
    fun allDecksSubmitted(): Boolean = players.values.all { it.hasSubmittedDeck }

    /**
     * Transition to tournament active state.
     * Used when all decks are submitted at once (legacy flow).
     */
    fun startTournament() {
        require(state == LobbyState.DECK_BUILDING) { "Not in deck building phase" }
        require(allDecksSubmitted()) { "Not all decks submitted" }
        state = LobbyState.TOURNAMENT_ACTIVE
    }

    /**
     * Activate tournament state for eager match starting.
     * Called when the first player submits their deck, allowing matches
     * to start as soon as both players in a match have submitted.
     */
    fun activateTournament() {
        if (state == LobbyState.DECK_BUILDING) {
            state = LobbyState.TOURNAMENT_ACTIVE
        }
    }

    /**
     * Premade-decks format: jump straight from WAITING_FOR_PLAYERS to TOURNAMENT_ACTIVE.
     * Decks were already submitted by players during the lobby phase, so DECK_BUILDING is skipped.
     */
    fun activatePremadeTournament() {
        require(format == TournamentFormat.PREMADE_DECKS) { "Only valid for premade decks format" }
        require(state == LobbyState.WAITING_FOR_PLAYERS) { "Lobby must be waiting for players" }
        state = LobbyState.TOURNAMENT_ACTIVE
    }

    /**
     * Mark tournament as complete.
     */
    fun completeTournament() {
        state = LobbyState.TOURNAMENT_COMPLETE
        completedAt = System.currentTimeMillis()
    }

    /**
     * Resume a completed tournament (for extra rounds).
     * Transitions back to TOURNAMENT_ACTIVE and clears ready state.
     */
    fun resumeTournament() {
        require(state == LobbyState.TOURNAMENT_COMPLETE) { "Tournament is not complete" }
        state = LobbyState.TOURNAMENT_ACTIVE
        completedAt = null
        clearReadyState()
    }

    /**
     * Get the submitted deck for a player.
     */
    fun getSubmittedDeck(playerId: EntityId): Map<String, Int>? {
        return players[playerId]?.submittedDeck
    }

    /**
     * Get the player's sideboard ("outside the game", CR 100.4) — card name → count. Derived as
     * pool − maindeck in Limited, or the explicit constructed sideboard in PREMADE_DECKS. Empty
     * when the player has no sideboard.
     */
    /** The companion [playerId] revealed with their submitted deck, if any (CR 702.139). */
    fun getSubmittedCompanion(playerId: EntityId): String? = players[playerId]?.companion

    fun supplementaryFor(playerId: EntityId): SupplementaryDecks =
        players[playerId]?.supplementary ?: SupplementaryDecks()

    fun getSubmittedSideboard(playerId: EntityId): Map<String, Int> {
        return players[playerId]?.submittedSideboard ?: emptyMap()
    }

    /**
     * Whether a game this lobby plays for ante settles into the players' card pools — the event
     * equivalent of playing "for keeps" (CR 407.1): the winner adds the card to their pool for
     * the rest of the event and the loser loses it. Only for 1v1 Limited tournaments, where a pool
     * is the player's collection; constructed decks, Jumpstart's fixed pair of packs and Pool
     * Play's shared cube have nothing to win or lose, so those settle as spoils only.
     */
    val anteSettlesIntoPools: Boolean
        get() = playingForAnte && gameMode == LobbyGameMode.TOURNAMENT &&
            format != TournamentFormat.PREMADE_DECKS && !isJumpstart && !isCubePoolPlay

    /**
     * Move one copy of [cardName] from [fromPlayerId]'s pool to [toPlayerId]'s, after a game
     * played for ante (see [anteSettlesIntoPools]). The card came out of the loser's deck — every
     * anted or traded card starts in the library — so their submitted deck loses that copy; if
     * that leaves it short of the 40-card minimum it is topped up with one more of the basic land
     * it already runs most, so the next round can start without a rebuild. Both sideboards are
     * re-derived (pool − deck, CR 100.4b): the winner's new card waits in their sideboard until
     * they choose to build it in.
     *
     * Basic lands are supplied, not opened, so winning one changes nobody's pool; a commander
     * never leaves its owner's deck. Returns what changed, or null when nothing did.
     */
    fun transferAnteCard(fromPlayerId: EntityId, toPlayerId: EntityId, cardName: String): AntePoolChange? {
        if (cardName in BASIC_LAND_NAMES) return null
        val loser = players[fromPlayerId] ?: return null
        val winner = players[toPlayerId] ?: return null
        if (cardName == loser.commander || cardName == loser.secondCommander) return null
        val index = loser.cardPool.indexOfFirst { it.name == cardName }
        if (index < 0) return null
        val card = loser.cardPool[index]
        val loserPool = loser.cardPool.toMutableList().apply { removeAt(index) }

        var refill: String? = null
        val loserDeck = loser.submittedDeck?.let { deck ->
            val copies = deck[cardName] ?: 0
            val trimmed = if (copies <= 1) deck - cardName else deck + (cardName to copies - 1)
            if (copies > 0 && trimmed.values.sum() < MIN_LIMITED_DECK_SIZE) {
                val basic = trimmed.filterKeys { it in BASIC_LAND_NAMES }.maxByOrNull { it.value }?.key
                    ?: BASIC_LAND_NAMES.first()
                refill = basic
                trimmed + (basic to (trimmed[basic] ?: 0) + 1)
            } else trimmed
        }
        players[fromPlayerId] = loser.copy(
            cardPool = loserPool,
            submittedDeck = loserDeck,
            submittedSideboard = loserDeck?.let { SideboardDerivation.fromPool(loserPool, it) }
                ?: loser.submittedSideboard,
        )

        val winnerPool = winner.cardPool + card
        players[toPlayerId] = winner.copy(
            cardPool = winnerPool,
            submittedSideboard = winner.submittedDeck?.let { SideboardDerivation.fromPool(winnerPool, it) }
                ?: winner.submittedSideboard,
        )
        return AntePoolChange(cardName, fromPlayerId, toPlayerId, refilledWith = refill)
    }

    /**
     * Build a lobby update message for a specific player.
     */
    fun buildLobbyUpdate(forPlayerId: EntityId, isAiPlayer: (EntityId) -> Boolean = { false }): ServerMessage.LobbyUpdate {
        // Use playerOrder for consistent ordering during draft so the frontend
        // can correctly determine left/right neighbors for pack passing.
        val orderedPlayers = if (playerOrder.isNotEmpty()) {
            playerOrder.mapNotNull { id -> players[id] }
        } else {
            players.values.toList()
        }
        val playerInfos = orderedPlayers.map { ps ->
            ServerMessage.LobbyPlayerInfo(
                playerId = ps.identity.playerId.value,
                playerName = ps.identity.playerName,
                isHost = isHost(ps.identity.playerId),
                isConnected = ps.identity.isConnected && !isSeatVacant(ps.identity.playerId),
                deckSubmitted = ps.hasSubmittedDeck,
                isAi = isAiPlayer(ps.identity.playerId),
                // Summary only — never the decklist itself. Lobby state is re-broadcast on every
                // change, and the only thing the seat's row renders is a label and a card count.
                aiDeck = if (isAiPlayer(ps.identity.playerId)) AiDeckSpecView.of(ps.aiDeckSpec) else null,
            )
        }

        val availableSets = boosterGenerator.availableSets.values.map { config ->
            ServerMessage.AvailableSet(
                code = config.setCode,
                name = config.setName,
                partial = !config.fullyImplemented,
                extensionSet = config.extensionSet,
                block = config.block,
                implementedCount = config.distinctCardCount,
                releaseDate = config.releaseDate,
                products = config.extraCardsByProduct.map { (id, cards) ->
                    ServerMessage.SetProduct(id, cards.size)
                },
            )
        }

        return ServerMessage.LobbyUpdate(
            lobbyId = lobbyId,
            state = state.name,
            players = playerInfos,
            jumpstart = if (isJumpstart && state != LobbyState.WAITING_FOR_PLAYERS) players[forPlayerId]?.let { player ->
                ServerMessage.JumpstartState(
                    selectedPacks = player.jumpstartSelections,
                    offers = player.jumpstartOffers.mapNotNull(::jumpstartOffer),
                    secondOffers = player.jumpstartSecondOffers.mapNotNull(::jumpstartOffer),
                    selected = player.jumpstartSelections.mapNotNull(::jumpstartOffer),
                )
            } else null,
            settings = ServerMessage.LobbySettings(
                setCodes = setCodes,
                setNames = setNames,
                availableSets = availableSets,
                format = format.name,
                useJumpstart = useJumpstart,
                jumpstartEligible = jumpstartEligible,
                jumpstartActive = isJumpstart,
                boosterCount = boosterCount,
                boosterDistribution = boosterDistribution,
                maxPlayers = maxPlayers,
                pickTimeSeconds = pickTimeSeconds,
                picksPerRound = picksPerRound,
                gamesPerMatch = gamesPerMatch,
                bestOf = bestOf,
                allowsSideboarding = allowsSideboarding,
                isPublic = isPublic,
                deckFormat = deckFormat?.name,
                rules = rules.name,
                deckSizeMin = deckSizeMin,
                allowDuplicates = allowDuplicates,
                limitedCopyLimit = limitedCopyLimit,
                commanderPreset = commanderPreset.name,
                freeMulligans = freeMulligans,
                chaosBoosters = chaosBoosters,
                includedSetProducts = includedSetProducts.mapValues { (_, ids) -> ids.sorted() },
                bannedCardNames = bannedCardNames.sorted(),
                cubeName = cube?.name,
                cubeCardCount = cube?.cards?.size,
                packSize = cube?.cardsPerPack,
                cubeBoosterStyle = cube?.boosterStyle?.name,
                cubePoolPlay = cubePoolPlay,
                aiAssistEnabled = aiAssistEnabled,
                gameMode = gameMode.name,
                attackMode = attackMode.name,
                randomTeams = randomTeams,
                teamAssignments = teamAssignments.mapKeys { it.key.value },
                ranked = ranked,
                rankedEligible = rankedEligible,
                playingForAnte = playingForAnte,
                monoColoredPartners = monoColoredPartners,
            ),
            isHost = isHost(forPlayerId)
        )
    }

    /**
     * Validate a premade-decks submission: ≥40 cards, ≤4 of any non-basic card.
     * Card-existence is checked by the caller (it has the CardRegistry).
     */
    private fun validatePremadeDeck(deckList: Map<String, Int>): String? {
        val sanitized = deckList.filterValues { it > 0 }
        val totalCards = sanitized.values.sum()
        if (totalCards < 40) {
            return "Deck must have at least 40 cards (has $totalCards)"
        }

        val basicLandNames = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        val countsByBaseName = mutableMapOf<String, Int>()
        for ((entry, count) in sanitized) {
            // Strip a "#variant" suffix so collector-number variants stack toward the 4-of rule.
            val baseName = entry.substringBefore('#')
            countsByBaseName.merge(baseName, count, Int::plus)
        }
        for ((cardName, count) in countsByBaseName) {
            if (cardName in basicLandNames) continue
            if (count > MAX_COPIES_PER_CARD) {
                return "Cannot have more than $MAX_COPIES_PER_CARD copies of $cardName (have $count)"
            }
        }
        return null
    }

    /**
     * Limited deck validation: min 40 cards, every card present in the player's pool, and no more
     * copies than the pool holds — plus the 4-of cap when the host turned on [limitedCopyLimit].
     * Basic lands are exempt throughout (they're supplied, not drafted).
     *
     * In Pool Play ([isCubePoolPlay]) copies are unlimited: the pool is the whole cube and every
     * player has the same one, so "how many copies did you open" is not a constraint — only
     * membership in the cube and the 4-of cap survive (see [limitedCopyCap]).
     */
    private fun validateDeck(pool: List<CardDefinition>, deckList: Map<String, Int>, choices: DraftSelections): String? {
        if (pool.any { it.isAttraction && (deckList[it.name] ?: 0) > 0 }) {
            return "Attractions belong in a separate deck"
        }
        if (deckList.values.any { it < 0 }) return "Card counts cannot be negative"
        choices.validate(pool, deckList)?.let { return it }
        val minimum = choices.deckMinimum(pool)
        val totalCards = deckList.values.sum()
        if (totalCards < minimum) {
            return "Deck must have at least $minimum cards (has $totalCards)"
        }

        val poolCounts = pool
            .filterNot { it.typeLine.isFreelyAddedBasicLand }
            .groupingBy { it.name }
            .eachCount()

        val basicLandNames = setOf("Plains", "Island", "Swamp", "Mountain", "Forest")
        val unlimitedCopies = isCubePoolPlay
        // CR 407.3 bars ante cards from the sideboard too, but a Limited sideboard is the whole
        // unused pool (derived, not chosen), so an opened ante card may sit there harmlessly. Only
        // playing one in the main deck needs a game played for ante.
        val anteOnlyNames = if (playingForAnte) emptySet() else pool.filter { it.requiresAnte }.mapTo(HashSet()) { it.name }

        for ((cardName, count) in deckList) {
            if (count <= 0) continue
            if (cardName in basicLandNames) continue

            val availableInPool = poolCounts[cardName] ?: 0
            if (availableInPool == 0) {
                return if (unlimitedCopies) "Card not in cube: $cardName" else "Card not in pool: $cardName"
            }
            if (cardName in anteOnlyNames) {
                return "$cardName can only be played in a game played for ante"
            }
            if (!unlimitedCopies && count > availableInPool) {
                return "Not enough copies of $cardName in pool (have $availableInPool, trying to use $count)"
            }

            val cap = limitedCopyCap
            if (cap != null && count > cap) {
                return "Cannot have more than $cap copies of $cardName (have $count)"
            }
        }

        return null
    }

    // =========================================================================
    // Sideboarding between the games of a match (CR 100.4)
    // =========================================================================

    /**
     * Whether players may change their deck between the games of a best-of-N match. Every format
     * with a sideboard may: Limited (the unplayed pool is the sideboard, CR 100.4b), Pool Play (its
     * wishboard) and premade decks (the sideboard they brought). Jumpstart decks are exactly the two
     * chosen packs, and Commander decks are held to identity and singleton rules the between-games
     * screen doesn't edit, so those play every game with the registered deck.
     */
    val allowsSideboarding: Boolean get() = !isJumpstart && !usesCommanderRules

    /**
     * Why [deckList] can't be [playerId]'s deck for the next game of the match, or null when it can.
     *
     * Limited decks pass the same check a submission does — every card from the pool, basic lands
     * free. A premade deck may only trade cards with the sideboard it was registered with: the deck
     * and sideboard together are a fixed set of cards (CR 100.4a), so nothing enters from outside.
     */
    fun matchDeckError(
        playerId: EntityId, deckList: Map<String, Int>, draftSelections: DraftSelections? = null,
    ): String? {
        if (!allowsSideboarding) return "Decks can't be changed between games in this format"
        val playerState = players[playerId] ?: return "Player not in lobby"
        val registered = playerState.submittedDeck ?: return "No registered deck"
        val deck = deckList.filterValues { it > 0 }
        if (format == TournamentFormat.PREMADE_DECKS) {
            if (draftSelections != null && draftSelections != DraftSelections()) return "No draft choices for a premade deck"
            val available = (registered.keys + playerState.submittedSideboard.keys).associateWith { name ->
                (registered[name] ?: 0) + (playerState.submittedSideboard[name] ?: 0)
            }
            for ((name, count) in deck) {
                val have = available[name] ?: 0
                if (count > have) {
                    return if (have == 0) "$name isn't in your deck or sideboard"
                    else "Only $have ${if (have == 1) "copy" else "copies"} of $name between your deck and sideboard"
                }
            }
            return validatePremadeDeck(deck)
        }
        return validateDeck(playerState.cardPool, deck, draftSelections ?: playerState.currentDraftSelections)
    }

    /**
     * The sideboard that goes with [deckList] for [playerId] — everything they could have played but
     * didn't. Derived the same way submission derives it (pool − deck, CR 100.4b), or, for a premade
     * deck, registered deck + sideboard − this deck.
     */
    fun sideboardFor(playerId: EntityId, deckList: Map<String, Int>): Map<String, Int> {
        val player = players[playerId] ?: return emptyMap()
        val choices = player.currentDraftSelections
        // CR 315.3: conspiracies that don't start in the command zone aren't part of the game at all.
        val conspiracies = player.cardPool.filter { it.script.conspiracy != null }.mapTo(HashSet()) { it.name }
        val sideboard = unusedPool(playerId, deckList) - conspiracies
        // Pool Play derives a small wishboard. Explicit pregame choices must be there too.
        if (!isCubePoolPlay || choices.exiled.isEmpty()) return sideboard
        val needed = choices.exiled.values.flatten().groupingBy { it }.eachCount()
        return sideboard + needed.mapValues { (name, count) -> maxOf(count, sideboard[name] ?: 0) }
    }

    fun draftSetupFor(playerId: EntityId, deck: Map<String, Int>): com.wingedsheep.sdk.model.DraftSetup {
        val player = players[playerId] ?: return com.wingedsheep.sdk.model.DraftSetup()
        val choices = player.currentDraftSelections
        if (choices == DraftSelections() && player.draftNotes == com.wingedsheep.sdk.model.DraftNotes()) {
            return com.wingedsheep.sdk.model.DraftSetup()
        }
        return choices.forGame(player, deck, sideboardFor(playerId, deck))
    }

    private fun unusedPool(playerId: EntityId, deckList: Map<String, Int>): Map<String, Int> {
        val playerState = players[playerId] ?: return emptyMap()
        val registered = playerState.submittedDeck ?: return playerState.submittedSideboard
        if (deckList == registered) return playerState.submittedSideboard
        return when {
            format == TournamentFormat.PREMADE_DECKS -> {
                val names = registered.keys + playerState.submittedSideboard.keys
                names.associateWith { name ->
                    (registered[name] ?: 0) + (playerState.submittedSideboard[name] ?: 0) - (deckList[name] ?: 0)
                }.filterValues { it > 0 }
            }
            isCubePoolPlay -> Wishboard.build(playerState.cardPool, exclude = deckList.keys)
            else -> SideboardDerivation.fromPool(playerState.cardPool, deckList)
        }
    }

    /**
     * The sideboard the between-games screen lays out for [playerId] to bring cards in from: their
     * [sideboardFor] minus, in Limited, the free basic-land supply ([SideboardDerivation]). The
     * screen offers basics on + / − steppers of their own, so listing the supply's fifty as
     * sideboard cards too would show them twice and cap a free resource at ten.
     */
    fun sideboardingWallFor(playerId: EntityId, deckList: Map<String, Int>): Map<String, Int> {
        val sideboard = unusedPool(playerId, deckList)
        if (format == TournamentFormat.PREMADE_DECKS) return sideboard
        return sideboard.filterKeys { !SideboardDerivation.isSuppliedBasic(it) }
    }

    sealed interface DeckSubmissionResult {
        data class Success(val allReady: Boolean) : DeckSubmissionResult
        data class Error(val message: String) : DeckSubmissionResult
    }

    // =========================================================================
    // Ready State Tracking (between tournament rounds)
    // =========================================================================

    /**
     * Mark a player as ready for the next round.
     * @return true if the player was newly marked ready, false if already ready
     */
    fun markPlayerReady(playerId: EntityId): Boolean {
        return playersReadyForNextRound.add(playerId)
    }

    /**
     * Clear the ready state for all players (called when starting a new round).
     */
    fun clearReadyState() {
        readyEpoch++
        playersReadyForNextRound.clear()
    }

    /**
     * Clear the ready state for a single player (called after their match starts).
     */
    fun clearPlayerReady(playerId: EntityId) {
        playersReadyForNextRound.remove(playerId)
    }

    /**
     * Get the set of player IDs who are ready for the next round.
     */
    fun getReadyPlayerIds(): Set<EntityId> = playersReadyForNextRound.toSet()

    /**
     * Check if all connected players are ready for the next round.
     */
    fun areAllPlayersReady(): Boolean {
        val connectedPlayers = players.values
            .filter { it.identity.isConnected }
            .map { it.identity.playerId }
        return connectedPlayers.isNotEmpty() && connectedPlayers.all { it in playersReadyForNextRound }
    }

    // =========================================================================
    // Persistence Support (for Redis caching)
    // =========================================================================

    /**
     * Restore lobby state from persistence.
     * Called when loading a lobby from Redis after server restart.
     *
     * Note: Players map should be populated before calling this.
     */
    internal fun restoreFromPersistence(
        state: LobbyState,
        hostPlayerId: EntityId?,
        completedAt: Long? = null
    ) {
        this.state = state
        this.hostPlayerId = hostPlayerId
        this.completedAt = completedAt
    }

    /**
     * Restore draft-specific state from persistence.
     */
    internal fun restoreDraftState(
        currentPackNumber: Int,
        currentPickNumber: Int,
        playerOrder: List<EntityId>
    ) {
        this.currentPackNumber = currentPackNumber
        this.currentPickNumber = currentPickNumber
        this.playerOrder = playerOrder
    }

    /**
     * Get player order for persistence.
     */
    fun getPlayerOrder(): List<EntityId> = playerOrder

    /**
     * Restore Winston Draft state from persistence.
     */
    internal fun restoreWinstonDraftState(
        mainDeck: List<CardDefinition>,
        piles: List<List<CardDefinition>>,
        activePlayerIndex: Int,
        currentPileIndex: Int,
        seenCards: Map<EntityId, MutableSet<String>> = emptyMap()
    ) {
        winstonMainDeck.clear()
        winstonMainDeck.addAll(mainDeck)
        for (i in 0 until 3) {
            winstonPiles[i].clear()
            if (i < piles.size) {
                winstonPiles[i].addAll(piles[i])
            }
        }
        winstonActivePlayerIndex = activePlayerIndex
        winstonCurrentPileIndex = currentPileIndex
        winstonSeenCards.clear()
        winstonSeenCards.putAll(seenCards)
    }

    /**
     * Associate a player identity with this lobby (for reconnection after restore).
     */
    fun associatePlayer(identity: PlayerIdentity, playerState: LobbyPlayerState) {
        players[identity.playerId] = playerState
        identity.currentLobbyId = lobbyId
    }

    // =========================================================================
    // Spectator Management
    // =========================================================================

    /**
     * Add a spectator to the tournament.
     */
    fun addSpectator(identity: PlayerIdentity) {
        spectators[identity.playerId] = identity
        identity.currentLobbyId = lobbyId
    }

    /**
     * Remove a spectator from the tournament.
     */
    fun removeSpectator(playerId: EntityId) {
        val identity = spectators.remove(playerId)
        if (identity != null) {
            identity.currentLobbyId = null
        }
    }

    /**
     * Check if a player is a spectator (not a participant).
     */
    fun isSpectator(playerId: EntityId): Boolean {
        return spectators.containsKey(playerId)
    }

    companion object {
        /**
         * Sentinel [pickTimeSeconds] value meaning "no time limit": the draft runs no pick timer
         * at all, so nothing is ever auto-picked and players take as long as they like. Kept as a
         * value of the existing field rather than a separate flag so persistence, the lobby
         * settings message and the recipe format all carry it for free.
         */
        const val NO_PICK_TIME_LIMIT = 0

        /**
         * Clamp a client-supplied pick time. Exactly [NO_PICK_TIME_LIMIT] is the untimed setting
         * and survives untouched - clamping it up to the floor would silently re-arm the timer.
         * Every other value is pinned into a usable window so a client can't ask for a one-second
         * or week-long timer.
         */
        fun clampPickTimeSeconds(requested: Int, max: Int): Int =
            if (requested == NO_PICK_TIME_LIMIT) NO_PICK_TIME_LIMIT else requested.coerceIn(15, max)

        /**
         * Sentinel set code for a deferred "Random Set" pick. A host can add one or more random
         * slots to a lobby's pool; each stays hidden (displayed as [RANDOM_SET_NAME]) until the
         * tournament starts, when [resolveRandomSets] rolls a concrete set. This mirrors the Quick
         * Game deferred roll (QuickGameLobbyHandler resolves a null set code at game start).
         *
         * Multiple random slots use suffixed codes (`RANDOM`, `RANDOM-2`, …) so each is a distinct
         * key in [setCodes] / [boosterDistribution] and resolves independently.
         */
        const val RANDOM_SET_CODE = "RANDOM"

        /**
         * Hard per-card copy cap for every deck this lobby validates, and the *only* copy constraint
         * left in Cube Pool Play (where the pool itself imposes none). Basic lands are exempt
         * everywhere — they're supplied, not opened.
         */
        const val MAX_COPIES_PER_CARD = 4

        /** Display name shown for an unresolved [RANDOM_SET_CODE] slot. */
        const val RANDOM_SET_NAME = "Random Set"

        /** True if [code] is an unresolved random-set placeholder (see [RANDOM_SET_CODE]). */
        fun isRandomSetCode(code: String): Boolean =
            code == RANDOM_SET_CODE || code.startsWith("$RANDOM_SET_CODE-")

        /**
         * Calculate a default booster distribution for the given sets and total booster count.
         * Distributes evenly with remainder going to the first sets.
         *
         * Example: ["ONS", "LGN", "SCG"] with 6 boosters → {ONS: 2, LGN: 2, SCG: 2}
         * Example: ["ONS", "SCG"] with 6 boosters → {ONS: 3, SCG: 3}
         * Example: ["ONS", "LGN", "SCG"] with 7 boosters → {ONS: 3, LGN: 2, SCG: 2}
         */
        fun calculateDefaultDistribution(setCodes: List<String>, boosterCount: Int): Map<String, Int> {
            if (setCodes.isEmpty()) return emptyMap()
            if (setCodes.size == 1) return mapOf(setCodes.first() to boosterCount)

            val perSet = boosterCount / setCodes.size
            val remainder = boosterCount % setCodes.size

            return setCodes.mapIndexed { index, code ->
                code to (perSet + if (index < remainder) 1 else 0)
            }.toMap()
        }
    }
}
