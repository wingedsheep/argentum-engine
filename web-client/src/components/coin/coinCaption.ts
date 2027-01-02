import type { FlippedCoin } from '@/store/gameStore.ts'
import type { EntityId } from '@/types'
import type { PieceNote } from '../tabletop/TableShow'

export interface CoinCaption {
  /** The outcome, large; null when several players' flips have to be told apart. */
  readonly results: string | null
  /** Whether that outcome is good for the viewer; null when it is mixed, or nobody wins or loses. */
  readonly tone: 'good' | 'bad' | null
  readonly line: string
  /** One note per coin, null where the coin and the result say it all. */
  readonly notes: readonly (PieceNote | null)[]
}

const unique = <T,>(values: readonly T[]): T[] => [...new Set(values)]

/**
 * Good is good for the viewer: an opponent losing their flip is good news. Someone watching has no
 * side, so for them a won flip is the good one.
 */
export const outcomeOf = (coin: FlippedCoin): 'good' | 'bad' | null =>
  coin.ignored || coin.won === null ? null : coin.won === (coin.isYours || coin.watching) ? 'good' : 'bad'

const wordFor = (coin: FlippedCoin): string =>
  coin.won === null ? (coin.heads ? 'Heads' : 'Tails') : coin.won ? 'Won' : 'Lost'

/** Puts a flip into words. Every outcome is the server's. */
export function describeFlip(coins: readonly FlippedCoin[], nameOf: (id: EntityId) => string): CoinCaption {
  const callIt = (c: FlippedCoin) => (c.isYours && !c.watching ? 'You' : nameOf(c.playerId))
  const players = unique(coins.map((c) => c.playerId))
  const sources = unique(coins.map((c) => c.sourceName))
  const who = players.length > 1 ? 'Players' : callIt(coins[0]!)
  const counted = coins.filter((c) => !c.ignored)
  const words = counted.map(wordFor)
  const only = counted.length === 1 ? counted[0]! : null
  // "Won" alone would leave open who did.
  const verdict = only && (only.won === null ? wordFor(only) : `${who} ${wordFor(only).toLowerCase()}`)
  const tally = ['Won', 'Lost', 'Heads', 'Tails']
    .map((word) => ({ word: word.toLowerCase(), count: words.filter((w) => w === word).length }))
    .filter(({ count }) => count > 0)
    .map(({ word, count }) => `${count} ${word}`)
  const tones = unique(counted.map(outcomeOf))
  return {
    results: players.length > 1 || counted.length === 0 ? null : verdict ?? tally.join(', '),
    tone: tones.length === 1 ? tones[0]! : null,
    line: `${who} flipped ${coins.length === 1 ? 'a coin' : `${coins.length} coins`}` +
      (sources.length === 1 ? ` for ${sources[0]}` : ''),
    notes: coins.map((c) => {
      // The large result already speaks for the one coin that counts.
      if (players.length === 1 && c === only) return null
      const parts = [
        players.length > 1 ? callIt(c) : null,
        sources.length > 1 ? c.sourceName : null,
        c.ignored ? 'Ignored' : wordFor(c),
      ]
      return { text: parts.filter((p) => p !== null).join(': '), tone: c.ignored ? 'muted' : outcomeOf(c) }
    }),
  }
}
