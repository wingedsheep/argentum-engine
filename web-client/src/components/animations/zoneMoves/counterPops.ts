import type { ClientGameState, EntityId } from '@/types'
import { ZoneType } from '@/types'
import { counterManaClass } from '@/assets/icons/keywords'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { centre, type Point } from './playZoneMoves'

const POP_MS = 420
/** Proliferate and the like: one badge answers the next across the table, still as a single beat. */
const RIPPLE_MS = 55
const MAX_RIPPLE_MS = 380
const MAX_POPS = 40

const GAINED = 'rgb(255, 226, 150)'
const LOST = 'rgb(150, 160, 190)'

/** A kind of counter that went up or down, on a permanent or on a player. */
export interface CounterPop {
  readonly holder: EntityId
  readonly kind: string
  readonly onPlayer: boolean
  readonly gained: boolean
}

const PLAYER_COUNTERS = {
  poison: 'poisonCounters', energy: 'energyCounters', experience: 'experienceCounters', rad: 'radCounters', ticket: 'ticketCounters',
} as const

/** Every counter that changed on something that was there before and still is. */
export function changedCounters(previous: ClientGameState | null, next: ClientGameState): CounterPop[] {
  if (!previous) return []
  const pops: CounterPop[] = []
  const compare = (holder: EntityId, onPlayer: boolean, kind: string, before: number, now: number) => {
    if (before !== now) pops.push({ holder, kind, onPlayer, gained: now > before })
  }
  const inPlay = new Set(previous.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds))
  for (const zone of next.zones) {
    if (zone.zoneId.zoneType !== ZoneType.BATTLEFIELD) continue
    for (const id of zone.cardIds) {
      const before = previous.cards[id]?.counters as Partial<Record<string, number>> | undefined
      const now = next.cards[id]?.counters as Partial<Record<string, number>> | undefined
      if (!inPlay.has(id) || !before || !now || before === now) continue
      for (const kind of new Set([...Object.keys(before), ...Object.keys(now)])) compare(id, false, kind, before[kind] ?? 0, now[kind] ?? 0)
    }
  }
  for (const player of next.players) {
    const then = previous.players.find((p) => p.playerId === player.playerId)
    if (!then) continue
    for (const [kind, field] of Object.entries(PLAYER_COUNTERS)) compare(player.playerId, true, kind, then[field] ?? 0, player[field] ?? 0)
  }
  return pops
}

/** The badge that shows the counter; null when the last one is gone or the board has no badge for it. */
function badgeOf({ holder, kind, onPlayer }: CounterPop): HTMLElement | null {
  if (onPlayer) return document.querySelector<HTMLElement>(`[data-player-counter="${CSS.escape(holder)}:${kind}"]`)
  const card = battlefieldCardElement(holder)
  // +1/+1 and -1/-1 counters share one badge, whose icon is that of the sum.
  const icons = kind.startsWith('PLUS_') || kind.startsWith('MINUS_') ? ['counter-plus', 'counter-minus'] : [counterManaClass[kind], kind.toLowerCase()]
  for (const icon of icons) {
    const badge = icon && card?.querySelector(`i.ms-${icon}`)?.parentElement
    if (badge) return badge
  }
  return null
}

/** Let each badge answer its new number. Call it once the new numbers are on screen. */
export function playCounterPops(layer: HTMLElement, pops: readonly CounterPop[]): void {
  const badges = new Map<HTMLElement, CounterPop & { at: Point }>()
  for (const pop of pops.slice(0, MAX_POPS)) {
    const badge = badgeOf(pop)
    if (!badge || badges.has(badge)) continue
    const rect = badge.getBoundingClientRect()
    if (rect.width > 0 && rect.right > 0 && rect.left < window.innerWidth) badges.set(badge, { ...pop, at: centre(rect) })
  }
  const ordered = [...badges].sort(([, a], [, b]) => a.at.x - b.at.x)
  const ripple = Math.min(RIPPLE_MS, MAX_RIPPLE_MS / Math.max(1, ordered.length))
  ordered.forEach(([badge, { at, gained }], i) => {
    const delay = i * ripple
    badge.animate(
      gained
        ? [{ scale: '1', filter: 'brightness(1)' }, { scale: '1.42', filter: 'brightness(1.5)', offset: 0.28 }, { scale: '1', filter: 'brightness(1)' }]
        : [{ scale: '1' }, { scale: '0.78', filter: 'brightness(0.75)', offset: 0.3 }, { scale: '1' }],
      { duration: POP_MS, delay, easing: 'cubic-bezier(0.2, 0.7, 0.3, 1)' },
    )
    if (gained) ring(layer, at, GAINED, delay)
    else ring(layer, at, LOST, delay, true)
  })
}

/** A thin circle opening from the badge, or closing on it as counters come off. */
function ring(layer: HTMLElement, at: Point, color: string, delay: number, inward = false) {
  const size = 58
  const el = document.createElement('div')
  Object.assign(el.style, {
    position: 'fixed', left: `${at.x - size / 2}px`, top: `${at.y - size / 2}px`, width: `${size}px`, height: `${size}px`, boxSizing: 'border-box',
    borderRadius: '50%', border: `1.5px solid ${color}`, opacity: '0', mixBlendMode: 'plus-lighter',
  })
  layer.append(el)
  const small = { opacity: inward ? 0 : 0.8, transform: 'scale(0.35)' }
  const wide = { opacity: inward ? 0.45 : 0, transform: 'scale(1)' }
  const open = el.animate(inward ? [wide, small] : [small, wide], { duration: POP_MS, delay: delay + 40, easing: 'cubic-bezier(0.1, 0.6, 0.3, 1)' })
  open.onfinish = open.oncancel = () => el.remove()
}
