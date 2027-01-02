import type { ClientEvent, ClientGameState, EntityId } from '@/types'
import { CARD_BACK_IMAGE_URL } from '@/utils/cardImages'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { gameSwapped, whereIs, type MoveDestination } from './planZoneMoves'
import { after, centre, copyOf, destinationRect, mount, type Ghost, type Point } from './playZoneMoves'

const FLIGHT_MS = 480
const APPEAR_MS = 340
/** The neighbours make room first, or a card that fades in is half buried under them. */
const APPEAR_DELAY_MS = 110
const STAGGER_MS = 55
const MAX_STAGGER_MS = 330
/** More than this at once and the board simply fills. */
const MAX_FLIGHTS = 24
/** How long a card waits for its picture before it sets off without it. */
const PICTURE_MS = 300
const TRAVEL = 'cubic-bezier(0.3, 0, 0.15, 1)'
/** How far a card is held above the table halfway. */
const LIFT = 0.07

/** Where a new permanent comes from. */
export type Origin = Exclude<MoveDestination, 'battlefield' | 'nowhere'>

/**
 * The zone each of [entering] was in before, for the ones that came from anywhere. A hidden zone
 * doesn't list its cards, so that one is told by which of the owner's hand and library shrank.
 * Tokens come from nowhere, and a card on the stack is followed from there already.
 */
export function originOf(previous: ClientGameState, next: ClientGameState, cardId: EntityId): Origin | null {
  const card = next.cards[cardId]
  if (!card || card.isToken) return null
  if (previous.zones.some((z) => z.zoneId.zoneType === 'Stack' && z.cardIds.includes(cardId))) return null
  const listed = whereIs(previous, cardId)
  if (listed !== 'nowhere' && listed !== 'battlefield') return listed
  const then = previous.players.find((p) => p.playerId === card.ownerId)
  const now = next.players.find((p) => p.playerId === card.ownerId)
  if (!then || !now) return null
  if (now.handSize < then.handSize) return 'hand'
  if (now.librarySize < then.librarySize) return 'library'
  return null
}

/** A new permanent and the places it may have come from, of which the nearest is used. */
export interface Arrival {
  readonly cardId: EntityId
  readonly places: readonly DOMRect[]
  /** It lay face down there, so it turns over on the way. */
  readonly faceDown: boolean
}

const onScreen = (r: DOMRect) => r.width > 0 && r.height > 0 && r.right > 0 && r.bottom > 0 && r.left < window.innerWidth && r.top < window.innerHeight

/** A card's worth of a place that isn't shaped like one: a whole hand, a player's badge. */
function cardWithin(r: DOMRect): DOMRect {
  const height = Math.min(r.height, r.width * 1.4)
  const width = height / 1.4
  return new DOMRect(r.left + (r.width - width) / 2, r.top + (r.height - height) / 2, width, height)
}

/**
 * Note where the cards about to enter are drawn. Call it before the new state is committed.
 *
 * A card that is also revealed is shown large in the middle of the screen, and stays out of this:
 * it would fly across its own picture.
 */
export function captureArrivals(events: readonly ClientEvent[], previous: ClientGameState | null, next: ClientGameState, entering: ReadonlySet<EntityId>): readonly Arrival[] {
  if (events.length === 0 || gameSwapped(events)) return []
  if (!previous || entering.size === 0 || entering.size > MAX_FLIGHTS || typeof document === 'undefined' || document.hidden) return []
  const revealed = new Set(events.flatMap((e) => (e.type === 'cardsRevealed' ? e.cardIds : [])))
  return [...entering].flatMap((cardId): Arrival[] => {
    if (revealed.has(cardId)) return []
    const origin = originOf(previous, next, cardId)
    if (!origin) return []
    const drawn = [...document.querySelectorAll(`[data-zone] [data-card-id="${CSS.escape(cardId)}"]`)].map((el) => el.getBoundingClientRect()).find(onScreen)
    if (drawn) return [{ cardId, places: [drawn], faceDown: false }]
    const ownerId = next.cards[cardId]!.ownerId
    const faceDown = origin === 'hand' || origin === 'library'
    if (origin === 'hand') {
      // Nobody else can tell which of these it was.
      const backs = [...document.querySelectorAll(`[data-zone="opponent-hand"][data-zone-owner="${CSS.escape(ownerId)}"] img`)].map((el) => el.getBoundingClientRect()).filter(onScreen)
      if (backs.length > 0) return [{ cardId, places: backs, faceDown }]
    }
    const pile = destinationRect({ cardId, ownerId, to: origin })
    return pile ? [{ cardId, places: [cardWithin(pile)], faceDown }] : []
  })
}

/** The card that stands for [cardId] on the board: itself, or the front of the pile it is hidden in. */
function standIn(cardId: string): { card: HTMLElement; hidden: boolean } | null {
  const own = battlefieldCardElement(cardId)
  if (own instanceof HTMLElement) return { card: own, hidden: false }
  const pile = document.querySelector(`[data-zone$="-battlefield"] [data-pile-ids~="${CSS.escape(cardId)}"]`)
  const front = [...pile?.querySelectorAll<HTMLElement>('[data-card-id]') ?? []].at(-1)
  return front ? { card: front, hidden: true } : null
}

/** How far a card is turned on the table, in degrees: a quarter when it is tapped. */
function quarterTurn(card: HTMLElement): number {
  const { a, b } = new DOMMatrixReadOnly(getComputedStyle(card).transform)
  return Math.round(Math.atan2(b, a) * 180 / Math.PI)
}

const nearest = (places: readonly DOMRect[], to: Point): DOMRect =>
  places.reduce((best, r) => Math.abs(centre(r).x - to.x) < Math.abs(centre(best).x - to.x) ? r : best)

const mix = (a: number, b: number, t: number) => a + (b - a) * t

/**
 * Bring every new permanent to its place: the ones that came from somewhere fly in and are laid
 * down, the rest take shape where they stand. [wait] is how long the board stays as it was.
 */
export function playArrivals(layer: HTMLElement, arrivals: readonly Arrival[], spells: readonly Ghost[], appearing: ReadonlySet<string>, wait: number): void {
  const flights = [
    ...spells.map((ghost) => ({ cardId: ghost.move.cardId as string, places: [ghost.rect], faceDown: false, ghost })),
    ...arrivals.map((arrival) => ({ ...arrival, cardId: arrival.cardId as string, ghost: null })),
  ].flatMap((f) => {
    const at = standIn(f.cardId)
    if (!at && f.ghost) fadeAway(layer, f.ghost)
    return at ? [{ ...f, ...at, to: centre(at.card.getBoundingClientRect()) }] : []
  }).sort((a, b) => a.to.x - b.to.x)
  const stagger = Math.min(STAGGER_MS, MAX_STAGGER_MS / Math.max(1, flights.length - 1))
  flights.forEach((f, i) => {
    if (onScreen(f.card.getBoundingClientRect())) fly(layer, f.cardId, nearest(f.places, f.to), f, wait + i * stagger)
    else if (f.ghost) fadeAway(layer, f.ghost)
  })

  const flying = new Set(flights.map((f) => f.cardId))
  const piles = new Set<HTMLElement>()
  for (const id of appearing) {
    if (flying.has(id)) continue
    const at = standIn(id)
    if (at?.hidden) piles.add(at.card)
    else at?.card.animate([
      { opacity: 0, scale: '0.84', filter: 'brightness(1.6)' },
      { opacity: 1, offset: 0.5 },
      { opacity: 1, scale: '1', filter: 'brightness(1)' },
    ], { duration: APPEAR_MS, delay: wait + APPEAR_DELAY_MS, easing: 'cubic-bezier(0.2, 0.7, 0.2, 1)', fill: 'backwards' })
  }
  piles.forEach((front) => countUp(front, wait))
}

/** A spell whose permanent can't be seen: on a board out of view, or tucked away under its host. */
function fadeAway(layer: HTMLElement, ghost: Ghost) {
  const box = mount(layer, ghost)
  box.animate([{ opacity: 1, scale: '1' }, { opacity: 0, scale: '0.94' }], { duration: APPEAR_MS, easing: 'ease-out', fill: 'forwards' })
  after(box, APPEAR_MS)
}

/** The number on a pile answers the card that joined it unseen. */
function countUp(front: HTMLElement, delay: number) {
  front.querySelector('[data-pile-count]')?.animate([{ scale: '1' }, { scale: '1.35', offset: 0.35 }, { scale: '1' }], { duration: 320, delay, easing: 'ease-out' })
}

const fill = { position: 'absolute', inset: '0', borderRadius: 'inherit' } as const

/**
 * Carry a card from [from] to where it lies now, and let the real one take over there.
 *
 * The board is still making room meanwhile — cards shrink, rows move — so the flight reads its
 * destination anew every frame. Aimed once at the start, it would land beside the card.
 */
function fly(layer: HTMLElement, cardId: string, from: DOMRect, { card, hidden, faceDown, ghost }: { card: HTMLElement; hidden: boolean; faceDown: boolean; ghost: Ghost | null }, delay: number) {
  const width = card.offsetWidth
  const height = card.offsetHeight
  const look = getComputedStyle(card)
  const angle = quarterTurn(card)
  // A split card or Room lies sideways already where it comes from.
  const startAngle = from.width > from.height ? angle : 0
  const startScale = Math.max(from.width, from.height) / Math.max(width, height)
  const start = centre(from)

  const box = document.createElement('div')
  Object.assign(box.style, {
    position: 'fixed', left: '0', top: '0', width: `${width}px`, height: `${height}px`,
    borderRadius: look.borderRadius, willChange: 'transform', pointerEvents: 'none',
  })
  const shadow = document.createElement('div')
  Object.assign(shadow.style, fill, { boxShadow: '0 18px 34px rgba(0, 0, 0, 0.6)', opacity: '0' })
  const face = copyOf(card)
  Object.assign(face.style, { ...fill, width: '100%', height: '100%', transform: 'none', opacity: '1', boxShadow: look.boxShadow, isolation: 'isolate' })
  if (hidden) face.querySelector('[data-pile-count]')?.remove()
  box.append(shadow, face)

  let back: HTMLElement | null = null
  if (faceDown) {
    back = document.createElement('div')
    Object.assign(back.style, fill, { background: `center / cover url("${CARD_BACK_IMAGE_URL}")`, boxShadow: '0 2px 8px rgba(0, 0, 0, 0.5)' })
    box.append(back)
  }
  // The card as it was drawn on the stack melts into the permanent on the way.
  let spell: HTMLElement | null = null
  if (ghost && from.width <= from.height) {
    spell = ghost.node
    Object.assign(spell.style, { position: 'absolute', left: '0', top: '0', width: `${from.width}px`, height: `${from.height}px`, borderRadius: `${from.width * 0.05}px`, overflow: 'hidden', transformOrigin: '0 0', transform: `scale(${width / from.width}, ${height / from.height})` })
    box.append(spell)
  }
  layer.append(box)

  // One card, drawn twice: the one on the board stays out of sight until this one lies on it.
  let veiled: Element | null = null
  let veil: Animation | null = null
  const hide = (drawn: HTMLElement) => {
    // A pile goes on lying there; only its number waits for the card that makes it true.
    const el = hidden ? drawn.querySelector('[data-pile-count]') : drawn
    if (!el || el === veiled) return
    veil?.cancel()
    veiled = el
    veil = el.animate([{ opacity: 0 }, { opacity: 0 }], { duration: 1000, iterations: Infinity })
  }

  // Its timeline is the clock, so the easing is the browser's own.
  const clock = box.animate([], { duration: FLIGHT_MS, delay, easing: TRAVEL, fill: 'both' })
  let end = start
  let endScale = 1
  const draw = () => {
    const now = standIn(cardId)
    if (now) {
      hide(now.card)
      const drawn = now.card.getBoundingClientRect()
      end = centre(drawn)
      endScale = Math.max(drawn.width, drawn.height) / Math.max(width, height)
    }
    const t = clock.effect?.getComputedTiming().progress ?? 0
    // Highest halfway, by distance covered rather than by time: it is down when it arrives.
    const held = Math.sin(Math.PI * t)
    const scale = mix(startScale, endScale, t) * (1 + LIFT * held)
    const x = mix(start.x, end.x, t) - width / 2
    const y = mix(start.y, end.y, t) - height / 2
    const turned = faceDown ? 180 * (1 - Math.min(1, t / 0.8)) : 0
    if (back) {
      back.style.visibility = turned > 90 ? 'visible' : 'hidden'
      face.style.visibility = turned > 90 ? 'hidden' : 'visible'
    }
    if (spell) spell.style.opacity = String(1 - Math.min(1, t / 0.7))
    shadow.style.opacity = String(held)
    box.style.transform = `translate(${x}px, ${y}px) perspective(900px) rotate(${mix(startAngle, angle, t)}deg) rotateY(${turned}deg) scale(${scale})`
  }
  const land = () => {
    veil?.cancel()
    box.remove()
    if (hidden) countUp(card, 0)
  }
  const step = () => {
    if (!box.isConnected || clock.playState === 'finished') return land()
    draw()
    requestAnimationFrame(step)
  }

  draw()
  const pictures = [...face.querySelectorAll('img')].filter((img) => !img.complete)
  if (pictures.length > 0) {
    clock.pause()
    const late = new Promise((done) => setTimeout(done, PICTURE_MS))
    void Promise.race([Promise.allSettled(pictures.map((img) => img.decode())), late]).then(() => clock.play())
  }
  requestAnimationFrame(step)
}
