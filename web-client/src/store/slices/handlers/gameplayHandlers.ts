/**
 * Handlers for gameplay messages: state updates, mulligan, game lifecycle, and errors.
 */
import type { MessageHandlers } from '@/network/messageHandlers.ts'
import { ErrorCode, ZoneType } from '@/types'
import type { EntityId } from '@/types'
import type { ClientGameState, ClientEvent, DecisionResponse, LegalActionInfo, PendingDecision, OpponentDecisionStatus, PriorityModeValue, Step, CardFlippedOntoBattlefieldEvent } from '@/types'
import type { FlipShow } from '../types'
import { trackEvent, setInGame } from '@/utils/analytics.ts'
import { applyStateDelta } from '@/network/deltaApplicator.ts'
import { getWebSocket, clearLobbyId, requestReauth } from '../shared'
import { keepAttackerPreview, keepBlockerPreview } from './combatPreview'
import { CLEARED_PIPELINE_SELECTIONS, isActionStillOffered } from '../ui/pipelineSlice'
import type { SetState, GetState } from './types'
import { useTableTalkStore } from '@/store/tableTalkStore'
import { setHoverPosition } from '@/store/hoverPosition'
import { getPreferences, usePreferences } from '@/store/preferencesStore'
import { autoAnswerFor, scheduleAutoAnswer } from './autoAnswer'
import { diceRollFrom } from './diceRoll'
import { battlefieldChanged, planZoneMoves } from '@/components/animations/zoneMoves/planZoneMoves'
import { captureBoard, captureLeavingCards, playZoneMoves } from '@/components/animations/zoneMoves/playZoneMoves'
import { createSetPriorityModeMessage, createSetStopOverridesMessage, createSetTriggerOrderingMessage } from '@/types'
import type {
  LogEntry,
  DrawAnimation,
  DamageAnimation,
  RevealAnimation,
  CoinFlipAnimation,
  TargetReselectedAnimation,
  GameStore,
  SubgameTransition,
} from '../types'

/**
 * Extract the relevant player ID from an event for log coloring.
 */
function getEventPlayerId(event: { type: string; playerId?: string; casterId?: string; controllerId?: string; attackingPlayerId?: string; viewingPlayerId?: string; revealingPlayerId?: string; activePlayerId?: string; newControllerId?: string; startingPlayerId?: string; newHolderId?: string; newOwnerId?: string }): EntityId | null {
  switch (event.type) {
    case 'lifeChanged': return event.playerId as EntityId
    case 'cardDrawn': return event.playerId as EntityId
    case 'cardDiscarded': return event.playerId as EntityId
    case 'manaAdded': return event.playerId as EntityId
    case 'playerLost': return event.playerId as EntityId
    case 'spellCast': return event.casterId as EntityId
    case 'permanentEntered': return event.controllerId as EntityId
    case 'creatureAttacked': return event.attackingPlayerId as EntityId
    case 'handLookedAt': return event.viewingPlayerId as EntityId
    case 'handRevealed': return event.revealingPlayerId as EntityId
    case 'cardsRevealed': return event.revealingPlayerId as EntityId
    case 'turnedFaceUp': return event.controllerId as EntityId
    case 'mutated': return event.controllerId as EntityId
    case 'transformed': return event.controllerId as EntityId
    case 'variantDeck':
    case 'dieRolled':
    case 'coinFlipped': return event.playerId as EntityId
    case 'turnChanged': return event.activePlayerId as EntityId
    case 'gameRestarted': return event.startingPlayerId as EntityId
    case 'subgameStarted': return event.startingPlayerId as EntityId
    case 'permanentsSacrificed': return event.playerId as EntityId
    case 'cardCycled': return event.playerId as EntityId
    case 'libraryShuffled': return event.playerId as EntityId
    case 'initiativeTaken': return event.newHolderId as EntityId
    case 'venturedIntoDungeon': return event.playerId as EntityId
    case 'dungeonCompleted': return event.playerId as EntityId
    case 'controlChanged': return event.newControllerId as EntityId
    case 'ownershipChanged': return event.newOwnerId as EntityId
    case 'decisionMade': return event.playerId as EntityId
    default: return null
  }
}

/**
 * True when every revealed card ID is present in the given SelectCards decision's
 * selectable + non-selectable options. Used to suppress a redundant reveal overlay
 * for the caster when the selection modal already displays the revealed cards.
 */
function isRevealCoveredBySelectDecision(
  revealedIds: readonly EntityId[],
  options: readonly EntityId[],
  nonSelectableOptions: readonly EntityId[]
): boolean {
  if (revealedIds.length === 0) return false
  const covered = new Set<EntityId>([...options, ...nonSelectableOptions])
  return revealedIds.every((id) => covered.has(id))
}

/**
 * Map a game log the server has resent into log entries, reusing the entries already built for
 * the prefix. The log is append-only, so everything but the new tail is unchanged — rebuilding
 * it wholesale meant every click late in a game re-mapped hundreds of entries it had already
 * mapped. Falls back to a full rebuild if the log ever shrinks (a new game, or an undo).
 */
function appendGameLogTail(
  existing: readonly LogEntry[],
  gameLog: readonly ClientEvent[] | undefined
): readonly LogEntry[] {
  const log = gameLog ?? []
  if (log.length === existing.length) return existing
  const reusable = log.length > existing.length ? existing.length : 0
  const entries: LogEntry[] = reusable > 0 ? existing.slice(0, reusable) : []
  const now = Date.now()
  for (let i = reusable; i < log.length; i++) {
    const e = log[i] as { type: string; description: string; playerId?: string; casterId?: string; controllerId?: string; attackingPlayerId?: string; viewingPlayerId?: string; revealingPlayerId?: string; activePlayerId?: string; newControllerId?: string; startingPlayerId?: string; newHolderId?: string }
    entries.push({
      description: e.description,
      playerId: getEventPlayerId(e),
      timestamp: now,
      type: getEventLogType(e.type),
    })
  }
  return entries
}

function getEventLogType(eventType: string): 'action' | 'turn' | 'combat' | 'system' {
  switch (eventType) {
    case 'turnChanged':
    case 'gameRestarted':
    case 'subgameStarted':
    case 'subgameEnded': return 'turn'
    case 'creatureAttacked':
    case 'creatureBlocked': return 'combat'
    case 'abilityFizzled':
    case 'abilityAutoAnswered':
    case 'triggersOrderedAutomatically':
    case 'gameEnded':
    case 'playerLost': return 'system'
    default: return 'action'
  }
}

type RawCardsRevealedEvent = {
  type: 'cardsRevealed'
  revealingPlayerId: EntityId
  cardIds: readonly EntityId[]
  cardNames: readonly string[]
  imageUris: readonly (string | null)[]
  source: string | null
  cardOwnerIds?: readonly EntityId[]
  /** Client-side only: set by [mergeCardsRevealedEvents] when the merged events' revealers differ. */
  multipleRevealers?: boolean
  fromZone?: string | null
  toZone?: string | null
}

/**
 * Merge every cardsRevealed event in a state update into one overlay payload. A single
 * resolution can reveal cards more than once (e.g. a creature exploring twice), and the
 * overlay can only show one reveal — so combine them rather than dropping all but the first.
 *
 * Fields that disagree across events degrade gracefully: mixed sources → no source label,
 * mixed zone transitions → plain reveal, mixed revealers → per-card owner attribution
 * (the same mechanism multi-player reveals like Psychic Battle already use). A card
 * revealed twice in the same update is shown once.
 */
function mergeCardsRevealedEvents(
  events: readonly RawCardsRevealedEvent[]
): RawCardsRevealedEvent | undefined {
  if (events.length <= 1) return events[0]

  const first = events[0]!
  const sameRevealer = events.every((e) => e.revealingPlayerId === first.revealingPlayerId)
  const needOwners = !sameRevealer || events.some((e) => e.cardOwnerIds && e.cardOwnerIds.length > 0)
  const sources = [...new Set(events.map((e) => e.source).filter((s): s is string => s != null))]
  const sameTransition = events.every(
    (e) => (e.fromZone ?? null) === (first.fromZone ?? null) && (e.toZone ?? null) === (first.toZone ?? null)
  )

  const seen = new Set<EntityId>()
  const cardIds: EntityId[] = []
  const cardNames: string[] = []
  const imageUris: (string | null)[] = []
  const cardOwnerIds: EntityId[] = []
  for (const e of events) {
    e.cardIds.forEach((id, i) => {
      if (seen.has(id)) return
      seen.add(id)
      cardIds.push(id)
      cardNames.push(e.cardNames[i] ?? 'Unknown Card')
      imageUris.push(e.imageUris[i] ?? null)
      cardOwnerIds.push(e.cardOwnerIds?.[i] ?? e.revealingPlayerId)
    })
  }

  return {
    type: 'cardsRevealed',
    revealingPlayerId: first.revealingPlayerId,
    cardIds,
    cardNames,
    imageUris,
    source: sources.length === 1 ? sources[0]! : null,
    ...(needOwners ? { cardOwnerIds } : {}),
    ...(sameRevealer ? {} : { multipleRevealers: true }),
    fromZone: sameTransition ? first.fromZone ?? null : null,
    toZone: sameTransition ? first.toZone ?? null : null,
  }
}

/**
 * Battlefield permanents that were already public before this update: on the battlefield both
 * before it and after it. A revealed card in this set is pulsed in place instead of shown in the
 * reveal overlay.
 *
 * Testing only the new state is wrong for a card the same resolution revealed *and* put onto the
 * battlefield ("reveal cards until you reveal a creature card, put it onto the battlefield"): it
 * was hidden in the library when it was revealed, and the overlay then showed every revealed card
 * except the one that stopped the reveal. With no previous state (the first update after a
 * connect) the new state alone is the best available answer.
 */
export function battlefieldIdsAlreadyPublic(
  previous: ClientGameState | null,
  current: ClientGameState
): ReadonlySet<EntityId> {
  const battlefieldIdsOf = (s: ClientGameState): EntityId[] =>
    s.zones.filter((z) => z.zoneId.zoneType === 'Battlefield').flatMap((z) => z.cardIds)
  const before = new Set<EntityId>(battlefieldIdsOf(previous ?? current))
  return new Set(battlefieldIdsOf(current).filter((id) => before.has(id)))
}

/**
 * Drop the draws everyone saw coming: a card already face up on top of its library before this
 * update (Courser of Kruphix, Lantern of Insight). Only cards turned over and drawn within the
 * update are news for the reveal overlay. That can only be a player's first library → hand reveal,
 * and it is matched by name because a card gets a new ID in an opponent's hand.
 */
export function withoutKnownDraws<
  T extends Pick<RawCardsRevealedEvent, 'revealingPlayerId' | 'cardNames' | 'fromZone' | 'toZone'>,
>(events: readonly T[], previous: ClientGameState | null): readonly T[] {
  const seen = new Set<EntityId>()
  return events.filter((e) => {
    if (e.fromZone !== ZoneType.LIBRARY || e.toZone !== ZoneType.HAND || seen.has(e.revealingPlayerId)) return true
    seen.add(e.revealingPlayerId)
    const library = previous?.zones.find(
      (z) => z.zoneId.zoneType === ZoneType.LIBRARY && z.zoneId.ownerId === e.revealingPlayerId
    )
    const topId = library?.positions?.[0] === 0 ? library.cardIds[0] : undefined
    const topName = topId && previous?.cards[topId]?.name
    return !(topName && e.cardNames.length === 1 && e.cardNames[0] === topName)
  })
}

/**
 * Common state update fields shared by both full and delta update messages.
 */
interface StateUpdateEnvelope {
  readonly interactionEpoch?: string | null
  readonly events: readonly ClientEvent[]
  readonly legalActions: readonly LegalActionInfo[]
  readonly pendingDecision?: PendingDecision
  readonly nextStopPoint?: string | null
  readonly opponentDecisionStatus?: OpponentDecisionStatus | null
  readonly stopOverrides?: { readonly myTurnStops: readonly string[]; readonly opponentTurnStops: readonly string[] } | null
  readonly undoAvailable?: boolean
  readonly priorityMode?: PriorityModeValue | null
  readonly nextResponseArmed?: boolean
  readonly autoAnswer?: DecisionResponse | null
  readonly autoAnswerPublic?: boolean
}

/** A replaced timeline invalidates every partially built action in the same store update. */
const CLEARED_ACTION_SELECTIONS = {
  selectedCardId: null,
  pipelineState: null,
  targetingState: null,
  modalModeSelectionState: null,
  xSelectionState: null,
  blightVariableSelectionState: null,
  payXLifeSelectionState: null,
  convokeSelectionState: null,
  tapForGenericSelectionState: null,
  harmonizeSelectionState: null,
  tapForPowerSelectionState: null,
  delveSelectionState: null,
  manaSelectionState: null,
  manaColorSelectionState: null,
  decisionSelectionState: null,
  damageDistributionState: null,
  lastDamageDistribution: null,
  distributeState: null,
  counterDistributionState: null,
  combatState: null,
  draggingBlockerId: null,
  draggingAttackerId: null,
  draggingCardId: null,
  opponentAttackerTargets: null,
  opponentBlockerAssignments: null,
} as const

/**
 * A cast or activation the player is still building client-side that the game has moved past.
 *
 * The interaction epoch only changes when undo replaces the timeline, so a same-epoch update keeps
 * a half-built action — which is right while the server is still offering it (a delta that doesn't
 * touch it). But the game can move on underneath a pipeline: a card clicked from the previous
 * update's actions just after passing priority, or a response that resolves while the player is
 * still picking. Once the server stops offering the action, its targeting banner and phase
 * pickers are answering nothing, and they would otherwise stay on screen until a reload.
 */
function isPipelineOutpaced(
  state: { pipelineState: GameStore['pipelineState']; targetingState: GameStore['targetingState'] },
  legalActions: readonly LegalActionInfo[],
): boolean {
  if (state.pipelineState == null) return state.targetingState != null
  return !isActionStillOffered(state.pipelineState.actionInfo.action, legalActions)
}

/**
 * The transient animation queues, emptied together. Every one of these layers sits far above the
 * result overlay in the stacking order (they're meant to clear modals), so once the game is over
 * they keep floating numbers and reveals on top of the Victory/Defeat card — narrating an exchange
 * whose outcome the player has already been told. Cleared rather than merely hidden: a layer that
 * stops rendering never runs its own completion callback, so the entries would outlive the game.
 */
const CLEARED_ANIMATIONS = {
  drawAnimations: [],
  damageAnimations: [],
  revealAnimations: [],
  coinFlipAnimations: [],
  diceRolls: [],
  flipShow: null,
  targetReselectedAnimations: [],
} as const

/**
 * Process a state update — shared between full StateUpdate and StateDeltaUpdate.
 * Takes the resolved (full) ClientGameState and the envelope fields.
 */
/**
 * Stamp the seat → team map from the state's own team fields, unless it already matches. In the
 * overwhelmingly common non-team game no seat carries a `teamIndex`, so this settles into
 * comparing two empty maps and returning without ever writing to the store.
 *
 * Exported for its own tests: this is the whole of the reconnect fix, and the bug it replaced
 * (team state riding only on the one-shot game-start roster) is an easy one to reintroduce.
 */
export function syncSeatTeams(state: ClientGameState, get: GetState): void {
  const next: Record<EntityId, number> = {}
  for (const p of state.players) {
    if (p.teamIndex != null) next[p.playerId] = p.teamIndex
  }
  const sharedLife = state.players.some((p) => p.teamSharedLife === true)
  const sharedTurns = state.players.some((p) => p.teamSharedTurns === true)
  const store = get()
  const current = store.teamByPlayerId
  const keys = Object.keys(next)
  if (
    keys.length === Object.keys(current).length &&
    keys.every((k) => current[k as EntityId] === next[k as EntityId]) &&
    store.teamSharedLife === sharedLife &&
    store.teamSharedTurns === sharedTurns
  ) {
    return
  }
  store.setSeatTeams(next, sharedLife, sharedTurns)
}

/**
 * The interstitial for a subgame that began or ended in [events] (CR 729), if any — the last such
 * event wins, so a subgame that ended in the same update it began announces its end. The spell's
 * art comes from whichever state still describes the subgame: the new one as it starts, the
 * previous one as it ends.
 */
function subgameTransitionFor(
  events: readonly ClientEvent[],
  next: ClientGameState,
  previous: ClientGameState | null,
): SubgameTransition | null {
  const event = [...events].reverse().find((e) => e.type === 'subgameStarted' || e.type === 'subgameEnded')
  if (!event) return null
  const nameOf = (id: EntityId) =>
    id === next.viewingPlayerId ? 'You' : next.players.find((p) => p.playerId === id)?.name ?? 'Opponent'
  if (event.type === 'subgameStarted') {
    const creator = next.subgame?.waitingGames[next.subgame.waitingGames.length - 1]
    return {
      kind: 'start',
      depth: event.depth,
      sourceName: event.sourceName ?? null,
      sourceImageUri: creator?.sourceImageUri ?? null,
      firstPlayerName: nameOf(event.startingPlayerId),
      youGoFirst: event.startingPlayerId === next.viewingPlayerId,
    }
  }
  if (event.type !== 'subgameEnded') return null
  const creator = previous?.subgame?.waitingGames[previous.subgame.waitingGames.length - 1]
  return {
    kind: 'end',
    depth: event.depth,
    sourceName: event.sourceName ?? null,
    sourceImageUri: creator?.sourceImageUri ?? null,
    winnerNames: event.winnerIds.map(nameOf),
    youWon: event.youWon === true,
    nonWinnerNames: event.nonWinnerIds.map(nameOf),
  }
}

function processStateUpdate(
  resolvedState: ClientGameState,
  msg: StateUpdateEnvelope,
  set: SetState,
  get: GetState
): void {
  const { playerId, addBeholdPulse, reconcileBeholdPulses, gameOverState } = get()
  // A final state update can land after the GameOver message. Queueing its animations would put
  // them straight back on top of the overlay CLEARED_ANIMATIONS just emptied. An eliminated player
  // who chooses to keep watching clears gameOverState, and their animations resume with it.
  const suppressAnimations = gameOverState !== null

  // Two-Headed Giant (CR 810) / Team vs. Team (CR 808): re-derive the seat → team map from the
  // state itself. The game-start roster also carries it, but that message is a one-shot — a
  // client that joined by *reconnecting* (hotseat, a scenario, a dropped connection resuming)
  // never receives it and would render a team game as a free-for-all. Doing it here covers every
  // entry path with one write, and it's a no-op (reference-stable) once the map already matches.
  syncSeatTeams(resolvedState, get)

  // A Magic subgame beginning or ending (CR 729) turns the table into a different game; announce it.
  const subgameTransition = subgameTransitionFor(msg.events, resolvedState, get().gameState)
  if (subgameTransition) {
    // The hovered or selected card belongs to the game being left. Its hand may have unmounted
    // under the cursor (the subgame opens on its mulligan), so no mouse-leave ever cleared it, and
    // the card would pop up again as a stray preview the moment that game came back.
    setHoverPosition(null)
    set({
      hoveredCardId: null,
      isCardHeld: false,
      selectedCardId: null,
      ...(suppressAnimations ? {} : { subgameTransition }),
    })
  }

  // Animations spawned by this update are collected here and committed with the state itself,
  // in one store write. Each separate write re-runs every subscriber's selector across the
  // whole board — a combat update that draws a card and changes two life totals used to cost
  // four of those passes before anything could paint.
  const newDrawAnimations: DrawAnimation[] = []
  const newDamageAnimations: DamageAnimation[] = []
  const newRevealAnimations: RevealAnimation[] = []
  const newCoinFlipAnimations: CoinFlipAnimation[] = []
  const newTargetReselectedAnimations: TargetReselectedAnimation[] = []

  // Check for hand reveal events
  const handLookedAtEvent = msg.events.find(
    (e) => e.type === 'handLookedAt'
  ) as { type: 'handLookedAt'; cardIds: readonly EntityId[] } | undefined

  const handRevealedEvent = msg.events.find(
    (e) => e.type === 'handRevealed' && (e as { revealingPlayerId: EntityId }).revealingPlayerId !== playerId
  ) as { type: 'handRevealed'; cardIds: readonly EntityId[] } | undefined

  const cardsRevealedEvents = withoutKnownDraws(
    msg.events.filter((e) => e.type === 'cardsRevealed') as RawCardsRevealedEvent[],
    get().gameState
  )

  // A single resolution can reveal more than once (e.g. Defossilize's creature explores
  // twice → two cardsRevealed events in one update). Merge them into one overlay payload
  // instead of taking the first and silently dropping the rest.
  const cardsRevealedEventRaw = mergeCardsRevealedEvents(cardsRevealedEvents)

  // The event carries per-card owners when any card isn't the revealing player's own (Psychic
  // Battle, "target player reveals a card"); derive a "belongs to the viewing player?" flag per
  // card so the overlay can say whose cards they are.
  const cardsRevealedEvent = cardsRevealedEventRaw
    ? {
        ...cardsRevealedEventRaw,
        ...(cardsRevealedEventRaw.cardOwnerIds && cardsRevealedEventRaw.cardOwnerIds.length > 0
          ? { cardOwnerIsYours: cardsRevealedEventRaw.cardOwnerIds.map((ownerId) => ownerId === playerId) }
          : {}),
      }
    : undefined

  const faceDownCastByOpponent = msg.events.some(
    (e) => e.type === 'spellCast' &&
      (e as { casterId?: EntityId; spellName?: string }).casterId !== playerId &&
      (e as { spellName?: string }).spellName === 'Face-down creature'
  )

  // Partition revealed cards into battlefield vs. other zones. Battlefield cards are already
  // public info, so instead of the reveal overlay (which misrepresents them as hidden→shown)
  // we pulse the permanent in place. Cards still hidden (hand) use the existing overlay.
  //
  // Exception: zone-transition reveals (fromZone/toZone set — e.g., graveyard → battlefield
  // via reanimation) always use the overlay so the opponent sees *what* came back and *why*.
  const battlefieldCardIds = new Set<EntityId>(
    resolvedState.zones
      .filter((z) => z.zoneId.zoneType === 'Battlefield')
      .flatMap((z) => z.cardIds)
  )
  const alreadyPublicIds = battlefieldIdsAlreadyPublic(get().gameState, resolvedState)
  const isZoneTransitionReveal = !!(cardsRevealedEvent?.fromZone && cardsRevealedEvent?.toZone)
  const beheldBattlefieldIds = cardsRevealedEvent && !isZoneTransitionReveal
    ? cardsRevealedEvent.cardIds.filter((id) => alreadyPublicIds.has(id))
    : []
  const revealOverlayIndices = cardsRevealedEvent
    ? isZoneTransitionReveal
      ? cardsRevealedEvent.cardIds.map((_, i) => i)
      : cardsRevealedEvent.cardIds
          .map((id, i) => (alreadyPublicIds.has(id) ? -1 : i))
          .filter((i) => i >= 0)
    : []
  const filteredReveal = cardsRevealedEvent && revealOverlayIndices.length > 0
    ? {
        ...cardsRevealedEvent,
        cardIds: revealOverlayIndices.map((i) => cardsRevealedEvent.cardIds[i]!),
        cardNames: revealOverlayIndices.map((i) => cardsRevealedEvent.cardNames[i]!),
        imageUris: revealOverlayIndices.map((i) => cardsRevealedEvent.imageUris[i]!),
        ...(cardsRevealedEvent.cardOwnerIsYours
          ? { cardOwnerIsYours: revealOverlayIndices.map((i) => cardsRevealedEvent.cardOwnerIsYours![i]!) }
          : {}),
        ...(cardsRevealedEvent.cardOwnerIds && cardsRevealedEvent.cardOwnerIds.length > 0
          ? { cardOwnerIds: revealOverlayIndices.map((i) => cardsRevealedEvent.cardOwnerIds![i]!) }
          : {}),
      }
    : null

  const currentVisibleHandCardIds = new Set<EntityId>(
    resolvedState.zones
      .filter((z) => z.zoneId.zoneType === ZoneType.HAND)
      .flatMap((z) => z.cardIds)
      .filter((id) => resolvedState.cards[id] != null)
  )

  const filterCurrentVisibleHandIds = (cardIds: readonly EntityId[]): readonly EntityId[] =>
    cardIds.filter((id) => currentVisibleHandCardIds.has(id))

  if (cardsRevealedEvent && beheldBattlefieldIds.length > 0 && cardsRevealedEvent.source) {
    for (const id of beheldBattlefieldIds) {
      addBeholdPulse(id, cardsRevealedEvent.source)
    }
  }

  // Clear any pulses whose beholding spell/ability has left the stack (resolved,
  // countered, or otherwise gone). Runs on every state update so the pulse tracks
  // the lifetime of the stack item that caused it.
  const stackZone = resolvedState.zones.find((z) => z.zoneId.zoneType === 'Stack')
  const stackItemNames = (stackZone?.cardIds ?? [])
    .map((id) => resolvedState.cards[id]?.name)
    .filter((n): n is string => typeof n === 'string')
  reconcileBeholdPulses(stackItemNames)

  // Process card draw events for animations
  const cardDrawnEvents = msg.events.filter((e) => e.type === 'cardDrawn') as {
    type: 'cardDrawn'
    playerId: EntityId
    cardId: EntityId | null
    cardName: string | null
  }[]

  cardDrawnEvents.forEach((event, index) => {
    const isOpponent = event.playerId !== playerId
    const card = event.cardId ? resolvedState.cards[event.cardId] : undefined
    newDrawAnimations.push({
      id: `draw-${event.cardId ?? event.playerId}-${Date.now()}-${index}`,
      cardId: event.cardId,
      cardName: event.cardName,
      imageUri: card?.imageUri ?? null,
      playerId: event.playerId,
      isOpponent,
      startTime: Date.now() + index * 100,
    })
  })

  // Process life changed events for animations
  const lifeChangedEvents = msg.events.filter(
    (e) => e.type === 'lifeChanged' && (e as { change: number }).change !== 0
  ) as {
    type: 'lifeChanged'
    playerId: EntityId
    change: number
  }[]

  const playerLifeChanges = new Map<EntityId, { damage: number; lifeGain: number }>()
  lifeChangedEvents.forEach((event) => {
    const current = playerLifeChanges.get(event.playerId) ?? { damage: 0, lifeGain: 0 }
    if (event.change < 0) {
      current.damage += Math.abs(event.change)
    } else {
      current.lifeGain += event.change
    }
    playerLifeChanges.set(event.playerId, current)
  })

  let animIndex = 0
  playerLifeChanges.forEach((changes, targetPlayerId) => {
    if (changes.damage > 0) {
      newDamageAnimations.push({
        id: `life-${targetPlayerId}-${Date.now()}-damage`,
        targetId: targetPlayerId,
        targetIsPlayer: true,
        amount: changes.damage,
        isLifeGain: false,
        startTime: Date.now() + animIndex * 50,
      })
      animIndex++
    }
    if (changes.lifeGain > 0) {
      newDamageAnimations.push({
        id: `life-${targetPlayerId}-${Date.now()}-gain`,
        targetId: targetPlayerId,
        targetIsPlayer: true,
        amount: changes.lifeGain,
        isLifeGain: true,
        startTime: Date.now() + animIndex * 50,
      })
      animIndex++
    }
  })

  // Damage dealt to a permanent — creature, planeswalker, battle. The player half of `damageDealt`
  // is deliberately skipped: `lifeChanged` above already covers it, and it covers it more
  // truthfully, since damage can be prevented or redirected on its way to becoming life loss.
  // Without this a blocked creature's only feedback is its toughness quietly recolouring, so a
  // trade in a crowded combat is easy to miss entirely.
  const permanentDamageEvents = msg.events.filter(
    (e) => e.type === 'damageDealt' &&
      !(e as { targetIsPlayer: boolean }).targetIsPlayer &&
      (e as { amount: number }).amount > 0
  ) as {
    type: 'damageDealt'
    targetId: EntityId
    amount: number
  }[]

  // One permanent can be dealt damage several times in a single update — an attacker blocked by
  // two creatures takes one event per blocker. Sum them into a single number: "-5" reads as the
  // trade it is, where three floaters stacked on one card just read as noise.
  const permanentDamage = new Map<EntityId, number>()
  permanentDamageEvents.forEach((event) => {
    permanentDamage.set(event.targetId, (permanentDamage.get(event.targetId) ?? 0) + event.amount)
  })

  permanentDamage.forEach((amount, targetId) => {
    // Only permanents that survived the damage get a number, and it's not a compromise for the
    // sake of anchoring it: a creature that died already announced itself by leaving the board,
    // which is a far louder signal than any floater. The number is for the case with no other
    // feedback — damage marked on something that's still standing. Skipping the dead ones also
    // means no floater can outlive the card it belongs to and end up labelling a stranger.
    if (!battlefieldCardIds.has(targetId)) return
    newDamageAnimations.push({
      id: `damage-${targetId}-${Date.now()}`,
      targetId,
      targetIsPlayer: false,
      amount,
      isLifeGain: false,
      // Combat damage is dealt simultaneously (CR 510.2), so these don't stagger the way the
      // per-player life floaters do — the whole exchange lands on one beat.
      startTime: Date.now(),
    })
  })

  // Process morph face-up events for reveal animations
  const turnedFaceUpEvents = msg.events.filter((e) => e.type === 'turnedFaceUp') as {
    type: 'turnedFaceUp'
    cardId: EntityId
    cardName: string
    controllerId: EntityId
  }[]

  turnedFaceUpEvents.forEach((event, index) => {
    const isOpponent = event.controllerId !== playerId
    const card = resolvedState.cards[event.cardId]
    newRevealAnimations.push({
      id: `reveal-${event.cardId}-${Date.now()}-${index}`,
      cardName: event.cardName,
      imageUri: card?.imageUri ?? null,
      isOpponent,
      startTime: Date.now() + index * 200,
    })
  })

  // Process coin flip events for animations
  const coinFlipEvents = msg.events.filter((e) => e.type === 'coinFlipped') as {
    type: 'coinFlipped'
    playerId: EntityId
    heads: boolean
    won: boolean | null
    sourceId: EntityId
    sourceName: string
    ignored?: boolean
  }[]

  // Coins that were flipped together are shown together, fanned out across the screen rather than
  // stacked on the centre — a Krark's Thumb flip is always at least two coins, and the point of
  // showing the ignored ones is that the player can see what was really flipped.
  coinFlipEvents.forEach((event, index) => {
    const isOpponent = event.playerId !== playerId
    newCoinFlipAnimations.push({
      id: `coin-${event.sourceId}-${Date.now()}-${index}`,
      sourceName: event.sourceName,
      heads: event.heads,
      won: event.won,
      isOpponent,
      startTime: Date.now() + index * 200,
      ignored: event.ignored ?? false,
      laneIndex: index,
      laneCount: coinFlipEvents.length,
    })
  })

  const diceRoll = diceRollFrom(msg.events, playerId)

  // A dexterity flip (Chaos Orb): join the thrower's own in-flight show, or start the replay on
  // every other client. The event carries the table as it lay, since the board it changed is gone.
  const flipEvent = msg.events.find((e) => e.type === 'cardFlippedOntoBattlefield') as
    | CardFlippedOntoBattlefieldEvent
    | undefined
  let newFlipShow: FlipShow | null = null
  if (flipEvent && !suppressAnimations) {
    const result = {
      landing: flipEvent.landing,
      turnedOver: flipEvent.turnedOver,
      touched: flipEvent.touched,
      affected: flipEvent.affected,
    }
    const inFlight = get().flipShow
    newFlipShow =
      inFlight && inFlight.isYours && inFlight.result === null && inFlight.flipperId === flipEvent.playerId
        ? { ...inFlight, table: flipEvent.table, result }
        : {
            id: `flip-${flipEvent.playerId}-${Date.now()}`,
            table: flipEvent.table,
            sourceName: flipEvent.sourceName,
            sourceImageUri: flipEvent.sourceImageUri,
            flipperId: flipEvent.playerId,
            isYours: flipEvent.playerId === playerId,
            aim: null,
            result,
            startedAt: Date.now(),
          }
  }

  // Process target reselection events for animations
  const targetReselectedEvents = msg.events.filter((e) => e.type === 'targetReselected') as {
    type: 'targetReselected'
    spellOrAbilityName: string
    oldTargetName: string
    newTargetName: string
    sourceName: string
  }[]

  targetReselectedEvents.forEach((event, index) => {
    newTargetReselectedAnimations.push({
      id: `reselect-${Date.now()}-${index}`,
      spellOrAbilityName: event.spellOrAbilityName,
      oldTargetName: event.oldTargetName,
      newTargetName: event.newTargetName,
      sourceName: event.sourceName,
      startTime: Date.now() + index * 200,
    })
  })

  // Sync stop overrides from server echo
  const serverOverrides = msg.stopOverrides
    ? {
        myTurnStops: msg.stopOverrides.myTurnStops as unknown as Step[],
        opponentTurnStops: msg.stopOverrides.opponentTurnStops as unknown as Step[],
      }
    : undefined

  // While two edits are in flight, an older echo must not undo the later selection.
  const { stopsPending, stopOverrides } = get()
  const confirmedStops = serverOverrides && (!stopsPending || 'state' in msg ||
    (['myTurnStops', 'opponentTurnStops'] as const).every(key =>
      stopOverrides[key].length === serverOverrides[key].length &&
      stopOverrides[key].every(step => serverOverrides[key].includes(step))))

  // Sync priority mode from server echo
  const serverPriorityMode = msg.priorityMode ?? undefined

  // Every gate in the live-submission mechanism fails closed on a null epoch: no action can be
  // submitted, no pipeline or combat declaration can even start. A board that renders but accepts
  // nothing is the worst possible failure mode, so say so instead of going quietly inert.
  if (msg.interactionEpoch == null) {
    console.error('State update carried no interactionEpoch — this client cannot submit actions.')
    get().setError({
      code: ErrorCode.INTERNAL_ERROR,
      message: 'Lost sync with the server. Reload to keep playing.',
      timestamp: Date.now(),
    })
  }

  // A question with one legal answer, which the server answered for us: never put it in front of
  // the player — not even for a frame — and send that answer after a short delay instead.
  const autoAnswer = autoAnswerFor(
    msg.pendingDecision,
    msg.autoAnswer,
    getPreferences().gameplay,
    msg.autoAnswerPublic === true
  )

  // Cards leaving the board or the stack are copied while they are still drawn; the commit below
  // removes them.
  const leavingCards = suppressAnimations
    ? []
    : captureLeavingCards(planZoneMoves(msg.events, get().gameState, resolvedState))
  const boardBefore = !suppressAnimations && msg.events.length > 0 && battlefieldChanged(get().gameState, resolvedState)
    ? captureBoard()
    : null

  set((state) => ({
    gameState: resolvedState,
    interactionEpoch: msg.interactionEpoch ?? null,
    legalActions: msg.legalActions.map((action) => ({ ...action, interactionEpoch: msg.interactionEpoch ?? null })),
    pendingDecision: autoAnswer ? null : msg.pendingDecision ?? null,
    // An open card menu sits above the decision UI, so a new question closes it.
    ...(msg.pendingDecision && msg.pendingDecision.id !== state.pendingDecision?.id ? { selectedCardId: null } : {}),
    autoAnswerPending: autoAnswer != null,
    opponentDecisionStatus: msg.opponentDecisionStatus ?? null,
    nextStopPoint: msg.nextStopPoint ?? null,
    undoAvailable: msg.undoAvailable ?? false,
    ...(serverPriorityMode ? { priorityMode: serverPriorityMode, fullControl: serverPriorityMode === 'fullControl' } : {}),
    nextResponseArmed: msg.nextResponseArmed ?? false,
    ...(confirmedStops && serverOverrides ? { stopOverrides: serverOverrides, stopsPending: false } : {}),
    // The server resends the whole game log every update, but it only ever grows at the tail:
    // re-mapping all of it each time did work proportional to the game's length so far, so a
    // long game paid steadily more per click. Map only the new tail and keep the prefix's
    // existing entries, which also keeps their identity stable for the log list.
    eventLog: appendGameLogTail(state.eventLog, resolvedState.gameLog),
    ...(newDrawAnimations.length > 0 && !suppressAnimations ? { drawAnimations: [...state.drawAnimations, ...newDrawAnimations] } : {}),
    ...(newDamageAnimations.length > 0 && !suppressAnimations ? { damageAnimations: [...state.damageAnimations, ...newDamageAnimations] } : {}),
    ...(newRevealAnimations.length > 0 && !suppressAnimations ? { revealAnimations: [...state.revealAnimations, ...newRevealAnimations] } : {}),
    ...(newCoinFlipAnimations.length > 0 && !suppressAnimations ? { coinFlipAnimations: [...state.coinFlipAnimations, ...newCoinFlipAnimations] } : {}),
    ...(diceRoll && !suppressAnimations ? { diceRolls: [...state.diceRolls, diceRoll] } : {}),
    ...(newFlipShow ? { flipShow: newFlipShow } : {}),
    ...(newTargetReselectedAnimations.length > 0 && !suppressAnimations
      ? { targetReselectedAnimations: [...state.targetReselectedAnimations, ...newTargetReselectedAnimations] }
      : {}),
    waitingForOpponentMulligan: false,
    revealedHandCardIds: (() => {
      if (faceDownCastByOpponent) return null
      const newIds = handLookedAtEvent?.cardIds ?? handRevealedEvent?.cardIds
      if (!newIds) {
        if (!state.revealedHandCardIds) return null
        const currentIds = filterCurrentVisibleHandIds(state.revealedHandCardIds)
        return currentIds.length > 0 ? currentIds : null
      }
      // Combined reveal+select UX: when the new hand reveal is paired with a
      // SelectCards decision assigned to this player that already displays every
      // revealed card, the decision modal IS the reveal for them — skip the
      // overlay so they don't have to dismiss a redundant view. (Used by
      // Auntie's Sentence / Despise / Mardu Charm's reveal-and-discard flow.)
      if (
        msg.pendingDecision?.type === 'SelectCardsDecision' &&
        msg.pendingDecision.playerId === playerId &&
        isRevealCoveredBySelectDecision(
          newIds,
          msg.pendingDecision.options,
          msg.pendingDecision.nonSelectableOptions ?? []
        )
      ) {
        return null
      }
      return newIds
    })(),
    // Combined reveal+select UX (e.g., Aurora Awakener's Vivid ETB): if this update
    // carries both a reveal to the caster AND a SelectCards decision covering every
    // revealed card, the selection modal is the reveal for them — suppress the
    // overlay entirely so it doesn't appear before or after the selection resolves.
    revealedCardsInfo: filteredReveal
      ? (filteredReveal.revealingPlayerId === playerId &&
         msg.pendingDecision?.type === 'SelectCardsDecision' &&
         isRevealCoveredBySelectDecision(
           filteredReveal.cardIds,
           msg.pendingDecision.options,
           msg.pendingDecision.nonSelectableOptions ?? []
         )
          ? null
          : { cardIds: filteredReveal.cardIds, cardNames: filteredReveal.cardNames, imageUris: filteredReveal.imageUris, source: filteredReveal.source, isYourReveal: filteredReveal.revealingPlayerId === playerId, revealingPlayerId: filteredReveal.revealingPlayerId, ...(filteredReveal.multipleRevealers ? { multipleRevealers: true } : {}), fromZone: filteredReveal.fromZone ?? null, toZone: filteredReveal.toZone ?? null, ...(filteredReveal.cardOwnerIsYours ? { cardOwnerIsYours: filteredReveal.cardOwnerIsYours } : {}), ...(filteredReveal.cardOwnerIds ? { cardOwnerIds: filteredReveal.cardOwnerIds } : {}) })
      : cardsRevealedEvent ? null : state.revealedCardsInfo,
    // The opponent's streamed declaration previews expire with their own declaration step.
    opponentAttackerTargets: keepAttackerPreview(resolvedState.currentStep, resolvedState.combat != null)
      ? state.opponentAttackerTargets
      : null,
    opponentBlockerAssignments: keepBlockerPreview(
      resolvedState.currentStep,
      resolvedState.combat != null,
      // A blocked attacker whose blockers all left combat still counts (CR 509.1h).
      (resolvedState.combat?.blockers?.length ?? 0) > 0 ||
        (resolvedState.combat?.attackers?.some((a) => a.isBlocked === true) ?? false),
    )
      ? state.opponentBlockerAssignments
      : null,
    // Shared-team choices can hand this connection another seat's declaration without an
    // epoch change. Drop the old seat's draft atomically; App enters the new server offer.
    ...(state.combatState && !msg.legalActions.some(({ action }) =>
      action.type === (state.combatState?.mode === 'declareAttackers' ? 'DeclareAttackers' : 'DeclareBlockers') &&
      (state.combatState?.actingSeat == null || action.playerId === state.combatState.actingSeat)
    ) ? { combatState: null, draggingBlockerId: null, draggingAttackerId: null } : {}),
    ...(state.interactionEpoch !== (msg.interactionEpoch ?? null)
      ? CLEARED_ACTION_SELECTIONS
      : isPipelineOutpaced(state, msg.legalActions) ? CLEARED_PIPELINE_SELECTIONS : {}),
  }))

  playZoneMoves(leavingCards, boardBefore)

  scheduleAutoAnswer(autoAnswer, set, get)

  // The game just ordered several of our triggers where the order could have mattered: say so,
  // the first time it happens, so a player learns they can choose it — then never again.
  const autoOrdered = msg.events.find((e) => e.type === 'triggersOrderedAutomatically') as
    | { type: 'triggersOrderedAutomatically'; count: number }
    | undefined
  if (autoOrdered && !suppressAnimations && getPreferences().gameplay.triggerOrderTip) {
    usePreferences.getState().update('gameplay', { triggerOrderTip: false })
    set({ triggerOrderNotice: { key: Date.now(), count: autoOrdered.count } })
  }

  // Auto-initialize inline distribute state for DistributeDecision
  const decision = autoAnswer ? undefined : msg.pendingDecision
  if (decision?.type === 'DistributeDecision') {
    const initial: Record<string, number> = {}
    for (const targetId of decision.targets) {
      initial[targetId] = decision.minPerTarget
    }
    get().initDistribute({
      decisionId: decision.id,
      prompt: decision.prompt,
      totalAmount: decision.totalAmount,
      targets: decision.targets,
      minPerTarget: decision.minPerTarget,
      ...(decision.maxPerTarget ? { maxPerTarget: decision.maxPerTarget } : {}),
      ...(decision.allowPartial ? { allowPartial: decision.allowPartial } : {}),
      ...(decision.preventsDamage ? { preventsDamage: true } : {}),
      distribution: initial,
    })
  } else if (!decision && get().distributeState) {
    // Clear distribute state when decision goes away
    get().clearDistribute()
  }
}

type GameplayHandlerKeys =
  | 'onGameCreated' | 'onGameStarted' | 'onGameCancelled'
  | 'onStateUpdate' | 'onStateDeltaUpdate'
  | 'onMulliganDecision' | 'onChooseBottomCards' | 'onMulliganComplete' | 'onWaitingForOpponentMulligan'
  | 'onGameOver' | 'onPlayerEliminated' | 'onError'

/**
 * Send the player's standing stops, starting priority mode and trigger ordering to the server for a
 * new game, and mirror them in the store so the step strip and mode button read right before the
 * first update. The server keeps them per game, so this runs once per game start.
 */
function applyGameplayPreferences(set: SetState) {
  const { priorityMode, myTurnStops, opponentTurnStops, ownStackStops, autoOrderTriggers } = getPreferences().gameplay
  set({
    stopOverrides: { myTurnStops, opponentTurnStops },
    nextResponseArmed: false,
    stopsPending: false,
    priorityMode,
    fullControl: priorityMode === 'fullControl',
  })
  const ws = getWebSocket()
  if (priorityMode === 'fast') {
    ws?.send(createSetPriorityModeMessage(priorityMode, { myTurnStops, opponentTurnStops, ownStackStops }))
  } else {
    if (myTurnStops.length || opponentTurnStops.length || ownStackStops.length) {
      ws?.send(createSetStopOverridesMessage(myTurnStops, opponentTurnStops, ownStackStops))
    }
    if (priorityMode !== 'auto') ws?.send(createSetPriorityModeMessage(priorityMode))
  }
  if (!autoOrderTriggers) ws?.send(createSetTriggerOrderingMessage(true))
}

export function createGameplayHandlers(set: SetState, get: GetState): Pick<MessageHandlers, GameplayHandlerKeys> {
  return {
    onGameCreated: (msg) => {
      // A rematch starts straight from the result screen: drop the finished game first, or its
      // overlay would sit on top of the new one. The server already closed the post-game.
      if (get().gameOverState) {
        useTableTalkStore.getState().resetForNewGame()
        get().returnToMenu()
      }
      // Clear any quick-game lobby state — the lobby has done its job (server already removed it).
      set({ sessionId: msg.sessionId, quickGameLobbyState: null })
    },

    onGameStarted: (msg) => {
      // Derive "the opponent" from the seat roster — the first non-you seat. For 2-player this is
      // the sole opponent; the N-player UI derives everything from gameState.players directly.
      const opponentName = msg.players.find((p) => !p.isYou)?.name ?? 'Opponent'
      trackEvent('game_started', { opponent_name: opponentName, seats: msg.players.length })
      setInGame(true)

      // Clear spectating state — active game takes priority. Fresh game, fresh camera.
      set({ spectatingState: null, triggerOrderNotice: null })
      useTableTalkStore.getState().resetForNewGame()
      get().resetBoardView()

      // Two-Headed Giant (CR 810): the seat → team map only arrives here, in the game-start
      // roster. Stamp it now (after resetBoardView clears it) so the team-grouped rail, team
      // colors, ally board, and shared-life headers can read it for the whole game.
      const seatTeams: Record<string, number> = {}
      for (const p of msg.players) {
        if (p.teamIndex != null) seatTeams[p.playerId] = p.teamIndex
      }
      // Shared life is a game-level fact (same on every seat); 2HG shares, Team vs. Team doesn't.
      const sharedLife = msg.players.some((p) => p.teamSharedLife)
      // Shared turns is the separate CR 805 axis: 2HG shares its turn *and* its priority, Team
      // vs. Team shares neither. `syncSeatTeams` re-derives both from every state update.
      const sharedTurns = msg.players.some((p) => p.teamSharedTurns)
      get().setSeatTeams(seatTeams, sharedLife, sharedTurns)
      get().setSeatAvatars(msg.players)

      // Start the game the way the player set the table up (Preferences → Gameplay): their
      // standing stops and their starting priority mode.
      applyGameplayPreferences(set)

      // Show match intro animation
      const playerName = localStorage.getItem('argentum-player-name') ?? 'You'
      const { tournamentState, playerId } = get()
      let round: number | undefined
      let matchGame: string | undefined
      let playerRecord: string | undefined
      let opponentRecord: string | undefined
      if (tournamentState && playerId) {
        round = tournamentState.currentRound
        const game = tournamentState.currentGame
        if (game && game.bestOf > 1) {
          // "Game 2 · 1–0": which game of the best-of-three, and the score going in (ours first).
          matchGame = game.gameNumber > 1
            ? `Game ${game.gameNumber} · ${game.yourGameWins}–${game.opponentGameWins}`
            : `Game 1 of ${game.bestOf}`
        }
        const playerStanding = tournamentState.standings.find((s) => s.playerId === playerId)
        const opponentStanding = tournamentState.standings.find((s) => s.playerName === opponentName)
        if (playerStanding) {
          playerRecord = `${playerStanding.wins}-${playerStanding.losses}${playerStanding.draws > 0 ? `-${playerStanding.draws}` : ''}`
        }
        if (opponentStanding) {
          opponentRecord = `${opponentStanding.wins}-${opponentStanding.losses}${opponentStanding.draws > 0 ? `-${opponentStanding.draws}` : ''}`
        }
      }
      set({
        matchIntro: {
          playerName,
          opponentName,
          opponentNames: msg.players.filter((p) => !p.isYou).map((p) => p.name),
          playerAvatar: msg.players.find((p) => p.isYou)?.avatar ?? null,
          opponentAvatars: msg.players.filter((p) => !p.isYou).map((p) => p.avatar ?? null),
          ...(round != null ? { round } : {}),
          ...(matchGame != null ? { matchGame } : {}),
          ...(playerRecord != null ? { playerRecord } : {}),
          ...(opponentRecord != null ? { opponentRecord } : {}),
        },
      })

      set((state) => ({
        opponentName,
        mulliganState: null,
        // Preserve the drafted deck in tournament/FFA mode so the player can still
        // view or save it from the standings screen between rounds and after
        // the tournament completes.
        deckBuildingState: state.tournamentState || state.ffaState ? state.deckBuildingState : null,
      }))
    },

    onGameCancelled: () => {
      trackEvent('game_cancelled_by_server')
      setInGame(false)
      set({
        sessionId: null,
        opponentName: null,
        gameState: null,
        interactionEpoch: null,
        legalActions: [],
        mulliganState: null,
        deckBuildingState: null,
      })
    },

    onStateUpdate: (msg) => {
      // Once we've left the game (returnToMenu nulls sessionId — e.g. an eliminated FFA player
      // who returned to the pod standings), ignore its ongoing broadcasts instead of being
      // dragged back into the board. sessionId is always set at game start before any state
      // flows, so this never drops a legitimate in-game update.
      if (get().sessionId == null) return
      getWebSocket()?.onStateVersionReceived(msg.stateVersion)
      processStateUpdate(msg.state, msg, set, get)
    },

    onStateDeltaUpdate: (msg) => {
      // See onStateUpdate: don't re-enter a game we've left (and don't request a resync for it).
      if (get().sessionId == null) return
      const ws = getWebSocket()
      ws?.onStateVersionReceived(msg.stateVersion)

      const currentState = get().gameState
      if (!currentState) {
        // No previous state to apply delta to — request a full resync.
        console.warn('[StateDelta] Received delta update but no current gameState exists. Requesting resync.')
        ws?.requestResync()
        return
      }
      const newState = applyStateDelta(currentState, msg.delta)
      processStateUpdate(newState, msg, set, get)
    },

    onMulliganDecision: (msg) => {
      set({
        mulliganState: {
          phase: 'deciding',
          startingHandSize: msg.startingHandSize ?? 7,
          extraHands: msg.extraHands ?? 0,
          pregameReveals: msg.pregameReveals ?? [],
          hand: msg.hand,
          mulliganCount: msg.mulliganCount,
          freeMulligansRemaining: msg.freeMulligansRemaining ?? 0,
          canMulligan: msg.canMulligan ?? true,
          canExileAndRedraw: msg.canExileAndRedraw ?? false,
          cardsToPutOnBottom: msg.cardsToPutOnBottom,
          selectedCards: [],
          cards: msg.cards || {},
          isOnThePlay: msg.isOnThePlay,
        },
      })
    },

    onChooseBottomCards: (msg) => {
      set((state) => ({
        mulliganState: {
          phase: 'choosingBottomCards',
          hand: msg.hand,
          mulliganCount: 0,
          cardsToPutOnBottom: msg.cardsToPutOnBottom,
          beforeKeeping: msg.beforeKeeping ?? false,
          selectedCards: [],
          cards: msg.cards ?? state.mulliganState?.cards ?? {},
          isOnThePlay: state.mulliganState?.isOnThePlay ?? false,
        },
      }))
    },

    onMulliganComplete: () => {
      set({ mulliganState: null })
    },

    onWaitingForOpponentMulligan: () => {
      set({ waitingForOpponentMulligan: true })
    },

    onGameOver: (msg) => {
      const { playerId, sessionId, spectatingState } = get()
      // A spectator watching the game that just ended: keep the final board up and show who won.
      // Leaving stays the spectator's call (or the banner's auto-return) via stopSpectating.
      if (!sessionId && spectatingState && !spectatingState.isReplay && msg.gameId === spectatingState.gameSessionId) {
        set({
          spectatingState: {
            ...spectatingState,
            decisionStatus: null,
            gameOver: {
              winnerIds: msg.winnerIds && msg.winnerIds.length > 0 ? msg.winnerIds : msg.winnerId ? [msg.winnerId] : [],
              reason: msg.reason,
              message: msg.message ?? null,
              ...(msg.ante ? { ante: msg.ante } : {}),
            },
          },
          // The fight is over; drop the declaration previews. Animations are left to play out:
          // the lethal hit is what the spectator came to see.
          opponentAttackerTargets: null,
          opponentBlockerAssignments: null,
        })
        return
      }
      // Ignore a game-over for a game we already left — e.g. an eliminated FFA player who
      // returned to the lobby still holds a seat server-side and receives the final GameOver.
      if (msg.gameId && sessionId !== msg.gameId) return
      // "Did I win?" is a team question in Two-Headed Giant (CR 810.8a): the server names every
      // winning seat in winnerIds; winnerId is one representative and would tell the other head
      // of the winning team they lost. Older servers send winnerId alone, so fall back to it.
      const won =
        msg.winnerIds && msg.winnerIds.length > 0
          ? playerId !== null && msg.winnerIds.includes(playerId)
          : msg.winnerId === playerId
      const result: 'win' | 'lose' | 'draw' = msg.winnerId === null ? 'draw' : won ? 'win' : 'lose'
      trackEvent('game_over', { result, reason: msg.reason })
      setInGame(false)
      set({
        gameOverState: {
          winnerId: msg.winnerId,
          reason: msg.reason,
          result,
          message: msg.message,
          gameId: msg.gameId,
          ...(msg.ante ? { ante: msg.ante } : {}),
          ...(msg.canPlayAgain ? { canPlayAgain: true } : {}),
        },
        ...CLEARED_ANIMATIONS,
      })
    },

    onPlayerEliminated: (msg) => {
      // Personal elimination from a multiplayer game that continues without us (e.g. we
      // conceded a 4-player pod). Show the defeat overlay; the table plays on.
      if (msg.gameId !== get().sessionId) return
      trackEvent('game_over', { result: 'lose', reason: msg.reason, eliminated: true })
      setInGame(false)
      set({
        gameOverState: {
          winnerId: null,
          reason: msg.reason,
          result: 'lose',
          message: 'You are out of the game — the table plays on without you.',
          gameId: msg.gameId,
          eliminated: true,
        },
        ...CLEARED_ANIMATIONS,
      })
    },

    onError: (msg) => {
      // NOT_CONNECTED means the server no longer recognizes this socket as an
      // authenticated session (e.g. it restarted while the tab was backgrounded).
      // Re-send the connect message with the stored token instead of surfacing the
      // error — the server's reconnect path restores identity, game, and lobby state.
      if (msg.code === 'NOT_CONNECTED' && requestReauth()) return
      if (msg.code === 'GAME_NOT_FOUND' || msg.message?.toLowerCase().includes('lobby')) {
        clearLobbyId()
      }
      // Suppress the error toast for "Not in a game" — this is a benign race condition
      // where an in-flight action (e.g. PassPriority) arrives after the game session has
      // already been torn down. The GameOver message handles the real cleanup; no user
      // action is required and showing a toast here is confusing.
      if (msg.code === 'GAME_NOT_FOUND' && msg.message === 'Not in a game') return
      get().setError({
        code: msg.code,
        message: msg.message,
        timestamp: Date.now(),
      })
    },
  }
}
