/**
 * The choreography of a random pick, as pure functions: which targets the highlight visits, when,
 * and how long the whole thing may take. The server has already made the pick; this only decides how
 * to get there.
 */

export interface Spot {
  x: number
  y: number
}

/** The highlight starts moving to target [index] at [at] ms into the sweep. */
export interface Stop {
  index: number
  at: number
}

/** The board dims before the highlight starts to move. */
export const INTRO_MS = 200
/** How long the highlight takes to glide onto the final target. */
export const SETTLE_MS = 220
/** The landed target holds the screen this long before its result is applied. */
export const LAND_MS = 650
/** Between two picks of one update the landing is shorter. */
const LAND_BETWEEN_MS = 380
/** The last part of the landing, in which the frame and arrow fade. */
export const POINT_AWAY_MS = 120
/** The dimmed board eases back to normal over the updated state. */
export const AFTERGLOW_MS = 450

/** One pick gets a full sweep; several in one update share the time. */
const SINGLE_SWEEP_MS = 1900
const SHARED_SWEEP_MS = 3600
const MIN_SWEEP_MS = 300
/** A board-wide effect can make dozens of picks at once. The log has them all; we show the first few. */
export const MAX_PICKS = 8

export interface PickTiming {
  /** When this pick's intro starts, from the start of the show. */
  start: number
  sweepMs: number
  /** When the highlight has settled on the chosen target. */
  landsAt: number
  end: number
}

export function pickTimings(count: number, reducedMotion: boolean): PickTiming[] {
  const sweepMs = reducedMotion
    ? 0
    : count === 1 ? SINGLE_SWEEP_MS : Math.max(MIN_SWEEP_MS, Math.min(1200, SHARED_SWEEP_MS / count))
  const timings: PickTiming[] = []
  let start = 0
  for (let i = 0; i < count; i++) {
    // Only the first pick waits for the board to dim; after that it already is.
    const landsAt = start + (i === 0 ? INTRO_MS : 0) + sweepMs
    const end = landsAt + (i === count - 1 ? LAND_MS : LAND_BETWEEN_MS)
    timings.push({ start, sweepMs, landsAt, end })
    start = end
  }
  return timings
}

/** The targets in a loop around the board, so neighbouring stops are neighbours on screen. */
export function loopOrder(spots: readonly Spot[]): number[] {
  const cx = spots.reduce((sum, s) => sum + s.x, 0) / spots.length
  const cy = spots.reduce((sum, s) => sum + s.y, 0) / spots.length
  const angle = (s: Spot) => Math.atan2(s.y - cy, s.x - cx)
  return spots
    .map((spot, index) => ({ index, angle: angle(spot), x: spot.x }))
    .sort((a, b) => a.angle - b.angle || a.x - b.x)
    .map((s) => s.index)
}

/**
 * The stops of one sweep: laps around the loop, quick at first and slower with every hop, ending on
 * [chosen]. The number of hops varies, so where it starts says nothing about where it ends.
 */
export function planSweep(
  spots: readonly Spot[],
  chosen: number,
  sweepMs: number,
  random: () => number = Math.random,
): Stop[] {
  const n = spots.length
  if (n < 2 || sweepMs <= 0) return [{ index: chosen, at: 0 }]
  const order = loopOrder(spots)
  const goal = order.indexOf(chosen)
  const fewest = Math.max(2, Math.round(sweepMs / 125))
  const hops = fewest + Math.floor(random() * Math.min(n, Math.max(2, fewest / 3)))

  // The gap after each hop: about six times as long at the end as at the start.
  const gaps = Array.from({ length: hops }, (_, i) => 1 + 5 * Math.pow(i / Math.max(1, hops - 1), 2.4))
  const scale = Math.max(0, sweepMs - SETTLE_MS) / gaps.reduce((a, b) => a + b, 0)

  const stops: Stop[] = []
  let at = 0
  for (let i = 0; i <= hops; i++) {
    const position = (((goal - (hops - i)) % n) + n) % n
    stops.push({ index: order[position]!, at })
    at += (gaps[i] ?? 0) * scale
  }
  return stops
}

// --- Cards drawn at random out of a hand or pile ---------------------------------------------------

/** The cards fly out of their zone and come to rest on the table. */
export const DEAL_MS = 460
const CARD_SWEEP_MS = 1350
/** Each further card of the same draw. */
export const NEXT_CARD_MS = 420
/** The drawn card turns over and is held up long enough to read. */
export const CARD_LAND_MS = 1150
/** More cards than this say nothing more; the draw shows a part of the pile with the drawn cards in it. */
export const MAX_LAID_OUT = 21

export function cardDrawTiming(start: number, drawn: number, reducedMotion: boolean): PickTiming {
  const sweepMs = reducedMotion ? 0 : CARD_SWEEP_MS
  const landsAt = start + (reducedMotion ? 0 : DEAL_MS) + sweepMs + (drawn - 1) * (reducedMotion ? 0 : NEXT_CARD_MS)
  return { start, sweepMs, landsAt, end: landsAt + CARD_LAND_MS }
}

export interface CardSpots {
  width: number
  height: number
  /** Centres, one per card. */
  spots: Spot[]
}

/** Rows of cards around the middle of the table, as large as [count] of them allow. */
export function layOutCards(count: number, viewport: { w: number; h: number }): CardSpots {
  const room = { w: Math.min(viewport.w * 0.92, 1180), h: viewport.h * 0.56 }
  const gap = 0.14
  let best = { width: 0, perRow: 1 }
  for (let rows = 1; rows <= Math.min(4, count); rows++) {
    const perRow = Math.ceil(count / rows)
    const width = Math.min(150, room.w / (perRow * (1 + gap)), room.h / (rows * 1.4 * (1 + gap * 0.7)))
    if (width > best.width + 2) best = { width, perRow }
  }
  const { width, perRow } = best
  const height = width * 1.4
  const rows = Math.ceil(count / perRow)
  const spots = Array.from({ length: count }, (_, i) => {
    const row = Math.floor(i / perRow)
    const inRow = Math.min(perRow, count - row * perRow)
    return {
      x: viewport.w / 2 + ((i % perRow) - (inRow - 1) / 2) * width * (1 + gap),
      y: viewport.h * 0.46 + (row - (rows - 1) / 2) * height * (1 + gap * 0.7),
    }
  })
  return { width, height, spots }
}

/** Cards of [size] as near to [spots] as they can be without covering each other or leaving the screen. */
export function spreadOut(spots: readonly Spot[], size: { w: number; h: number }, viewport: { w: number; h: number }): Spot[] {
  const gap = 12
  // The caption goes below.
  const keep = (v: number, half: number, end: number) => Math.max(half, Math.min(end - half, v))
  const placed = spots.map(({ x, y }) => ({ x: keep(x, size.w / 2 + 10, viewport.w), y: keep(y, size.h / 2 + 10, viewport.h - 76) }))
  const byRow = [...placed].sort((a, b) => a.x - b.x)
  for (let pass = 0; pass < 12; pass++) {
    byRow.forEach((a, i) => byRow.slice(i + 1).forEach((b) => {
      const overlap = size.w + gap - (b.x - a.x)
      if (overlap <= 0 || Math.abs(a.y - b.y) >= size.h) return
      a.x = keep(a.x - overlap / 2, size.w / 2 + 10, viewport.w)
      b.x = keep(b.x + overlap / 2, size.w / 2 + 10, viewport.w)
    }))
  }
  return placed
}
