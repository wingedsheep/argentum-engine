/**
 * Plays "chosen at random" on the board before the update that carries the result is applied.
 *
 * The server sends the pick and everything that followed from it together: by the time we hear that
 * Goblin Test Pilot picked your Bears, they may already be dead. So the gate sits in front of the
 * message handlers. An update with a random pick in it waits while the highlight runs over the board
 * the player is still looking at, and every later message about the game waits behind it, in order.
 */
import type { EntityId, RandomTargetChosenEvent, ServerMessage } from '@/types'
import type { RandomPick, RandomPickShow } from '../types'
import { targetAnchorElement } from '@/utils/cardAnchor'
import { animationsOff } from '@/store/preferencesStore'
import { selectGameState } from '@/store/selectors'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { AFTERGLOW_MS, LAND_MS, MAX_PICKS, POINT_AWAY_MS, pickTimings } from '@/components/animations/randomPick/plan'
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
    const timings = pickTimings(picks.length, reducedMotion)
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
        skip: () => { if (releaseTimer !== null) hold(LAND_MS) },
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

/** The picks of [message] that can be shown on the board as it stands. */
function picksToShow(message: ServerMessage, get: GetState): RandomPick[] {
  const watching = message.type === 'spectatorStateUpdate'
  if (!watching && message.type !== 'stateUpdate' && message.type !== 'stateDeltaUpdate') return []
  const events = (message.events ?? []).filter((e): e is RandomTargetChosenEvent => e.type === 'randomTargetChosen')
  if (events.length === 0) return []
  const { sessionId, gameOverState } = get()
  const gameState = selectGameState(get())
  // Nobody is watching a hidden tab, and its animation frames don't run.
  if ((sessionId == null) !== watching || !gameState || gameOverState || animationsOff() || typeof document === 'undefined' || document.hidden) return []
  return events
    .filter((event) => {
      const anchor = (id: EntityId) => targetAnchorElement(id, gameState)
      if (!anchor(event.chosenId)) return false
      // One possible target, or all of them behind one opponent's badge: nothing to choose between.
      return new Set(event.candidateIds.map(anchor).filter((el) => el !== null)).size >= 2
    })
    .slice(0, MAX_PICKS)
}
