/**
 * Shared types for store slices.
 */
import type { ClashInfo } from './handlers/clash'
import type { VoteBoard } from './handlers/votes'
import type { TableReveal } from '@/components/votes/tableReveal'
import type { PickTiming } from '@/components/animations/randomPick/plan'
import type { SupplementaryDecks } from '@/types/supplementaryDecks'
import type { DraftSelections } from '@/types'
import type { StateCreator } from 'zustand'
import type { ServerRestartState } from './serverRestart'
import type { ActiveGame } from '@/components/table/activeGames'
import type { TableStatus } from '@/components/table/tableRoute'
import type {
  EntityId,
  ClientGameState,
  GameAction,
  LegalActionInfo,
  ConvokeCreatureInfo,
  TapForGenericPermanentInfo,
  TapForPowerCreatureInfo,
  DelveCardInfo,
  HarmonizeCreatureInfo,

  GameOverReason,
  ErrorCode,
  PendingDecision,
  OpponentDecisionStatus,
  LobbyPlayerInfo,
  LobbySettings,
  TournamentFormat,
  GameRules,
  PlayerStandingInfo,
  MatchResultInfo,
  BetweenGamesMessage,
  ActiveMatchInfo,
  FfaStandingInfo,
  LobbyGameMode,
  SpectatorPlayerState,
  SealedCardInfo,
  DraftTableView,
  Step,
  AvailableSet,
  QuickGameLobbyStateMessage,
  AiDeckSpec,
  DeckFormat,
  YieldKind,
  MatchmakingMode,
  MatchmakingStatusMessage,
  MatchFoundMessage,
  MatchmakingQueueCount,
  FlipTable,
  FlipLanding,
} from '@/types'
import type { ConnectionStatus } from '@/network/websocket.ts'
import type { AssistUndo, DeckSnapshot } from './assistDeck'
import type { CounterRemovalCreatureInfo, PlayerSeatInfo, PrintingRef, SpectatorCombatState, SpectatorDecisionStatus, UpdateLobbySettingsMessage } from '@/types/messages.ts'

/**
 * Every field of the omnibus lobby-settings message except its discriminator.
 *
 * Derived from the wire type rather than restated. There used to be *two* hand-written copies of this
 * object — one here and one in `lobbySlice.ts` — and they had drifted: the slice's was missing
 * `deckSizeMin`, `allowDuplicates` and `commanderPreset`, all three of which the lobby's Commander
 * rows had been sending for some time. Only this copy was reachable from components, which is the
 * only reason that compiled.
 */
export type LobbySettingsUpdate = Omit<UpdateLobbySettingsMessage, 'type'>

// Re-export for convenience
export type { EntityId, ConnectionStatus }

/**
 * Mulligan card info.
 */
export interface MulliganCardInfo {
  name: string
  imageUri: string | null
}

/**
 * Mulligan state during the mulligan phase.
 */
export interface MulliganState {
  phase: 'deciding' | 'choosingBottomCards'
  hand: readonly EntityId[]
  mulliganCount: number
  freeMulligansRemaining?: number
  canMulligan?: boolean
  canExileAndRedraw?: boolean
  startingHandSize?: number
  extraHands?: number
  pregameReveals?: readonly string[]
  cardsToPutOnBottom: number
  /** Bottoming comes first; keep or mulligan is asked afterwards. */
  beforeKeeping?: boolean
  selectedCards: readonly EntityId[]
  cards: Record<EntityId, MulliganCardInfo>
  isOnThePlay: boolean
}

/**
 * Targeting state when selecting targets for a spell/ability.
 */
export interface TargetingState {
  /** Original pool, preserved while selections narrow the highlighted choices. */
  selectionPool?: readonly EntityId[]
  /** Server-approved pools whose members may be selected together. */
  selectionGroups?: readonly (readonly EntityId[])[] | null
  exclusiveGroups?: readonly (readonly EntityId[])[] | null
  /** Each candidate's claimable categories; picks must each claim a different one ("of each color"). */
  distinctCategories?: Readonly<Record<EntityId, readonly string[]>> | null
  action: GameAction
  validTargets: readonly EntityId[]
  selectedTargets: readonly EntityId[]
  minTargets: number
  maxTargets: number
  /** If set, this targeting phase is for sacrifice selection, not spell targets */
  isSacrificeSelection?: boolean
  /** If set, this targeting phase is for tapping permanents as a cost */
  isTapPermanentSelection?: boolean
  /**
   * Teamwork N (CR 702.194a) and any other `TapForTotalPower` cost: the selection is complete
   * once the chosen permanents' combined power reaches this number, however many that takes —
   * so `minTargets`/`maxTargets` don't gate confirm, this does. Powers come from the server in
   * `powerByEntityId`; the client never derives them (rules stay server-side).
   */
  requiredTotalPower?: number
  /** Server-supplied projected power per selectable entity, for `requiredTotalPower` progress. */
  powerByEntityId?: Readonly<Record<EntityId, number>>
  /** If set, this targeting phase is for discarding cards as a cost */
  isDiscardSelection?: boolean
  /** If set, this targeting phase is for revealing cards from hand as a cost */
  isRevealSelection?: boolean
  /** If set, this targeting phase is for returning permanents to hand as a cost */
  isBounceSelection?: boolean
  /** If set, this targeting phase is for beholding (choosing from battlefield or hand) */
  isBeholdSelection?: boolean
  /**
   * If set, this targeting phase is for selecting Craft materials across the activator's
   * battlefield and graveyard (CR 702.167a-b). Materials live in both zones simultaneously
   * — render with a dedicated overlay rather than the single-zone battlefield/graveyard
   * targeting flows.
   */
  isCraftMaterialSelection?: boolean
  /** The original action info, used to chain sacrifice -> spell targeting -> damage distribution */
  pendingActionInfo?: LegalActionInfo
  /** Current target requirement index for multi-target spells (0-indexed) */
  currentRequirementIndex?: number
  /** All selected targets for each requirement (for multi-target spells) */
  allSelectedTargets?: readonly (readonly EntityId[])[]
  /** All target requirements (for multi-target spells) */
  targetRequirements?: LegalActionInfo['targetRequirements']
  /** If set, this spell requires damage distribution after target selection */
  requiresDamageDistribution?: boolean
  /**
   * The sum gate shared by the graveyard exile costs that constrain a *total* rather than a count
   * — collect evidence N (CR 701.59a, mana value) and Baron Helmut Zemo's black-pip total.
   * `minTotalWeight` is the floor, `cardWeights` gives each selectable card's server-computed
   * contribution, and `weightUnit` names one unit for the tally ("mana value"); all three are set
   * together. When set, the confirm button stays disabled until the running total reaches the
   * floor, and the overlay shows that total — `minTargets` / `maxTargets` say nothing useful here,
   * because the cost constrains no card count at all. An empty selection is exempt so an optional
   * collection can still be declined.
   */
  minTotalWeight?: number
  cardWeights?: Record<string, number>
  weightUnit?: string
  /**
   * Per-card card types for a union-measured exile (Nethergoyf's "four or more card types among
   * them"). When set, the tally toward `minTotalWeight` is the count of distinct types across the
   * selection instead of the sum of `cardWeights`.
   */
  cardTypes?: Record<string, readonly string[]>
  /** The zone the current targets are in (e.g., "Graveyard"). Set by server via targetRequirements. */
  targetZone?: string
  /** Description of the current target requirement (e.g., "non-Zombie creature") */
  targetDescription?: string
  /** Total number of target requirements for multi-target spells (for step indicator) */
  totalRequirements?: number
  /** Name of the card that initiated this targeting (shown in overlay header) */
  sourceCardName?: string
  /**
   * Emerge (CR 702.119): the spell's mana cost before any reduction, and the cost that remains
   * after sacrificing each candidate (server-computed, keyed by candidate). Set only for a
   * sacrifice step whose choice changes the mana owed, so the overlay can show
   * `{5}{U} → {2}{U}` live instead of leaving the player to do the arithmetic.
   */
  costBeforeSacrifice?: string
  costAfterSacrifice?: Readonly<Record<EntityId, string>>
  /** Transient warning shown when the user tries an illegal toggle (e.g. clicking past max
   * on a multi-target step). Cleared on the next successful add/remove. */
  warning?: string | null
  /**
   * Snapshot stack of already-confirmed requirements' states (multi-target spells).
   * confirmTargeting pushes the outgoing state when advancing to the next requirement;
   * goBackTargeting pops it so the player can revise an earlier target before the
   * action is submitted. Each snapshot carries its own shorter stack, so a pop
   * restores the full targeting state as it was presented (including X-narrowed
   * valid-target pools and the picks that were confirmed).
   */
  previousRequirementStates?: readonly TargetingState[]
}

/**
 * Combat mode state for declaring attackers or blockers.
 */
export interface CombatState {
  interactionEpoch: string | null
  /** When this declaration came up (epoch ms), stamped by `startCombat`. */
  openedAt?: number
  mode: 'declareAttackers' | 'declareBlockers'
  /**
   * The seat this declaration is being made for, from the legal action's
   * `playerId`. Matters in multiplayer: a hotseat connection declares for the
   * acting seat. The server provides the defending player's or shared team's
   * eligible blockers and attackers. Null when unknown.
   */
  actingSeat: EntityId | null
  /**
   * Multiplayer declare-attackers: the last defender the player assigned —
   * newly selected attackers default to it (sticky assignment). Null until the
   * first defender pick; never set in 2-player games (the sole opponent is the
   * implicit default).
   */
  stickyDefenderId: EntityId | null
  /** Selected attackers (creature IDs) */
  selectedAttackers: readonly EntityId[]
  /** Attack target per attacker: attacker ID -> defender ID (player or planeswalker). If absent, defaults to opponent player. */
  attackerTargets: Readonly<Record<EntityId, EntityId>>
  /** Planeswalker IDs that can be attacked */
  validAttackTargets: readonly EntityId[]
  /**
   * Server-sent per-attacker narrowing of `validAttackTargets` (sparse): an attacker listed here
   * may attack only these targets. Read it through `attackTargetsFor`.
   */
  attackTargetsByAttacker: Readonly<Record<EntityId, readonly EntityId[]>>
  /** Blocker assignments: blocker ID -> attacker IDs (supports blocking multiple attackers) */
  blockerAssignments: Record<EntityId, EntityId[]>
  /** Previously submitted team choices: shown as arrows but never included in this seat's input. */
  proposedBlockerAssignments?: Readonly<Record<EntityId, readonly EntityId[]>>
  /** Valid creatures that can participate (attackers or blockers depending on mode) */
  validCreatures: readonly EntityId[]
  /** Creatures that must attack this combat (from MustAttack, Taunt, etc.) */
  mandatoryAttackers: readonly EntityId[]
  /**
   * Valid attackers that can only attack alone (Master of Cruelties) — the server's list. Picking
   * one clears the rest of the selection; picking another creature drops it.
   */
  loneAttackers?: readonly EntityId[]
  /** For blockers mode: creatures that are attacking */
  attackingCreatures: readonly EntityId[]
  /** For blockers mode: attackers that must be blocked by all creatures able to block them */
  mustBeBlockedAttackers: readonly EntityId[]
  /** Max block counts for blockers that can block more than one attacker (blocker ID -> max attackers) */
  blockerMaxBlockCounts: Readonly<Record<EntityId, number>>
  /**
   * Banding bands declared during declare-attackers (CR 702.21): each entry is the set of
   * attacker IDs grouped into one band. Assembled client-side by dragging an attacker onto
   * another (see `linkBand`); legality is re-checked server-side on confirm. Empty otherwise.
   */
  bands: readonly (readonly EntityId[])[]
}

/**
 * Game over state when the game has ended.
 */
export interface GameOverState {
  winnerId: EntityId | null
  reason: GameOverReason
  result: 'win' | 'lose' | 'draw'
  message?: string | undefined
  gameId?: string | undefined
  /**
   * True when this is a personal elimination from a multiplayer game that continues
   * without the player — the overlay then offers "Keep watching" (spectate the rest
   * of the game) alongside the exit buttons.
   */
  eliminated?: boolean
  /** A vs-AI quick game the server can replay with the same two decks (Play Again). */
  canPlayAgain?: boolean
  /** The ante settlement (CR 407) when the game was played for ante. */
  ante?: import('../../types').AnteResult | null
  /** The game ended in a blow that is still on screen; the result waits this long, in ms, for it to land and be seen. */
  afterBlow?: number
}

/**
 * Decision selection state for SelectCardsDecision with useTargetingUI=true.
 */
export interface DecisionSelectionState {
  selectionLimits?: Readonly<Record<EntityId, number>> | null
  /** Original pool, preserved while selections narrow the highlighted choices. */
  selectionPool?: readonly EntityId[]
  /** Server-approved pools whose members may be selected together. */
  selectionGroups?: readonly (readonly EntityId[])[] | null
  exclusiveGroups?: readonly (readonly EntityId[])[] | null
  /** Each candidate's claimable categories; picks must each claim a different one ("of each color"). */
  distinctCategories?: Readonly<Record<EntityId, readonly string[]>> | null
  /** The pending decision this selection is for */
  decisionId: string
  /** Valid card IDs that can be selected */
  validOptions: readonly EntityId[]
  /** Currently selected card IDs */
  selectedOptions: readonly EntityId[]
  /** Minimum selections required */
  minSelections: number
  /** Maximum selections allowed */
  maxSelections: number
  /** Prompt to display */
  prompt: string
  /** Transient warning shown when the user tries an illegal toggle (e.g. clicking past max
   * on a multi-select step). Cleared on the next successful toggle. */
  warning?: string | null
  /** "... with total mana value / power N or less": for each cap, the picks' summed value may not
   * exceed `cap`; `values` holds each option's value and `label` names it ("mana value", "power"). */
  totalCaps?: readonly SelectionTotalCap[] | null
}

/** One aggregate cap on a decision selection — see [DecisionSelectionState.totalCaps]. */
export interface SelectionTotalCap {
  readonly label: string
  readonly cap: number
  readonly values: Readonly<Record<EntityId, number>>
}

/**
 * Error state for displaying errors to the user.
 */
export interface ErrorState {
  /** Only transport warnings can be dismissed by a successful reconnect. */
  source?: 'websocket'
  code: ErrorCode
  message: string
  timestamp: number
}

/**
 * Mana source selection state for pre-cast mana source selection.
 * The player clicks sources on the battlefield to toggle them before casting.
 */
export interface ManaSelectionState {
  /** The action we're selecting mana for */
  action: GameAction
  /** The full legal action info (needed to route through executeAction on confirm) */
  actionInfo: LegalActionInfo
  /** All source entity IDs available for selection */
  validSources: readonly EntityId[]
  /** Currently selected source IDs */
  selectedSources: readonly EntityId[]
  /** The mana cost string (e.g., "{2}{R}") */
  manaCost: string
  /** X value if spell has X cost */
  xValue: number
  /**
   * Generic mana the Harmonize creature-tap removes from the cost (the tapped
   * creature's power), or 0 when none is tapped / not a Harmonize cast. Reduces
   * both the pre-selected sources and the generic shown in the confirmation HUD.
   */
  harmonizeReduction: number
  /** Color production per source: entityId -> list of color symbols (W/U/B/R/G) */
  sourceColors: Readonly<Record<EntityId, readonly string[]>>
  /** Mana amount per source: entityId -> amount (e.g., 3 for Gilded Lotus) */
  sourceManaAmounts: Readonly<Record<EntityId, number>>
  /** Indices of Phyrexian pips selected to be paid with life. */
  phyrexianLifePipIndices: readonly number[]
}

/**
 * Variable-blight (`AdditionalCost.BlightVariable`) X-amount selection state.
 * Only handles the numeric X chooser; the creature target (when X > 0) is
 * picked inline on the battlefield via the standard targeting overlay.
 */
export interface BlightVariableSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  maxX: number
  selectedX: number
}

export interface PayXLifeSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  maxX: number
  selectedX: number
}

/**
 * X cost selection state when casting spells with X in their mana cost.
 */
export interface XSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  minX: number
  maxX: number
  selectedX: number
  /** When true, this is a repeat count selector (not X cost) */
  isRepeatCount?: boolean
  /** When true, this picks the optional extra mana paid for entry counters (Chorus of the Conclave) */
  isAdditionalManaForCounters?: boolean
}

/**
 * Damage distribution state for DividedDamageEffect spells.
 */
export interface DamageDistributionState {
  /** The action info containing the spell being cast or the ability being activated */
  actionInfo: LegalActionInfo
  /** The action with targets already set (a divided-damage spell or activated ability) */
  action: import('../../types').CastSpellAction | import('../../types').ActivateAbilityAction
  /** Card name for display */
  cardName: string
  /** Selected target entity IDs */
  targetIds: readonly EntityId[]
  /** Total damage to distribute */
  totalDamage: number
  /** Minimum damage per target (usually 1 per MTG rules) */
  minPerTarget: number
  /** What is divided when it isn't damage — "+1/+1 counter", "damage prevention". Absent means damage. */
  unit?: string
  /** Current distribution (targetId -> damage amount) */
  distribution: Record<EntityId, number>
}

/**
 * Distribute decision state for inline damage distribution on the board.
 * Used when the server sends a DistributeDecision (e.g., Butcher Orgg combat damage).
 */
export interface DistributeState {
  decisionId: string
  prompt: string
  totalAmount: number
  targets: readonly EntityId[]
  minPerTarget: number
  maxPerTarget?: Record<EntityId, number>
  allowPartial?: boolean
  /** The shares are prevention shields on the targets, not something dealt to them. */
  preventsDamage?: boolean
  distribution: Record<EntityId, number>
}

/**
 * Counter distribution state for counter-removal costs.
 *
 * Two flavours:
 * - X cost (e.g., `Remove X +1/+1 counters`): `requiredTotal` is null, any positive total confirms.
 * - Fixed cost (e.g., Dawnhand Dissident's "remove three counters from among creatures you control"):
 *   `requiredTotal` is set; confirm only enables at exactly that total.
 */
export interface CounterDistributionState {
  actionInfo: LegalActionInfo
  cardName: string
  xValue: number
  creatures: readonly CounterRemovalCreatureInfo[]
  /**
   * Per-creature, per-type allocation. Outer key is entity id; inner key is the
   * counter-type symbol (e.g. "+1/+1", "stun"). For creatures that carry only one
   * type, the inner record has a single entry.
   */
  distribution: Record<EntityId, Record<string, number>>
  /** When set, total allocated counters must equal this to confirm (fixed-cost mode). */
  requiredTotal?: number
  /** Label shown to the player (e.g., "Remove +1/+1 counters" vs. "Remove counters"). */
  description?: string
}

/**
 * Selected creature for Convoke with its payment choice.
 */
export interface ConvokeCreatureSelection {
  entityId: EntityId
  name: string
  /** If set, this creature pays for this color. If null, pays for generic. */
  payingColor: string | null
}

/**
 * Mana color selection state when activating "add one mana of any color" abilities.
 */
export interface ManaColorSelectionState {
  /** The action ready to submit (with costPayment already set) */
  action: GameAction
  /**
   * Restricted set of producible colors for this ability ("WHITE", ...). Undefined = all five.
   */
  availableColors?: readonly string[]
}

/**
 * Convoke selection state when casting spells with Convoke.
 */
export interface ConvokeSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  /** Original mana cost of the spell */
  manaCost: string
  /** Creatures that have been selected for Convoke */
  selectedCreatures: ConvokeCreatureSelection[]
  /** All valid creatures that can be tapped for Convoke */
  validCreatures: readonly ConvokeCreatureInfo[]
}

/**
 * Mode-selection state for a choose-N modal (Spree / "choose one or more") spell. Drives the
 * single-panel selector: the player toggles a subset of modes (respecting min/max and repeat
 * rules) with a live combined-cost preview, then the cast pipeline submits `chosenModes`.
 */
export interface ModalModeSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  /** The spell's base (printed) mana cost string, for the cost-total preview. */
  baseManaCost: string
  /** The cast-time modal enumeration (modes, costs, min/max, repeat) from the legal action. */
  enumeration: import('../../types').ModalLegalEnumerationInfo
}

/**
 * Tap-for-generic selection state — the one HUD behind every "tap untapped permanents you
 * control, each paying {1} generic" payment. Like Convoke but generic-only: no color choice.
 * Improvise (CR 702.126, artifacts only) and Waterbend (artifacts or creatures) differ only in
 * [label] and in which permanents the server put in [validPermanents].
 */
export interface TapForGenericSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  /** The cost being paid (the mana string the taps come off) */
  manaCost: string
  /** Entity ids of permanents selected to tap */
  selectedPermanents: EntityId[]
  /** All valid permanents that can be tapped, as sent by the server */
  validPermanents: readonly TapForGenericPermanentInfo[]
  /**
   * Maximum number of permanents that may be tapped — one per generic mana being paid this way.
   * For a spell-level waterbend cost that is its amount N (the chosen X for "waterbend {X}");
   * for improvise and an ability waterbend it is the generic in the cost.
   */
  maxTaps: number
  /** Player-facing verb — `"improvise"` / `"waterbend"`. Shown in the HUD. */
  label: string
}

/**
 * Harmonize creature-tap selection state when casting a spell from the graveyard via
 * Harmonize. The player may tap at most one creature to reduce the generic portion of the
 * harmonize cost by its power (and {X} is generic, so it reduces the X mana paid). Tapping
 * is optional — the player can confirm with no creature selected to pay the full cost.
 */
export interface HarmonizeSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  /** Harmonize cost with {X} already expanded to the chosen X (e.g. "{3}{G}{G}{G}{G}"). */
  manaCost: string
  /** The single creature chosen to tap, or null when none is selected yet. */
  selectedCreature: EntityId | null
  /** All untapped creatures that can be tapped, with the power each would reduce by. */
  validCreatures: readonly HarmonizeCreatureInfo[]
}

/**
 * "Tap creatures with total power N" selection state — shared by Crew N (Vehicles) and
 * Saddle N (Mounts). The action type on [actionInfo] determines which is being paid.
 */
export interface TapForPowerSelectionState {
  actionInfo: LegalActionInfo
  /** The source permanent (Vehicle or Mount) being paid for. */
  sourceId: EntityId
  /** The source permanent's name (Vehicle or Mount). */
  sourceName: string
  /** The verb shown to the player: "Crew" or "Saddle". */
  verb: string
  /** Total power requirement (N in "Crew N" / "Saddle N"). */
  requiredPower: number
  /** Creatures selected to tap. */
  selectedCreatures: EntityId[]
  /** All valid creatures that can be tapped. */
  validCreatures: readonly TapForPowerCreatureInfo[]
  /** Saddle only: the Mount already carries the saddled designation (CR 702.171b), so this
   * activation only adds saddlers for "creatures that saddled it this turn" payoffs. */
  alreadySaddled: boolean
}

/**
 * Delve selection state when casting spells with Delve.
 */
export interface DelveSelectionState {
  actionInfo: LegalActionInfo
  cardName: string
  /** Original mana cost of the spell */
  manaCost: string
  /** Cards that have been selected for Delve (to exile from graveyard) */
  selectedCards: readonly EntityId[]
  /** All valid cards in graveyard that can be exiled for Delve */
  validCards: readonly DelveCardInfo[]
  /** Maximum number of generic mana that can be paid via Delve */
  maxDelve: number
  /** Minimum number of cards to exile to afford the spell (from server) */
  minDelveNeeded: number
}

/**
 * Deck building state during sealed draft.
 */
/** A single card's AI pick evaluation (keyed by card name in the store's `pickScores`). */
export interface PickScore {
  readonly score: number
  readonly reason: string
}

/** One candidate deck from an Auto-build, shown as a choice in the deck builder. */
export interface AutoBuildOption {
  /** Deck score (Draftsim: 0–10; heuristic: sum of card ratings), or null if unscored. */
  readonly score: number | null
  /** Targeted archetype / colour label, if the engine identifies one. */
  readonly archetype: string | null
  /** Build colors as WUBRG single-letter codes, for the option's color pips. */
  readonly colors: readonly string[]
  /** Full decklist (spells + basics) for this option, re-applied when the player switches to it. */
  readonly deckList: Readonly<Record<string, number>>
}

/** The most recent Auto-build: its candidate decks plus which one is currently applied. */
export interface AutoBuildResult {
  /** Engine that produced the builds (e.g. "draftsim", "heuristic"). */
  readonly advisorId: string
  /** Candidate decks, ordered best-first. */
  readonly options: readonly AutoBuildOption[]
  /** Index of the option currently applied to the deck. */
  readonly appliedIndex: number
}

export interface DeckBuildingState {
  phase: 'waiting' | 'building' | 'submitted'
  setCodes: readonly string[]
  setNames: readonly string[]
  cardPool: readonly SealedCardInfo[]
  basicLands: readonly SealedCardInfo[]
  /** Card names currently in the deck */
  deck: readonly string[]
  /** Basic land counts by land name */
  landCounts: Record<string, number>
  opponentReady: boolean
  /**
   * Selected commander name for Commander Draft / Sealed lobbies. Null when no commander
   * is chosen yet, or when the lobby format isn't commander-shape. The card MUST exist in
   * [cardPool] (the deckbuilder UI gates the picker to eligible pool cards).
   */
  commander: string | null
  /**
   * The second commander of a partner pair (CR 702.124) for Commander Draft / Sealed. Null
   * without [commander] or when only one is designated; like it, the card MUST be in [deck].
   */
  secondCommander: string | null
  /**
   * Cube Pool Play: [cardPool] is the entire cube and copies are unlimited (bounded only by the
   * usual 4-of cap), so adding a card must not remove it from the pool view.
   */
  poolPlay: boolean
  /**
   * Per-card copy cap (basic lands exempt), or null when the pool's own copy count is the only
   * limit. Sent by the server, which enforces the same cap on submit.
   */
  maxCopiesPerCard: number | null
  /** Conspiracies and pregame exiles chosen so far; kept here so they outlive the overlay. */
  draftSelections?: DraftSelections | undefined
}

/**
 * Draft state during the drafting phase.
 */
export interface DraftState {
  draftTable?: DraftTableView | undefined
  currentPack: readonly SealedCardInfo[]
  packNumber: number
  pickNumber: number
  pickedCards: readonly SealedCardInfo[]
  /** Seconds left to pick, or `null` when the draft has no time limit. */
  timeRemaining: number | null
  passDirection: 'LEFT' | 'RIGHT'
  picksPerRound: number
  queuedPacks: number
  playerPackCounts: Readonly<Record<string, number>>
  /**
   * Total picks a pack of this round's size yields, derived from the latest received
   * pack (booster sizes vary: 15-card classic, 13-card Play Booster, 20-card commander).
   * Null until a non-empty pack has been seen.
   */
  picksPerPack: number | null
}

/**
 * Winston Draft state during the Winston drafting phase.
 */
export interface WinstonDraftState {
  isYourTurn: boolean
  activePlayerName: string
  currentPileIndex: number
  pileSizes: readonly number[]
  mainDeckRemaining: number
  currentPileCards: readonly SealedCardInfo[] | null
  pickedCards: readonly SealedCardInfo[]
  totalPickedByOpponent: number
  knownOpponentCards: readonly SealedCardInfo[]
  unknownOpponentCardCount: number
  lastAction: string | null
  /** Seconds left to pick, or `null` when the draft has no time limit. */
  timeRemaining: number | null
  lastPickedCards: readonly SealedCardInfo[]
}

/**
 * Grid Draft state during the grid drafting phase.
 */
export interface GridDraftState {
  isYourTurn: boolean
  activePlayerName: string
  grid: readonly (SealedCardInfo | null)[]
  mainDeckRemaining: number
  pickedCards: readonly SealedCardInfo[]
  totalPickedByOthers: Record<string, number>
  pickedCardsByOthers: Record<string, readonly SealedCardInfo[]>
  lastPickedCards: readonly SealedCardInfo[]
  lastAction: string | null
  /** Seconds left to pick, or `null` when the draft has no time limit. */
  timeRemaining: number | null
  availableSelections: readonly string[]
  playerOrder: readonly string[]
  currentPickerIndex: number
  gridNumber: number
}

/**
 * Lobby state for tournament lobbies (sealed, draft, Winston draft, or grid draft).
 */
export interface LobbyState {
  jumpstart?: import('@/types/messages').JumpstartState | null
  lobbyId: string
  state: 'WAITING_FOR_PLAYERS' | 'DRAFTING' | 'DECK_BUILDING' | 'TOURNAMENT_ACTIVE' | 'TOURNAMENT_COMPLETE'
  players: readonly LobbyPlayerInfo[]
  settings: LobbySettings
  isHost: boolean
  /** Draft-specific state (only populated when format is DRAFT and state is DRAFTING) */
  draftState: DraftState | null
  /** Winston Draft-specific state (only populated when format is WINSTON_DRAFT and state is DRAFTING) */
  winstonDraftState: WinstonDraftState | null
  /** Grid Draft-specific state (only populated when format is GRID_DRAFT and state is DRAFTING) */
  gridDraftState: GridDraftState | null
}

/**
 * Tournament state.
 */
export interface TournamentState {
  lobbyId: string
  totalRounds: number
  currentRound: number
  standings: readonly PlayerStandingInfo[]
  lastRoundResults: readonly MatchResultInfo[] | null
  currentMatchGameSessionId: string | null
  currentMatchOpponentName: string | null
  isBye: boolean
  isComplete: boolean
  finalStandings: readonly PlayerStandingInfo[] | null
  activeMatches?: readonly ActiveMatchInfo[]
  /** Players who are ready for the next round */
  readyPlayerIds: readonly string[]
  /** Name of next opponent (null if BYE or tournament complete) */
  nextOpponentName: string | null
  /** True if player has a BYE in the next round */
  nextRoundHasBye: boolean
  /**
   * True once every match in `currentRound` is finished. While false, we are an early finisher and
   * the round is still being played at other tables — `lastRoundResults` being populated says only
   * that *our* match ended, so it must never be read as "the round is over".
   */
  currentRoundComplete: boolean
  /**
   * Set while our best-of-three sits between two of its games — the sideboarding step. The server's
   * latest snapshot, replaced whole; null (or absent) the rest of the time.
   */
  betweenGames?: BetweenGamesMessage | null
  /** The game being played in our current match, when the match is longer than one game. */
  currentGame?: CurrentMatchGame | null
  /**
   * Our last decided best-of-three, for the game-over card ("You won the match 2–1"). Set when the
   * match completes and cleared when the next one starts, so it never describes an older match.
   */
  lastMatchScore?: LastMatchScore | null
}

export interface LastMatchScore {
  readonly result: 'WIN' | 'LOSS' | 'DRAW'
  readonly yourGameWins: number
  readonly opponentGameWins: number
}

/** Where a best-of-N match stands while one of its games is played. */
export interface CurrentMatchGame {
  readonly gameNumber: number
  readonly bestOf: number
  readonly yourGameWins: number
  readonly opponentGameWins: number
}

/**
 * Free-for-All pod state (the FFA-mode counterpart of [TournamentState]). Created when the
 * first FFA game starts and lives for the lifetime of the pod's play-again loop.
 */
export interface FfaState {
  lobbyId: string
  /** Session id of the running game, or null between games. */
  currentGameSessionId: string | null
  /** Number of the running/next game in the play-again loop (1-based). */
  gameNumber: number
  /** Final standings of the last completed game (placement order), or null before game 1 ends. */
  standings: readonly FfaStandingInfo[] | null
  gamesPlayed: number
  /** Players who are ready for the next game ("play again"). */
  readyPlayerIds: readonly string[]
}

/**
 * State for spectating a game.
 */
export interface SpectatingState {
  gameSessionId: string
  /** Full ClientGameState for reusing GameBoard component (both hands masked) */
  gameState: ClientGameState | null
  /** Player 1's entity ID */
  player1Id: string | null
  /** Player 2's entity ID */
  player2Id: string | null
  player1Name: string
  player2Name: string
  // Legacy fields for backward compatibility
  player1: SpectatorPlayerState | null
  player2: SpectatorPlayerState | null
  currentPhase: string | null
  activePlayerId: string | null
  priorityPlayerId: string | null
  combat: SpectatorCombatState | null
  /** Pending decision status (null if no decision in progress) */
  decisionStatus: SpectatorDecisionStatus | null
  /** When true, `ReplayPlayer` handles its own UI — SpectatorGameBoard should not render */
  isReplay?: boolean
  /**
   * Set when the server reports the watched game has ended. The board stays up behind a result
   * banner until the spectator goes back to the overview (or the banner's auto-return fires).
   */
  gameOver?: SpectatorGameOver | null
}

/** How a spectated game ended — the public `gameOver` payload, seen from outside the game. */
export interface SpectatorGameOver {
  /** Every seat that won (the whole team in Two-Headed Giant). Empty for a draw. */
  winnerIds: readonly EntityId[]
  reason: GameOverReason
  /** Server-written end-of-game text (e.g. a stalled game's explanation), preferred when present. */
  message: string | null
  /** The ante settlement (CR 407) when the game was played for ante. */
  ante?: import('../../types').AnteResult | null
}

/**
 * Match intro animation state.
 */
export interface MatchIntro {
  playerName: string
  opponentName: string
  /** Every opponent's name in seat order (length > 1 in a multiplayer game). */
  opponentNames: string[]
  /** Account avatars from the seat roster — yours, then each opponent's in `opponentNames` order. */
  playerAvatar?: string | null
  opponentAvatars?: (string | null)[]
  /** Your seat, then each opponent's in `opponentNames` order. */
  seatIds?: EntityId[]
  /** Who goes first; arrives with the opening hands, while the intro is on screen. */
  startingPlayerId?: EntityId
  round?: number
  /** Within a best-of-three: "Game 1 of 3", or "Game 2 · 1–0" with the score going in. */
  matchGame?: string
  playerRecord?: string
  opponentRecord?: string
}

/**
 * The interstitial shown as a Magic subgame (Shahrazad, CR 729) begins or ends: the table is about
 * to become a different game, and the players should see that happen rather than find it.
 */
export type SubgameTransition =
  | {
      kind: 'start'
      /** 1 for a subgame of the main game, 2 for one within it. */
      depth: number
      sourceName: string | null
      sourceImageUri: string | null
      /** The randomly chosen first player: "You" or their name. */
      firstPlayerName: string
      youGoFirst: boolean
    }
  | {
      kind: 'end'
      depth: number
      sourceName: string | null
      sourceImageUri: string | null
      /** Empty for a draw. */
      winnerNames: string[]
      youWon: boolean
      /** The players who didn't win — what the spell does to them next, it says itself. */
      nonWinnerNames: string[]
    }

/**
 * A log entry for the game log panel.
 */
export interface LogEntry {
  description: string
  playerId: EntityId | null
  timestamp: number
  type: 'action' | 'turn' | 'combat' | 'system'
}

/**
 * A card draw animation.
 */
export interface DrawAnimation {
  id: string
  cardId: EntityId | null
  cardName: string | null
  imageUri: string | null
  /** The drawing player — picks *which* opponent's library and hand the card flies between. */
  playerId: EntityId
  isOpponent: boolean
  startTime: number
}

/**
 * A morph face-up reveal animation.
 */
export interface RevealAnimation {
  id: string
  cardName: string
  imageUri: string | null
  isOpponent: boolean
  startTime: number
}

/**
 * A dexterity flip (Chaos Orb) in the air or just landed. The thrower's client creates it the
 * moment they let go (so the flight starts with no network wait); the server's
 * `cardFlippedOntoBattlefield` event then supplies [result] — and creates it outright on every
 * other client.
 */
export interface FlipShow {
  id: string
  table: FlipTable
  sourceName: string
  sourceImageUri: string | null
  flipperId: EntityId
  /** True on the thrower's own client, and for the bottom seat of a game being watched. */
  isYours: boolean
  /** The viewer holds no seat in this game, so nobody in it is "you". */
  watching: boolean
  /** The thrower's intent, known only on their client before the result arrives. */
  aim: { x: number; y: number } | null
  result: {
    landing: FlipLanding
    turnedOver: boolean
    touched: readonly EntityId[]
    affected: readonly EntityId[]
  } | null
  startedAt: number
}

/** One coin of a [CoinFlip], as the server flipped it. */
export interface FlippedCoin {
  playerId: EntityId
  /** From the bottom of the screen: the viewer's own seat, unless they are [watching]. */
  isYours: boolean
  watching: boolean
  heads: boolean
  /** Null when nobody wins or loses this flip, and the side is all there is to tell. */
  won: boolean | null
  /** Flipped, but discarded by a Krark's Thumb-style replacement. */
  ignored: boolean
  sourceName: string
}

/** The coins of one state update, flipped together. */
export interface CoinFlip {
  id: string
  coins: readonly FlippedCoin[]
  createdAt: number
}

/** One die of a [DiceRoll], as the server resolved it. */
export interface RolledDie {
  playerId: EntityId
  /** From the bottom of the screen: the viewer's own seat, unless they are [watching]. */
  isYours: boolean
  watching: boolean
  sides: number
  /** The face that came up. */
  natural: number
  /** What the roll counts as, once modifiers are in. */
  result: number
  /** Rolled, but discarded by "roll an extra die and ignore the lowest". */
  ignored: boolean
  sourceName: string
}

/** The dice of one state update, thrown together. */
export interface DiceRoll {
  id: string
  dice: readonly RolledDie[]
  createdAt: number
}

/**
 * A target reselection animation (Grip of Chaos, etc.).
 */
export interface TargetReselectedAnimation {
  id: string
  spellOrAbilityName: string
  oldTargetName: string
  newTargetName: string
  sourceName: string
  startTime: number
}

/** One "chosen at random", as the highlight that runs over the board shows it. */
export interface RandomPick {
  sourceId: EntityId | null
  sourceName: string
  candidateIds: readonly EntityId[]
  chosenId: EntityId
  chosenName: string
}

/** A card in a random draw. Null where the viewer sees only its back. */
export interface DrawnFromCard {
  name: string | null
  imageUri: string | null
}

/** Cards of a hand or pile, laid out on the table, out of which the game draws some at random. */
export interface RandomCardDraw {
  sourceName: string | null
  playerId: EntityId
  /** The zone they lie in, to fly out of. */
  zone: string
  cards: readonly DrawnFromCard[]
  /** Which of [cards] are drawn, in the order the highlight finds them, and what they turn out to be. */
  drawn: readonly { index: number; cardId: EntityId | null; face: DrawnFromCard }[]
}

/**
 * The random picks of one update, playing over the board as it was before them. The update itself
 * waits (see `randomPickGate`) until the phase is `released`; `pointing-away` is the moment before it, in
 * which the frame and arrow leave so they never point at a board that has moved on.
 */
export interface RandomPickShow {
  id: number
  picks: readonly (RandomPick | RandomCardDraw)[]
  /** When each pick starts, lands and ends, in ms from the start of the show. */
  timings: readonly PickTiming[]
  phase: 'picking' | 'pointing-away' | 'released'
  /** The player doesn't want to wait: the gate now releases one landing from here. */
  skip: () => void
}

/**
 * A floating number for damage or life gain. `targetIsPlayer` picks which of the two it is:
 * a player's life total, anchored to their life display, or a permanent that was dealt damage,
 * anchored to the card itself — which it tracks, since the board reflows underneath it.
 */
export interface DamageAnimation {
  id: string
  targetId: EntityId
  targetIsPlayer: boolean
  amount: number
  isLifeGain: boolean
  startTime: number
  /** Wait this long once it is on screen, for a blow that is still on its way. */
  afterMs?: number
  /** How much of [amount] came over a blocker with trample; absent when none did. */
  trampled?: number
}

// ============================================================================
// Action Pipeline Types
// ============================================================================

/**
 * A phase in the action pipeline. Computed up front by computePhases().
 */
export type PipelinePhase =
  | { type: 'modalModes' }
  | { type: 'counterDistribution' }
  | { type: 'xSelection' }
  /** "You may pay any amount of mana" as an additional cost (Chorus of the Conclave). */
  | { type: 'additionalManaForCounters' }
  | { type: 'delve' }
  | { type: 'convoke' }
  | { type: 'tapForGeneric' }
  | { type: 'harmonize' }
  | { type: 'manaSource' }
  /**
   * Pays one additional cost. `costIndex` picks it out of `[additionalCostInfo, ...alsoRequired]`
   * for a spell with several selection costs; absent means the first.
   */
  | { type: 'costPayment'; costIndex?: number }
  /**
   * Non-mana escalate (CR 702.120a): pay the escalate cost once for each mode chosen beyond the
   * first. Its own phase rather than a plain `costPayment` because the cost and its count come
   * from `modalEnumeration.additionalCostPerExtraMode` scaled by the modes just picked, not from
   * the action's card-level `additionalCostInfo`. Injected after `modalModes` resolves.
   */
  | { type: 'escalateCost' }
  | { type: 'blightVariable' }
  | { type: 'payXLife' }
  | { type: 'manaColorChoice' }
  | { type: 'targeting' }
  | { type: 'damageDistribution' }

/**
 * Result reported by a phase's confirm handler.
 */
export type PhaseResult =
  | { type: 'modalModes'; chosenModes: number[] }
  | {
      type: 'counterDistribution'
      xValue: number
      /** Typed distribution: each entry removes `count` counters of `counterType` from `entityId`. */
      distributedCounterRemovals: ReadonlyArray<{ entityId: EntityId; counterType: string; count: number }>
    }
  | { type: 'xSelection'; xValue: number; isRepeatCount?: boolean }
  | { type: 'additionalManaForCounters'; amount: number }
  | { type: 'delve'; delvedCards: EntityId[]; modifiedManaCost: string }
  | { type: 'convoke'; convokedCreatures: Record<string, { color: string | null }> }
  | { type: 'tapForGeneric'; tapForGenericPermanents: EntityId[] }
  | { type: 'harmonize'; harmonizeCreature: EntityId | null; reduction: number }
  | { type: 'manaSource'; selectedSources: EntityId[]; phyrexianLifePayments?: string[] }
  | { type: 'costPayment'; costType: string; selectedTargets: EntityId[] }
  | { type: 'blightVariable'; blightAmount: number }
  | { type: 'payXLife'; payXLifeAmount: number }
  | { type: 'manaColorChoice'; color: string }
  | { type: 'targeting'; selectedTargets: EntityId[]; targetGroupCounts?: number[] }
  | { type: 'damageDistribution'; distribution: Record<EntityId, number> }

/**
 * Pipeline coordinator state: tracks the action being built and remaining phases.
 */
export interface ActionPipelineState {
  interactionEpoch: string
  actionInfo: import('../../types').LegalActionInfo
  accumulatedAction: import('../../types').GameAction
  remainingPhases: readonly PipelinePhase[]
}

// ============================================================================
// Slice Creator Type
// ============================================================================

// Forward declaration - actual types are in each slice file
// This type allows slices to access the full store while defining their own subset
export type SliceCreator<T> = StateCreator<GameStore, [], [], T>

// Combined store type - imports from individual slices
// This is forward-declared here and the actual slices import from their own files
export type GameStore = {
  // Connection slice
  connectionStatus: ConnectionStatus
  playerId: EntityId | null
  sessionId: string | null
  pendingTournamentId: string | null
  pendingSpectateGameId: string | null
  aiEnabled: boolean
  availableSets: readonly AvailableSet[]
  onlinePlayers: number | null
  /** True when another tab/device took over this identity; auto-reconnect is stopped. */
  sessionReplaced: boolean
  /** The player's unfinished games, in whichever tab each one is. */
  activeGames: readonly ActiveGame[]
  /** Whether the player's lobby and tournament come to this tab. */
  isHomeTab: boolean
  /** Connected only to watch: a player of its own, who must leave no trace in the real one's storage. */
  isSpectatorTab: boolean
  /** Why this tab's address names a game it isn't showing. */
  tableStatus: TableStatus | null
  /** Set while the server is restarting (see `serverRestart.ts`). */
  serverRestart: ServerRestartState | null
  /** Epoch ms the server came back after a restart; drives the brief "back online" notice. */
  serverBackAt: number | null
  /** Epoch ms an established connection dropped, until it is re-established. */
  connectionLostAt: number | null
  connect: (playerName: string, options?: { spectator?: boolean; home?: boolean }) => void
  disconnect: () => void
  retryConnection: () => void
  /** Show one of the player's own games in this tab, in place of any it was showing. */
  openTable: (gameSessionId: string) => void
  /** The scenario this tab was opened for is over: be the player themselves again. */
  leaveScenario: () => void
  /** The address moved on from the game {@link tableStatus} is about. */
  forgetTableStatus: () => void
  setPendingTournamentId: (lobbyId: string | null) => void
  setPendingSpectateGameId: (gameSessionId: string | null) => void

  // Gameplay slice
  gameState: ClientGameState | null
  interactionEpoch: string | null
  legalActions: readonly LegalActionInfo[]
  pendingDecision: PendingDecision | null
  opponentDecisionStatus: OpponentDecisionStatus | null
  mulliganState: MulliganState | null
  waitingForOpponentMulligan: boolean
  eventLog: readonly LogEntry[]
  gameOverState: GameOverState | null
  lastError: ErrorState | null
  fullControl: boolean
  priorityMode: import('../../types').PriorityModeValue
  stopOverrides: { myTurnStops: Step[]; opponentTurnStops: Step[] }
  nextStopPoint: string | null
  opponentName: string | null
  undoAvailable: boolean
  /** Epoch ms at which an opponent who has the game open in no tab concedes; null while they are here. */
  opponentAwayUntil: number | null
  autoTapEnabled: boolean
  /** Number of spectators currently watching this player's game (0 if none). */
  spectatorCount: number
  /** Names of currently-active spectators (for hover display on the badge). */
  spectatorNames: readonly string[]
  /** The last forced question this client answered for the player, shown as a brief notice. */
  autoAnswerNotice: import('./handlers/autoAnswer').AutoAnswerNotice | null
  dismissAutoAnswerNotice: () => void
  /**
   * Automatic ordering just put several of the player's triggers on the stack in an order they
   * could have chosen — a tip shown once, the first time it happens.
   */
  triggerOrderNotice: { key: number; count: number } | null
  dismissTriggerOrderNotice: () => void
  /** A forced question is waiting to be answered for the player (see `autoAnswer.ts`). */
  autoAnswerPending: boolean
  createGame: (deckList: Record<string, number>, setCode?: string) => void
  createAiGame: (deckList: Record<string, number>, setCode?: string) => void
  joinGame: (sessionId: string, deckList: Record<string, number>) => void
  submitAction: (action: GameAction, interactionEpoch: string | null | undefined) => void
  /** The decision ID must come from the rendered prompt, never from a later store snapshot. */
  submitDecision: (decisionId: string, selectedCards: readonly EntityId[]) => void
  submitTargetsDecision: (decisionId: string, selectedTargets: Record<number, readonly EntityId[]>) => void
  submitOrderedDecision: (decisionId: string, orderedObjects: readonly EntityId[]) => void
  /** Answer an OrderTriggersDecision: the decision's trigger indices, first-to-resolve first. */
  submitTriggerOrder: (decisionId: string, resolutionOrder: readonly number[]) => void
  submitYesNoDecision: (decisionId: string, choice: boolean) => void
  submitNumberDecision: (decisionId: string, number: number) => void
  submitOptionDecision: (decisionId: string, optionIndex: number) => void
  submitReplacementDecision: (decisionId: string, fromIndex: number, toIndex: number) => void
  submitBudgetModalDecision: (decisionId: string, selectedModeIndices: readonly number[]) => void
  submitFlipThrow: (decisionId: string, velocityX: number, velocityY: number, spin: number) => void
  submitDistributeDecision: (decisionId: string, distribution: Record<EntityId, number>) => void
  submitCombatResolutionDecision: (decisionId: string, edges: ReadonlyArray<{ edgeId: string; amount: number }>) => void
  submitColorDecision: (decisionId: string, color: string, colors?: readonly string[]) => void
  submitManaSourcesDecision: (
    decisionId: string,
    selectedSources: readonly EntityId[],
    autoPay: boolean,
    waterbendPermanents?: readonly EntityId[],
    declined?: boolean,
    phyrexianLifePayments?: readonly string[],
  ) => void
  submitCancelDecision: (decisionId: string) => void
  submitSplitPilesDecision: (decisionId: string, piles: readonly (readonly EntityId[])[]) => void
  keepHand: (handIndex?: number) => void
  mulligan: (exileAndRedraw?: boolean, handIndex?: number) => void
  chooseBottomCards: (cardIds: readonly EntityId[]) => void
  toggleMulliganCard: (cardId: EntityId) => void
  /**
   * Concede. During a Magic subgame (CR 729), `subgameOnly` concedes just the subgame — the main
   * game then resumes — instead of the main game as well.
   */
  concede: (subgameOnly?: boolean) => void
  requestUndo: () => void
  toggleAutoTap: () => void
  cancelGame: () => void
  setFullControl: (enabled: boolean) => void
  setPriorityMode: (mode: import('../../types').PriorityModeValue) => void
  toggleNextResponse: () => void
  nextResponseArmed: boolean
  stopsPending: boolean
  toggleStopOverride: (step: Step, isMyTurn: boolean) => void
  setAbilityYield: (cardDefinitionId: string, abilityId: string, kind: YieldKind) => void
  clearAbilityYield: (cardDefinitionId: string, abilityId: string) => void
  clearAllYields: () => void
  returnToMenu: () => void
  setError: (error: ErrorState) => void
  clearError: () => void

  // Lobby slice
  lobbyState: LobbyState | null
  tournamentState: TournamentState | null
  ffaState: FfaState | null
  spectatingState: SpectatingState | null
  createTournamentLobby: (setCodes: string[], format?: TournamentFormat, boosterCount?: number, maxPlayers?: number, pickTimeSeconds?: number, isPublic?: boolean, gameMode?: LobbyGameMode, rules?: GameRules, playingForAnte?: boolean) => void
  joinLobby: (lobbyId: string) => void
  startLobby: () => void
  leaveLobby: () => void
  addAiToLobby: () => void
  removeAiFromLobby: (playerId: string) => void
  /** Host picks what one AI seat plays (premade-decks lobbies — elsewhere it builds from its pool). */
  setLobbyAiDeck: (playerId: string, spec: AiDeckSpec) => void
  stopLobby: () => void
  pickJumpstartPacks: (firstPackId: string, secondPackId: string) => void
  updateLobbySettings: (settings: LobbySettingsUpdate) => void
  /** Disconnected tournament players: playerId -> info */
  disconnectedPlayers: Record<string, { playerName: string; secondsRemaining: number; disconnectedAt: number }>
  readyForNextRound: () => void
  /** Between games of a best-of-three: play `deck` for the rest of the match and ready up. */
  submitMatchDeck: (deck: Readonly<Record<string, number>>, playFirst?: boolean, draftSelections?: DraftSelections) => void
  /** Between games: take back a ready to keep sideboarding. */
  editMatchDeck: () => void
  addExtraRound: () => void
  spectateGame: (gameSessionId: string) => void
  stopSpectating: () => void
  setSpectatingState: (state: SpectatingState | null) => void
  addDisconnectTime: (playerId: string) => void
  kickPlayer: (playerId: string) => void
  leaveTournament: () => void
  /** Submit a deck directly from the lobby (Premade Decks tournament format). */
  submitLobbyDeck: (
    deckList: Record<string, number>,
    commander?: string | null,
    sideboard?: Record<string, number>,
    /** The second commander of a partner pair; ignored without `commander`. */
    secondCommander?: string | null,
    /** The deck's companion (CR 702.139), a sideboard card; null for none. */
    companion?: string | null,
    /** The printings picked for the deck and its commanders, card name → printing. */
    printings?: Readonly<Record<string, PrintingRef>>,
    supplements?: SupplementaryDecks,
  ) => void
  unsubmitLobbyDeck: () => void

  // Quick Game Lobby slice
  quickGameLobbyState: QuickGameLobbyStateMessage | null
  createQuickGameLobby: (vsAi?: boolean, setCode?: string, isPublic?: boolean, format?: DeckFormat, momirBasic?: boolean, ranked?: boolean, playingForAnte?: boolean, freeMulligans?: number) => void
  addQuickGameAi: () => void
  removeQuickGameAi: () => void
  joinQuickGameLobby: (lobbyId: string) => void
  leaveQuickGameLobby: () => void
  submitQuickGameLobbyDeck: (
    deckList: Record<string, number>,
    commander?: string | null,
    sideboard?: Record<string, number>,
    /** The second commander of a partner pair; ignored without `commander`. */
    secondCommander?: string | null,
    /** The deck's companion (CR 702.139), a sideboard card; null for none. */
    companion?: string | null,
    /** The format the deck was built for, or null; see `SubmitQuickGameLobbyDeckMessage.deckFormat`. */
    deckFormat?: string | null,
    /** The printings picked for the deck and its commanders, card name → printing. */
    printings?: Readonly<Record<string, PrintingRef>>,
    supplements?: SupplementaryDecks,
  ) => void
  setQuickGameLobbyReady: (ready: boolean) => void
  setQuickGameLobbySetCode: (setCodes: readonly string[]) => void
  setQuickGameLobbyPublic: (isPublic: boolean) => void
  setQuickGameLobbyRanked: (ranked: boolean) => void
  setQuickGameCommanderVariant: (variant: import('@/types/messages').CommanderVariant) => void
  setQuickGameFreeMulligans: (count: number) => void
  setQuickGameLobbyAnte: (playingForAnte: boolean) => void
  setQuickGameLobbyFormat: (format: DeckFormat | null, momirBasic?: boolean) => void
  /** Host-only: choose what the AI opponent plays (auto / built from sets / an exact list). */
  setQuickGameAiDeck: (spec: AiDeckSpec) => void

  // Matchmaking (lives in the quick-game slice: a confirmed match becomes a quick-game lobby)
  /** The server's last matchmaking status for this player; null before any. */
  matchmaking: MatchmakingStatusMessage | null
  /** An open "match found" prompt, stamped with its arrival time for the local countdown. */
  matchOffer: (MatchFoundMessage & { readonly receivedAt: number }) | null
  /** Searching players per queue; null until first loaded. */
  matchmakingQueues: readonly MatchmakingQueueCount[] | null
  joinMatchmaking: (mode: MatchmakingMode, format: DeckFormat | null, ranked: boolean) => void
  leaveMatchmaking: () => void
  respondToMatch: (accept: boolean) => void
  dismissMatchmakingNotice: () => void

  // Draft slice
  deckBuildingState: DeckBuildingState | null
  createSealedGame: (setCode: string) => void
  joinSealedGame: (sessionId: string) => void
  addCardToDeck: (cardName: string) => void
  removeCardFromDeck: (cardName: string) => void
  clearDeck: () => void
  setLandCount: (landType: string, count: number) => void
  /** Replace the entire deck (non-basic cards as a flat list) and basic land counts. */
  setDeck: (deck: readonly string[], landCounts: Record<string, number>) => void
  /**
   * Set the commander designation for Commander Draft / Sealed lobbies: none, one, or a partner
   * pair (CR 702.124). Further names are ignored.
   */
  setCommanders: (cardNames: readonly string[]) => void
  setDraftSelections: (draftSelections: DraftSelections | undefined) => void
  submitSealedDeck: (draftSelections?: DraftSelections) => void
  unsubmitDeck: () => void
  makePick: (cardNames: string[], draftAction?: number, revision?: number) => void
  winstonTakePile: () => void
  winstonSkipPile: () => void
  gridDraftPick: (selection: string) => void
  // AI assistance (Suggest Pick / Auto-build)
  pickScores: Readonly<Record<string, PickScore>> | null
  recommendedPick: readonly string[]
  aiAssistBusy: boolean
  aiAssistError: string | null
  /** Candidate decks + applied index from the most recent Auto-build, or null. */
  autoBuildResult: AutoBuildResult | null
  /** Selected engine for the draft / deckbuild dropdowns; persists across edits and remounts. */
  draftAdvisorId: string | null
  deckbuildAdvisorId: string | null
  setDraftAdvisorId: (advisorId: string | null) => void
  setDeckbuildAdvisorId: (advisorId: string | null) => void
  /** Per-card scores for the deck-builder pool (name → score/reason), or null. */
  deckCardScores: Readonly<Record<string, PickScore>> | null
  scoreDeckCards: (advisorId?: string) => Promise<void>
  clearDeckCardScores: () => void
  deckCardScoresContext: DeckSnapshot | null
  deckAssistTask: 'build' | 'score' | null
  assistUndo: AssistUndo | null
  applyAssistDeck: (deck: readonly string[], landCounts: Record<string, number>) => void
  undoAssistDeck: () => void
  clearAutoBuildResult: () => void
  clearAiAssistError: () => void
  suggestPick: (advisorId?: string) => Promise<void>
  clearPickSuggestion: () => void
  autoBuildDeck: (advisorId?: string) => Promise<void>
  /** Switch the deck to a different Auto-build candidate (by index into `autoBuildResult.options`). */
  applyAutoBuildOption: (index: number) => void

  // Pipeline slice
  pipelineState: ActionPipelineState | null
  startPipeline: (
    actionInfo: import('../../types').LegalActionInfo,
    options?: { forceManualTap?: boolean },
  ) => void
  advancePipeline: (result: PhaseResult) => void
  cancelPipeline: () => void

  // Board view slice (multiplayer viewed-opponent board + follow-the-action camera)
  viewedOpponentId: EntityId | null
  viewPinned: boolean
  followAction: boolean
  overviewMode: boolean
  collapsedSeats: readonly EntityId[]
  expandedStackCardIds: ReadonlySet<EntityId>
  eliminatedSpectating: boolean
  eliminatedBottomSeatId: EntityId | null
  spectatorBottomSeatId: EntityId | null
  teamByPlayerId: Readonly<Record<EntityId, number>>
  teamSharedLife: boolean
  teamSharedTurns: boolean
  avatarByPlayerId: Readonly<Record<EntityId, string>>
  viewOpponent: (playerId: EntityId, opts?: { pin?: boolean }) => void
  unpinView: () => void
  toggleFollowAction: () => void
  toggleOverviewMode: () => void
  toggleSeatCollapsed: (playerId: EntityId) => void
  setStackExpanded: (cardIds: readonly EntityId[], expanded: boolean) => void
  enterEliminatedSpectate: () => void
  setEliminatedBottomSeat: (playerId: EntityId | null) => void
  followViewTo: (playerId: EntityId) => void
  setSpectatorBottomSeat: (playerId: EntityId | null) => void
  setSeatTeams: (
    teamByPlayerId: Record<EntityId, number>,
    sharedLife?: boolean,
    sharedTurns?: boolean,
  ) => void
  setSeatAvatars: (players: readonly PlayerSeatInfo[]) => void
  resetBoardView: () => void

  // UI slice
  selectedCardId: EntityId | null
  targetingState: TargetingState | null
  combatState: CombatState | null
  xSelectionState: XSelectionState | null
  modalModeSelectionState: ModalModeSelectionState | null
  convokeSelectionState: ConvokeSelectionState | null
  tapForGenericSelectionState: TapForGenericSelectionState | null
  tapForPowerSelectionState: TapForPowerSelectionState | null
  delveSelectionState: DelveSelectionState | null
  manaColorSelectionState: ManaColorSelectionState | null
  decisionSelectionState: DecisionSelectionState | null
  damageDistributionState: DamageDistributionState | null
  lastDamageDistribution: Record<EntityId, number> | null
  distributeState: DistributeState | null
  counterDistributionState: CounterDistributionState | null
  manaSelectionState: ManaSelectionState | null
  hoveredCardId: EntityId | null
  isCardHeld: boolean
  autoTapPreview: readonly EntityId[] | null
  draggingBlockerId: EntityId | null
  draggingAttackerId: EntityId | null
  draggingCardId: EntityId | null
  revealedHandCardIds: readonly EntityId[] | null
  revealedCardsInfo: {
    cardIds: readonly EntityId[]
    cardNames: readonly string[]
    imageUris: readonly (string | null)[]
    source: string | null
    isYourReveal: boolean
    /**
     * Whether each revealed card (parallel to cardIds) belongs to the viewing player. Present when
     * any card isn't the revealing player's own (Psychic Battle, clash, "target player reveals").
     */
    cardOwnerIsYours?: readonly boolean[]
    /**
     * Owner of each revealed card (parallel to cardIds), present alongside [cardOwnerIsYours].
     * Lets the overlay name *whose* cards these are.
     */
    cardOwnerIds?: readonly EntityId[]
    /** Player whose effect revealed the cards, not necessarily their owner; absent for locally-triggered reveals. */
    revealingPlayerId?: EntityId
    /** Reveals by several players were merged; [revealingPlayerId] is only the first of them. */
    multipleRevealers?: boolean
    /** Zone the card came from (e.g., 'Graveyard', 'Exile') when this reveal is a zone transition. */
    fromZone?: string | null
    /** Zone the card moved to (e.g., 'Hand', 'Library') when this reveal is a zone transition. */
    toZone?: string | null
    /** The cards came one by one until these turned up (possibly none); absent for an ordinary reveal. */
    soughtIds?: readonly EntityId[]
  } | null
  opponentAttackerTargets: { selectedAttackers: readonly EntityId[]; attackerTargets: Record<EntityId, EntityId> } | null
  opponentBlockerAssignments: Record<EntityId, EntityId[]> | null
  clashInfo: ClashInfo | null
  voteBoard: VoteBoard | null
  drawAnimations: readonly DrawAnimation[]
  damageAnimations: readonly DamageAnimation[]
  revealAnimations: readonly RevealAnimation[]
  coinFlips: readonly CoinFlip[]
  diceRolls: readonly DiceRoll[]
  flipShow: FlipShow | null
  tableReveal: TableReveal | null
  randomPickShow: RandomPickShow | null
  targetReselectedAnimations: readonly TargetReselectedAnimation[]
  /**
   * Battlefield card ids currently pulsing after being beheld, along with the
   * name of the spell/ability that beheld them. A pulse persists until the
   * stack no longer contains an item with that source name (i.e. the beholding
   * spell has resolved, been countered, or otherwise left the stack). Each
   * pulse also has a minimum floor duration so it stays visible briefly even
   * when the beholding spell auto-resolves without any response.
   */
  beholdPulses: readonly { cardId: EntityId; sourceName: string; floorUntil: number }[]
  selectCard: (cardId: EntityId | null) => void
  hoverCard: (cardId: EntityId | null, position?: { x: number; y: number }, held?: boolean) => void
  startTargeting: (state: TargetingState) => void
  addTarget: (targetId: EntityId) => void
  removeTarget: (targetId: EntityId) => void
  cancelTargeting: (interactionEpoch: string | null) => void
  confirmTargeting: (interactionEpoch: string | null) => void
  goBackTargeting: () => void
  startCombat: (state: CombatState) => void
  toggleAttacker: (creatureId: EntityId) => void
  assignBlocker: (blockerId: EntityId, attackerId: EntityId) => void
  removeBlockerAssignment: (blockerId: EntityId) => void
  clearBlockerAssignments: () => void
  startDraggingBlocker: (blockerId: EntityId) => void
  stopDraggingBlocker: () => void
  startDraggingAttacker: (attackerId: EntityId) => void
  stopDraggingAttacker: () => void
  setAttackTarget: (attackerId: EntityId, targetId: EntityId) => void
  assignDefenderToSelectedAttackers: (defenderId: EntityId) => void
  startDraggingCard: (cardId: EntityId) => void
  stopDraggingCard: () => void
  confirmCombat: (interactionEpoch: string | null) => void
  cancelCombat: (interactionEpoch: string | null) => void
  attackWithAll: () => void
  clearAttackers: () => void
  clearCombat: () => void
  removeBand: (bandIndex: number) => void
  clearBands: () => void
  linkBand: (sourceId: EntityId, targetId: EntityId) => void
  startXSelection: (state: XSelectionState) => void
  updateXValue: (x: number) => void
  cancelXSelection: (interactionEpoch: string | null) => void
  startModalModeSelection: (state: ModalModeSelectionState) => void
  confirmModalModeSelection: (interactionEpoch: string | null, chosenModes: number[]) => void
  cancelModalModeSelection: (interactionEpoch: string | null) => void
  confirmXSelection: (interactionEpoch: string | null) => void
  blightVariableSelectionState: BlightVariableSelectionState | null
  startBlightVariableSelection: (state: BlightVariableSelectionState) => void
  updateBlightVariableX: (x: number) => void
  cancelBlightVariableSelection: (interactionEpoch: string | null) => void
  confirmBlightVariableSelection: (interactionEpoch: string | null) => void
  payXLifeSelectionState: PayXLifeSelectionState | null
  startPayXLifeSelection: (state: PayXLifeSelectionState) => void
  updatePayXLifeX: (x: number) => void
  cancelPayXLifeSelection: (interactionEpoch: string | null) => void
  confirmPayXLifeSelection: (interactionEpoch: string | null) => void
  startConvokeSelection: (state: ConvokeSelectionState) => void
  toggleConvokeCreature: (entityId: EntityId, name: string, payingColor: string | null) => void
  cancelConvokeSelection: (interactionEpoch: string | null) => void
  confirmConvokeSelection: (interactionEpoch: string | null) => void
  startTapForGenericSelection: (state: TapForGenericSelectionState) => void
  toggleTapForGenericPermanent: (entityId: EntityId) => void
  cancelTapForGenericSelection: (interactionEpoch: string | null) => void
  confirmTapForGenericSelection: (interactionEpoch: string | null) => void
  harmonizeSelectionState: HarmonizeSelectionState | null
  startHarmonizeSelection: (state: HarmonizeSelectionState) => void
  toggleHarmonizeCreature: (entityId: EntityId) => void
  cancelHarmonizeSelection: (interactionEpoch: string | null) => void
  confirmHarmonizeSelection: (interactionEpoch: string | null) => void
  startTapForPowerSelection: (state: TapForPowerSelectionState) => void
  toggleTapForPowerCreature: (entityId: EntityId) => void
  setTapForPowerCreatures: (entityIds: readonly EntityId[]) => void
  cancelTapForPowerSelection: (interactionEpoch: string | null) => void
  confirmTapForPowerSelection: (interactionEpoch: string | null) => void
  startDelveSelection: (state: DelveSelectionState) => void
  toggleDelveCard: (entityId: EntityId) => void
  cancelDelveSelection: (interactionEpoch: string | null) => void
  confirmDelveSelection: (interactionEpoch: string | null) => void
  startManaColorSelection: (state: ManaColorSelectionState) => void
  confirmManaColorSelection: (interactionEpoch: string | null, color: string) => void
  cancelManaColorSelection: (interactionEpoch: string | null) => void
  startDecisionSelection: (state: DecisionSelectionState) => void
  toggleDecisionSelection: (cardId: EntityId) => void
  decrementDecisionSelection: (cardId: EntityId) => void
  /** Replace the whole pick at once (quick-select "All" / "Recommended" / "Clear"). Ids outside the pool are dropped. */
  setDecisionSelection: (cardIds: readonly EntityId[]) => void
  cancelDecisionSelection: (decisionId: string) => void
  confirmDecisionSelection: (decisionId: string) => void
  startDamageDistribution: (state: DamageDistributionState) => void
  updateDamageDistribution: (targetId: EntityId, amount: number) => void
  cancelDamageDistribution: (interactionEpoch: string | null) => void
  confirmDamageDistribution: (interactionEpoch: string | null) => void
  initDistribute: (state: DistributeState) => void
  incrementDistribute: (targetId: EntityId) => void
  decrementDistribute: (targetId: EntityId) => void
  confirmDistribute: (decisionId: string) => void
  clearDistribute: () => void
  startCounterDistribution: (state: CounterDistributionState) => void
  incrementCounterRemoval: (entityId: EntityId, counterType: string) => void
  decrementCounterRemoval: (entityId: EntityId, counterType: string) => void
  cancelCounterDistribution: (interactionEpoch: string | null) => void
  confirmCounterDistribution: (interactionEpoch: string | null) => void
  startManaSelection: (actionInfo: LegalActionInfo) => void
  toggleManaSource: (entityId: EntityId) => void
  togglePhyrexianLifePayment: (pipIndex: number) => void
  cancelManaSelection: (interactionEpoch: string | null) => void
  confirmManaSelection: (
    interactionEpoch: string | null,
    selection: ManaSelectionState,
    executeAction: (actionInfo: LegalActionInfo) => void,
  ) => void
  showRevealedHand: (cardIds: readonly EntityId[]) => void
  dismissRevealedHand: () => void
  showRevealedCards: (cardIds: readonly EntityId[], cardNames: readonly string[], imageUris: readonly (string | null)[], source: string | null, isYourReveal: boolean) => void
  dismissRevealedCards: () => void
  dismissClash: () => void
  dismissVoteBoard: () => void
  addDrawAnimation: (animation: DrawAnimation) => void
  removeDrawAnimation: (id: string) => void
  addDamageAnimation: (animation: DamageAnimation) => void
  removeDamageAnimation: (id: string) => void
  addRevealAnimation: (animation: RevealAnimation) => void
  removeRevealAnimation: (id: string) => void
  removeCoinFlip: (id: string) => void
  removeDiceRoll: (id: string) => void
  setFlipShow: (show: FlipShow | null) => void
  dismissTableReveal: () => void
  addTargetReselectedAnimation: (animation: TargetReselectedAnimation) => void
  removeTargetReselectedAnimation: (id: string) => void
  addBeholdPulse: (cardId: EntityId, sourceName: string) => void
  reconcileBeholdPulses: (stackItemNames: readonly string[]) => void
  setAutoTapPreview: (preview: readonly EntityId[] | null) => void
  matchIntro: MatchIntro | null
  setMatchIntro: (intro: MatchIntro) => void
  clearMatchIntro: () => void
  subgameTransition: SubgameTransition | null
  clearSubgameTransition: () => void
}
