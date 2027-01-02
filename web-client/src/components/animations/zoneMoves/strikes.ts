import type { ClientEvent, EntityId } from '@/types'
import { battlefieldCardElement, playerAnchorElement } from '@/utils/cardAnchor'
import type { Lunge } from './fights'
import { centre, type Point } from './playZoneMoves'
import type { Breach } from './trample'

/**
 * Combat happens nearly every turn, so this is a nudge where a fight gets a full lunge: a short
 * lean into the blow, over before anyone could wait for it.
 */
export const STRIKE_IMPACT_MS = 110
const STRIKE_MS = 300
const MIN_REACH = 7
const MAX_REACH = 18

/** A creature that deals combat damage, and the way it leans as it does. */
export interface Strike { readonly cardId: EntityId; readonly towards: Point }

/** Whom each creature hits. One that hits several leans towards the one it hits hardest. */
export function combatHits(events: readonly ClientEvent[]): ReadonlyMap<EntityId, { readonly targetId: EntityId; readonly amount: number }> {
  const hits = new Map<EntityId, { targetId: EntityId; amount: number }>()
  for (const e of events) {
    if (e.type !== 'damageDealt' || !e.isCombatDamage || !e.sourceId || e.amount <= 0) continue
    if (e.amount > (hits.get(e.sourceId)?.amount ?? 0)) hits.set(e.sourceId, { targetId: e.targetId, amount: e.amount })
  }
  return hits
}

/** The step from [from] towards [to]: far enough to read, never far enough to leave its place. */
export function reach(from: Point, to: Point, height: number): Point {
  const dx = to.x - from.x
  const dy = to.y - from.y
  const apart = Math.hypot(dx, dy)
  if (apart < 1) return { x: 0, y: 0 }
  const distance = Math.min(MAX_REACH, Math.max(MIN_REACH, height * 0.14))
  return { x: (dx / apart) * distance, y: (dy / apart) * distance }
}

/**
 * Measures who strikes whom. Call it before the new state is committed: the dead are still there.
 * An attacker in [found] strikes what it breaks through, however little damage that took.
 */
export function captureStrikes(events: readonly ClientEvent[], found: readonly Breach[] = []): readonly Strike[] {
  if (typeof document === 'undefined' || document.hidden) return []
  const strikes: Strike[] = []
  for (const [cardId, hardest] of combatHits(events)) {
    const targetId = found.find((b) => b.attackerId === cardId)?.through ?? hardest.targetId
    const from = battlefieldCardElement(cardId)?.getBoundingClientRect()
    const to = (battlefieldCardElement(targetId) ?? playerAnchorElement(targetId))?.getBoundingClientRect()
    if (!from || !to || from.width === 0 || from.right <= 0 || from.left >= window.innerWidth) continue
    strikes.push({ cardId, towards: reach(centre(from), centre(to), from.height) })
  }
  return strikes
}

const lean = ({ x, y }: Point, property: 'translate' | 'transform'): Keyframe[] => {
  const at = (px: string, py: string) => (property === 'translate' ? { translate: `${px} ${py}` } : { transform: `translate(${px}, ${py})` })
  return [
    { ...at('0px', '0px'), easing: 'cubic-bezier(0.5, 0, 0.9, 0.6)' },
    { ...at(`${x}px`, `${y}px`), offset: STRIKE_IMPACT_MS / STRIKE_MS, easing: 'cubic-bezier(0.2, 0.6, 0.3, 1)' },
    at('0px', '0px'),
  ]
}

/** Plays [strikes]; returns the lean of each creature that isn't staying, for its copy to play. */
export function playStrikes(strikes: readonly Strike[], leaving: ReadonlySet<EntityId>): ReadonlyMap<EntityId, Lunge> {
  const falling = new Map<EntityId, Lunge>()
  for (const { cardId, towards } of strikes) {
    if (leaving.has(cardId)) {
      falling.set(cardId, { frames: lean(towards, 'transform'), duration: STRIKE_MS })
      continue
    }
    // `translate`, because the card's transform is its tapped state. The board easing into a new
    // layout moves the frame around the card, so the two add up.
    battlefieldCardElement(cardId)?.animate(lean(towards, 'translate'), { duration: STRIKE_MS })
  }
  return falling
}
