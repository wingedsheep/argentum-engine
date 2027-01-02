import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'

const TURN_MS = 1150
const EXTRA_TURN_MS = 2100
const EXTRA_COLOR = '#ffd88a'

/** A turn that begins, and the colour of the player who takes it. */
export interface TurnChange { readonly text: string; readonly color: string; readonly extra: boolean }

/**
 * Say whose turn begins, over the phase bar that tells it for the rest of the turn. It comes round
 * every turn, so it is brief and takes no clicks; an extra turn is rare and gets a fanfare.
 */
export function announceTurn(layer: HTMLElement, { text, color, extra }: TurnChange): void {
  layer.querySelector('[data-turn-banner]')?.remove()
  const strip = document.querySelector('[data-phase-strip]')?.getBoundingClientRect()
  const x = strip ? strip.left + strip.width / 2 : window.innerWidth / 2
  const y = strip ? strip.top + strip.height / 2 : window.innerHeight / 2
  const still = prefersReducedMotion()
  const duration = extra ? EXTRA_TURN_MS : TURN_MS
  const reach = Math.min(window.innerWidth, extra ? 1100 : 760)
  const tall = extra ? 104 : 66
  const light = extra ? EXTRA_COLOR : color

  const banner = div({
    position: 'fixed', left: `${x - reach / 2}px`, top: `${y - tall / 2}px`, width: `${reach}px`, height: `${tall}px`,
    display: 'grid', placeItems: 'center', opacity: '0', pointerEvents: 'none',
    background: 'linear-gradient(90deg, transparent, rgba(7, 9, 17, 0.94) 26%, rgba(7, 9, 17, 0.94) 74%, transparent)',
  })
  banner.dataset.turnBanner = ''
  const label = div({
    font: `600 ${Math.min(extra ? 44 : 27, window.innerWidth / (text.length * 0.62))}px var(--font-display)`, color: '#f6f3ea', whiteSpace: 'nowrap',
    textShadow: `0 0 ${extra ? 34 : 20}px ${light}`, letterSpacing: '0.03em',
  })
  label.textContent = text
  banner.append(label)
  for (const edge of ['top', 'bottom'] as const) {
    const line = div({
      position: 'absolute', left: '0', right: '0', height: extra ? '2px' : '1px', [edge]: '0',
      background: `linear-gradient(90deg, transparent 8%, ${light} 50%, transparent 92%)`,
    })
    banner.append(line)
    if (!still) line.animate([{ transform: 'scaleX(0)' }, { transform: 'scaleX(1)' }], { duration: extra ? 620 : 420, easing: 'cubic-bezier(0.15, 0.8, 0.25, 1)' })
  }
  if (extra && !still) {
    // A glint runs along the words.
    const glint = div({
      position: 'absolute', inset: '0', mixBlendMode: 'plus-lighter',
      background: 'linear-gradient(105deg, transparent 42%, rgba(255, 226, 160, 0.34) 50%, transparent 58%)',
    })
    banner.append(glint)
    glint.animate([{ transform: 'translateX(-60%)', opacity: 0 }, { opacity: 1, offset: 0.4 }, { transform: 'translateX(60%)', opacity: 0 }], { duration: 1000, delay: 260, easing: 'ease-in-out', fill: 'both' })
  }
  layer.append(banner)
  if (!still) {
    label.animate(
      [{ letterSpacing: extra ? '0.3em' : '0.14em', filter: 'blur(5px)' }, { letterSpacing: '0.03em', filter: 'blur(0)' }],
      { duration: extra ? 560 : 340, easing: 'cubic-bezier(0.15, 0.8, 0.25, 1)' },
    )
  }
  const show = banner.animate(
    [{ opacity: 0 }, { opacity: 1, offset: extra ? 0.12 : 0.16 }, { opacity: 1, offset: 0.72 }, { opacity: 0 }],
    { duration, easing: 'linear' },
  )
  show.onfinish = show.oncancel = () => banner.remove()
}

function div(style: Partial<CSSStyleDeclaration>): HTMLDivElement {
  const el = document.createElement('div')
  Object.assign(el.style, style)
  return el
}
