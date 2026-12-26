import type { CombatResolutionDecision, EntityId } from '@/types'

export interface CombinedDamage {
  /** How many sources assign to the creature, those a later chooser has yet to divide left out. */
  readonly sources: number
  readonly amount: number
  /** What the creature needs from sources without deathtouch. */
  readonly lethalAt: number
  readonly lethal: boolean
}

/**
 * What the damage step assigns to one creature altogether, as the engine judges it for trample
 * (CR 702.19b): sources count together, and any damage from one with deathtouch is lethal (CR 702.2c).
 */
export function combinedDamage(
  decision: Pick<CombatResolutionDecision, 'attackers' | 'blockers' | 'edges' | 'undecidedSourceIds'>,
  targetId: EntityId,
  amounts: Readonly<Record<string, number>>,
): CombinedDamage {
  const creatures = [...decision.attackers, ...decision.blockers]
  const edges = decision.edges.filter(
    (e) => e.targetId === targetId && !decision.undecidedSourceIds?.includes(e.sourceId),
  )
  const amountOf = (id: string) => amounts[id] ?? 0
  const amount = edges.reduce((sum, e) => sum + amountOf(e.id), 0)
  const lethalAt = creatures.find((c) => c.id === targetId)?.lethalDamage ?? 0
  const touched = edges.some(
    (e) => amountOf(e.id) > 0 && creatures.some((c) => c.id === e.sourceId && c.hasDeathtouch),
  )
  return { sources: edges.length, amount, lethalAt, lethal: touched || amount >= lethalAt }
}
