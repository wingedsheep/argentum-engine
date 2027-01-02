package com.wingedsheep.engine.view

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import kotlinx.serialization.Serializable

/**
 * Client-facing game state DTO.
 *
 * This is an explicit API contract for what the client receives.
 * All internal implementation details (components, etc.) are transformed
 * into explicit fields that the client needs for rendering.
 *
 * Benefits:
 * - Client doesn't need rules-engine component classes
 * - API is stable even if internal representation changes
 * - Information leakage is prevented by explicit field selection
 * - Smaller message size (only include what's needed)
 */
@Serializable
data class ClientGameState(
    /** The player viewing this state */
    val viewingPlayerId: EntityId,

    /** All visible cards/permanents */
    val cards: Map<EntityId, ClientCard>,

    /** Zone information */
    val zones: List<ClientZone>,

    /** Player information */
    val players: List<ClientPlayer>,

    /** Current phase and step */
    val currentPhase: Phase,
    val currentStep: Step,

    /** Whose turn it is */
    val activePlayerId: EntityId,

    /** Who currently has priority */
    val priorityPlayerId: EntityId,

    /** Turn number — counts player turns, see [com.wingedsheep.engine.state.GameState.turnNumber] */
    val turnNumber: Int,

    /** Round number for display — one number per pass around the table */
    val roundNumber: Int = turnNumber,

    /** Whether the game is over */
    val isGameOver: Boolean,

    /** The winner, if the game is over */
    val winnerId: EntityId?,

    /** Combat state, if in combat */
    val combat: ClientCombatState?,

    /** Accumulated game log entries for this player */
    val gameLog: List<ClientEvent> = emptyList(),

    /**
     * Whether the global Void condition is satisfied this turn (a nonland permanent left
     * the battlefield this turn or a spell was warped this turn). Drives UI cues for cards
     * with Void abilities (Edge of Eternities).
     */
    val voidActive: Boolean = false,

    /**
     * The game's day/night designation (Innistrad, CR 731), or `null` while it's neither — the state
     * the game starts in and never returns to once a designation is gained. Public information (like
     * the turn number), so it's never masked. Drives the day/night indicator and any daybound/nightbound
     * transform cues.
     */
    val dayNight: com.wingedsheep.sdk.core.DayNight? = null,

    /**
     * The Free-for-All attack restriction (CR 803 — attack left / attack right), or `null` when
     * every opponent may be attacked (CR 802.2, and every two-player game). Fixed for the whole
     * game and public, so never masked and never carried in a delta. Drives the rail's attack
     * direction header and the "target" / "attacks you" seat tags; the server's
     * `validAttackTargets` stays the authority on what a declaration may actually name.
     */
    val attackMode: com.wingedsheep.sdk.core.AttackMode? = null,

    /**
     * True when this game is played for ante (CR 407). Fixed for the whole game and public, like
     * [attackMode], so never masked and never carried in a delta. Tells the board to show each
     * player's ante; the ante cards themselves arrive as ordinary public `Ante` zones.
     */
    val playingForAnte: Boolean = false,

    /**
     * If non-null, the affected player whose choices the viewing player is currently
     * driving during turn, combat or stack-resolution control. Drives UI cues such as the controller banner
     * and promoting the affected player's hand to face-up.
     */
    val youAreHijacking: EntityId? = null,

    /**
     * If non-null, the controller currently driving the viewing player's choices.
     * Drives UI cues such as the affected-player banner and disabling click handlers.
     */
    val youAreHijackedBy: EntityId? = null,

    /**
     * True when the viewing player controls *every* seat for the whole game — the
     * single-client "hotseat" / play-against-yourself mode. Drives the "controlling both
     * players" banner and lets the client act for whichever seat currently has priority.
     * Distinct from [youAreHijacking], which is temporary rules control; the two are
     * never set together.
     */
    val hotseat: Boolean = false,

    /** True while turns pass the other way around the table; [players] keeps its seat order. */
    val turnOrderReversed: Boolean = false,

    /**
     * The viewing player's active persistent yields (MTGO right-click yields — backlog §C). Masked
     * per-player: only the viewer's own yields are ever included. Drives the "Active yields" panel
     * (revoke / clear-all) and lets the client suppress re-prompting cues. Empty for spectators.
     */
    val activeYields: List<ClientYield> = emptyList(),

    /**
     * The viewing player's own decklist — one entry per distinct card they own, with how many
     * copies they still haven't seen. Drives the in-game deck tracker. Strictly private: empty for
     * spectators and never populated for anyone but [viewingPlayerId], so a player can review their
     * own 60 without learning anything about an opponent's. Library *order* is never exposed —
     * entries are aggregated counts, not positions. See [ClientDeckCard].
     */
    val deck: List<ClientDeckCard> = emptyList(),

    /**
     * Set while this state is a Magic subgame (CR 729) — the board, zones and life totals above are
     * the subgame's. Describes the games waiting on it, so the players can see what's at stake.
     * Null in an ordinary game.
     */
    val subgame: ClientSubgame? = null,
)

/**
 * A Magic subgame in progress (CR 729).
 *
 * @property depth 1 for a subgame of the main game, 2 for a subgame within that one (CR 729.6)
 * @property waitingGames the games discontinued while it's played, outermost first; the last is the
 *   game the subgame was created in, whose spell finishes resolving when it's over
 */
@Serializable
data class ClientSubgame(
    val depth: Int,
    val waitingGames: List<ClientWaitingGame>,
)

/**
 * A game discontinued while a subgame it created is played. All public: life totals and the spell
 * still on its stack.
 *
 * @property sourceName the spell that created the subgame this game waits on (Shahrazad)
 * @property sourceImageUri that spell's art, for its card preview
 * @property sourceOracleText that spell's rules text — what happens when the subgame is over
 * @property players each player's standing in this game
 */
@Serializable
data class ClientWaitingGame(
    val sourceName: String? = null,
    val sourceImageUri: String? = null,
    val sourceOracleText: String? = null,
    val players: List<ClientWaitingPlayer>,
)

/** A player's life total in a waiting game, and whether they have already left it. */
@Serializable
data class ClientWaitingPlayer(
    val playerId: EntityId,
    val life: Int,
    val hasLost: Boolean = false,
)

/**
 * One distinct card in the viewing player's deck, aggregated across every zone.
 *
 * Field names mirror the recorded-deck DTO the profile/admin deck viewer already uses
 * (`GameDeckCard`), so the client renders both through the same component.
 *
 * @property copies Total copies of this card the player owns that are in the game — the printed
 *   count in their deck. Cards in the sideboard are excluded (CR 400.11a puts them outside the game);
 *   a card wished in from the sideboard therefore *adds* to the deck when it enters.
 * @property remaining Copies whose current location the viewer cannot identify — i.e. still in
 *   their library, or hidden from them elsewhere (a card of theirs exiled face down, or a
 *   face-down permanent an opponent controls). Lumping "hidden elsewhere" in with "in library"
 *   is deliberate: reporting an exact library count would leak *which* card an opponent exiled
 *   face down. In an ordinary game nothing is hidden outside the library, so `remaining` is
 *   exactly "cards of this name left to draw".
 */
@Serializable
data class ClientDeckCard(
    val cardName: String,
    val copies: Int,
    val remaining: Int,
    /** Mana value, for the curve histogram. */
    val cmc: Int,
    /** Card type enum names, e.g. `["CREATURE"]` — the client buckets rows by these. */
    val cardTypes: List<String>,
    /** The card's own colours as enum names; empty for colourless. */
    val colors: List<String>,
    /** Art URL for the hover preview; null falls back to a client-side name lookup. */
    val imageUri: String? = null
)

/**
 * Client-facing form of [com.wingedsheep.sdk.scripting.AbilityIdentity] — the stable
 * (cardDefinitionId, abilityId) key an ability is yielded against (backlog §C).
 */
@Serializable
data class ClientAbilityIdentity(
    val cardDefinitionId: String,
    val abilityId: String
)

/**
 * One ability the viewing player has set a yield on, flattened from [PlayerYields] for display.
 * Keyed by its [com.wingedsheep.sdk.scripting.AbilityIdentity] ([cardDefinitionId] + [abilityId]);
 * [displayName] is the human-readable card name derived from the definition id.
 */
@Serializable
data class ClientYield(
    val cardDefinitionId: String,
    val abilityId: String,
    val displayName: String,
    /** Auto-pass priority on this ability's stack objects until end of turn. */
    val untilEndOfTurn: Boolean = false,
    /** Auto-pass priority on this ability's stack objects for the rest of the game. */
    val wholeGame: Boolean = false,
    /** Remembered may-question answer (`true`=always yes, `false`=always no), or null if none. */
    val autoAnswer: Boolean? = null
)

/**
 * Card/permanent information for client display.
 *
 * Contains all the information needed to render a card in the UI.
 * Does NOT include server-internal data like triggers, abilities, etc.
 */
@Serializable
data class ClientCard(
    /** Unique identifier */
    val id: EntityId,

    /** Card name for display */
    val name: String,

    /** Mana cost as a string (e.g., "{2}{G}{G}") */
    val manaCost: String,

    /** Converted mana cost / mana value */
    val manaValue: Int,

    /**
     * What casting this card from the viewer's own hand costs right now, when that differs from
     * [manaCost]. The legal actions already price a cast the player can make, but a cast they can't
     * pay for (or can't make at this moment) is not offered, and its discount would go unseen.
     */
    val castCost: String? = null,

    /** Type line as displayed on the card (e.g., "Creature — Human Warrior") */
    val typeLine: String,

    /** Card types for filtering (creature, land, instant, etc.) */
    val cardTypes: Set<String>,

    /** Subtypes for display and filtering (e.g., "Human", "Warrior", "Forest") */
    val subtypes: Set<String>,
    val attractionLights: Set<Int> = emptySet(),

    /** Card colors */
    val colors: Set<Color>,

    /**
     * Colors this permanent has been granted by an attached "choose a color" aura
     * (e.g. Shimmerwilds Growth's "Enchanted land is the chosen color"). The chosen
     * colour lives on the hidden aura behind the host, so we surface it here so the
     * client can paint a mana pip on the host showing the colour it has become.
     */
    val grantedColors: Set<Color> = emptySet(),

    /** Oracle text / rules text (for display in card details) */
    val oracleText: String,

    /** Power for creatures (null if not a creature) - this is the projected/modified value */
    val power: Int?,

    /** Toughness for creatures (null if not a creature) - this is the projected/modified value */
    val toughness: Int?,

    /** Base power (before modifications) - for displaying buff indicators */
    val basePower: Int?,

    /** Base toughness (before modifications) - for displaying buff indicators */
    val baseToughness: Int?,

    /** Current damage on creature (only present on battlefield) */
    val damage: Int?,

    /** Keywords the card has (flying, haste, etc.) */
    val keywords: Set<Keyword>,

    /** Ability flags (non-keyword static abilities like "can't be blocked") */
    val abilityFlags: Set<AbilityFlag> = emptySet(),

    /** Protection colors (for colored protection shield icons) */
    val protections: List<Color> = emptyList(),

    /** Hexproof-from-color colors (for colored hexproof shield icons) */
    val hexproofFromColors: List<Color> = emptyList(),

    /** Hexproof from monocolored (CR 105.2) — shows an uncolored hexproof shield chip */
    val hexproofFromMonocolored: Boolean = false,

    /** Hexproof from multicolored (CR 105.2b) — shows an uncolored hexproof shield chip */
    val hexproofFromMulticolored: Boolean = false,

    /**
     * This permanent's "bands with other [quality]" abilities (CR 702.22b), as their projected
     * keyword strings (`BANDS_WITH_OTHER_SUPERTYPE_LEGENDARY`, …). [keywords] can't carry them —
     * they have no [Keyword] constant. Empty off the battlefield and for nearly every permanent.
     */
    val bandsWithOther: List<String> = emptyList(),

    /**
     * Which of the "bands with other" abilities on the battlefield this creature has the quality
     * for — the subset of every permanent's [bandsWithOther] it would satisfy as a bandmate. With
     * [bandsWithOther] this is everything the declare-attackers UI needs to mirror the server's
     * CR 702.22c band check without reading types or names itself: a band is legal through
     * "bands with other" when some member's ability is in every member's [bandQualities].
     */
    val bandQualities: List<String> = emptyList(),

    /** Counters on the card */
    val counters: Map<CounterType, Int>,

    /** State flags */
    val isTapped: Boolean,
    val hasSummoningSickness: Boolean,

    /** Exerted (CR 701.43a) — won't untap during its controller's next untap step. */
    val isExerted: Boolean = false,

    /** Phased out (Rule 702.26) — treated as though it doesn't exist; rendered translucent */
    val isPhasedOut: Boolean = false,

    /** Combat state (if in combat) */
    val isAttacking: Boolean,
    val isBlocking: Boolean,
    val attackingTarget: EntityId?,
    val blockingTarget: EntityId?,

    /** Controller (who controls it now) */
    val controllerId: EntityId,

    /**
     * For a battle (CR 310): the player designated as its protector (CR 310.9) — the player who
     * defends it, may never attack it, and is the only one who may block creatures attacking it.
     * Deliberately separate from [controllerId], which for a Siege is usually its protector's
     * opponent. Null on every non-battle permanent, and on a battle whose protector has not been
     * designated yet (the CR 704.5x state-based action closes that gap).
     *
     * The battle's defense needs no field of its own: it *is* the defense-counter count
     * (CR 310.4c), which the client already receives in [counters].
     */
    val protectorId: EntityId? = null,

    /** Owner (who started with it in their deck) */
    val ownerId: EntityId,

    /** Whether this is a token */
    val isToken: Boolean,

    /**
     * True iff this card carries `CommanderComponent` (Commander format). Set on the card
     * regardless of which zone it's in — including the battlefield — so the client can render a
     * crown / gold border at all times. Token copies of a commander never carry this (CR 903.10a).
     */
    val isCommander: Boolean = false,

    /**
     * True iff this permanent carries `RingBearerComponent` — i.e. it is its controller's
     * Ring-bearer (CR 701.54). Battlefield only; the designation is stripped on a real control
     * change so a token/stolen permanent never falsely shows it. Lets the UI render a prominent
     * golden Ring icon on the bearer.
     */
    val isRingBearer: Boolean = false,

    /**
     * The creature this one is soulbond-paired with (CR 702.95b), or `null` when unpaired.
     * Battlefield only, and always symmetric — if A names B then B names A — which is what lets the
     * client draw one bond between the two slots rather than two overlapping halves.
     */
    val pairedWithId: EntityId? = null,

    /** Zone this card is currently in */
    val zone: ZoneKey?,

    /** Attached to (for auras, equipment) */
    val attachedTo: EntityId?,

    /** What's attached to this card (auras, equipment on this permanent) */
    val attachments: List<EntityId>,

    /** Exiled cards displayed with this permanent, including cards haunting it. */
    val linkedExile: List<EntityId> = emptyList(),

    /** Whether this card is face-down (for morph, manifest, hidden info) */
    val isFaceDown: Boolean,

    /**
     * Which mechanic made this permanent face down — "MORPH", "MANIFEST", "DISGUISE" or "CLOAK"
     * (a [com.wingedsheep.sdk.scripting.effects.FaceDownMode] name). Public information per
     * CR 708.6; drives which face-down helper-card art the client renders. Null when the
     * permanent isn't face down, or came from a path that didn't record a mode.
     */
    val faceDownMode: String? = null,

    /** Whether this permanent is suspected (CR 701.60 — has menace and can't block). Battlefield only. */
    val isSuspected: Boolean = false,

    /** Whether this Case has the solved designation (CR 719.3b — its "Solved —" abilities are
     * switched on). Sticky until it leaves the battlefield. Battlefield only. */
    val isSolved: Boolean = false,

    /** Whether this creature has the renowned designation (CR 702.112b — its renown payoffs are
     * switched on and renown can't trigger again). Sticky until it leaves the battlefield.
     * Battlefield only. */
    val isRenowned: Boolean = false,

    /** Whether this permanent has the monstrous designation (CR 701.37b). Sticky until it leaves
     * the battlefield. Battlefield only. */
    val isMonstrous: Boolean = false,

    /**
     * Saddle N (CR 702.171a) printed on this permanent, or null if it has no saddle ability.
     * Battlefield only. Sent for every player's Mounts, not just the controller's: whether a Mount
     * is saddled is public information that changes how the table blocks, and the number is the
     * only way to read how much power the controller has to spend to turn it on.
     */
    val saddleRequirement: Int? = null,

    /**
     * Whether this permanent is currently saddled (CR 702.171b) — the designation a resolved Saddle
     * ability grants until end of turn. Battlefield only. Mount payoffs are gated on it, and it
     * silently expires at cleanup, so without a flag a saddled Mount and an unsaddled one are
     * indistinguishable on the board.
     */
    val isSaddled: Boolean = false,

    /**
     * Crew N (CR 702.122a): the least power that crews this Vehicle, or null if it has no crew
     * ability. Battlefield only, and sent for every player's Vehicles like [saddleRequirement].
     */
    val crewRequirement: Int? = null,

    /**
     * Whether a crew ability of this permanent has resolved this turn (CR 702.122e). Battlefield
     * only. A Vehicle shows its power and toughness all the time, so without this nothing on the
     * card says that it is a creature for now.
     */
    val isCrewed: Boolean = false,

    /**
     * The charge counts printed in this permanent's station symbols (CR 721.2a), lowest first:
     * 2 and 12 for "2+ |" and "12+ |". Battlefield only; empty for anything without them.
     */
    val stationLevels: List<Int> = emptyList(),

    /** Whether this card is plotted in exile (CR 718 — Plot keyword, castable for free on a later turn). Exile only. */
    val isPlotted: Boolean = false,

    /** Whether this card is an active paradigm card in exile (Secrets of Strixhaven — Paradigm): it
     * stays exiled and casts a free copy of itself at the start of each of its owner's precombat main
     * phases. Surfaced so the client can show it in a dedicated, public pile. Exile only. */
    val isParadigm: Boolean = false,

    /** Whether this card is actively suspended in exile (CR 702.62b — has the suspend marker and at
     * least one time counter). Face-up and public; surfaced so the client can show it in a dedicated
     * pile instead of it reading as a generic exiled card. False once the last time counter is
     * removed (CR 702.62b's "suspended" requires >=1 counter), even if it lingers in exile after the
     * owner declines the free cast. Exile only. */
    val isSuspended: Boolean = false,

    /** Whether this permanent is prepared (Secrets of Strixhaven — Prepared keyword): a copy of its
     * prepare spell sits castable in its controller's exile until cast. Battlefield only. */
    val isPrepared: Boolean = false,

    /** Whether this exiled card is the prepare-spell copy of a prepared permanent (Secrets of
     * Strixhaven). It shows up as a castable ghost card in its controller's hand; this flag lets the
     * client badge it so the player sees it originates from a prepared creature. Exile only. */
    val isPreparedSpell: Boolean = false,

    /** Whether this permanent was cast for its warp cost (CR 702.185, Edge of Eternities): it will be
     * exiled at the beginning of the next end step, after which it can be recast from exile. Drives the
     * cosmic "warped" cue on the battlefield. Battlefield only. */
    val isWarped: Boolean = false,

    /** Whether this permanent was cast for its dash cost (CR 702.109, Khans of Tarkir): it has
     * haste and will be returned to its owner's hand at the beginning of the next end step. Drives
     * a "dashed" cue on the battlefield, distinct from Warp's (returns to hand, not exile — no
     * later recast). Battlefield only. */
    val isDashed: Boolean = false,

    /** Whether this permanent's blitz cost was paid (CR 702.152, Streets of New Capenna): it has
     * haste and "when this dies, draw a card", and is sacrificed at the beginning of the next end
     * step. Drives a "blitzed" cue on the battlefield. Battlefield only. */
    val isBlitzed: Boolean = false,

    /** Morph cost for face-down creatures (only visible to controller) */
    val morphCost: String? = null,

    /** Targets for spells/abilities on the stack (for targeting arrows) */
    val targets: List<ClientChosenTarget> = emptyList(),

    /** Image URI from card metadata (for rendering card images) */
    val imageUri: String? = null,

    /**
     * Clockwise rotation in degrees to apply to the card art when rendering (default 0). Non-zero
     * only for flip-layout tokens whose single Scryfall image shows the other face upright — e.g.
     * the Wilds of Eldraine "Cursed" / "Sorcerer" Roles need 180 — and for a flipped flip card
     * (CR 710), whose flip half is printed upside down. Purely cosmetic.
     */
    val imageRotation: Int = 0,

    /** Active effects on this card (e.g., "can't be blocked except by black creatures") */
    val activeEffects: List<ClientCardEffect> = emptyList(),

    /**
     * Set when this battlefield creature assigns combat damage equal to its toughness rather than
     * its power (Tapestry Warden, Doran the Siege Tower, Bark of Doran, Bill the Pony) *and* that
     * changes the number. Its power is unchanged — the client shows the damage it will deal next to
     * the P/T box instead of rewriting power. `null` otherwise.
     */
    val toughnessCombatDamage: ClientToughnessCombatDamage? = null,

    /** Official rulings for this card (for card details view) */
    val rulings: List<ClientRuling> = emptyList(),

    /**
     * The optional additional cost this spell declared as it was cast — "Kicked", "Bargained",
     * "Offspring" — or null when it declared none. Only present on the stack; rendered verbatim as
     * a badge, so the naming decision stays server-side.
     */
    val optionalCostLabel: String? = null,

    /**
     * How this spell was cast — "Disturb · Graveyard", "Command zone" — or null for an ordinary
     * cast from hand. Only present on the stack; rendered verbatim as a badge, like
     * [optionalCostLabel], so the naming decision stays server-side. Without it a graveyard cast is
     * indistinguishable from a cast out of hand, which is most misleading for the disturb cycle:
     * the spell wears its back face's unfamiliar name and has no printed mana cost of its own.
     */
    val castProvenanceLabel: String? = null,

    /**
     * What this spell's alternative cost consumed — "Sacrificed Niblis of the Urn" — or null when it
     * consumed nothing. Only present on the stack, rendered verbatim as its own badge beneath
     * [castProvenanceLabel]. Emerge (CR 702.119a) is why it exists: the sacrifice is what makes the
     * spell cheap, so without it a `{7}` Eldrazi resolving off four lands is unexplainable from the
     * other seat. Read from the sacrificed permanents' last-known names (CR 608.2h), so a token that
     * has already ceased to exist is still named.
     */
    val costSacrificeLabel: String? = null,

    /**
     * The mana actually spent on this cast as a mana-cost string ("{W}{W}{W}{U}"), or null for a
     * normal cast or one that spent nothing. Only present on the stack, and deliberately only for
     * alternative-cost casts: those are exactly the casts whose printed cost tells the opponent
     * nothing about what was paid. See [com.wingedsheep.engine.view.CastProvenance.paidManaCost].
     */
    val manaPaidCost: String? = null,

    /** Whether this spell promised a gift (Bloomburrow gift mechanic — only present on stack) */
    val giftPromised: Boolean = false,
    /** The public, non-target recipient of a gift promised on the stack. */
    val giftRecipient: EntityId? = null,

    /** Whether this spell's optional Blight additional cost was paid (Lorwyn Eclipsed — only present on stack) */
    val wasBlightPaid: Boolean = false,

    /** Chosen X value for spells with X in their cost (only present on stack) */
    val chosenX: Int? = null,

    /**
     * For a triggered/activated ability on the stack: the definition-scoped identity of that
     * ability (backlog §C). Lets the stack-item context menu offer "yield / always yes-no to this
     * ability". Null for spells and for ability sources with no card definition.
     */
    val abilityIdentity: ClientAbilityIdentity? = null,

    /** Copy index for storm/copy effects on the stack (1, 2, 3...) */
    val copyIndex: Int? = null,

    /** Total number of copies for storm/copy effects on the stack */
    val copyTotal: Int? = null,

    /** Chosen creature type (Doom Cannon) or planeswalker type (Deification) for "as enters, choose a … type" permanents */
    val chosenCreatureType: String? = null,

    /** Chosen color for "as enters, choose a color" permanents (e.g., Riptide Replicator) */
    val chosenColor: String? = null,

    /**
     * Chosen mode label for "as enters, choose X or Y" permanents (e.g., the Siege cycle).
     * Rendered as a badge on the permanent so the player can see which mode is active.
     */
    val chosenMode: String? = null,

    /** Chosen card name for "as enters, choose a card name" permanents (e.g., Petrified Hamlet) */
    val chosenCardName: String? = null,

    /** Chosen card type for "choose a card type" permanents (e.g., Arachne, Psionic Weaver) */
    val chosenCardType: String? = null,

    /**
     * Number chosen as the permanent entered (Shapeshifter's "choose a number between 0 and 7",
     * Haktos the Unscarred's random 2, 3, or 4). Not sent for a Saga, whose number is its
     * read-ahead starting chapter and is already shown by its lore counters.
     */
    val chosenNumber: Int? = null,

    /** Triggering entity ID for triggered abilities on the stack (for source arrows) */
    val triggeringEntityId: EntityId? = null,

    /** Source zone for triggered abilities on the stack (e.g., "GRAVEYARD" for Gigapede) */
    val sourceZone: String? = null,

    /** Creature types of the sacrificed permanent (for spells like Endemic Plague on the stack) */
    val sacrificedCreatureTypes: Set<String>? = null,

    /** Specific ability text when on the stack (e.g., spell effect description, not full oracle text) */
    val stackText: String? = null,

    /**
     * Runtime descriptions of each chosen mode, in the order they were picked (700.2). Empty for
     * non-modal spells and for modal spells whose mode hasn't been selected yet. For opponent
     * visibility of choose-N commands (Brigid's Command, Sygg's Command, etc.).
     */
    val chosenModeDescriptions: List<String> = emptyList(),

    /**
     * Per-mode target groups for modal spells on the stack, aligned 1:1 with
     * [chosenModeDescriptions]. Each group carries the mode's description, the chosen targets
     * (for arrow rendering), and human-readable target names (for text rendering).
     */
    val perModeTargets: List<ClientPerModeTargetGroup> = emptyList(),

    /** Revealed name for face-down creatures that this player has peeked at (e.g., via Spy Network) */
    val revealedName: String? = null,

    /** Revealed image URI for face-down creatures that this player has peeked at */
    val revealedImageUri: String? = null,

    /** Whether this card can be played from exile (e.g., Mind's Desire impulse draw) */
    val playableFromExile: Boolean = false,

    /** Original card name when this permanent is a copy (e.g., "Clever Impersonator" copying a Wind Drake) */
    val copyOf: String? = null,

    /**
     * Art of the original card's own printing when this permanent is a copy, so the copy badge's
     * preview shows the version the player actually has (a Jumpstart 2022 Pirated Copy) rather
     * than whatever printing a by-name lookup lands on.
     */
    val copyOfImageUri: String? = null,

    /**
     * True when this permanent's printed card has the Legendary supertype but it is not legendary
     * now — i.e. a copy effect explicitly stripped legendariness ("except it isn't legendary" /
     * Impostor Syndrome). Lets the UI flag the difference between an original legendary creature
     * and a non-legendary token copy of it. Mutually exclusive with [legendaryByEffect]: an effect
     * that grants the supertype back wins, because the permanent then really is legendary.
     */
    val nonLegendaryCopy: Boolean = false,

    /**
     * The mirror of [nonLegendaryCopy]: this permanent's printed card is *not* legendary but a
     * continuous effect has granted it the Legendary supertype — Origin of Spider-Man's "it becomes
     * a legendary Spider Hero", the Ring emblem's "your Ring-bearer is legendary" (CR 701.54c). The
     * printed art still shows a non-legendary frame, so the UI needs the flag to tell the player the
     * legend rule now applies. [typeLine] carries the supertype too; this is the at-a-glance cue.
     *
     * Deliberately narrowed to Legendary rather than a general `grantedSupertypes` set: only the
     * legend rule changes how a permanent must be played around, so only it earns a badge. A granted
     * Snow or World supertype reaches the client through [typeLine] alone — widen this to a set
     * rather than adding a second boolean if one of those ever needs its own cue.
     */
    val legendaryByEffect: Boolean = false,

    /**
     * Subtypes this permanent has only because an effect granted them — the projected subtypes minus
     * the printed ones (e.g. Super-Soldier Serum's "is a legendary Soldier in addition to its other
     * types").
     *
     * The battlefield renders the printed card image, which can never show a granted type, and the
     * hover preview only prints [typeLine] for tokens. Without this the grant is invisible to the
     * player even though the rules apply it. Empty when nothing was granted, and deliberately empty
     * for "is every creature type" effects, which would otherwise list ~150 entries.
     */
    val grantedSubtypes: Set<String> = emptySet(),

    /**
     * Card types this permanent has only because an effect granted them — the projected card types
     * minus the printed ones (I Am Iron Man's "becomes an artifact creature", a manland's animation).
     * Uppercase, matching [cardTypes]. Invisible to the player for the same reason as
     * [grantedSubtypes]: the battlefield draws the printed image.
     */
    val grantedCardTypes: Set<String> = emptySet(),

    /**
     * The division a spell or ability on the stack announced (target entity ID -> share): damage for
     * a divided-damage effect, counters for a counter distribution (see [damageDistributionUnit]).
     */
    val damageDistribution: Map<EntityId, Int>? = null,

    /** What [damageDistribution] divides when it isn't damage — "+1/+1 counter". Null means damage. */
    val damageDistributionUnit: String? = null,

    /** For Sagas: the total number of chapters (e.g., 3). Null for non-Sagas. */
    val sagaTotalChapters: Int? = null,

    /** For Class enchantments: the current class level (1, 2, or 3). Null for non-Classes. */
    val classLevel: Int? = null,

    /** For Class enchantments: the maximum class level (e.g., 3). Null for non-Classes. */
    val classMaxLevel: Int? = null,

    /**
     * For cards with a "threshold"-style static ability (one whose condition compares the
     * controller's graveyard size to a fixed number, e.g., "as long as there are seven or
     * more cards in your graveyard"). Lets the client render a progress badge.
     */
    val thresholdInfo: ClientThresholdInfo? = null,

    /**
     * For cards that care about Delirium (a condition gated on "four or more card types among
     * cards in your graveyard"). Present only when the card's definition actually references
     * delirium — wherever it appears (static/triggered/activated ability, spell effect, cost
     * reduction, replacement effect) — so the badge shows up exactly on the relevant cards
     * rather than on every graveyard. `current` is the distinct card-type count in the card
     * controller's graveyard; `required` is the printed threshold (always 4 in practice).
     */
    val deliriumInfo: ClientDeliriumInfo? = null,

    /** Whether this is a double-faced card (DFC). */
    val isDoubleFaced: Boolean = false,

    /** Which face is currently up on a DFC permanent: "FRONT" or "BACK" (null if not a DFC). */
    val currentFace: String? = null,

    /** Back face's display name for DFCs. Null if not a DFC. */
    val backFaceName: String? = null,

    /** Back face's type line for DFCs. */
    val backFaceTypeLine: String? = null,

    /** Back face's oracle text for DFCs. */
    val backFaceOracleText: String? = null,

    /** Back face's image URI for DFCs. */
    val backFaceImageUri: String? = null,

    /**
     * Back face's printed power / toughness, and its printed keywords.
     *
     * The siblings of [backFaceName] / [backFaceTypeLine] / [backFaceOracleText], and they exist
     * for the same reason: a client showing the back face — a hover flip, or the disturb offer a
     * graveyard card is rendered as (CR 712.8c) — otherwise pairs the back's art and text with the
     * *front's* stats and keyword chips. Printed values, not projected ones: the back face of a
     * card outside the battlefield has no projection entry of its own.
     */
    val backFacePower: Int? = null,
    val backFaceToughness: Int? = null,
    val backFaceKeywords: Set<Keyword> = emptySet(),

    /**
     * For planeswalkers on the battlefield: every loyalty ability on the card, in declaration
     * order. Lets the client show the full menu with unavailable abilities grayed out instead of
     * hiding them. Null for non-planeswalkers and for planeswalkers outside the battlefield.
     */
    val planeswalkerAbilities: List<ClientPlaneswalkerAbility>? = null,

    /**
     * Whether this card is a split-layout Room (CR 709.5 + 205.3h, "Enchantment — Room"). Drives
     * split-card rendering in hand/stack/battlefield and the lock-state overlay on the
     * battlefield. False for normal cards and for non-Room split layouts (Aftermath etc.).
     */
    val isRoom: Boolean = false,

    /**
     * Whether the face currently being shown is printed **landscape** — its image is a portrait
     * file containing a card lying on its side. Drives the 90° rotation and the landscape footprint
     * everywhere the card is drawn: battlefield, stack, and hover previews.
     *
     * Which cards those are is decided in exactly one place,
     * [com.wingedsheep.sdk.model.CardDefinition.isLandscapePrint] (split layouts including Rooms,
     * and battles) — renderers must read this flag rather than re-deriving orientation from
     * `isRoom` / `cardFaces` / type lines, which is how battles ended up rendering sideways.
     *
     * Keyed to the *displayed* face, not the card: Invasion of Innistrad is landscape, but the
     * Deluge of the Dead face it becomes is an ordinary portrait enchantment, so the same card
     * reports true before it's defeated and false after. Read from the printed card definition
     * rather than projected types — a type-changing effect that turns a permanent into a battle
     * doesn't reprint its art sideways.
     */
    val isLandscapeFace: Boolean = false,

    /**
     * [isLandscapeFace] for the card's *other* face — what a hover preview shows when the player
     * flips it. Needed because flipping swaps which image is on screen in both directions: peeking
     * at a Siege's portrait back face must not rotate, and peeking at the landscape front of a
     * permanent that has already transformed must.
     */
    val backFaceIsLandscape: Boolean = false,

    /**
     * For split-layout cards (currently Rooms): one entry per face with that face's name, mana
     * cost, type line, oracle text, and (on the battlefield) whether the door is unlocked. Empty
     * for normal single-face cards.
     */
    val cardFaces: List<ClientCardFace> = emptyList(),

    /**
     * For Rooms on the stack: index into [cardFaces] of the face that was cast. The stack should
     * show only this face's name (CR 709.3b). Null for normal cards and for Rooms outside the
     * stack.
     */
    val castFaceIndex: Int? = null,

    /**
     * Impending alternative cost (CR 702.176), derived from the card's `KeywordAbility.Impending`.
     * Present on any card whose definition has impending, regardless of zone, so the client can
     * always offer the impending cast option alongside the normal cast — graying out whichever the
     * player can't currently pay for — and annotate it with a time-counter glyph. Null for cards
     * without impending.
     */
    val impending: ClientImpending? = null,

    /**
     * Evoke alternative cost (CR 702.74), derived from the card's `KeywordAbility.Evoke`. Present
     * on any card whose definition has evoke, regardless of zone, so the client can always offer
     * the evoke cast option alongside the normal cast — graying out whichever the player can't
     * currently pay for. Null for cards without evoke.
     *
     * Carries the non-mana half of the evoke cost too ("Exile a green card from your hand",
     * Endurance), the way [ClientBestow] does, so a purely non-mana evoke never reads as "{0}".
     */
    val evoke: ClientEvoke? = null,

    /** Bestow price, including any nonmana payment, shown alongside the ordinary creature cast. */
    val bestow: ClientBestow? = null,

    /**
     * Mutate cost (CR 702.140), shown alongside the ordinary creature cast like [evoke] — so a card
     * the player can only afford to mutate never mutates itself the moment it's dragged out.
     */
    val mutate: String? = null
)

/**
 * The impending option on a card (CR 702.176): its reduced mana cost and the number of time
 * counters the permanent enters with when cast this way. Used by the client to render the
 * impending cast button (with a time-counter glyph showing [time]) even when it's unaffordable.
 */
@Serializable
data class ClientImpending(
    /** Reduced mana cost paid to cast for impending, e.g. "{2}{W}{W}". */
    val cost: String,
    /** Number of time counters the permanent enters with (e.g. 4). */
    val time: Int
)

/**
 * One face of a split-layout card (CR 709). Carries every per-face value the client needs to
 * render either half of the card; for a Room on the battlefield, [isUnlocked] reflects the door
 * state captured by [com.wingedsheep.engine.state.components.identity.RoomComponent].
 *
 * In zones other than the battlefield (hand, stack, graveyard, library, exile), [isUnlocked] is
 * always `false` — there's no Room permanent yet, just a card with two halves.
 */
@Serializable
data class ClientCardFace(
    /** Stable face id — currently the face's printed name (matches RoomFaceId). */
    val faceId: String,
    val name: String,
    val manaCost: String,
    val typeLine: String,
    val oracleText: String,
    val isUnlocked: Boolean
)

/**
 * One loyalty ability on a planeswalker, for rendering the full ability menu (including
 * abilities the controller can't currently pay for, rendered grayed out). The client matches
 * by [abilityId] against the `action.abilityId` in `legalActions` to decide availability.
 */
@Serializable
data class ClientPlaneswalkerAbility(
    /** Stable id — matches `ActivateAbility.abilityId` in legal actions. */
    val abilityId: String,
    /** Signed loyalty change (e.g., +1, -2, -8). */
    val loyaltyChange: Int,
    /** True for a −X cost; the chosen X is supplied through the ordinary X picker. */
    val loyaltyX: Boolean = false,
    /** Ability text (e.g., "Create a 1/1 green and white Kithkin creature token"). */
    val description: String
)

/**
 * Threshold progress for cards whose static ability turns on at a graveyard-size milestone.
 * Both `current` and `required` are graveyard card counts for the card's controller.
 */
@Serializable
data class ClientThresholdInfo(
    val current: Int,
    val required: Int,
    val active: Boolean
)

/**
 * Per-card Delirium progress (CR — four or more card types among cards in your graveyard).
 *
 * - [current]: distinct card types in the card controller's graveyard.
 * - [required]: the delirium threshold the card gates on (4 for printed delirium).
 * - [active]: whether [current] has reached [required].
 */
@Serializable
data class ClientDeliriumInfo(
    val current: Int,
    val required: Int,
    val active: Boolean
)

/**
 * Zone information for client display.
 */
@Serializable
data class ClientZone(
    val zoneId: ZoneKey,

    /**
     * Card IDs in this zone, in order. A hidden zone lists only the cards whose identity the viewer
     * knows; the rest are counted by [size] and never named, since an ID is enough to follow a card
     * (and, with a known decklist, to read it).
     */
    val cardIds: List<EntityId>,

    /** Number of cards in the zone (always available, even for hidden zones) */
    val size: Int,

    /** Whether the contents are visible to the viewing player */
    val isVisible: Boolean,

    /**
     * Libraries only: the index from the top (0 = top card) of each entry of [cardIds], in the same
     * order. `null` for every other zone, whose [cardIds] carry their own order.
     */
    val positions: List<Int>? = null
)

/** Chosen sheets are revealed to the whole table (CR 123.2c). Slot positions
 * distinguish duplicates and do not expose the identity of any hidden object. */
@Serializable
data class ClientStickerSheet(
    val number: Int,
    val name: String,
    val imageUri: String,
    val labels: List<String>,
    val used: Set<Int>,
)

/**
 * Player information for client display.
 */
@Serializable
data class ClientPlayer(
    val playerId: EntityId,
    val draftNotes: List<String> = emptyList(),
    val stickerSheets: List<ClientStickerSheet> = emptyList(),
    /** Public size only. The order and identities in a supplementary deck are hidden. */
    val attractionDeckSize: Int? = null,
    val name: String,
    val life: Int,
    val poisonCounters: Int,
    val handSize: Int,

    /**
     * This player's effective maximum hand size (CR 402.2) — the limit cleanup discards down to,
     * shared with [com.wingedsheep.engine.core.MaximumHandSize] so the displayed badge matches what
     * cleanup enforces. `7` by default; a smaller/larger value when an effect set it (Cursed Rack);
     * `null` when the player has no maximum (Reliquary Tower, Thought Vessel). The client shows a
     * badge only when this differs from the default 7 (or is unlimited).
     */
    val maxHandSize: Int? = 7,
    val librarySize: Int,
    val graveyardSize: Int,
    val exileSize: Int,
    val landsPlayedThisTurn: Int,
    val hasLost: Boolean,

    /** Mana in mana pool (only visible for own player) */
    val manaPool: ClientManaPool?,

    /** Server-authoritative accepted actual mana colors, keyed by required pip symbol. */
    val manaPaymentColors: Map<String, List<String>> = emptyMap(),

    /** Active effects on this player (e.g., "Skip Combat" from False Peace) */
    val activeEffects: List<ClientPlayerEffect> = emptyList(),

    /**
     * Per-commander cumulative combat damage dealt to this player (CR 903.10a). One entry per
     * commander that has dealt at least 1 damage. Empty when the format has no commanders. The client
     * renders these as progress badges (e.g., `⚔ Atraxa 14/21`) under the life orb.
     */
    val commanderDamage: List<ClientCommanderDamage> = emptyList(),

    /**
     * This player's speed, 0–4 (Aetherdrift, CR 702.179). `0` means they have no speed and the client
     * renders no speed gauge at all; `4` is max speed.
     *
     * Public information — speed is a visible player designation like poison counters, so it is not
     * masked. Defaulted so every non-Aetherdrift game serializes it away and the field costs nothing.
     */
    val speed: Int = 0,

    /**
     * This player's current energy counter total (Kaladesh block onward, CR 107.14). Public
     * information like poison counters, so it is not masked. Defaulted so every non-energy game
     * serializes it away and the field costs nothing.
     */
    val energyCounters: Int = 0,
    val ticketCounters: Int = 0,
    val radCounters: Int = 0,

    /**
     * This player's current experience counter total (CR 122.1 — a counter on a player; Aang,
     * Airbending Master and Toph, Earthbending Master give and read them). Public information like
     * poison and energy, so it is not masked. Defaulted so every game without them serializes it away.
     */
    val experienceCounters: Int = 0,

    /**
     * Team membership in a team variant (Two-Headed Giant — CR 810; Team vs. Team — CR 808):
     * players sharing a [teamIndex] are teammates. `null` in every non-team game, where each
     * player is their own team.
     *
     * Carried on the *state* rather than only on the seat roster because the roster is a
     * one-shot game-start message: a client that joins by reconnecting (hotseat, scenario, a
     * dropped connection resuming) never sees it, and without this would render a team game as
     * a free-for-all — four separate life totals, no ally board, no team colors.
     */
    val teamIndex: Int? = null,

    /**
     * True when this game's format pools life per team (Two-Headed Giant, CR 810.4). A game-level
     * fact, repeated per player so the client can read it off any seat. Team vs. Team is a team
     * game with per-player life, so it sets [teamIndex] but leaves this false.
     */
    val teamSharedLife: Boolean = false,

    /**
     * True when this game's format gives the team one shared turn and one shared priority
     * (CR 805 / 810.2). A game-level fact, repeated per player exactly like [teamSharedLife] so the
     * client can read it off any seat — and, like it, carried on the *state* so a reconnecting
     * client is never without it.
     *
     * The client needs it to answer "may I act?": under shared team turns a player holds priority
     * whenever any member of their team does (CR 805.5), so the UI can't derive that from
     * `priorityPlayerId == me` alone. Team vs. Team sets [teamIndex] but takes individual turns
     * (CR 808.4), so it leaves this false — which is exactly why it can't be folded into
     * [teamSharedLife] or into "has a team".
     */
    val teamSharedTurns: Boolean = false,

    /**
     * This player's revealed companion while it waits outside the game (CR 103.2b, 702.139a), or
     * `null` when they have none or have already put it into their hand. Public: every viewer
     * gets the card itself in [ClientGameState.cards], from its owner's sideboard zone, which is
     * otherwise private. The client shows it beside the command zone.
     */
    val companionId: EntityId? = null,

    /**
     * The dungeon this player owns in the command zone and where their venture marker is
     * (CR 309.4), or `null` when they aren't in a dungeon. Public information — dungeons and the
     * marker are on the table for everyone.
     */
    val dungeon: ClientDungeon? = null,

    /** Names of the dungeons this player has completed, in order (CR 309.7). Empty in most games. */
    val completedDungeons: List<String> = emptyList()
)

/**
 * A player's dungeon in the command zone (CR 309): the whole room graph, so the client can draw the
 * map, and the room the venture marker is on.
 */
@Serializable
data class ClientDungeon(
    val name: String,
    val imageUri: String? = null,
    val currentRoom: Int,
    val rooms: List<ClientDungeonRoom>
)

/** One room of a [ClientDungeon]: its name, its printed effect, and the rooms its arrows lead to. */
@Serializable
data class ClientDungeonRoom(
    val name: String,
    val text: String,
    val leadsTo: List<Int>
)

/**
 * Per-commander commander-damage tally against a single defending player. Carried inside
 * [ClientPlayer.commanderDamage].
 *
 * @property threshold Single-source loss threshold from `Format.commanderDamageThreshold`
 *   (21 in classic Commander, 16 in the BRAWL preset). Included per-entry so the client doesn't
 *   need to know format internals to render `amount/threshold`.
 */
@Serializable
data class ClientCommanderDamage(
    val commanderId: EntityId,
    val commanderName: String,
    /** Current controller (may differ from owner under control-changing effects). */
    val controllerId: EntityId,
    val amount: Int,
    val threshold: Int,
    val imageUri: String? = null,
)

/**
 * An active effect on a player that should be displayed as a badge.
 */
@Serializable
data class ClientPlayerEffect(
    /** Unique identifier for the effect type */
    val effectId: String,
    /** Human-readable name for display */
    val name: String,
    /** Optional description/tooltip text */
    val description: String? = null,
    /** Optional icon identifier for UI rendering */
    val icon: String? = null,
    /**
     * Optional image URL for the badge — typically a Scryfall marker-card image
     * (e.g., the "City's Blessing" marker). When present, the UI shows the image
     * in place of the emoji-style [icon].
     */
    val imageUri: String? = null,
    /**
     * Optional progression for cumulative effects that climb toward a cap — e.g.
     * The Ring's four-step temptation (CR 701.54c). The UI can render this as
     * filled/empty pips so the player sees how far the effect has advanced.
     */
    val progress: ClientEffectProgress? = null,
    /** When the effect ends, e.g. "until end of turn"; `null` when no end is stated. */
    val duration: String? = null,
    /**
     * The emblem entity behind this badge, when the emblem has activated abilities of its own
     * (Karn, Living Legacy's). The client matches it against legal actions' `sourceId` so the
     * badge is where the player activates them; `null` for every other effect.
     */
    val sourceId: EntityId? = null
)

/**
 * A staged progression for a cumulative player effect: [current] steps reached out
 * of [total] meaningful steps. [current] may exceed [total] (e.g. the Ring can tempt
 * more than four times); consumers cap the visualization at [total].
 */
@Serializable
data class ClientEffectProgress(
    val current: Int,
    val total: Int
)

/**
 * An active effect on a card that should be displayed as a badge.
 * Used for temporary effects like "can't be blocked except by black creatures".
 */
@Serializable
data class ClientCardEffect(
    /** Unique identifier for the effect type */
    val effectId: String,
    /** Human-readable name for display */
    val name: String,
    /** Optional description/tooltip text */
    val description: String? = null,
    /** Optional icon identifier for UI rendering */
    val icon: String? = null,
    /** When the effect ends, e.g. "until end of turn"; `null` when no end is stated. */
    val duration: String? = null,
    /**
     * The emblem entity behind this badge, when the emblem has activated abilities of its own
     * (Karn, Living Legacy's). The client matches it against legal actions' `sourceId` so the
     * badge is where the player activates them; `null` for every other effect.
     */
    val sourceId: EntityId? = null
)

/**
 * The combat damage a creature assigns because an effect has it use its toughness rather than its
 * power. See [ClientCard.toughnessCombatDamage].
 */
@Serializable
data class ClientToughnessCombatDamage(
    /** The combat damage it assigns: its toughness, floored at 0. */
    val amount: Int,
    /**
     * Name of the permanent whose ability does it ("Tapestry Warden"; the creature's own name for
     * Doran), or `null` when a granted effect names no permanent (Bill the Pony's until-end-of-turn grant).
     */
    val sourceName: String? = null,
)

/**
 * An official ruling for a card.
 * Displayed in card details view to clarify complex interactions.
 */
@Serializable
data class ClientRuling(
    /** Date of the ruling (e.g., "6/8/2016") */
    val date: String,
    /** The ruling text */
    val text: String
)

/**
 * Mana pool state for client display.
 */
@Serializable
data class ClientManaPool(
    val white: Int,
    val blue: Int,
    val black: Int,
    val red: Int,
    val green: Int,
    val colorless: Int,
    val restrictedMana: List<ClientRestrictedManaEntry> = emptyList()
) {
    val total: Int get() = white + blue + black + red + green + colorless + restrictedMana.size
    val isEmpty: Boolean get() = total == 0
}

/**
 * A single unit of restricted mana for client display.
 *
 * @property color Mana color symbol ("W", "U", "B", "R", "G") or null for colorless.
 * @property restrictionDescription Human-readable restriction (e.g., "Spend this mana only to cast spells with mana value 4 or greater").
 */
@Serializable
data class ClientRestrictedManaEntry(
    val color: String?,
    val restrictionDescription: String
)

/**
 * Combat state for client display.
 */
@Serializable
data class ClientCombatState(
    /** Who is attacking */
    val attackingPlayerId: EntityId,

    /** Who is defending */
    val defendingPlayerId: EntityId,

    /** All declared attackers with their targets */
    val attackers: List<ClientAttacker>,

    /** All declared blockers with what they're blocking */
    val blockers: List<ClientBlocker>
)

/**
 * Attacker information for combat display.
 */
@Serializable
data class ClientAttacker(
    val creatureId: EntityId,
    val creatureName: String,
    val attackingTarget: ClientCombatTarget,
    val blockedBy: List<EntityId>,
    /**
     * Whether this attacker is blocked. Usually the same as `blockedBy` being non-empty, but a
     * blocked creature stays blocked after every creature blocking it leaves combat (CR 509.1h),
     * so an attacker can be blocked with an empty `blockedBy`.
     */
    val isBlocked: Boolean = false,
    /** True if all creatures that can block this creature must do so (Alluring Scent) */
    val mustBeBlockedByAll: Boolean = false,
    /**
     * Banding band id (CR 702.22) shared by every attacker in the same band, or null if this
     * attacker isn't banded. Lets the client keep showing the band grouping after attacks are
     * declared (during the defender's blocks and combat), not just during declare-attackers.
     */
    val bandId: String? = null,
    /** Ordered list of blockers for damage assignment (first receives damage first). Null if not yet ordered. */
    val damageAssignmentOrder: List<EntityId>? = null,
    /** Damage assigned to each target (blocker ID or player ID -> damage amount). Null if not yet assigned. */
    val damageAssignments: Map<EntityId, Int>? = null
)

/**
 * What an attacker is attacking.
 */
@Serializable
sealed interface ClientCombatTarget {
    @Serializable
    @kotlinx.serialization.SerialName("Player")
    data class Player(val playerId: EntityId) : ClientCombatTarget

    @Serializable
    @kotlinx.serialization.SerialName("Planeswalker")
    data class Planeswalker(val permanentId: EntityId) : ClientCombatTarget

    /** A battle being attacked (CR 310.5); its defending player is its protector, not its controller. */
    @Serializable
    @kotlinx.serialization.SerialName("Battle")
    data class Battle(val permanentId: EntityId) : ClientCombatTarget
}

/**
 * Blocker information for combat display.
 */
@Serializable
data class ClientBlocker(
    val creatureId: EntityId,
    val creatureName: String,
    val blockingAttacker: EntityId
)

/**
 * A group of targets chosen for a single mode of a modal spell on the stack. The index refers to
 * the position within [ClientCard.perModeTargets], not the original [Mode] index (the same mode
 * can appear twice with [ModalEffect.allowRepeat]).
 */
@Serializable
data class ClientPerModeTargetGroup(
    /** The mode index in the spell's [ModalEffect.modes] list. */
    val modeIndex: Int,
    /** Runtime description of the mode, with dynamic amounts evaluated. */
    val modeDescription: String,
    /** Chosen targets for this mode, for arrow rendering. */
    val targets: List<ClientChosenTarget> = emptyList(),
    /**
     * Human-readable target names aligned 1:1 with [targets]. For hidden-zone targets (e.g., a
     * card in an opponent's hand), the name is generic ("a card in Opponent's hand") to avoid
     * leaking hidden information.
     */
    val targetNames: List<String> = emptyList()
)

/**
 * Represents a chosen target for a spell or ability on the stack.
 * Used to draw targeting arrows in the UI.
 */
@Serializable
sealed interface ClientChosenTarget {
    @Serializable
    @kotlinx.serialization.SerialName("Player")
    data class Player(val playerId: EntityId) : ClientChosenTarget

    @Serializable
    @kotlinx.serialization.SerialName("Permanent")
    data class Permanent(val entityId: EntityId) : ClientChosenTarget

    @Serializable
    @kotlinx.serialization.SerialName("Spell")
    data class Spell(val spellEntityId: EntityId) : ClientChosenTarget

    @Serializable
    @kotlinx.serialization.SerialName("Card")
    data class Card(val cardId: EntityId) : ClientChosenTarget
}

/** Printed evoke price; legal actions determine whether it can currently be paid. */
@Serializable
data class ClientEvoke(
    val cost: String,
    val additionalCostDescription: String? = null
)

/** Printed bestow price; legal actions determine whether it can currently be paid. */
@Serializable
data class ClientBestow(
    val cost: String,
    val additionalCostDescription: String? = null
)
