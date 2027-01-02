import type { ClientGameState, EntityId } from '@/types'
import { playerAnchorElement } from '@/utils/cardAnchor'
import { centre, type Point } from './playZoneMoves'

const RISE_MS = 380
const CROSS_MS = 780
const LAND_MS = 520
const SIZE = 46
const GOLD = '#ffd76a'

/** What one player at the table holds, until somebody takes it from them. */
const SYMBOLS = { monarch: '👑', initiative: '🗝️' } as const
type Designation = keyof typeof SYMBOLS

/** The crown or the initiative on its way to a new holder, from where it was drawn until now. */
export interface Crown { readonly kind: Designation; readonly to: EntityId; readonly from: Point | null }

const holderOf = (state: ClientGameState, kind: Designation): EntityId | undefined =>
  state.players.find((p) => p.activeEffects?.some((e) => e.effectId === kind))?.playerId

/** Designations that got a new holder between two states. */
export function newHolders(previous: ClientGameState | null, next: ClientGameState): { kind: Designation; to: EntityId; before: EntityId | undefined }[] {
  if (!previous) return []
  return (Object.keys(SYMBOLS) as Designation[]).flatMap((kind) => {
    const before = holderOf(previous, kind)
    const to = holderOf(next, kind)
    return to && to !== before ? [{ kind, to, before }] : []
  })
}

/** Note where each crown that is about to change heads is now. Call it before the new state is drawn. */
export function captureCrowns(previous: ClientGameState | null, next: ClientGameState): Crown[] {
  return newHolders(previous, next).map(({ kind, to, before }) => {
    const at = before && (badgeOf(before, kind) ?? playerAnchorElement(before))
    return { kind, to, from: at ? centre(at.getBoundingClientRect()) : null }
  })
}

const badgeOf = (player: EntityId, kind: Designation) =>
  [...document.querySelectorAll<HTMLElement>(`[data-player-effect="${CSS.escape(player)}:${kind}"]`)]
    .find((el) => el.getBoundingClientRect().width > 0)

/** Lift the crown off its old holder, or out of the middle of the table, and set it down on the new one. */
export function passCrown(layer: HTMLElement, { kind, to, from }: Crown): void {
  const badge = badgeOf(to, kind)
  const target = badge ?? playerAnchorElement(to)
  if (!target) return
  const end = centre(target.getBoundingClientRect())
  const start = from ?? { x: window.innerWidth / 2, y: window.innerHeight / 2 }
  const total = RISE_MS + CROSS_MS
  const arc = Math.min(90, Math.hypot(end.x - start.x, end.y - start.y) * 0.16)

  const crown = document.createElement('div')
  crown.textContent = SYMBOLS[kind]
  Object.assign(crown.style, {
    position: 'fixed', left: `${end.x - SIZE / 2}px`, top: `${end.y - SIZE / 2}px`, width: `${SIZE}px`, height: `${SIZE}px`,
    display: 'grid', placeItems: 'center', fontSize: `${SIZE * 0.8}px`, lineHeight: '1', filter: `drop-shadow(0 0 12px ${GOLD}) drop-shadow(0 8px 10px rgba(0, 0, 0, 0.5))`,
  })
  layer.append(crown)
  const away = `${start.x - end.x}px ${start.y - end.y}px`
  crown.animate([
    { translate: away, easing: 'linear' },
    { translate: away, offset: RISE_MS / total, easing: 'cubic-bezier(0.5, 0, 0.15, 1)' },
    { translate: '0 0' },
  ], { duration: total, fill: 'both' })
  const flight = crown.animate([
    { opacity: 0, transform: `scale(${from ? 0.35 : 1.7})`, easing: 'cubic-bezier(0.2, 0.8, 0.3, 1)' },
    { opacity: 1, transform: 'translateY(-14px) scale(1.15)', offset: RISE_MS / total, easing: 'ease-out' },
    { opacity: 1, transform: `translateY(${-arc}px) scale(1.15)`, offset: (RISE_MS + CROSS_MS * 0.5) / total, easing: 'ease-in' },
    { opacity: 1, transform: 'scale(0.4)' },
  ], { duration: total })
  flight.onfinish = flight.oncancel = () => crown.remove()

  if (badge) {
    // The badge is already there; it takes over from the crown as that lands.
    badge.animate([{ opacity: 0 }, { opacity: 0 }], { duration: total })
    badge.animate([{ scale: '1.35', filter: `brightness(1.5) drop-shadow(0 0 12px ${GOLD})` }, { scale: '1', filter: 'brightness(1) drop-shadow(0 0 0 transparent)' }],
      { duration: LAND_MS, delay: total, easing: 'cubic-bezier(0.2, 0.7, 0.3, 1)' })
  }
  const ring = document.createElement('div')
  Object.assign(ring.style, {
    position: 'fixed', left: `${end.x - 45}px`, top: `${end.y - 45}px`, width: '90px', height: '90px', boxSizing: 'border-box',
    borderRadius: '50%', border: `2px solid ${GOLD}`, opacity: '0', mixBlendMode: 'plus-lighter',
  })
  layer.append(ring)
  const open = ring.animate([{ opacity: 0.8, transform: 'scale(0.2)' }, { opacity: 0, transform: 'scale(1)' }], { duration: LAND_MS, delay: total - 40, easing: 'cubic-bezier(0.1, 0.6, 0.3, 1)' })
  open.onfinish = open.oncancel = () => ring.remove()
}
