import type { ClientEvent, ClientGameState } from '@/types'
import { animationsOff } from '@/store/preferencesStore'
import { selectGameState, selectViewingPlayerId } from '@/store/selectors'
import type { GameStore } from '../types'
import { nextClash } from './clash'
import { nextVoteBoard } from './votes'
import { animationsFrom, prepareCardMoves, queueAnimations } from './gameAnimations'
import type { GetState, SetState } from './types'

/**
 * Puts the next state of a watched game on screen, a live one or a replay, together with what
 * [events] say happened on the way there. [commit] writes the state itself.
 */
export function showWatchedState(
  events: readonly ClientEvent[],
  next: ClientGameState | null,
  commit: (state: GameStore) => Partial<GameStore>,
  set: SetState,
  get: GetState,
): void {
  const previous = get().spectatingState ? selectGameState(get()) : null
  // The first state of a game has nothing to come from.
  if (!next || !previous || events.length === 0) {
    set(commit)
    return
  }
  const decorative = !animationsOff()
  const moveCards = decorative ? prepareCardMoves(events, previous, next, selectViewingPlayerId(get())) : null
  const viewer = { seat: selectViewingPlayerId(get()), watching: true }
  set((state) => ({
    ...commit(state),
    ...queueAnimations(state, animationsFrom(events, next, viewer, null), decorative),
    voteBoard: nextVoteBoard(state.voteBoard, events, next, Date.now()),
    clashInfo: nextClash(state.clashInfo, events, null, Date.now()),
  }))
  moveCards?.()
}
