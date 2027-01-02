import type { RolledDie } from '@/store/gameStore.ts'
import type { EntityId } from '@/types'

export interface DiceCaption {
  /** The results that count, large; null when several players' rolls have to be told apart. */
  readonly results: string | null
  readonly line: string
  /** One note per die, null where the face says it all. */
  readonly notes: readonly (string | null)[]
}

const unique = <T,>(values: readonly T[]): T[] => [...new Set(values)]

/** Puts a throw into words. Every number is the server's. */
export function describeRoll(dice: readonly RolledDie[], nameOf: (id: EntityId) => string): DiceCaption {
  const callIt = (d: RolledDie) => (d.isYours && !d.watching ? 'You' : nameOf(d.playerId))
  const players = unique(dice.map((d) => d.playerId))
  const sources = unique(dice.map((d) => d.sourceName))
  const sizes = unique(dice.map((d) => d.sides))
  const who = players.length > 1 ? 'Players' : callIt(dice[0]!)
  const what =
    dice.length === 1 ? `a d${sizes[0]}`
    : players.length > 1 || sizes.length > 1 ? 'dice'
    : `${dice.length}d${sizes[0]}`
  return {
    results: players.length > 1 ? null : dice.filter((d) => !d.ignored).map((d) => d.result).join('  '),
    line: `${who} rolled ${what}${sources.length === 1 ? ` for ${sources[0]}` : ''}`,
    notes: dice.map((d) => {
      const parts = [
        players.length > 1 ? callIt(d) : null,
        sources.length > 1 ? d.sourceName : null,
        d.ignored ? 'Ignored' : d.result !== d.natural ? `Counts as ${d.result}` : null,
      ].filter((p) => p !== null)
      return parts.length > 0 ? parts.join(': ') : null
    }),
  }
}
