import type { ClientGameState, EntityId } from '@/types'
import { ZoneType } from '@/types'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { after, centre, copyOf, mount, type BoardPositions, type Point } from './playZoneMoves'

const CROSS_MS = 620
const GLOW_MS = 420
const RIPPLE_MS = 50
const MAX_RIPPLE_MS = 300
/** More than this at once (a mass exchange) and the board simply settles into place. */
const MAX_CROSSING = 24

/** A permanent that changed sides, and the colour of whoever has it now. */
export interface Handover { readonly cardId: EntityId; readonly color: string }

/** Permanents that were and are in play, under somebody else than before. */
export function changedSides(previous: ClientGameState | null, next: ClientGameState): EntityId[] {
  if (!previous) return []
  const inPlay = (state: ClientGameState) =>
    new Set(state.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds))
  const before = inPlay(previous)
  return [...inPlay(next)].filter((id) => {
    const then = previous.cards[id]
    const now = next.cards[id]
    return before.has(id) && then && now && then.controllerId !== now.controllerId
  })
}

/**
 * Carry each permanent across to its new controller, lifted over the rest of the board, and let it
 * glow in their colour as it is put down. Call it once they stand in their new places.
 */
export function playHandovers(layer: HTMLElement, handovers: readonly Handover[], from: BoardPositions): void {
  const crossing = handovers.slice(0, MAX_CROSSING).flatMap(({ cardId, color }) => {
    const card = battlefieldCardElement(cardId)
    const start = from.cards.get(cardId)
    if (!(card instanceof HTMLElement) || !start) return []
    return [{ card, color, start, rect: card.getBoundingClientRect() }]
  }).sort((a, b) => a.start.x - b.start.x)
  const ripple = Math.min(RIPPLE_MS, MAX_RIPPLE_MS / Math.max(1, crossing.length))
  crossing.forEach((c, i) => cross(layer, c, i * ripple))
}

function cross(layer: HTMLElement, { card, color, start, rect }: { card: HTMLElement; color: string; start: Point; rect: DOMRect }, delay: number) {
  const box = mount(layer, { node: copyOf(card), rect })
  const end = centre(rect)
  const dx = start.x - end.x
  const dy = start.y - end.y
  const landed = delay + CROSS_MS
  // The card itself is already in its new place, and takes over there.
  card.animate([{ opacity: 0 }, { opacity: 0 }], { duration: landed })
  box.animate([{ translate: `${dx}px ${dy}px` }, { translate: '0 0' }], { duration: CROSS_MS, delay, easing: 'cubic-bezier(0.45, 0, 0.15, 1)', fill: 'both' })
  // Up, over, and down: the shadow falls further away the higher it is held.
  const held = (scale: number, drop: number, glow: string) => ({ scale: String(scale), filter: `drop-shadow(0 ${drop}px ${drop * 1.2}px rgba(0, 0, 0, 0.5)) drop-shadow(0 0 ${glow})` })
  box.animate([
    held(1, 0, `0 transparent`),
    { ...held(1.12, 16, `5px ${color}`), offset: 0.38 },
    { ...held(1.12, 16, `7px ${color}`), offset: 0.62 },
    held(1, 1, `9px ${color}`),
  ], { duration: CROSS_MS, delay, easing: 'ease-in-out', fill: 'both' })
  after(box, landed)
  card.animate([{ filter: `drop-shadow(0 0 9px ${color})` }, { filter: 'drop-shadow(0 0 0 transparent)' }], { duration: GLOW_MS, delay: landed, easing: 'ease-out' })
}
