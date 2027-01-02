import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { ZoneType } from '@/types'
import { DayNight } from '@/types/enums'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { after, centre, copyOf, mount } from './playZoneMoves'

const AWAY_MS = 190
const BACK_MS = 260
/** The change of light crosses the table in this time, and turns each card over as it passes. */
const SWEEP_MS = 900
const RIPPLE_MS = 45
const MAX_RIPPLE_MS = 320
const MAX_FLIPS = 40

interface Flip {
  readonly cardId: EntityId
  readonly rect: DOMRect
  /** The side that was up. */
  readonly node: HTMLElement
}

export interface Flips {
  readonly cards: readonly Flip[]
  /** Day broke or night fell. */
  readonly turnedTo: DayNight | null
}

/** Permanents that are another side up in [next]: transformed, or a face-down card turned over. */
export function turnedOver(events: readonly ClientEvent[], previous: ClientGameState | null, next: ClientGameState): EntityId[] {
  if (!previous) return []
  const told = new Set(events.flatMap((e) => (e.type === 'transformed' || e.type === 'turnedFaceUp' ? [e.cardId] : [])))
  if (told.size === 0) return []
  const ids = next.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds)
  return ids.filter((id) => {
    const before = previous.cards[id]
    const now = next.cards[id]
    return told.has(id) && before && now && (before.name !== now.name || before.currentFace !== now.currentFace || before.isFaceDown !== now.isFaceDown)
  })
}

/** Copies the sides about to turn away. Call it before the new state is committed. */
export function captureFlips(events: readonly ClientEvent[], previous: ClientGameState | null, next: ClientGameState): Flips {
  const change = events.find((e) => e.type === 'dayNightChanged')
  // Neither day nor night until now: the badge appears, and nothing turns.
  const turnedTo = change?.type === 'dayNightChanged' && change.oldDesignation !== null ? change.newDesignation : null
  if (typeof document === 'undefined' || document.hidden) return { cards: [], turnedTo: null }
  const cards = turnedOver(events, previous, next).slice(0, MAX_FLIPS).flatMap((cardId): Flip[] => {
    const el = battlefieldCardElement(cardId)
    if (!(el instanceof HTMLElement)) return []
    const rect = el.getBoundingClientRect()
    return rect.width > 0 && rect.right > 0 && rect.left < window.innerWidth ? [{ cardId, rect, node: copyOf(el) }] : []
  })
  return { cards, turnedTo }
}

const turn = (deg: number) => `perspective(900px) rotateY(${deg}deg)`

/** Turn each card over where it lies. Called once the new sides are on the board, before the next paint. */
export function playFlips(layer: HTMLElement, { cards, turnedTo }: Flips): void {
  if (turnedTo) sweepLight(layer, turnedTo)
  const ordered = [...cards].sort((a, b) => a.rect.left - b.rect.left)
  const ripple = Math.min(RIPPLE_MS, MAX_RIPPLE_MS / Math.max(1, ordered.length))
  ordered.forEach(({ cardId, rect, node }, i) => {
    const delay = turnedTo ? SWEEP_MS * (0.02 + 0.62 * (centre(rect).x / window.innerWidth)) : i * ripple
    const box = mount(layer, { node, rect })
    // Added to the card's own transform, so a tapped one turns about its own long side.
    node.animate(
      [{ transform: turn(0), filter: 'brightness(1)' }, { transform: turn(-90), filter: 'brightness(0.55)' }],
      { duration: AWAY_MS, delay, easing: 'cubic-bezier(0.5, 0, 0.9, 0.6)', fill: 'both', composite: 'add' },
    )
    after(box, delay + AWAY_MS)
    const card = battlefieldCardElement(cardId)
    if (!card) return
    const lift = { duration: BACK_MS, delay: delay + AWAY_MS, fill: 'backwards' } as const
    card.animate([{ transform: turn(90) }, { transform: turn(0) }], { ...lift, easing: 'cubic-bezier(0.1, 0.5, 0.25, 1)', composite: 'add' })
    card.animate([{ filter: 'brightness(1.7)' }, { filter: 'brightness(1)' }], { ...lift, duration: BACK_MS + 160, easing: 'ease-out' })
    card.animate([{ opacity: 0 }, { opacity: 0 }], { duration: delay + AWAY_MS })
  })
}

/** Dusk or dawn passing over the table, left to right. */
function sweepLight(layer: HTMLElement, to: DayNight) {
  const night = to === DayNight.NIGHT
  const edge = night ? 'rgba(142, 166, 255, 0.24)' : 'rgba(255, 214, 120, 0.26)'
  const wash = night ? 'rgba(38, 52, 128, 0.26)' : 'rgba(255, 176, 76, 0.15)'
  const sky = document.createElement('div')
  Object.assign(sky.style, {
    position: 'fixed', top: '0', left: '0', width: '100vw', height: '100vh', overflow: 'hidden', mixBlendMode: 'screen',
  })
  const band = document.createElement('div')
  // Wide enough that the wash behind the edge still covers the table as the edge leaves it.
  Object.assign(band.style, {
    position: 'absolute', top: '-10%', left: '0', width: '150vw', height: '120%', transform: 'translateX(-150vw) skewX(-8deg)',
    background: `linear-gradient(90deg, transparent, ${wash} 35%, ${wash} 88%, ${edge} 97%, transparent)`,
  })
  sky.append(band)
  layer.append(sky)
  band.animate([{ transform: 'translateX(-150vw) skewX(-8deg)' }, { transform: 'translateX(-30vw) skewX(-8deg)' }], { duration: SWEEP_MS, easing: 'cubic-bezier(0.35, 0.1, 0.5, 1)', fill: 'forwards' })
  sky.animate([{ opacity: 1 }, { opacity: 1, offset: 0.55 }, { opacity: 0 }], { duration: SWEEP_MS + 420, fill: 'forwards' })
  after(sky, SWEEP_MS + 420)
}
