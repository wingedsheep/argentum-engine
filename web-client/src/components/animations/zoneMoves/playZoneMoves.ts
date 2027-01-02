import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { playArrivals, type Arrival } from './arrivals'
import { dissolve } from './dissolve'
import { FIGHT_IMPACT_MS, FIGHT_MS, playFights, type Fight, type Lunge } from './fights'
import { playCounterPops, type CounterPop } from './counterPops'
import { playFlips, type Flips } from './flips'
import { STRIKE_IMPACT_MS, playStrikes, type Strike } from './strikes'
import { playHandovers, type Handover } from './handovers'
import { playPowerUps, powerUpLead, type PowerUps } from './powerUps'
import { passCrown, type Crown } from './crowns'
import { playLibraryMove, type LibraryMove } from './libraryMoves'
import { announceTurn, type TurnChange } from './turnBanner'
import { SURGE_GONE_MS, playSurges, type Surge } from './trample'
import { VENOM, VENOM_MS, playSurvivedVenom, venomIn, type Wound } from './deathtouch'
import type { ZoneMove } from './planZoneMoves'

/** More cards than this at once is a blur either way; the rest just leave. */
const MAX_GHOSTS = 60
const DEATH_MS = 560
const EXILE_MS = 680
const COUNTER_MS = 560
const SPENT_MS = 380
const GLIDE_MS = 420
const FADE_MS = 180
/** A counterspell lies on top of what it counters; let it clear before the spell breaks up. */
const COUNTER_DELAY_MS = 200
/** Between one card and the next when many go at once: a ripple, still a single beat. */
const RIPPLE_MS = 18
const MAX_RIPPLE_MS = 160
const SETTLE_MS = 300
/** Venom glows to the last; the neighbours don't slide in under it. */
const LINGER_MS = 160

const GLIDE = 'cubic-bezier(0.3, 0, 0.15, 1)'

/** The light each fate gives off. */
const EMBER = 'rgb(214, 128, 78)'
const PALE = 'rgb(236, 214, 168)'
const SEVERED = 'rgb(104, 184, 255)'
const SPENT = 'rgb(168, 178, 232)'

export interface Point { readonly x: number; readonly y: number }

export interface Ghost {
  readonly move: ZoneMove
  readonly node: HTMLElement
  readonly rect: DOMRect
}

export const centre = (r: DOMRect): Point => ({ x: r.left + r.width / 2, y: r.top + r.height / 2 })

/** On-screen only: a table with several boards keeps the ones it has slid away from mounted. */
export function visibleRect(selector: string): DOMRect | null {
  for (const el of document.querySelectorAll(selector)) {
    const r = el.getBoundingClientRect()
    if (r.width > 0 && r.height > 0 && r.right > 0 && r.bottom > 0 && r.left < window.innerWidth && r.top < window.innerHeight) return r
  }
  return null
}

/** Where a card that moved is drawn now, or the pile or hand that took it in. */
export function destinationRect(move: Pick<ZoneMove, 'cardId' | 'ownerId' | 'to'>): DOMRect | null {
  const id = CSS.escape(move.ownerId)
  const player = `[data-player-id="${id}"], [data-life-id="${id}"]`
  const own = (selector: string) => visibleRect(selector) ?? visibleRect(player)
  switch (move.to) {
    case 'battlefield': return battlefieldCardElement(move.cardId)?.getBoundingClientRect() ?? null
    case 'graveyard': return own(`[data-graveyard-id="${id}"]`)
    case 'exile': return own(`[data-exile-id="${id}"]`)
    case 'library': return own(`[data-zone-owner="${id}"][data-zone$="-library"]`)
    // Your own hand carries no owner; every other hand does.
    case 'hand': return own(document.querySelector(`[data-zone="opponent-hand"][data-zone-owner="${id}"]`)
      ? `[data-zone="opponent-hand"][data-zone-owner="${id}"]` : '[data-zone="hand"]')
    case 'command': return own(`[data-zone$="-command"]:has([data-card-id="${CSS.escape(move.cardId)}"])`)
    case 'nowhere': return null
  }
}

/** A copy of a card exactly as it is drawn now. */
export function copyOf(el: HTMLElement): HTMLElement {
  const node = el.cloneNode(true) as HTMLElement
  // Arrows and drop targets find cards by these; the copy must not answer for the real one.
  for (const n of [node, ...node.querySelectorAll<HTMLElement>('*')]) {
    n.removeAttribute('data-card-id')
    n.removeAttribute('data-testid')
    n.removeAttribute('id')
  }
  Object.assign(node.style, { margin: '0', transition: 'none', animation: 'none', boxShadow: 'none', zIndex: 'auto', pointerEvents: 'none' })
  return node
}

/**
 * Copy the leaving cards exactly as they are drawn now — art, counters, tapped or not. Call it
 * before the new state is committed: afterwards React has already removed them.
 */
export function captureLeavingCards(moves: readonly ZoneMove[]): readonly Ghost[] {
  if (moves.length === 0 || typeof document === 'undefined' || document.hidden) return []
  const ghosts: Ghost[] = []
  for (const move of moves.slice(0, MAX_GHOSTS)) {
    const el = move.from === 'battlefield'
      ? battlefieldCardElement(move.cardId)
      : document.querySelector(`[data-stack-item][data-card-id="${CSS.escape(move.cardId)}"]`)
    if (!(el instanceof HTMLElement)) continue
    const rect = el.getBoundingClientRect()
    if (rect.width === 0 || rect.right <= 0 || rect.left >= window.innerWidth) continue
    const node = copyOf(el)
    ghosts.push({ move, node, rect })
  }
  return ghosts
}

/** Wrap a copy so the wrapper's centre is the card's centre, whatever transform the card carries. */
export function mount(layer: HTMLElement, { node, rect }: Pick<Ghost, 'node' | 'rect'>): HTMLElement {
  const box = document.createElement('div')
  Object.assign(box.style, {
    position: 'fixed', left: `${rect.left}px`, top: `${rect.top}px`,
    width: `${rect.width}px`, height: `${rect.height}px`, willChange: 'transform, opacity', pointerEvents: 'none',
  })
  Object.assign(node.style, { position: 'absolute', left: '0', top: '0' })
  box.append(node)
  layer.append(box)
  const drawn = node.getBoundingClientRect()
  node.style.left = `${rect.left - drawn.left}px`
  node.style.top = `${rect.top - drawn.top}px`
  return box
}

export function after(box: HTMLElement, ms: number) {
  // A plain timer on the element's own timeline, so the copy goes when its effects have finished.
  const end = box.animate([], { duration: ms })
  end.onfinish = end.oncancel = () => box.remove()
}

/** A mote of light carrying what is left of a card to its pile, which answers with a soft glow. */
function sendMote(layer: HTMLElement, from: Point, pile: DOMRect, color: string, delay: number, pulse: boolean) {
  const to = centre(pile)
  const dx = to.x - from.x
  const dy = to.y - from.y
  const length = Math.hypot(dx, dy)
  if (length < 24) return
  const duration = Math.min(560, 260 + length * 0.32)
  // Bow the path sideways by a fraction of its length; always upward, so it reads as drifting.
  const bow = Math.min(60, length * 0.14) * (dx >= 0 ? -1 : 1)
  const control = { x: from.x + dx / 2 - (dy / length) * bow, y: from.y + dy / 2 + (dx / length) * bow }
  const mote = document.createElement('div')
  Object.assign(mote.style, {
    position: 'fixed', left: '0', top: '0', width: '54px', height: '5px', borderRadius: '999px', opacity: '0',
    background: `linear-gradient(90deg, transparent, ${color} 78%, #fff)`, filter: `blur(0.8px) drop-shadow(0 0 5px ${color})`,
    offsetPath: `path("M ${from.x} ${from.y} Q ${control.x} ${control.y} ${to.x} ${to.y}")`, offsetRotate: 'auto', offsetAnchor: '100% 50%', transformOrigin: '100% 50%',
    mixBlendMode: 'plus-lighter',
  })
  layer.append(mote)
  const flight = mote.animate([
    // `transform`, not `scale`: the latter applies outside the path and would drag the mote off it.
    { offsetDistance: '0%', opacity: 0, transform: 'scaleX(0.3)' },
    { opacity: 0.85, transform: 'scaleX(1)', offset: 0.3 },
    { opacity: 0.85, transform: 'scaleX(1)', offset: 0.85 },
    { offsetDistance: '100%', opacity: 0, transform: 'scaleX(0.3)' },
  ], { duration, delay, easing: 'cubic-bezier(0.45, 0, 0.35, 1)', fill: 'both' })
  flight.onfinish = flight.oncancel = () => mote.remove()
  if (!pulse) return
  const glow = document.createElement('div')
  Object.assign(glow.style, {
    position: 'fixed', left: `${pile.left}px`, top: `${pile.top}px`, width: `${pile.width}px`, height: `${pile.height}px`,
    borderRadius: '5px', boxShadow: `0 0 14px 1px ${color}, inset 0 0 10px ${color}`, opacity: '0',
  })
  layer.append(glow)
  const answer = glow.animate([{ opacity: 0 }, { opacity: 0.55, offset: 0.25 }, { opacity: 0 }], { duration: 420, delay: delay + duration * 0.86, easing: 'ease-out' })
  answer.onfinish = answer.oncancel = () => glow.remove()
}

/** An intact card gliding to its destination along a shallow arc, sized to what it lands on. */
function glide(box: HTMLElement, from: DOMRect, target: DOMRect, scale: number): void {
  const a = centre(from)
  const b = centre(target)
  const dx = b.x - a.x
  const dy = b.y - a.y
  const lift = Math.min(36, Math.hypot(dx, dy) * 0.08)
  // Two animations, two axes of motion: the travel, and a lift that rises and settles on top of it.
  box.animate([{ translate: '0 0', scale: '1' }, { translate: `${dx}px ${dy}px`, scale: String(scale) }], { duration: GLIDE_MS, easing: GLIDE, fill: 'forwards' })
  box.animate([{ transform: 'translateY(0)' }, { transform: `translateY(${-lift}px)`, offset: 0.4 }, { transform: 'translateY(0)' }], { duration: GLIDE_MS, easing: 'ease-in-out' })
  box.animate([{ opacity: 1 }, { opacity: 1, offset: 0.78 }, { opacity: 0 }], { duration: GLIDE_MS, fill: 'forwards' })
  after(box, GLIDE_MS)
}

interface Beat { readonly delay: number; readonly covered: boolean; readonly answered: Set<string>; readonly lunge?: Lunge | undefined; readonly wound?: Wound | undefined }

function play(layer: HTMLElement, ghost: Ghost, { delay, covered, answered, lunge, wound }: Beat) {
  const { move, rect } = ghost
  const target = destinationRect(move)
  const box = mount(layer, ghost)

  if (prefersReducedMotion()) {
    box.animate([{ opacity: 1 }, { opacity: 0 }], { duration: FADE_MS, fill: 'forwards' })
    after(box, FADE_MS)
    return
  }

  // It dies of the blow, so it goes through the fight first.
  if (lunge) box.animate(lunge.frames, { duration: lunge.duration })

  if (wound) {
    // One body with the card, so that it goes where the card goes and dissolves with it.
    const body = document.createElement('div')
    Object.assign(body.style, { position: 'absolute', inset: '0' })
    body.append(...box.childNodes, venomIn(wound, delay))
    box.append(body)
  }

  // Poisoned, it stands a moment longer.
  const falls = delay + (wound ? VENOM_MS : 0)

  const mote = (color: string, at: number) => {
    if (!target) return
    const key = `${move.to}:${move.ownerId}`
    sendMote(layer, centre(rect), target, color, at, !answered.has(key))
    answered.add(key)
  }

  if (!move.countered && target && (move.to === 'hand' || move.to === 'library' || move.to === 'command')) {
    glide(box, rect, target, Math.min(1, Math.max(target.height, 30) / rect.height))
    return
  }

  if (move.countered) {
    const wait = delay + (covered ? COUNTER_DELAY_MS : 0)
    dissolve(box, { shape: 'burst', color: SEVERED, strength: 0.8, duration: COUNTER_MS, delay: wait })
    box.animate([
      { filter: 'brightness(1) saturate(1)', scale: '1' },
      { filter: 'brightness(1.2) saturate(0.8)', scale: '1.025', offset: 0.18 },
      { filter: 'brightness(0.8) saturate(0.35)', scale: '1.04' },
    ], { duration: COUNTER_MS, delay: wait, easing: 'ease-out', fill: 'both' })
    after(box, wait + COUNTER_MS)
  } else if (move.from === 'stack') {
    // The commonest move of all: the spell simply gives itself up.
    box.animate([
      { opacity: 1, scale: '1', filter: 'brightness(1)' },
      { opacity: 0.9, scale: '1.015', filter: 'brightness(1.25)', offset: 0.3 },
      { opacity: 0, scale: '0.97', filter: 'brightness(1)' },
    ], { duration: SPENT_MS, easing: 'ease-in-out', fill: 'forwards' })
    mote(SPENT, SPENT_MS * 0.35)
    after(box, SPENT_MS)
  } else if (move.to === 'exile') {
    dissolve(box, { shape: 'rise', color: PALE, strength: 0.6, duration: EXILE_MS, delay: falls })
    box.animate([
      { filter: 'brightness(1) saturate(1)', translate: '0 0' },
      { filter: 'brightness(1.08) saturate(0.3)', translate: '0 -6px' },
    ], { duration: EXILE_MS, delay: falls, easing: 'ease-out', fill: 'both' })
    mote(PALE, falls + EXILE_MS * 0.45)
    after(box, falls + EXILE_MS)
  } else {
    const light = wound ? VENOM : EMBER
    dissolve(box, { shape: 'rise', color: light, strength: 0.7, duration: DEATH_MS, delay: falls + 60 })
    box.animate([
      { filter: 'brightness(1) saturate(1)', translate: '0 0', scale: '1' },
      { filter: wound ? 'brightness(0.8) saturate(0.8)' : 'brightness(0.55) saturate(0.25)', translate: '0 4px', scale: '0.975' },
    ], { duration: DEATH_MS * 0.7, delay: falls, easing: 'ease-out', fill: 'both' })
    mote(light, falls + DEATH_MS * 0.5)
    after(box, falls + DEATH_MS + 60)
  }
}

/** Where something was drawn, and how large. */
export interface Place extends Point { readonly size: number }

/** Where every permanent stood before an update that changes who is on the board. */
export interface BoardPositions {
  readonly cards: ReadonlyMap<string, Place>
  /** The life totals and the phase bar between the two boards, which make way for them. */
  readonly hud: Point | null
}

const boardCards = () => document.querySelectorAll<HTMLElement>('[data-zone$="-battlefield"] [data-card-id]')
const boardHud = () => document.querySelector<HTMLElement>('[data-board-hud]')
/** What moves with a card: the frame also holds what hangs outside it, a crown or its counter buttons. */
const frameOf = (card: HTMLElement) => card.parentElement ?? card

export function captureBoard(): BoardPositions {
  const cards = new Map<string, Place>()
  for (const el of boardCards()) {
    // Caught on its way from an earlier update, a card is drawn smaller or larger than it is laid out.
    const scale = Number.parseFloat(getComputedStyle(frameOf(el)).scale)
    cards.set(el.dataset.cardId!, { ...centre(el.getBoundingClientRect()), size: el.offsetHeight * (Number.isNaN(scale) ? 1 : scale) })
  }
  const hud = boardHud()
  return { cards, hud: hud && centre(hud.getBoundingClientRect()) }
}

/** The board solves its layout once more after it has measured its new rows. It is done by then. */
const LAYOUT_FRAMES = 8

/** What is still easing into place; a later update takes over from wherever it has got to. */
let settling: Animation[] = []

/**
 * Put the board in its new layout at once, so that it can be measured. Cards ease their own size
 * when nothing else moves them; here that would shift them underneath the easing of their place.
 */
function finishLayout() {
  settling.forEach((a) => a.cancel())
  settling = []
  const boards = document.querySelectorAll('[data-zone$="-battlefield"]')
  boards.forEach((b) => b.setAttribute('data-laying-out', ''))
  void document.body.offsetWidth
  boards.forEach((b) => b.removeAttribute('data-laying-out'))
}

/**
 * Hold everything that stayed where it was, and ease it into its new place and size once [wait] is
 * over: the board closes up after the dead are gone, not underneath them.
 */
function settleBoard(before: BoardPositions, carried: ReadonlySet<string>, wait: number) {
  const moved: [Element, string, string][] = []
  const frames = new Map<Element, { readonly dx: number; readonly dy: number; readonly scale: number; readonly around: Point }>()
  const added: Element[] = []
  for (const el of boardCards()) {
    const id = el.dataset.cardId!
    const old = before.cards.get(id)
    const frame = frameOf(el)
    if (!old) added.push(frame)
    if (!old || carried.has(id)) continue
    const now = centre(el.getBoundingClientRect())
    const around = centre(frame.getBoundingClientRect())
    const scale = old.size / el.offsetHeight
    // The frame scales around its own middle, which takes an off-centre card along.
    const dx = old.x - around.x - scale * (now.x - around.x)
    const dy = old.y - around.y - scale * (now.y - around.y)
    if (Math.abs(dx) + Math.abs(dy) < 1.5 && Math.abs(scale - 1) < 0.01) continue
    frames.set(frame, { dx, dy, scale, around })
    moved.push([frame, `${dx}px ${dy}px`, String(scale)])
  }
  // A pile's buttons belong to no card of it; they keep to the corner of the nearest one.
  for (const el of document.querySelectorAll('[data-zone$="-battlefield"] [data-pile-button]')) {
    const frame = frames.get(el.parentElement?.querySelector('[data-card-id]')?.parentElement ?? el)
    if (!frame) continue
    const at = centre(el.getBoundingClientRect())
    const grown = frame.scale - 1
    moved.push([el, `${frame.dx + grown * (at.x - frame.around.x)}px ${frame.dy + grown * (at.y - frame.around.y)}px`, '1'])
  }
  const hud = boardHud()
  if (hud && before.hud) {
    const dy = before.hud.y - centre(hud.getBoundingClientRect()).y
    if (Math.abs(dy) >= 1.5) moved.push([hud, `0 ${dy}px`, '1'])
  }
  // Written only after everything has been measured, or each card would force a layout of its own.
  // A new card is there at once, so the others slide out from under it rather than across it.
  for (const el of added) el.animate([{ zIndex: 5 }, { zIndex: 5 }], { duration: wait + SETTLE_MS })
  settling = moved.map(([el, translate, scale]) =>
    el.animate([{ translate, scale }, { translate: '0 0', scale: '1' }], { duration: SETTLE_MS, delay: wait, easing: GLIDE, fill: 'backwards' }))
}

/** Settle the board, and again if its layout turns out not to have been the last word. */
function keepSettling(before: BoardPositions, carried: ReadonlySet<string>, wait: number) {
  settleBoard(before, carried, wait)
  const mine = settling
  const sizes = [...boardCards()].map((el) => [el, el.offsetHeight] as const)
  const began = performance.now()
  const check = (frames: number) => requestAnimationFrame(() => {
    if (settling !== mine || frames === 0) return
    if (sizes.every(([el, height]) => el.offsetHeight === height)) return check(frames - 1)
    finishLayout()
    settleBoard(before, carried, Math.max(0, wait - (performance.now() - began)))
  })
  check(LAYOUT_FRAMES)
}

/** Everything an update does to the cards in play, captured while they were still drawn as before. */
export interface BoardChanges {
  /** Copies of the cards that leave. */
  readonly leaving: readonly Ghost[]
  /** Where everything stood, when the update makes the rest shift. */
  readonly board: BoardPositions | null
  /** New permanents that get an entrance; any other is simply there. */
  readonly entering: ReadonlySet<string>
  /** Where those of them came from that weren't on the stack. */
  readonly arrivals: readonly Arrival[]
  readonly fights: readonly Fight[]
  readonly strikes: readonly Strike[]
  /** Trample damage on its way past a blocker. */
  readonly surges: readonly Surge[]
  /** Where deathtouch got into a creature. */
  readonly wounds: readonly Wound[]
  readonly flips: Flips
  readonly handovers: readonly Handover[]
  readonly counters: readonly CounterPop[]
  readonly turn: TurnChange | null
  readonly libraries: readonly LibraryMove[]
  readonly crowns: readonly Crown[]
  readonly powerUps: PowerUps
}

/** Send the captured cards on their way, once the board they left has been redrawn. */
export function playBoardChanges({ leaving: ghosts, board, entering, arrivals, fights, strikes, surges, wounds, flips, handovers, counters, turn, libraries, crowns, powerUps }: BoardChanges): void {
  if (ghosts.length === 0 && !board && fights.length === 0 && strikes.length === 0 && wounds.length === 0 && flips.cards.length === 0 && !flips.turnedTo && counters.length === 0 && !turn && libraries.length === 0 && crowns.length === 0 && powerUps.efforts.length === 0 && powerUps.awakenings.length === 0) return
  const layer = document.querySelector<HTMLElement>('[data-zone-move-layer]')
  if (!layer) return
  // Before the next paint, or the new layout would flash for a frame ahead of its own animation.
  requestAnimationFrame(() => {
    if (board && !prefersReducedMotion()) finishLayout()
    if (turn) announceTurn(layer, turn)
    libraries.forEach((move) => playLibraryMove(layer, move))
    if (!prefersReducedMotion()) {
      crowns.forEach((crown) => passCrown(layer, crown))
      playFlips(layer, flips)
      playCounterPops(layer, counters)
      if (board) playHandovers(layer, handovers, board)
    }
    // What a blow causes waits for it to land.
    const impact = prefersReducedMotion() ? 0 : fights.length > 0 ? FIGHT_IMPACT_MS : strikes.length > 0 ? STRIKE_IMPACT_MS : 0
    // A crewed Vehicle joins the creatures once the crew has done its part.
    const lead = powerUpLead(powerUps)
    const lunges = new Map(impact > 0 ? playFights(layer, fights) : [])
    const left = ghosts.filter((g) => g.move.from === 'battlefield')
    const resolved = prefersReducedMotion() ? [] : ghosts.filter((g) => g.move.to === 'battlefield')
    if (!prefersReducedMotion()) {
      const dying = new Set(left.map((g) => g.move.cardId))
      const venom = wounds.some((w) => dying.has(w.cardId)) ? VENOM_MS + LINGER_MS : 0
      const wait = Math.max((left.length > 0 ? 260 + venom : 0) + impact, surges.length > 0 ? impact + SURGE_GONE_MS : 0, lead)
      if (board) keepSettling(board, new Set(handovers.map((h) => h.cardId)), wait)
      playArrivals(layer, arrivals, resolved, board ? entering : new Set(), wait)
      for (const [id, lean] of playStrikes(strikes, dying)) lunges.set(id, lean)
      playSurges(layer, surges, impact)
      // While a survivor fights, a copy stands in for it: its venom shows once it is back.
      const fighters = new Set(fights.flatMap((fight) => fight.map((f) => f.cardId)))
      for (const wound of wounds) if (!dying.has(wound.cardId)) playSurvivedVenom(layer, wound, fighters.has(wound.cardId) ? FIGHT_MS : impact)
    }
    playPowerUps(layer, powerUps, lead)
    const covered = ghosts.some((g) => g.move.from === 'stack' && !g.move.countered)
    const answered = new Set<string>()
    const ripple = Math.min(RIPPLE_MS, MAX_RIPPLE_MS / Math.max(1, left.length))
    left.sort((a, b) => a.rect.left - b.rect.left)
    for (const ghost of ghosts) if (!resolved.includes(ghost)) play(layer, ghost, {
      delay: Math.max(0, left.indexOf(ghost)) * ripple + (ghost.move.from === 'battlefield' ? impact : 0),
      covered, answered, lunge: lunges.get(ghost.move.cardId),
      wound: wounds.find((w) => w.cardId === ghost.move.cardId),
    })
  })
}
