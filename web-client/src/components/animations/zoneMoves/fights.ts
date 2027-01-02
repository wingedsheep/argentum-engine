import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { ZoneType } from '@/types'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { after, centre, copyOf, mount, type Point } from './playZoneMoves'

/** From the start of a fight to the blow: what the blow causes waits this long. */
export const FIGHT_IMPACT_MS = 340
const RECOIL_MS = 300
/** Until both are back in their places. */
export const FIGHT_MS = FIGHT_IMPACT_MS + RECOIL_MS
/** More fights than this at once stop being duels to follow. */
const MAX_FIGHTS = 6

interface Fighter {
  readonly cardId: EntityId
  readonly rect: DOMRect
  /** A copy to fight in its place; null for one that leaves the board, which has a copy already. */
  readonly node: HTMLElement | null
}

export type Fight = readonly [Fighter, Fighter]
export interface Lunge { readonly frames: Keyframe[]; readonly duration: number }

/** Copies the creatures that fought as they stood. Call it before the new state is committed. */
export function captureFights(events: readonly ClientEvent[], next: ClientGameState): readonly Fight[] {
  const fights: Fight[] = []
  if (typeof document === 'undefined' || document.hidden) return fights
  const staying = new Set(next.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds))
  const fighter = (cardId: EntityId): Fighter | null => {
    const el = battlefieldCardElement(cardId)
    if (!(el instanceof HTMLElement)) return null
    const rect = el.getBoundingClientRect()
    if (rect.width === 0 || rect.right <= 0 || rect.left >= window.innerWidth) return null
    return { cardId, rect, node: staying.has(cardId) ? copyOf(el) : null }
  }
  for (const e of events) {
    if (e.type !== 'creaturesFought' || e.creatureId === e.opponentId || fights.length >= MAX_FIGHTS) continue
    const one = fighter(e.creatureId)
    const other = fighter(e.opponentId)
    if (one && other) fights.push([one, other])
  }
  return fights
}

/** How far each of two cards travels so that their edges meet halfway. */
export function lungeDistance(a: DOMRect, b: DOMRect): number {
  const dx = Math.abs(centre(b).x - centre(a).x)
  const dy = Math.abs(centre(b).y - centre(a).y)
  const apart = Math.hypot(dx, dy)
  if (apart < 1) return 0
  // Half a card, measured along the line between them.
  const half = (r: DOMRect) => apart * Math.min(dx > 0 ? r.width / 2 / dx : Infinity, dy > 0 ? r.height / 2 / dy : Infinity)
  return Math.max(10, (apart - half(a) - half(b)) / 2 + 6)
}

function lunge(from: Point, to: Point, distance: number): Lunge {
  const apart = Math.hypot(to.x - from.x, to.y - from.y) || 1
  const ux = (to.x - from.x) / apart
  const uy = (to.y - from.y) / apart
  const at = (d: number, turn = 0, scale = 1) => `translate(${ux * d}px, ${uy * d}px) rotate(${turn}deg) scale(${scale})`
  const lean = ux >= 0 ? 1 : -1
  const hit = FIGHT_IMPACT_MS / FIGHT_MS
  return {
    duration: FIGHT_MS,
    frames: [
      { transform: at(0), easing: 'cubic-bezier(0.3, 0, 0.4, 1)' },
      // A breath back, then all of it at once.
      { transform: at(-Math.min(14, distance * 0.3), -2 * lean, 1.04), offset: hit * 0.48, easing: 'cubic-bezier(0.7, 0, 0.9, 0.6)' },
      { transform: at(distance, 3 * lean, 1.04), offset: hit, easing: 'cubic-bezier(0.1, 0.7, 0.2, 1)' },
      { transform: at(0) },
    ],
  }
}

/** A short flare where the two meet. */
function flare(layer: HTMLElement, at: Point, angle: number) {
  const spark = (width: number, height: number, turn: number, from: string, to: string, background: string) => {
    const el = document.createElement('div')
    Object.assign(el.style, {
      position: 'fixed', left: `${at.x - width / 2}px`, top: `${at.y - height / 2}px`, width: `${width}px`, height: `${height}px`,
      borderRadius: '50%', background, rotate: `${turn}deg`, mixBlendMode: 'plus-lighter', opacity: '0',
    })
    layer.append(el)
    const burst = el.animate(
      [{ opacity: 1, transform: from }, { opacity: 0, transform: to }],
      { duration: 260, delay: FIGHT_IMPACT_MS - 10, easing: 'cubic-bezier(0.1, 0.7, 0.3, 1)' },
    )
    burst.onfinish = burst.oncancel = () => el.remove()
  }
  spark(96, 96, 0, 'scale(0.35)', 'scale(1)', 'radial-gradient(circle, rgba(255, 240, 214, 0.9), rgba(255, 172, 84, 0.4) 34%, transparent 68%)')
  // Across the line of attack, where the edges grind against each other.
  spark(150, 5, angle + 90, 'scaleX(0.25)', 'scaleX(1)', 'linear-gradient(90deg, transparent, rgba(255, 232, 196, 0.95), transparent)')
}

/** Plays [fights]; returns the lunge of each fighter that isn't staying, for its own copy to play. */
export function playFights(layer: HTMLElement, fights: readonly Fight[]): ReadonlyMap<EntityId, Lunge> {
  const leaving = new Map<EntityId, Lunge>()
  for (const [a, b] of fights) {
    const distance = lungeDistance(a.rect, b.rect)
    const from = centre(a.rect)
    const to = centre(b.rect)
    for (const [self, other] of [[a, b], [b, a]] as const) {
      const move = lunge(centre(self.rect), centre(other.rect), distance)
      if (!self.node) {
        leaving.set(self.cardId, move)
        continue
      }
      const box = mount(layer, { node: self.node, rect: self.rect })
      box.animate(move.frames, { duration: FIGHT_MS })
      // Hand over to the card itself, wherever the board has put it, while the copy comes to rest.
      const card = battlefieldCardElement(self.cardId)
      card?.animate([{ opacity: 0 }, { opacity: 0, offset: 0.86 }, { opacity: 1 }], { duration: FIGHT_MS })
      box.animate([{ opacity: 1 }, { opacity: 1, offset: 0.86 }, { opacity: 0 }], { duration: FIGHT_MS })
      after(box, FIGHT_MS)
    }
    flare(layer, { x: (from.x + to.x) / 2, y: (from.y + to.y) / 2 }, (Math.atan2(to.y - from.y, to.x - from.x) * 180) / Math.PI)
  }
  return leaving
}
