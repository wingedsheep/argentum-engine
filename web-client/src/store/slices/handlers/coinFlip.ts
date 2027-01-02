import type { ClientEvent, CoinFlippedEvent } from '@/types'
import type { CoinFlip } from '../types'
import type { Viewer } from './gameAnimations'

let flipCount = 0

/**
 * Every coin of one state update, flipped together; null when none were. Ignored coins are in it:
 * a Krark's Thumb player should see what was really flipped.
 */
export function coinFlipFrom(events: readonly ClientEvent[], viewer: Viewer): CoinFlip | null {
  const coins = events
    .filter((e): e is CoinFlippedEvent => e.type === 'coinFlipped')
    .map((e) => ({
      playerId: e.playerId,
      isYours: e.playerId === viewer.seat,
      watching: viewer.watching,
      heads: e.heads,
      won: e.won,
      ignored: e.ignored ?? false,
      sourceName: e.sourceName,
    }))
  return coins.length > 0 ? { id: `coins-${++flipCount}`, coins, createdAt: Date.now() } : null
}
