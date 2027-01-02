import type { ClientEvent, ClientGameState, DamageDealtEvent, EntityId } from '@/types'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { centre, visibleRect, type Point } from './playZoneMoves'

/** From the blow on the blocker until what is left of it reaches the defender. */
export const SURGE_MS = 300
/** The whole streak, with its tail gone into the target: the board keeps still until then. */
export const SURGE_GONE_MS = SURGE_MS / 0.7
const LAND_MS = 300

const AMBER = '255, 176, 84'
const HOT = '#fff3d6'

/** An attacker with trample whose damage carried on past what stood in its way. */
export interface Breach {
  readonly attackerId: EntityId
  /** What it went through: the one it hit hardest. */
  readonly through: EntityId
  /** The player, planeswalker or battle behind it. */
  readonly targetId: EntityId
  readonly amount: number
}

/** [previous] is the combat as it was before the damage; it knows blockers that took none of it. */
export function breaches(events: readonly ClientEvent[], previous: ClientGameState | null): readonly Breach[] {
  const bySource = new Map<EntityId, DamageDealtEvent[]>()
  for (const e of events) {
    if (e.type !== 'damageDealt' || !e.trample || !e.sourceId || e.amount <= 0) continue
    bySource.set(e.sourceId, [...(bySource.get(e.sourceId) ?? []), e])
  }
  const found: Breach[] = []
  for (const [attackerId, hits] of bySource) {
    const attacker = previous?.combat?.attackers.find((a) => a.creatureId === attackerId)
    const attacked = attacker && attacker.attackingTarget.type !== 'Player' ? attacker.attackingTarget.permanentId : null
    const last = hits.find((h) => h.targetIsPlayer) ?? hits.find((h) => h.targetId === attacked)
    if (!last) continue
    const inTheWay = hits.filter((h) => h !== last && !h.targetIsPlayer).sort((a, b) => b.amount - a.amount)
    const through = inTheWay[0]?.targetId ?? attacker?.blockedBy[0]
    if (through) found.push({ attackerId, through, targetId: last.targetId, amount: last.amount })
  }
  return found
}

/** Where a breach runs, measured while the blocker still stood. */
export interface Surge { readonly from: Point; readonly heading: Point; readonly blocker: DOMRect; readonly targetId: EntityId; readonly amount: number }

/** Call it before the new state is committed: a blocker that died is still there. */
export function captureSurges(found: readonly Breach[]): readonly Surge[] {
  if (typeof document === 'undefined' || document.hidden) return []
  return found.flatMap(({ attackerId, through, targetId, amount }) => {
    const attacker = battlefieldCardElement(attackerId)?.getBoundingClientRect()
    const blocker = battlefieldCardElement(through)?.getBoundingClientRect()
    if (!attacker || !blocker || blocker.width === 0 || blocker.right <= 0 || blocker.left >= window.innerWidth) return []
    const from = centre(blocker)
    const a = centre(attacker)
    const apart = Math.hypot(from.x - a.x, from.y - a.y)
    if (apart < 1) return []
    return [{ from, heading: { x: (from.x - a.x) / apart, y: (from.y - a.y) / apart }, blocker, targetId, amount }]
  })
}

/** From the middle of a card to its edge, along [heading]. */
const reachOf = (heading: Point, { width, height }: Pick<DOMRect, 'width' | 'height'>) => (Math.abs(heading.x) * width + Math.abs(heading.y) * height) / 2

const within = (v: number, size: number) => Math.min(size - 20, Math.max(20, v))

/** Right through the blocker with the attacker's momentum, then round to the defender, all of it inside [screen]. */
export function surgePath(
  { from: middle, heading, blocker }: { from: Point; heading: Point; blocker: Pick<DOMRect, 'width' | 'height'> },
  to: Point,
  screen: { width: number; height: number },
): string {
  const reach = reachOf(heading, blocker)
  const near = { x: middle.x - heading.x * reach, y: middle.y - heading.y * reach }
  const far = { x: middle.x + heading.x * reach, y: middle.y + heading.y * reach }
  const apart = Math.hypot(to.x - middle.x, to.y - middle.y)
  const carry = reach + Math.max(blocker.height * 0.9, Math.min(apart * 0.45, blocker.height * 1.6))
  const out = { x: within(middle.x + heading.x * carry, screen.width), y: within(middle.y + heading.y * carry, screen.height) }
  const bend = { x: out.x + (to.x - out.x) * 0.62, y: out.y + (to.y - out.y) * 0.3 }
  const n = (v: number) => v.toFixed(1)
  return `M ${n(near.x)} ${n(near.y)} L ${n(far.x)} ${n(far.y)} C ${n(out.x)} ${n(out.y)} ${n(bend.x)} ${n(bend.y)} ${n(to.x)} ${n(to.y)}`
}

/** Everything here is drawn over the blocker's copy, which may be falling apart underneath it. */
const SVG = 'http://www.w3.org/2000/svg'

/** Strokes that share a head and get shorter as they get wider: enough of them make one smooth taper. */
const LAYERS = 14
const TAPER = [
  ...Array.from({ length: LAYERS }, (_, i) => {
    const t = i / (LAYERS - 1)
    return { width: 1.2 + 15 * t, tail: 10 + 210 * (1 - t) ** 1.25, color: `rgba(${AMBER}, ${(0.3 - 0.17 * t).toFixed(2)})` }
  }),
  ...Array.from({ length: 5 }, (_, i) => ({ width: 1 + i * 1.05, tail: 104 - i * 22, color: HOT })),
]

function streak(layer: HTMLElement, d: string, size: number, delay: number) {
  const svg = document.createElementNS(SVG, 'svg')
  Object.assign(svg.style, { position: 'fixed', inset: '0', width: '100%', height: '100%', overflow: 'visible', zIndex: '1', mixBlendMode: 'plus-lighter' })
  const paths = TAPER.map(({ width, color }) => {
    const path = document.createElementNS(SVG, 'path')
    path.setAttribute('d', d)
    Object.assign(path.style, { fill: 'none', stroke: color, strokeWidth: `${width * size}px`, strokeLinecap: 'round' })
    svg.append(path)
    return path
  })
  layer.append(svg)
  const length = paths[0]!.getTotalLength()
  paths.forEach((path, i) => {
    const tail = Math.min(TAPER[i]!.tail * size, length * 0.7)
    path.style.strokeDasharray = `${tail} ${length + tail * 2}`
    // Nothing shows before it sets off: the dash waits just short of the start of the path.
    path.style.strokeDashoffset = `${tail + 20}`
    // The head arrives on time; the tail follows it into the target.
    path.animate([{ strokeDashoffset: tail, easing: 'cubic-bezier(0.35, 0.1, 0.55, 1)' }, { strokeDashoffset: tail - length, offset: 0.7, easing: 'ease-out' }, { strokeDashoffset: -length - 20 }],
      { duration: SURGE_GONE_MS, delay, fill: 'forwards' })
  })
  const life = svg.animate([], { duration: delay + SURGE_GONE_MS })
  life.onfinish = life.oncancel = () => svg.remove()
}

const piece = (layer: HTMLElement, style: Partial<CSSStyleDeclaration>, frames: Keyframe[], timing: KeyframeAnimationOptions) => {
  const el = document.createElement('div')
  Object.assign(el.style, { position: 'fixed', opacity: '0', zIndex: '1', mixBlendMode: 'plus-lighter', ...style })
  layer.append(el)
  const play = el.animate(frames, timing)
  play.onfinish = play.oncancel = () => el.remove()
}

/** The blow goes through the blocker: a cut of light across it, and splinters out of its far side. */
function breach(layer: HTMLElement, { from, heading, blocker }: Surge, delay: number) {
  const angle = Math.atan2(heading.y, heading.x)
  const reach = reachOf(heading, blocker)
  const edge = { x: from.x + heading.x * reach * 0.8, y: from.y + heading.y * reach * 0.8 }
  const across = blocker.width * 1.25
  piece(layer, {
    left: `${edge.x - across / 2}px`, top: `${edge.y - across * 0.19}px`, width: `${across}px`, height: `${across * 0.38}px`, borderRadius: '50%',
    rotate: `${angle + Math.PI / 2}rad`, background: `radial-gradient(closest-side, rgba(255, 240, 210, 0.95), rgba(${AMBER}, 0.5) 38%, transparent)`,
  }, [{ opacity: 0.95, transform: 'scale(0.2, 0.5)' }, { opacity: 0, transform: 'scale(1, 1)' }], { duration: 300, delay, easing: 'cubic-bezier(0.1, 0.7, 0.3, 1)' })
  for (let i = 0; i < 9; i++) {
    // Spread over the cone by the golden ratio: even, without looking like a comb.
    const t = (i * 0.618) % 1
    const turn = angle + (t - 0.5) * 1.5
    const far = blocker.height * (0.34 + ((i * 0.383) % 1) * 0.42)
    const long = 7 + (i % 3) * 4
    piece(layer, {
      left: `${edge.x - long / 2}px`, top: `${edge.y - 2}px`, width: `${long}px`, height: '4px',
      background: i % 3 === 0 ? HOT : `rgb(${AMBER})`, clipPath: 'polygon(0 50%, 70% 0, 100% 50%, 70% 100%)',
    }, [
      { opacity: 1, transform: `rotate(${turn}rad) translateX(0) scale(1)` },
      { opacity: 0.9, offset: 0.5 },
      { opacity: 0, transform: `rotate(${turn}rad) translateX(${far}px) scale(0.3)` },
    ], { duration: 300 + (i % 4) * 45, delay, easing: 'cubic-bezier(0.1, 0.65, 0.35, 1)' })
  }
}

function land(layer: HTMLElement, at: Point, delay: number) {
  const size = 96
  piece(layer, {
    left: `${at.x - size / 2}px`, top: `${at.y - size / 2}px`, width: `${size}px`, height: `${size}px`, boxSizing: 'border-box',
    borderRadius: '50%', border: `3px solid rgb(${AMBER})`, boxShadow: `0 0 16px rgba(${AMBER}, 0.6), inset 0 0 14px rgba(${AMBER}, 0.5)`,
  }, [{ opacity: 0.95, transform: 'scale(0.45)' }, { opacity: 0, transform: 'scale(1.15)' }], { duration: LAND_MS, delay, easing: 'cubic-bezier(0.1, 0.6, 0.3, 1)' })
}

/** Carry each breach on to the defender, from the moment of [impact]. */
export function playSurges(layer: HTMLElement, surges: readonly Surge[], impact: number): void {
  for (const surge of surges) {
    const id = CSS.escape(surge.targetId)
    const target = battlefieldCardElement(surge.targetId)?.getBoundingClientRect()
      ?? visibleRect(`[data-life-display="${id}"]`) ?? visibleRect(`[data-player-id="${id}"]`)
    if (!target) {
      breach(layer, surge, impact)
      continue
    }
    const to = centre(target)
    // The splinters fly as it comes out of the far side.
    const inside = 2 * reachOf(surge.heading, surge.blocker)
    breach(layer, surge, impact + SURGE_MS * 0.7 * (inside / (inside + Math.hypot(to.x - surge.from.x, to.y - surge.from.y))))
    // A bigger hit is a heavier one, within reason.
    streak(layer, surgePath(surge, to, { width: window.innerWidth, height: window.innerHeight }), Math.min(1.35, 0.8 + surge.amount * 0.07), impact)
    land(layer, to, impact + SURGE_MS - 20)
  }
}
