import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { keywordManaClass } from '@/assets/icons/keywords'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { centre, type Point } from './playZoneMoves'

/** The venom takes hold before the creature starts to fall, or nobody would see what killed it. */
export const VENOM_MS = 340
const RECEDE_MS = 380

/** The edge a poisoned creature dissolves along. */
export const VENOM = 'rgb(124, 222, 98)'
const SVG = 'http://www.w3.org/2000/svg'

/** Creatures dealt damage by a source with deathtouch, and that source. Any amount of it will do. */
export function poisoned(events: readonly ClientEvent[], previous: ClientGameState | null): ReadonlyMap<EntityId, EntityId | null> {
  const found = new Map<EntityId, EntityId | null>()
  for (const e of events) {
    if (e.type !== 'damageDealt' || !e.deathtouch || e.targetIsPlayer || e.amount <= 0 || found.has(e.targetId)) continue
    // Deathtouch does nothing to a planeswalker or a battle.
    if (previous?.cards[e.targetId]?.cardTypes.some((t) => t.toUpperCase() === 'CREATURE')) found.set(e.targetId, e.sourceId)
  }
  return found
}

/** Where the venom gets in, measured from the card's top left corner. */
export interface Wound { readonly cardId: EntityId; readonly rect: DOMRect; readonly at: Point }

/** The point on the edge of a [width] by [height] card that faces [towards], given from its middle. */
export function woundAt(width: number, height: number, towards: Point | null): Point {
  if (!towards || Math.hypot(towards.x, towards.y) < 1) return { x: width / 2, y: height / 2 }
  const scale = Math.min(width / 2 / Math.max(1e-6, Math.abs(towards.x)), height / 2 / Math.max(1e-6, Math.abs(towards.y)))
  return { x: width / 2 + towards.x * scale, y: height / 2 + towards.y * scale }
}

/** Call it before the new state is committed: both creatures may be about to leave. */
export function captureWounds(bitten: ReadonlyMap<EntityId, EntityId | null>): readonly Wound[] {
  if (typeof document === 'undefined' || document.hidden) return []
  const wounds: Wound[] = []
  for (const [cardId, sourceId] of bitten) {
    const rect = battlefieldCardElement(cardId)?.getBoundingClientRect()
    if (!rect || rect.width === 0 || rect.right <= 0 || rect.left >= window.innerWidth) continue
    const source = sourceId ? battlefieldCardElement(sourceId)?.getBoundingClientRect() : undefined
    const from = source && centre(source)
    const middle = centre(rect)
    wounds.push({ cardId, rect, at: woundAt(rect.width, rect.height, from ? { x: from.x - middle.x, y: from.y - middle.y } : null) })
  }
  return wounds
}

interface Vein { readonly d: string; readonly depth: number; readonly begin: number; readonly end: number }

/** Branching veins from [at] across the card. The same card always gets the same ones. */
export function veins(width: number, height: number, at: Point, seed: string): readonly Vein[] {
  let state = [...seed].reduce((h, c) => Math.imul(h ^ c.charCodeAt(0), 16777619) >>> 0, 2166136261)
  const random = () => {
    state = (Math.imul(state, 1664525) + 1013904223) >>> 0
    return state / 4294967296
  }
  const found: Vein[] = []
  const size = Math.hypot(width, height)
  const grow = (from: Point, heading: number, length: number, depth: number, begin: number) => {
    const steps = depth === 0 ? 6 : 4
    const end = Math.min(1, begin + (length / size) * 0.9)
    let { x, y } = from
    let turn = heading
    let d = `M ${x.toFixed(1)} ${y.toFixed(1)}`
    for (let i = 1; i <= steps; i++) {
      turn += (random() - 0.5) * 0.95
      const bend = { x: x + Math.cos(turn) * length / steps / 2, y: y + Math.sin(turn) * length / steps / 2 }
      turn += (random() - 0.5) * 0.5
      x = bend.x + Math.cos(turn) * length / steps / 2
      y = bend.y + Math.sin(turn) * length / steps / 2
      d += ` Q ${bend.x.toFixed(1)} ${bend.y.toFixed(1)} ${x.toFixed(1)} ${y.toFixed(1)}`
      if (depth < 2 && i < steps && random() < 0.72) {
        const side = random() < 0.5 ? -1 : 1
        grow({ x, y }, turn + side * (0.5 + random() * 0.6), length * (0.32 + random() * 0.2), depth + 1, begin + (end - begin) * (i / steps))
      }
    }
    found.push({ d, depth, begin, end })
  }
  const inward = Math.atan2(height / 2 - at.y, width / 2 - at.x)
  const centred = Math.hypot(width / 2 - at.x, height / 2 - at.y) < 1
  const roots = 5
  for (let i = 0; i < roots; i++) {
    const spread = centred ? (i / roots) * Math.PI * 2 : inward + ((i + 0.5) / roots - 0.5) * 2.5
    grow(at, spread, size * (centred ? 0.42 : 0.62 + random() * 0.24), 0, 0)
  }
  return found
}

/** The venom in a card: spreading from the wound, and the mark of what did it, [aside] when the middle is taken. */
export function venomIn({ cardId, rect, at }: Wound, delay: number, aside = false): HTMLElement {
  const { width, height } = rect
  const venom = document.createElement('div')
  Object.assign(venom.style, { position: 'absolute', inset: '0', overflow: 'hidden', borderRadius: '5px', pointerEvents: 'none' })

  const stain = document.createElement('div')
  const spread = Math.hypot(width, height) * 1.25
  Object.assign(stain.style, {
    position: 'absolute', left: `${at.x - spread}px`, top: `${at.y - spread}px`, width: `${spread * 2}px`, height: `${spread * 2}px`, transform: 'scale(0)',
    background: 'radial-gradient(closest-side, rgba(38, 78, 30, 0.7), rgba(12, 28, 14, 0.68) 72%, transparent)',
  })
  stain.animate([{ transform: 'scale(0)' }, { transform: 'scale(1)' }], { duration: VENOM_MS, delay, easing: 'cubic-bezier(0.25, 0.6, 0.4, 1)', fill: 'forwards' })
  venom.append(stain)

  const svg = document.createElementNS(SVG, 'svg')
  Object.assign(svg.style, { position: 'absolute', inset: '0', width: `${width}px`, height: `${height}px`, filter: 'drop-shadow(0 0 2.5px rgba(108, 214, 78, 0.6))' })
  const thick = Math.max(0.7, width / 110)
  for (const [color, grown] of [['rgba(8, 20, 8, 0.85)', 2.2], ['#93dc74', 1]] as const) {
    for (const { d, depth, begin, end } of veins(width, height, at, cardId)) {
      const path = document.createElementNS(SVG, 'path')
      path.setAttribute('d', d)
      path.setAttribute('pathLength', '1')
      Object.assign(path.style, {
        fill: 'none', stroke: color, strokeWidth: `${[2, 1.2, 0.7][depth]! * thick * grown}px`, strokeLinecap: 'round', strokeLinejoin: 'round',
        // A gap longer than the path, or its round cap shows before it starts.
        strokeDasharray: '1 2', strokeDashoffset: '1.1',
      })
      path.animate([{ strokeDashoffset: 1.1 }, { strokeDashoffset: 0 }],
        { duration: Math.max(40, (end - begin) * VENOM_MS), delay: delay + begin * VENOM_MS, easing: 'ease-out', fill: 'forwards' })
      svg.append(path)
    }
  }
  venom.append(svg)

  const size = Math.min(width, height) * 0.5
  const middle = {
    x: aside && width > height ? width * 0.78 : width / 2,
    y: aside && width <= height ? height * 0.2 : height / 2,
  }
  const mark = document.createElement('div')
  Object.assign(mark.style, {
    position: 'absolute', left: `${middle.x - size / 2}px`, top: `${middle.y - size / 2}px`, width: `${size}px`, height: `${size}px`, display: 'grid', placeItems: 'center',
    borderRadius: '50%', background: 'radial-gradient(circle, rgba(6, 16, 8, 0.92) 42%, rgba(6, 16, 8, 0.55) 62%, transparent 72%)', color: '#d4ffc2', opacity: '0',
    fontSize: `${size * 0.6}px`, lineHeight: '1', textShadow: '0 0 8px rgba(124, 240, 96, 0.9)',
  })
  const icon = document.createElement('i')
  icon.className = `ms ms-${keywordManaClass.DEATHTOUCH}`
  mark.append(icon)
  mark.animate([{ opacity: 0, transform: 'scale(1.5)' }, { opacity: 1, transform: 'scale(1)' }],
    { duration: 200, delay: delay + 60, easing: 'cubic-bezier(0.2, 0.9, 0.3, 1)', fill: 'forwards' })
  venom.append(mark)
  return venom
}

/** A creature that lives through it, being indestructible for one: the venom takes hold, and lets go. */
export function playSurvivedVenom(layer: HTMLElement, wound: Wound, delay: number): void {
  const card = battlefieldCardElement(wound.cardId)
  if (!card) return
  const box = document.createElement('div')
  // A survivor shows how much damage it took in its middle.
  box.append(venomIn(wound, delay, true))
  Object.assign(box.style, { position: 'fixed', width: `${wound.rect.width}px`, height: `${wound.rect.height}px`, pointerEvents: 'none' })
  layer.append(box)
  // The card leans into its own blow and may be moving over; the venom stays in it.
  let frame = 0
  const follow = () => {
    const now = card.getBoundingClientRect()
    if (now.width > 0) {
      const at = centre(now)
      box.style.left = `${at.x - wound.rect.width / 2}px`
      box.style.top = `${at.y - wound.rect.height / 2}px`
    }
    frame = requestAnimationFrame(follow)
  }
  follow()
  const recede = box.animate([{ opacity: 1 }, { opacity: 0 }], { duration: RECEDE_MS, delay: delay + VENOM_MS + 60, easing: 'ease-in' })
  recede.onfinish = recede.oncancel = () => {
    cancelAnimationFrame(frame)
    box.remove()
  }
}
