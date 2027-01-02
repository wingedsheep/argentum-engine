import type { ClientEvent, DieRolledEvent } from '@/types'
import type { DiceRoll } from '../types'
import type { Viewer } from './gameAnimations'

let rollCount = 0

/** Every die of one state update, thrown together; null when none were rolled. */
export function diceRollFrom(events: readonly ClientEvent[], viewer: Viewer): DiceRoll | null {
  const dice = events
    .filter((e): e is DieRolledEvent => e.type === 'dieRolled')
    .map((e) => ({
      playerId: e.playerId,
      isYours: e.playerId === viewer.seat,
      watching: viewer.watching,
      sides: e.sides,
      natural: e.natural ?? e.result,
      result: e.result,
      ignored: e.ignored ?? false,
      sourceName: e.sourceName,
    }))
  return dice.length > 0 ? { id: `dice-${++rollCount}`, dice, createdAt: Date.now() } : null
}
