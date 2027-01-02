/**
 * Plays "chosen at random" on the board before the update that carries the result is applied.
 *
 * The server sends the pick and everything that followed from it together: by the time we hear that
 * Goblin Test Pilot picked your Bears, they may already be dead. So the gate sits in front of the
 * message handlers. An update with a random pick in it waits while the highlight runs over the board
 * the player is still looking at, and every later message about the game waits behind it, in order.
 */
import type { CardsChosenAtRandomEvent, ClientGameState, EntityId, RandomTargetChosenEvent, ServerMessage } from '@/types'
import { ZoneType } from '@/types'
import type { RandomCardDraw, RandomPick, RandomPickShow } from '../types'
import { targetAnchorElement } from '@/utils/cardAnchor'
import { animationsOff } from '@/store/preferencesStore'
import { selectGameState } from '@/store/selectors'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { AFTERGLOW_MS, LAND_MS, CARD_LAND_MS, MAX_LAID_OUT, MAX_PICKS, POINT_AWAY_MS, cardDrawTiming, pickTimings, type PickTiming } from '@/components/animations/randomPick/plan'
import type { GetState, SetState } from './types'

/** Messages that continue the game on screen, so they have to wait their turn. */
const GAME_MESSAGES: ReadonlySet<ServerMessage['type']> = new Set<ServerMessage['type']>([
  'stateUpdate', 'stateDeltaUpdate', 'gameOver', 'playerEliminated', 'opponentAttackerTargets',
  'opponentBlockerAssignments', 'postGame', 'matchComplete', 'roundComplete', 'betweenGames',
  'tournamentComplete', 'freeForAllGameComplete', 'spectatorStateUpdate',
])

/** Messages that put a different game, or none, on screen: stop the show and catch up at once. */
const GAME_CHANGES: ReadonlySet<ServerMessage['type']> = new Set<ServerMessage['type']>([
  'connected', 'reconnected', 'gameCreated', 'gameStarted', 'gameCancelled', 'sessionReplaced', 'gameOpened',
  'gameOpenedElsewhere', 'gameUnavailable', 'tournamentMatchStarting', 'freeForAllGameStarting',
  'spectatingStarted', 'spectatingStopped',
])

/** Drops what the previous connection's gate still held: a new connection starts from a full state. */
let abandonPrevious: () => void = () => {}

/** Stop the show on screen and forget what waited for it: a replay jumped somewhere else. */
export const abandonRandomPick = (): void => abandonPrevious()

export function createRandomPickGate(
  deliver: (message: ServerMessage) => void,
  set: SetState,
  get: GetState,
): (message: ServerMessage) => void {
  let waiting: ServerMessage[] = []
  let releaseTimer: ReturnType<typeof setTimeout> | null = null
  let shows = 0

  abandonPrevious()
  abandonPrevious = () => {
    if (releaseTimer !== null) clearTimeout(releaseTimer)
    releaseTimer = null
    waiting = []
    if (get().randomPickShow) set({ randomPickShow: null })
  }

  /** Apply what waited, in order, until another random pick needs the board. */
  const drain = () => {
    while (releaseTimer === null && waiting.length > 0) {
      const [next, ...rest] = waiting
      waiting = rest
      if (!play(next!)) deliver(next!)
    }
  }

  const setPhase = (id: number, phase: RandomPickShow['phase']) =>
    set((state) => (state.randomPickShow?.id === id ? { randomPickShow: { ...state.randomPickShow, phase } } : {}))

  const release = (id: number) => {
    releaseTimer = null
    setPhase(id, 'released')
    const [held, ...rest] = waiting
    waiting = rest
    setTimeout(() => {
      if (get().randomPickShow?.id === id) set({ randomPickShow: null })
    }, AFTERGLOW_MS)
    try {
      if (held) deliver(held)
    } finally {
      drain()
    }
  }

  /** Start the show for [message], keeping it at the head of the queue. False if there is none to play. */
  const play = (message: ServerMessage): boolean => {
    const picks = picksToShow(message, get)
    if (picks.length === 0) return false
    waiting = [message, ...waiting]
    const id = ++shows
    const reducedMotion = prefersReducedMotion()
    const timings = timingsFor(picks, reducedMotion)
    const landMs = isCardDraw(picks[picks.length - 1]!) ? CARD_LAND_MS : LAND_MS
    const hold = (ms: number) => {
      if (releaseTimer !== null) clearTimeout(releaseTimer)
      releaseTimer = setTimeout(() => {
        setPhase(id, 'pointing-away')
        releaseTimer = setTimeout(() => release(id), POINT_AWAY_MS)
      }, ms - POINT_AWAY_MS)
    }
    hold(timings[timings.length - 1]!.end)
    set({
      hoveredCardId: null,
      selectedCardId: null,
      randomPickShow: {
        id,
        picks,
        timings,
        phase: 'picking',
        skip: () => { if (releaseTimer !== null) hold(landMs) },
      },
    })
    return true
  }

  return (message) => {
    if (releaseTimer !== null && GAME_CHANGES.has(message.type)) {
      clearTimeout(releaseTimer)
      releaseTimer = null
      set({ randomPickShow: null })
      const held = waiting
      waiting = []
      held.forEach(deliver)
    }
    if (releaseTimer !== null && GAME_MESSAGES.has(message.type)) {
      waiting.push(message)
      return
    }
    if (!play(message)) deliver(message)
  }
}

export const isCardDraw = (pick: RandomPick | RandomCardDraw): pick is RandomCardDraw => 'drawn' in pick

/** Targets share one sweep's time between them; a draw of cards, which is rarer, takes its own. */
function timingsFor(picks: readonly (RandomPick | RandomCardDraw)[], reducedMotion: boolean): PickTiming[] {
  if (!picks.some(isCardDraw)) return pickTimings(picks.length, reducedMotion)
  let start = 0
  return picks.map((pick) => {
    const one = isCardDraw(pick) ? cardDrawTiming(0, pick.drawn.length, reducedMotion) : pickTimings(1, reducedMotion)[0]!
    const timing = { ...one, start, landsAt: start + one.landsAt, end: start + one.end }
    start = timing.end
    return timing
  })
}

type Cards = Readonly<Record<EntityId, { readonly name: string; readonly imageUri?: string | null }>>

/** Cards [message] brings in, such as ones drawn just before the pick, which the screen doesn't know yet. */
function arrivingCards(message: ServerMessage): Cards {
  switch (message.type) {
    case 'stateUpdate': return message.state.cards
    case 'stateDeltaUpdate': return { ...message.delta.addedCards, ...message.delta.updatedCards }
    case 'spectatorStateUpdate': return message.gameState?.cards ?? {}
    default: return {}
  }
}

/** Lays out what [event] drew from; null when there was nothing to choose between. */
function cardDraw(event: CardsChosenAtRandomEvent, gameState: ClientGameState, arriving: Cards): RandomCardDraw | null {
  const { playerId, sourceName } = event
  // A library's cards are unknown even to their owner, and a pick on the battlefield needs no laying out.
  const zone = event.zone
  if (zone !== ZoneType.HAND && zone !== ZoneType.GRAVEYARD && zone !== ZoneType.EXILE) return null
  const faceOf = (id: EntityId) => {
    const card = gameState.cards[id] ?? arriving[id] ?? event.chosen.find((c) => c.cardId === id)
    return { name: card?.name ?? null, imageUri: card?.imageUri ?? null }
  }
  const seen = event.candidateIds.length > 0
  const size = seen
    ? event.candidateIds.length
    : gameState.zones.find((z) => z.zoneId.zoneType === zone && z.zoneId.ownerId === playerId)?.size ?? 0
  if (size < 2 || size <= event.chosen.length && seen) return null
  const shown = Math.min(size, MAX_LAID_OUT)
  if (event.chosen.length > shown) return null
  let ids = [...event.candidateIds]
  if (seen && size > shown) {
    const drawn = new Set(event.chosen.map((c) => c.cardId))
    const others = ids.filter((id) => !drawn.has(id)).slice(0, shown - drawn.size)
    const kept = new Set([...others, ...drawn])
    ids = ids.filter((id) => kept.has(id))
  }
  const free = Array.from({ length: shown }, (_, i) => i)
  const drawn = event.chosen.map((card) => {
    const at = seen && card.cardId
      ? ids.indexOf(card.cardId)
      // Which of the backs it is, nobody at the table can tell.
      : free.splice(Math.floor(Math.random() * free.length), 1)[0]!
    return { index: at, cardId: card.cardId, face: { name: card.name, imageUri: card.imageUri } }
  })
  if (drawn.some((d) => d.index < 0)) return null
  return {
    sourceName, playerId, zone, drawn,
    cards: Array.from({ length: shown }, (_, i) => (seen ? faceOf(ids[i]!) : { name: null, imageUri: null })),
  }
}

/** Permanents are picked where they stand; cards anywhere else are laid out on the table. */
function cardPicks(event: CardsChosenAtRandomEvent, gameState: ClientGameState, arriving: Cards): (RandomPick | RandomCardDraw)[] {
  if (event.zone !== ZoneType.BATTLEFIELD) {
    const draw = cardDraw(event, gameState, arriving)
    return draw ? [draw] : []
  }
  return event.chosen.flatMap(({ cardId, name }) => cardId === null ? [] : {
    sourceId: event.sourceId, sourceName: event.sourceName ?? 'At random',
    candidateIds: event.candidateIds, chosenId: cardId, chosenName: name ?? 'a card',
  })
}

/** The picks of [message] that can be shown on the board as it stands. */
function picksToShow(message: ServerMessage, get: GetState): (RandomPick | RandomCardDraw)[] {
  const watching = message.type === 'spectatorStateUpdate'
  if (!watching && message.type !== 'stateUpdate' && message.type !== 'stateDeltaUpdate') return []
  const events = (message.events ?? []).filter((e): e is RandomTargetChosenEvent | CardsChosenAtRandomEvent =>
    e.type === 'randomTargetChosen' || e.type === 'cardsChosenAtRandom')
  if (events.length === 0) return []
  const { sessionId, gameOverState } = get()
  const gameState = selectGameState(get())
  // Nobody is watching a hidden tab, and its animation frames don't run.
  if ((sessionId == null) !== watching || !gameState || gameOverState || animationsOff() || typeof document === 'undefined' || document.hidden) return []
  const arriving = arrivingCards(message)
  return events
    .flatMap((event) => (event.type === 'cardsChosenAtRandom' ? cardPicks(event, gameState, arriving) : event))
    .filter((event) => {
      if (isCardDraw(event)) return true
      const anchor = (id: EntityId) => targetAnchorElement(id, gameState)
      if (!anchor(event.chosenId)) return false
      // One possible target, or all of them behind one opponent's badge: nothing to choose between.
      return new Set(event.candidateIds.map(anchor).filter((el) => el !== null)).size >= 2
    })
    .slice(0, MAX_PICKS)
}
