import type { ClientCard, ClientEvent, ClientGameState, EntityId, PowerUse } from '@/types'
import { ZoneType } from '@/types'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { battlefieldCardElement } from '@/utils/cardAnchor'
import { nextStationLevel } from '@/utils/stationLevel'
import { after, centre, copyOf, type Point } from './playZoneMoves'

/**
 * Crew, saddle and station, told in two beats: the creatures that pay send their power into the
 * permanent, whose rim fills like a gauge; then, as the ability resolves, a label says what became
 * of it and settles into the badge that says so for as long as it lasts.
 */
const FLIGHT_MS = 440
const STAGGER_MS = 75
const MAX_STAGGER_MS = 300
/** More creatures than this for one permanent and the rest pay unseen. */
const MAX_FLIGHTS = 12
/** How long a filled rim waits for the ability to resolve before it dims. */
const HOLD_MS = 900
const FILL_MS = 320
const BLOOM_MS = 560
const LABEL_IN_MS = 200
const LABEL_OUT_MS = 240
const LABEL_GAP = 9
/** Long enough to read a word and a short line; a station charge that unlocks nothing is a number. */
const READ_MS = 950
const READ_NUMBER_MS = 620

interface Look { readonly color: string; readonly bright: string; readonly icon: string }
const LOOKS: Record<PowerUse, Look> = {
  CREW: { color: 'rgb(170, 192, 220)', bright: 'rgb(238, 245, 255)', icon: 'ability-crew' },
  SADDLE: { color: 'rgb(224, 154, 78)', bright: 'rgb(255, 225, 184)', icon: 'ability-saddle' },
  STATION: { color: 'rgb(80, 180, 255)', bright: 'rgb(208, 238, 255)', icon: 'counter-charge' },
}

/** Creatures tapped for one permanent, and how full each of them leaves its rim. */
export interface Effort {
  readonly use: PowerUse
  readonly cardId: EntityId
  readonly start: number
  readonly from: readonly { readonly cardId: EntityId; readonly power: number; readonly fill: number }[]
}

/** What a resolved crew, saddle or station ability made of a permanent. */
export interface Awakening {
  readonly use: PowerUse
  readonly cardId: EntityId
  readonly start: number
  readonly end: number
  readonly title: string
  readonly detail: string | null
  /** It changed what the permanent is or does; otherwise it only came closer. */
  readonly milestone: boolean
}

export interface PowerUpPlan { readonly efforts: readonly Effort[]; readonly awakenings: readonly Awakening[] }
/** The badges as they were drawn before the update; they stay up until the news has reached them. */
export interface PowerUps extends PowerUpPlan { readonly badges: ReadonlyMap<EntityId, OldBadge> }
interface OldBadge { readonly node: HTMLElement; readonly at: DOMRect; readonly card: DOMRect }

const isCreature = (card: ClientCard | undefined) => card?.cardTypes.includes('CREATURE') === true
const chargeOn = (card: ClientCard | undefined) => (card?.counters as Partial<Record<string, number>> | undefined)?.CHARGE ?? 0

export function planPowerUps(events: readonly ClientEvent[], previous: ClientGameState | null, next: ClientGameState): PowerUpPlan {
  if (!previous) return { efforts: [], awakenings: [] }
  const inPlay = new Set(next.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds))

  const tapped = new Map<string, { use: PowerUse; cardId: EntityId; from: { cardId: EntityId; power: number }[] }>()
  const awakenings: Awakening[] = []
  const charged = new Set<EntityId>()
  for (const e of events) {
    if (e.type === 'creatureLentPower' && inPlay.has(e.permanentId)) {
      const key = `${e.use}:${e.permanentId}`
      const group = tapped.get(key) ?? { use: e.use, cardId: e.permanentId, from: [] }
      group.from.push({ cardId: e.creatureId, power: e.power })
      tapped.set(key, group)
    } else if (e.type === 'permanentCrewed' && inPlay.has(e.permanentId)) {
      const now = next.cards[e.permanentId]
      const woke = isCreature(now) && !isCreature(previous.cards[e.permanentId])
      awakenings.push({
        use: 'CREW', cardId: e.permanentId, start: 0, end: 1, title: 'Crewed',
        detail: woke ? `${now?.power}/${now?.toughness} creature this turn` : null, milestone: true,
      })
    } else if (e.type === 'permanentSaddled' && inPlay.has(e.permanentId)) {
      awakenings.push({ use: 'SADDLE', cardId: e.permanentId, start: 0, end: 1, title: 'Saddled', detail: 'until end of turn', milestone: true })
    } else if (e.type === 'counterAdded' && inPlay.has(e.permanentId) && !charged.has(e.permanentId)) {
      const awakening = chargeUp(previous.cards[e.permanentId], next.cards[e.permanentId])
      if (!awakening) continue
      charged.add(e.permanentId)
      awakenings.push(awakening)
    }
  }

  const efforts = [...tapped.values()].map(({ use, cardId, from }): Effort => {
    const before = previous.cards[cardId]
    const card = next.cards[cardId] ?? before
    // A station ability only adds its charge as it resolves, so until then the rim shows what is there.
    const level = nextStationLevel(before?.stationLevels, chargeOn(before))
    if (use === 'STATION') {
      const start = level ? chargeOn(before) / level : 1
      return { use, cardId, start, from: from.map((c) => ({ ...c, fill: start })) }
    }
    const needed = (use === 'CREW' ? card?.crewRequirement : card?.saddleRequirement) ?? 0
    let sum = 0
    return {
      use, cardId, start: 0,
      from: from.map((c, i) => {
        sum += Math.max(0, c.power)
        // The cost is paid once the last of them is in, whatever was needed.
        return { ...c, fill: i === from.length - 1 || needed <= 0 ? 1 : Math.min(1, sum / needed) }
      }),
    }
  })
  return { efforts, awakenings }
}

function chargeUp(before: ClientCard | undefined, now: ClientCard | undefined): Awakening | null {
  const levels = now?.stationLevels
  const had = chargeOn(before)
  const has = chargeOn(now)
  if (!before || !now || !levels || levels.length === 0 || has <= had) return null
  const aim = nextStationLevel(levels, had)
  const reached = levels.filter((level) => level > had && level <= has).at(-1)
  const base = { use: 'STATION' as const, cardId: now.id, start: aim ? had / aim : 1, end: aim ? Math.min(1, has / aim) : 1 }
  if (reached === undefined) return { ...base, title: `+${has - had}`, detail: aim ? `${has} of ${aim}` : `${has} charge`, milestone: false }
  const woke = isCreature(now) && !isCreature(before)
  return { ...base, title: `${reached}+ reached`, detail: woke ? `Now a ${now.power}/${now.toughness} creature` : 'New abilities unlocked', milestone: true }
}

const badgeOf = (card: Element | null, use: PowerUse) => card?.querySelector<HTMLElement>(`[data-power-badge="${use}"]`) ?? null

/** Plans the update and keeps the badges it is about to change. Call it before the new state is committed. */
export function capturePowerUps(events: readonly ClientEvent[], previous: ClientGameState | null, next: ClientGameState): PowerUps {
  const badges = new Map<EntityId, OldBadge>()
  if (typeof document === 'undefined' || document.hidden) return { efforts: [], awakenings: [], badges }
  const plan = planPowerUps(events, previous, next)
  for (const { cardId, use } of plan.awakenings) {
    const card = battlefieldCardElement(cardId)
    const badge = badgeOf(card, use)
    // On a tapped card the badge lies on its side, which the copy would not.
    if (!card || !badge || card.hasAttribute('data-tapped')) continue
    const at = badge.getBoundingClientRect()
    const node = copyOf(badge)
    Object.assign(node.style, { position: 'static', width: `${at.width}px`, height: `${at.height}px`, boxSizing: 'border-box' })
    badges.set(cardId, { node, at, card: card.getBoundingClientRect() })
  }
  return { ...plan, badges }
}

/** When the creatures paying for a permanent are done, in case its ability resolves before that. */
const paidAt = new Map<EntityId, number>()
/** The rims still lit, and how full. */
const rims = new Map<EntityId, { readonly box: HTMLElement; readonly fill: number }>()

const staggerOf = (count: number) => Math.min(STAGGER_MS, MAX_STAGGER_MS / Math.max(1, count - 1))
const effortMs = ({ from }: Effort) => {
  const count = Math.min(from.length, MAX_FLIGHTS)
  return Math.max(0, count - 1) * staggerOf(count) + FLIGHT_MS
}

/** How long what the abilities in this update did has to wait for the creatures paying for it. */
export function powerUpLead({ efforts, awakenings }: PowerUpPlan): number {
  if (prefersReducedMotion()) return 0
  const now = performance.now()
  return awakenings.reduce((lead, { cardId }) => {
    const paying = efforts.filter((e) => e.cardId === cardId).map(effortMs)
    return Math.max(lead, (paidAt.get(cardId) ?? 0) - now, ...paying)
  }, 0)
}

const onScreen = (el: Element | null): DOMRect | null => {
  const r = el?.getBoundingClientRect()
  return r && r.width > 0 && r.right > 0 && r.left < window.innerWidth ? r : null
}

/** Call it once the board is in its new layout; [lead] is what [powerUpLead] gave for this update. */
export function playPowerUps(layer: HTMLElement, { efforts, awakenings, badges }: PowerUps, lead: number): void {
  const still = prefersReducedMotion()
  if (!still) efforts.forEach((effort) => playEffort(layer, effort))
  // Several abilities can resolve for one permanent in one update; the last word is the one to read.
  const last = new Map(awakenings.map((a) => [a.cardId, a]))
  for (const awakening of last.values()) awaken(layer, awakening, badges.get(awakening.cardId), lead, still)
}

// ---------------------------------------------------------------------------------------------
// The creatures pay
// ---------------------------------------------------------------------------------------------

function playEffort(layer: HTMLElement, effort: Effort) {
  const { use, cardId, from, start } = effort
  const target = onScreen(battlefieldCardElement(cardId))
  if (!target) return
  const total = effortMs(effort)
  const flights = from.slice(0, MAX_FLIGHTS)
  const stagger = staggerOf(flights.length)
  paidAt.set(cardId, performance.now() + total)
  flights.forEach((creature, i) => lend(layer, use, creature, cardId, target, i * stagger))

  const length = total + HOLD_MS
  const landed = flights.map(({ fill }, i) => ({ at: (i * stagger + FLIGHT_MS) / length, fill: i === flights.length - 1 ? from.at(-1)!.fill : fill }))
  const steps = [{ at: 0, fill: start }]
  for (const { at, fill } of landed) {
    // Each one tops it up as it arrives, quickly, and the rim waits for the next.
    steps.push({ at: Math.max(steps.at(-1)!.at, at - 20 / length), fill: steps.at(-1)!.fill }, { at: Math.min(1, at + 150 / length), fill })
  }
  const box = lightRim(layer, cardId, target, use, steps, length)
  box.animate([{ opacity: 0 }, { opacity: 1, offset: 0.12 }, { opacity: 1, offset: 0.72 }, { opacity: 0 }], { duration: length, fill: 'both' })
}

/** One creature's power, as the number it counts for, on its way into the permanent. */
function lend(layer: HTMLElement, use: PowerUse, creature: { cardId: EntityId; power: number }, targetId: EntityId, target: DOMRect, delay: number) {
  const card = battlefieldCardElement(creature.cardId)
  const rect = onScreen(card)
  if (!card || !rect) return
  const { color, bright } = LOOKS[use]
  const a = centre(rect)
  const b = centre(target)
  const dx = b.x - a.x
  const dy = b.y - a.y
  const length = Math.hypot(dx, dy) || 1
  const bow = Math.min(46, length * 0.16) * (dx >= 0 ? -1 : 1)
  const route = `path("M ${a.x} ${a.y} Q ${a.x + dx / 2 - (dy / length) * bow} ${a.y + dy / 2 + (dx / length) * bow} ${b.x} ${b.y}")`

  const glow = add(layer, {
    left: `${rect.left}px`, top: `${rect.top}px`, width: `${rect.width}px`, height: `${rect.height}px`, borderRadius: '6px',
    boxShadow: `0 0 12px 1px ${color}, inset 0 0 12px ${color}`, opacity: '0',
  })
  follow(glow, creature.cardId, rect)
  play(glow, [{ opacity: 0 }, { opacity: 0.85, offset: 0.3 }, { opacity: 0 }], { duration: 380, delay })

  const easing = 'cubic-bezier(0.55, 0, 0.35, 1)'
  const tail = add(layer, {
    left: '0', top: '0', width: `${Math.min(84, length * 0.5)}px`, height: '7px', borderRadius: '999px', opacity: '0', mixBlendMode: 'plus-lighter',
    background: `linear-gradient(90deg, transparent, ${color})`, filter: 'blur(1.2px)', offsetPath: route, offsetRotate: 'auto', offsetAnchor: '100% 50%', transformOrigin: '100% 50%',
  })
  play(tail, [
    { offsetDistance: '0%', opacity: 0, transform: 'scaleX(0.1)' },
    { opacity: 0.9, transform: 'scaleX(1)', offset: 0.5 },
    { offsetDistance: '100%', opacity: 0, transform: 'scaleX(0.2)' },
  ], { duration: FLIGHT_MS, delay, easing })

  const chip = add(layer, {
    left: '0', top: '0', width: '30px', height: '30px', boxSizing: 'border-box', borderRadius: '50%', display: 'grid', placeItems: 'center', opacity: '0',
    font: '800 16px/1 var(--font-sans)', fontVariantNumeric: 'tabular-nums', color: bright, background: 'rgba(12, 15, 24, 0.94)',
    border: `2px solid ${color}`, boxShadow: `0 0 12px ${color}, 0 3px 8px rgba(0, 0, 0, 0.5)`, offsetPath: route, offsetRotate: '0deg', offsetAnchor: '50% 50%',
  })
  chip.textContent = String(creature.power)
  play(chip, [
    { offsetDistance: '0%', opacity: 0, transform: 'scale(0.5)' },
    { opacity: 1, transform: 'scale(1.12)', offset: 0.26 },
    { opacity: 1, transform: 'scale(1)', offset: 0.84 },
    { offsetDistance: '100%', opacity: 0, transform: 'scale(0.45)' },
  ], { duration: FLIGHT_MS, delay, easing })

  battlefieldCardElement(targetId)?.animate([{ scale: '1' }, { scale: '1.022' }, { scale: '1' }], { duration: 190, delay: delay + FLIGHT_MS - 30, easing: 'ease-out' })
}

// ---------------------------------------------------------------------------------------------
// The permanent answers
// ---------------------------------------------------------------------------------------------

function awaken(layer: HTMLElement, awakening: Awakening, old: OldBadge | undefined, lead: number, still: boolean) {
  const { cardId, use, end, milestone } = awakening
  const card = battlefieldCardElement(cardId)
  const rect = onScreen(card)
  if (!card || !rect) return
  const read = milestone ? READ_MS : READ_NUMBER_MS

  if (!still) {
    const lit = rims.get(cardId)
    const start = Math.min(end, lit?.box.isConnected ? lit.fill : awakening.start)
    lit?.box.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 140, delay: lead, fill: 'forwards' })
    const length = FILL_MS + (milestone ? BLOOM_MS : read)
    const rim = lightRim(layer, cardId, rect, use, [{ at: 0, fill: start }, { at: FILL_MS / length, fill: end }], length, lead)
    rim.animate([{ opacity: 0 }, { opacity: 1, offset: 0.06 }, { opacity: 1, offset: 0.66 }, { opacity: 0 }], { duration: length, delay: lead, fill: 'both' })
    if (milestone) bloom(layer, cardId, rect, use, lead + (start < 1 ? FILL_MS * 0.8 : 40))
  }
  sayIt(layer, awakening, card, rect, old, lead, read, still)
}

/** The rim is full: the card lifts and lights up, each of the three in its own way. */
function bloom(layer: HTMLElement, cardId: EntityId, rect: DOMRect, use: PowerUse, delay: number) {
  const { color, bright } = LOOKS[use]
  battlefieldCardElement(cardId)?.animate(
    [{ scale: '1' }, { scale: '1.055', offset: 0.28 }, { scale: '1' }],
    { duration: BLOOM_MS, delay, easing: 'cubic-bezier(0.2, 0.7, 0.3, 1)' },
  )
  const over = (style: Partial<CSSStyleDeclaration>) => {
    const el = add(layer, { left: `${rect.left}px`, top: `${rect.top}px`, width: `${rect.width}px`, height: `${rect.height}px`, borderRadius: '6px', ...style })
    follow(el, cardId, rect)
    return el
  }
  const halo = over({ boxShadow: `0 0 30px 5px ${color}, inset 0 0 18px ${color}`, opacity: '0' })
  play(halo, [{ opacity: 0 }, { opacity: 0.8, offset: 0.25 }, { opacity: 0 }], { duration: BLOOM_MS, delay, easing: 'ease-out' })

  if (use === 'SADDLE') {
    // The girth is drawn tight: both ends meet at the top, and the buckle catches the light.
    const buckle = over({ opacity: '0', mixBlendMode: 'plus-lighter' })
    const glint = (width: number, height: number) => {
      const el = document.createElement('div')
      Object.assign(el.style, {
        position: 'absolute', left: `calc(50% - ${width / 2}px)`, top: `${-height / 2}px`, width: `${width}px`, height: `${height}px`, borderRadius: '50%',
        background: `radial-gradient(closest-side, #fff, ${bright} 30%, transparent)`,
      })
      buckle.append(el)
    }
    glint(rect.width * 0.9, 7)
    glint(26, 26)
    play(buckle, [{ opacity: 0 }, { opacity: 1, offset: 0.2 }, { opacity: 0 }], { duration: 420, delay })
    return
  }

  // A light runs over it: across a Vehicle as it starts, up a station as it comes online.
  const pane = over({ overflow: 'hidden', mixBlendMode: 'plus-lighter' })
  const sheen = document.createElement('div')
  Object.assign(sheen.style, {
    position: 'absolute', inset: '-20%', opacity: '0',
    background: `linear-gradient(${use === 'CREW' ? 108 : 4}deg, transparent 38%, ${color} 47%, ${bright} 50%, ${color} 53%, transparent 62%)`,
  })
  pane.append(sheen)
  const [from, to] = use === 'CREW' ? ['translateX(-75%)', 'translateX(75%)'] : ['translateY(75%)', 'translateY(-75%)']
  const run = sheen.animate([{ transform: from, opacity: 0 }, { opacity: 0.62, offset: 0.35 }, { opacity: 0.62, offset: 0.65 }, { transform: to, opacity: 0 }],
    { duration: 520, delay, easing: 'cubic-bezier(0.4, 0, 0.4, 1)' })
  run.onfinish = run.oncancel = () => pane.remove()

  if (use === 'STATION') {
    // Reaching a station level happens once in a permanent's life, so it may be seen from afar.
    for (const [i, reach] of [1.22, 1.42].entries()) {
      const ring = over({ border: `2px solid ${bright}`, boxSizing: 'border-box', opacity: '0', mixBlendMode: 'plus-lighter' })
      const wave = document.createElement('div')
      Object.assign(wave.style, { position: 'absolute', inset: '-2px', borderRadius: '7px', border: `2px solid ${color}` })
      ring.style.border = 'none'
      ring.append(wave)
      wave.animate([{ transform: 'scale(1)' }, { transform: `scale(${reach})` }], { duration: 720, delay: delay + i * 110, easing: 'cubic-bezier(0.1, 0.6, 0.3, 1)', fill: 'both' })
      play(ring, [{ opacity: 0.85 }, { opacity: 0 }], { duration: 720, delay: delay + i * 110, easing: 'ease-out' })
    }
  }
}

/** The label: what it is now, above the card, and then into the badge that keeps saying it. */
function sayIt(layer: HTMLElement, { cardId, use, title, detail }: Awakening, card: Element, rect: DOMRect, old: OldBadge | undefined, lead: number, read: number, still: boolean) {
  const { color, bright, icon } = LOOKS[use]
  const label = add(layer, {
    left: '0', top: '0', display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '3px', padding: detail ? '7px 13px 8px' : '7px 13px', borderRadius: '9px', opacity: '0',
    whiteSpace: 'nowrap', background: 'linear-gradient(rgba(26, 30, 44, 0.97), rgba(11, 13, 21, 0.97))', border: `1px solid ${color}`, boxShadow: `0 8px 22px rgba(0, 0, 0, 0.55), 0 0 16px -3px ${color}`,
  })
  const heading = document.createElement('div')
  Object.assign(heading.style, { display: 'flex', alignItems: 'center', gap: '6px', font: '700 17px/1.1 var(--font-sans)', color: bright, fontVariantNumeric: 'tabular-nums' })
  const symbol = document.createElement('i')
  symbol.className = `ms ms-${icon}`
  Object.assign(symbol.style, { fontSize: '16px', color })
  heading.append(symbol, title)
  label.append(heading)
  if (detail) {
    const line = document.createElement('div')
    Object.assign(line.style, { font: '600 12px/1.2 var(--font-sans)', color: 'rgba(232, 236, 246, 0.86)', fontVariantNumeric: 'tabular-nums' })
    line.textContent = detail
    label.append(line)
  }
  const { offsetWidth: width, offsetHeight: height } = label
  // Above the card, so what it says and the card it says it of are both in view. It stays with a
  // card still on its way to another row, and never leaves the screen.
  const place = (r: DOMRect): Point => {
    const above = r.top - height - LABEL_GAP
    return {
      x: Math.min(window.innerWidth - width - 6, Math.max(6, r.left + r.width / 2 - width / 2)),
      y: above >= 6 ? above : Math.min(window.innerHeight - height - 6, r.bottom + LABEL_GAP),
    }
  }
  let leaving = false
  everyFrame(label, () => {
    const r = battlefieldCardElement(cardId)?.getBoundingClientRect()
    if (!r || leaving) return
    const at = place(r)
    label.style.left = `${at.x}px`
    label.style.top = `${at.y}px`
  })

  const shown = lead + (still ? 0 : 60)
  const until = shown + LABEL_IN_MS + read
  const badge = badgeOf(card, use)
  // What the badge said before stands until the label reaches it.
  if (badge && old && !still) {
    badge.animate([{ opacity: 0 }, { opacity: 0 }], { duration: until + LABEL_OUT_MS * 0.7 })
    const k = rect.width / old.card.width
    // In the new badge's place: a Vehicle that is now a creature has its power and toughness in the old one's.
    const from = card.getBoundingClientRect(), to = badge.getBoundingClientRect()
    const held = add(layer, { left: `${rect.left}px`, top: `${rect.top}px`, width: `${rect.width}px`, height: `${rect.height}px` })
    Object.assign(old.node.style, {
      position: 'absolute', right: 'auto', bottom: 'auto', transformOrigin: '0 0', transform: `scale(${k})`,
      left: `${to.right - from.left - old.at.width * k}px`, top: `${to.bottom - from.top - old.at.height * k}px`,
    })
    held.append(old.node)
    follow(held, cardId, rect)
    after(held, until + LABEL_OUT_MS * 0.7)
  }

  const show = label.animate(
    still ? [{ opacity: 0 }, { opacity: 1 }] : [{ opacity: 0, transform: 'translateY(7px) scale(0.86)' }, { opacity: 1, transform: 'none' }],
    { duration: LABEL_IN_MS, delay: shown, easing: 'cubic-bezier(0.2, 0.9, 0.3, 1.15)', fill: 'both' },
  )
  show.onfinish = () => {
    const wait = label.animate([], { duration: read })
    wait.onfinish = () => {
      const home = onScreen(badgeOf(battlefieldCardElement(cardId), use))
      const now = centre(label.getBoundingClientRect())
      const to = home && !still ? centre(home) : now
      leaving = true
      const leave = label.animate(
        [{ opacity: 1, transform: 'none' }, { opacity: 1, offset: 0.55 }, { opacity: 0, transform: `translate(${to.x - now.x}px, ${to.y - now.y}px) scale(${home && !still ? 0.4 : 1})` }],
        { duration: LABEL_OUT_MS, easing: 'cubic-bezier(0.5, 0, 0.7, 0.4)', fill: 'forwards' },
      )
      leave.onfinish = leave.oncancel = () => label.remove()
      if (!still) badgeOf(battlefieldCardElement(cardId), use)?.animate(
        [{ scale: '1', filter: 'brightness(1)' }, { scale: '1.35', filter: `brightness(1.5)`, offset: 0.3 }, { scale: '1', filter: 'brightness(1)' }],
        { duration: 380, delay: LABEL_OUT_MS * 0.7, easing: 'cubic-bezier(0.2, 0.7, 0.3, 1)' },
      )
    }
  }
}

// ---------------------------------------------------------------------------------------------
// The rim
// ---------------------------------------------------------------------------------------------

const SVG = 'http://www.w3.org/2000/svg'
const EDGE = 9

/** The edge of a card as strokes to fill: clockwise from the top, or both ways round from below. */
export function rimPaths(width: number, height: number, bothWays: boolean): readonly string[] {
  const r = Math.min(7, width / 8)
  const mid = width / 2
  const side = (x: 1 | -1) => {
    const edge = mid + x * mid
    const sweep = x === 1 ? 0 : 1
    return `M ${mid} ${height} H ${edge - x * r} A ${r} ${r} 0 0 ${sweep} ${edge} ${height - r} V ${r} A ${r} ${r} 0 0 ${sweep} ${edge - x * r} 0 H ${mid}`
  }
  if (bothWays) return [side(1), side(-1)]
  return [`M ${mid} 0 H ${width - r} A ${r} ${r} 0 0 1 ${width} ${r} V ${height - r} A ${r} ${r} 0 0 1 ${width - r} ${height} H ${r} A ${r} ${r} 0 0 1 0 ${height - r} V ${r} A ${r} ${r} 0 0 1 ${r} 0 Z`]
}

/** Light a card's edge up to where [steps] say, each `at` a share of [duration]. The caller fades it. */
function lightRim(layer: HTMLElement, cardId: EntityId, rect: DOMRect, use: PowerUse, reached: readonly { at: number; fill: number }[], duration: number, delay = 0): HTMLElement {
  // Without a last keyframe of its own it would drift back to an unlit rim.
  const steps = [...reached, { at: 1, fill: reached.at(-1)!.fill }]
  const { color, bright } = LOOKS[use]
  const box = add(layer, { left: `${rect.left}px`, top: `${rect.top}px`, width: `${rect.width}px`, height: `${rect.height}px`, opacity: '0' })
  const svg = document.createElementNS(SVG, 'svg')
  svg.setAttribute('viewBox', `${-EDGE} ${-EDGE} ${rect.width + EDGE * 2} ${rect.height + EDGE * 2}`)
  Object.assign(svg.style, { position: 'absolute', left: `${-EDGE}px`, top: `${-EDGE}px`, width: `${rect.width + EDGE * 2}px`, height: `${rect.height + EDGE * 2}px`, overflow: 'visible' })
  const stroke = (d: string, paint: string, width: number, dash: string | null, blur = 0) => {
    const path = document.createElementNS(SVG, 'path')
    path.setAttribute('d', d)
    path.setAttribute('pathLength', '1')
    Object.assign(path.style, { fill: 'none', stroke: paint, strokeWidth: `${width}px`, ...(dash ? { strokeDasharray: dash } : {}), ...(blur ? { filter: `blur(${blur}px)` } : {}) })
    svg.append(path)
    return path
  }
  const HEAD = 0.035
  const frames = (offset: (fill: number) => number) => steps.map(({ at, fill }) => ({ strokeDashoffset: String(offset(fill)), offset: at, easing: 'cubic-bezier(0.3, 0, 0.2, 1)' }))
  const timing = { duration, delay, fill: 'both' } as const
  for (const d of rimPaths(rect.width, rect.height, use === 'SADDLE')) {
    stroke(d, 'rgba(8, 10, 16, 0.55)', 5, null)
    stroke(d, color, 1.5, null).style.opacity = '0.35'
    stroke(d, color, 8, '1 2', 4).animate(frames((f) => 1 - f), timing)
    stroke(d, color, 3.5, '1 2').animate(frames((f) => 1 - f), timing)
    // The leading end burns brightest, until there is nowhere left for it to go.
    const head = stroke(d, bright, 4, `${HEAD} 3`, 0.6)
    head.animate(frames((f) => HEAD - f), timing)
    head.animate(steps.map(({ at, fill }) => ({ opacity: fill < 1 ? 1 : 0, offset: at })), timing)
  }
  box.append(svg)
  follow(box, cardId, rect)
  rims.set(cardId, { box, fill: steps.at(-1)!.fill })
  const end = box.animate([], { duration: duration + delay })
  end.onfinish = end.oncancel = () => {
    box.remove()
    if (rims.get(cardId)?.box === box) rims.delete(cardId)
    if ((paidAt.get(cardId) ?? 0) < performance.now()) paidAt.delete(cardId)
  }
  return box
}

// ---------------------------------------------------------------------------------------------

function add(layer: HTMLElement, style: Partial<CSSStyleDeclaration>): HTMLDivElement {
  const el = document.createElement('div')
  Object.assign(el.style, { position: 'fixed', pointerEvents: 'none' }, style)
  layer.append(el)
  return el
}

/** Plays once, and takes the element with it. */
function play(el: HTMLElement, frames: Keyframe[], timing: KeyframeAnimationOptions) {
  const run = el.animate(frames, timing)
  run.onfinish = run.oncancel = () => el.remove()
}

function everyFrame(el: HTMLElement, step: () => void) {
  const tick = () => {
    if (!el.isConnected) return
    step()
    requestAnimationFrame(tick)
  }
  tick()
}

/** Keep something drawn over a card on it: a crewed Vehicle moves up to the creatures meanwhile. */
function follow(el: HTMLElement, cardId: EntityId, origin: DOMRect) {
  el.style.transformOrigin = '0 0'
  everyFrame(el, () => {
    const r = battlefieldCardElement(cardId)?.getBoundingClientRect()
    if (!r || r.width === 0) return
    el.style.transform = `translate(${r.left - origin.left}px, ${r.top - origin.top}px) scale(${r.width / origin.width}, ${r.height / origin.height})`
  })
}
