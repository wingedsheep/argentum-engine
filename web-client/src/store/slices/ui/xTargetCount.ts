/**
 * A requirement whose target count is the announced X ("Exile X target cards from target player's
 * graveyard", Suffer the Past). The server flags it (`xConstrainsCount` / `xConstrainsCountExactly`)
 * and sends the legal choices; once the player has chosen X, the client only narrows what the server
 * sent to the X they picked — it never computes legality of its own.
 */
import type { EntityId, GameAction } from '@/types'
import type { LegalActionTargetInfo } from '@/types/messages'

/** The X the pending cast or activation announced, or null before (or without) one. */
export function announcedX(action: GameAction | null | undefined): number | null {
  if (action == null) return null
  if (action.type === 'CastSpell' && action.additionalCostPayment?.payXLifeAmount != null) {
    return action.additionalCostPayment.payXLifeAmount
  }
  if (action.type === 'CastSpell' || action.type === 'ActivateAbility' || action.type === 'TurnFaceUp') {
    return typeof action.xValue === 'number' ? action.xValue : null
  }
  return null
}

/** "Select X target cards" reads "Select 2 target cards" once X is announced. */
export function describeWithX(description: string, constrained: boolean | undefined, chosenX: number | null): string {
  return constrained && chosenX != null ? description.replace(/\bX\b/, String(chosenX)) : description
}

/**
 * Drop the choices for requirement [index] that would leave a later exactly-X slot short of X
 * picks: with X = 3, a player whose graveyard holds one card can't be "target player" for Suffer
 * the Past. Reads the later slot's server-sent per-prefix table ([validTargetsByPrefix], keyed by the
 * comma-joined earlier picks), so a choice survives when some completion of it offers X targets.
 */
export function reachableUnderX(
  candidates: readonly EntityId[],
  requirements: readonly LegalActionTargetInfo[] | undefined,
  index: number,
  alreadySelected: readonly EntityId[],
  chosenX: number | null,
): EntityId[] {
  if (!requirements || chosenX == null || chosenX <= 0) return [...candidates]
  const exactLater = requirements
    .slice(index + 1)
    .filter((req) => req.xConstrainsCountExactly && req.validTargetsByPrefix)
  // A group that cannot supply all X targets would strand the picker after the first
  // selection (for example one card in our graveyard and two in theirs with X = 2).
  const current = requirements[index]
  const groups = current?.xConstrainsCountExactly ? current.selectionGroups : null
  const eligible = new Set(candidates)
  const viable = groups && new Set(groups.filter((group) =>
    group.filter((id) => eligible.has(id)).length >= chosenX).flat())
  const reachable = viable ? candidates.filter((id) => viable.has(id)) : [...candidates]
  if (exactLater.length === 0) return reachable
  return reachable.filter((candidate) => {
    const prefix = [...alreadySelected, candidate].join(',')
    return exactLater.every((req) =>
      Object.entries(req.validTargetsByPrefix!).some(
        ([key, targets]) => (key === prefix || key.startsWith(`${prefix},`)) && targets.length >= chosenX,
      ),
    )
  })
}
