import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { CARD_BACK_IMAGE_URL } from '@/utils/cardImages'
import { visibleRect } from './playZoneMoves'

const LIFT_MS = 260
const PLACE_MS = 420
const STAGGER_MS = 70
const MAX_BACKS = 5
const NOTE_MS = 2000
/** A library is drawn as no more cards than this, and as no more than it has. */
const MAX_RIFFLED = 14
const CUT_MS = 270
const FALL_GAP_MS = 32
const FALL_MS = 170

/** Something the whole table sees happen to a library: cards looked at and put back, or a shuffle. */
export type LibraryMove =
  | { readonly kind: 'shuffle'; readonly ownerId: EntityId; readonly cards: number }
  | { readonly kind: 'look'; readonly ownerId: EntityId; readonly top: number; readonly bottom: number; readonly graveyard: number; readonly note: string | null }

/** The library moves in [events]. Whoever did the looking needs no note about what they chose. */
export function libraryMoves(events: readonly ClientEvent[], state: ClientGameState, viewer: EntityId | null): LibraryMove[] {
  const moves: LibraryMove[] = []
  for (const e of events) {
    if (e.type === 'libraryLooked') {
      const { top, bottom = 0, graveyard = 0 } = e
      const note = [top > 0 && `${top} on top`, bottom > 0 && `${bottom} on the bottom`, graveyard > 0 && `${graveyard} to the graveyard`].filter(Boolean).join(' · ')
      moves.push({ kind: 'look', ownerId: e.playerId, top, bottom, graveyard, note: e.playerId === viewer ? null : note })
    } else if (e.type === 'libraryShuffled' && !moves.some((m) => m.kind === 'shuffle' && m.ownerId === e.playerId)) {
      // One card has no order to change.
      const cards = state.players.find((p) => p.playerId === e.playerId)?.librarySize ?? 0
      if (cards > 1) moves.push({ kind: 'shuffle', ownerId: e.playerId, cards })
    }
  }
  return moves
}

export function playLibraryMove(layer: HTMLElement, move: LibraryMove): void {
  const id = CSS.escape(move.ownerId)
  const pile = visibleRect(`[data-zone-owner="${id}"][data-zone$="-library"]`)
  if (!pile) return
  const still = prefersReducedMotion()
  if (move.kind === 'shuffle') {
    if (!still) riffle(layer, pile, move.cards, document.querySelector(`[data-zone-owner="${id}"][data-zone$="-library"]`))
    return
  }
  if (!still) putBack(layer, pile, visibleRect(`[data-graveyard-id="${id}"]`), move)
  if (move.note) showNote(layer, pile, move.note)
}

/** A face-down card lying exactly on [pile]. */
function back(layer: HTMLElement, pile: DOMRect): HTMLElement {
  const el = document.createElement('div')
  Object.assign(el.style, {
    position: 'fixed', left: `${pile.left}px`, top: `${pile.top}px`, width: `${pile.width}px`, height: `${pile.height}px`,
    borderRadius: '5px', background: `center / cover url("${CARD_BACK_IMAGE_URL}")`, boxShadow: '0 4px 12px rgba(0, 0, 0, 0.5)', opacity: '0',
  })
  layer.append(el)
  return el
}

/** The looked-at cards rise off the pile in a small fan, and each goes where it was put. */
function putBack(layer: HTMLElement, pile: DOMRect, graveyard: DOMRect | null, { top, bottom, graveyard: dead }: { top: number; bottom: number; graveyard: number }) {
  const goes = [
    ...Array<'graveyard'>(dead).fill('graveyard'), ...Array<'bottom'>(bottom).fill('bottom'), ...Array<'top'>(top).fill('top'),
  ].slice(0, MAX_BACKS)
  const w = pile.width
  goes.forEach((to, i) => {
    const el = back(layer, pile)
    const lifted = `translate(${-w * (0.5 + (goes.length - 1 - i) * 0.3)}px, ${-w * 0.16}px) rotate(${-4 * (goes.length - 1 - i)}deg)`
    const delay = LIFT_MS + 160 + i * STAGGER_MS
    const total = delay + PLACE_MS
    const end =
      to === 'top' ? { transform: 'none', opacity: 1 }
      : to === 'graveyard' && graveyard ? { transform: `translate(${graveyard.left - pile.left}px, ${graveyard.top - pile.top}px)`, opacity: 0.2 }
      // Slid in under the pile from below.
      : { transform: `translate(0, ${pile.height * 0.34}px) scale(0.94)`, opacity: 0 }
    const play = el.animate([
      { transform: 'none', opacity: 1, easing: 'cubic-bezier(0.2, 0.8, 0.3, 1)' },
      { transform: lifted, opacity: 1, offset: LIFT_MS / total },
      { transform: lifted, opacity: 1, offset: delay / total, easing: 'cubic-bezier(0.5, 0, 0.2, 1)' },
      end,
    ], { duration: total })
    play.onfinish = play.oncancel = () => el.remove()
  })
}

/**
 * A riffle: the library is lifted and cut into two packets, whose cards fall one from each in turn
 * onto a new pile, which is squared up and put down. It stays on the spot, as libraries are
 * shuffled often.
 */
function riffle(layer: HTMLElement, pile: DOMRect, cards: number, drawn: HTMLElement | null) {
  const w = pile.width
  const count = Math.min(cards, MAX_RIFFLED)
  // A handful of cards falls more slowly, or it would be over before it is seen.
  const gap = FALL_GAP_MS * (1 + Math.max(0, 7 - count) / 3)
  const duration = CUT_MS + 70 + count * gap + FALL_MS + 210
  const at = (ms: number) => ms / duration
  // The packets stay on the screen, which libraries sit at the edge of.
  const reach = w * 1.4
  const middle = pile.left + w / 2
  const inward = Math.min(0, window.innerWidth - middle - reach) + Math.max(0, reach - middle)
  // The pile itself is in hand meanwhile, and so is its count.
  drawn?.animate([{ opacity: 0 }, { opacity: 0 }], { duration })
  for (let i = 0; i < count; i++) {
    const side = i % 2 === 0 ? -1 : 1
    const el = back(layer, pile)
    el.style.boxShadow = i < 2 ? '0 5px 9px rgba(0, 0, 0, 0.45)' : '0 0.5px 1.5px rgba(0, 0, 0, 0.75)'
    const layerUp = -i * 0.5
    const inPacket = Math.floor(i / 2)
    const lifted = `perspective(500px) translate(0, ${-w * 0.14 + layerUp}px) scale(1.1)`
    // Each packet leans outwards, its cards a little apart at the inner edge they are let go from.
    const held = `perspective(500px) translate(${inward + side * (w * 0.68 - inPacket * 0.7)}px, ${-w * 0.62 - inPacket * 1.3}px) rotate(${side * (15 - inPacket * 0.9)}deg) scale(1.1)`
    const falling = `perspective(500px) translate(${inward * 0.5 + side * w * 0.24}px, ${-w * 0.5}px) rotate(${side * 7}deg) rotateX(28deg) scale(1.1)`
    const falls = CUT_MS + 70 + i * gap
    const play = el.animate([
      { transform: 'perspective(500px) translate(0, 0) scale(1)', opacity: 1, easing: 'cubic-bezier(0.3, 0, 0.3, 1)' },
      { transform: lifted, opacity: 1, offset: at(CUT_MS * 0.4), easing: 'cubic-bezier(0.3, 0, 0.2, 1)' },
      { transform: held, opacity: 1, offset: at(CUT_MS) },
      { transform: held, opacity: 1, offset: at(falls), easing: 'ease-out' },
      { transform: falling, opacity: 1, offset: at(falls + FALL_MS * 0.45), easing: 'ease-in' },
      { transform: lifted, opacity: 1, offset: at(falls + FALL_MS) },
      { transform: lifted, opacity: 1, offset: at(duration - 190), easing: 'cubic-bezier(0.5, 0, 0.3, 1)' },
      { transform: 'perspective(500px) translate(0, 0) scale(1)', opacity: 1 },
    ], { duration })
    play.onfinish = play.oncancel = () => el.remove()
  }
}

/** A few words beside the pile, on the side that faces the table and leaves the other piles in sight. */
function showNote(layer: HTMLElement, pile: DOMRect, text: string) {
  const el = document.createElement('div')
  const onRight = pile.left > window.innerWidth / 2
  // Clear of the cards, which fan out to the left.
  const aside = pile.width * 1.5
  Object.assign(el.style, {
    position: 'fixed', top: `${pile.top + pile.height / 2 - 14}px`, ...(onRight ? { right: `${window.innerWidth - pile.left + aside}px` } : { left: `${pile.right + 12}px` }),
    padding: '5px 11px', borderRadius: '999px', background: 'rgba(13, 15, 24, 0.94)', border: '1px solid rgba(255, 255, 255, 0.14)',
    color: 'var(--text-primary)', font: '600 12px var(--font-body, inherit)', whiteSpace: 'nowrap', boxShadow: '0 6px 18px rgba(0, 0, 0, 0.45)', opacity: '0',
  })
  el.textContent = text
  layer.append(el)
  const show = el.animate(
    [{ opacity: 0, transform: 'translateX(6px)' }, { opacity: 1, transform: 'none', offset: 0.1 }, { opacity: 1, transform: 'none', offset: 0.86 }, { opacity: 0, transform: 'none' }],
    { duration: NOTE_MS, delay: 180, easing: 'ease-out' },
  )
  show.onfinish = show.oncancel = () => el.remove()
}
