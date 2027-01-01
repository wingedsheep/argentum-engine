import type { Vec3 } from '../dice/diceMath'
import { HALF_THICKNESS } from './coinThrow'

/** Where the enamel ring runs, in radii. */
export const RING_INNER = 0.68
export const RING_OUTER = 0.885

const SIZE = 512
const TAU = Math.PI * 2

type G = CanvasRenderingContext2D
type Point = readonly [number, number]

const grey = (height: number) => `rgb(${Math.round(height * 255)} ${Math.round(height * 255)} ${Math.round(height * 255)})`

function shape(g: G, height: number, points: readonly Point[]) {
  g.fillStyle = grey(height)
  g.beginPath()
  points.forEach(([x, y], i) => (i ? g.lineTo(x, y) : g.moveTo(x, y)))
  g.closePath()
  g.fill()
}
function dot(g: G, height: number, x: number, y: number, r: number) {
  g.fillStyle = grey(height)
  g.beginPath()
  g.arc(x, y, r, 0, TAU)
  g.fill()
}
function box(g: G, height: number, x: number, y: number, w: number, h: number) {
  g.fillStyle = grey(height)
  g.fillRect(x, y, w, h)
}

/** Heads: a crowned great helm in a laurel wreath. */
function drawHelm(g: G) {
  for (const side of [-1, 1]) {
    for (let i = 0; i < 9; i++) {
      const angle = Math.PI / 2 - side * (0.3 + i * 0.235)
      for (const [out, turn] of [[0.045, 0.5], [-0.04, -0.5]] as const) {
        const r = 0.55 + out
        g.save()
        g.translate(Math.cos(angle) * r, Math.sin(angle) * r)
        g.rotate(angle - side * (Math.PI / 2 - turn))
        g.fillStyle = grey(0.62)
        g.beginPath()
        g.ellipse(0, 0, 0.066, 0.024, 0, 0, TAU)
        g.fill()
        g.restore()
      }
    }
  }
  // The skull of the helm, tapering to the chin.
  g.fillStyle = grey(0.72)
  g.beginPath()
  g.moveTo(-0.29, -0.16)
  g.lineTo(0.29, -0.16)
  g.lineTo(0.285, 0.2)
  g.quadraticCurveTo(0.25, 0.38, 0, 0.5)
  g.quadraticCurveTo(-0.25, 0.38, -0.285, 0.2)
  g.closePath()
  g.fill()
  // A raised cross reinforces the face; the eye slits are cut through its arms.
  box(g, 0.95, -0.29, -0.035, 0.58, 0.15)
  shape(g, 0.95, [[-0.05, -0.16], [0.05, -0.16], [0.045, 0.48], [0, 0.5], [-0.045, 0.48]])
  for (const side of [-1, 1]) {
    shape(g, 0.05, [[side * 0.065, 0.012], [side * 0.25, 0.0], [side * 0.25, 0.062], [side * 0.065, 0.068]])
    for (let row = 0; row < 3; row++)
      for (let i = 0; i < 3 - (row === 2 ? 1 : 0); i++) dot(g, 0.1, side * (0.1 + i * 0.062), 0.19 + row * 0.066, 0.017)
  }
  // The crown.
  const peaks: Point[] = [[-0.35, -0.44], [-0.185, -0.5], [0, -0.56], [0.185, -0.5], [0.35, -0.44]]
  const outline: Point[] = [[-0.3, -0.16]]
  peaks.forEach((peak, i) => {
    outline.push(peak)
    const next = peaks[i + 1]
    if (next) outline.push([(peak[0] + next[0]) / 2 * 0.95, -0.335])
  })
  outline.push([0.3, -0.16])
  shape(g, 0.9, outline)
  for (const [x, y] of peaks) dot(g, 1, x, y, 0.036)
  box(g, 0.35, -0.305, -0.262, 0.61, 0.014)
  box(g, 0.35, -0.3, -0.158, 0.6, 0.014)
  for (const x of [-0.2, -0.1, 0, 0.1, 0.2]) dot(g, x === 0 ? 1 : 0.5, x, -0.204, 0.025)
}

/** Tails: a walled keep under a banner. */
function drawKeep(g: G) {
  const tower = (x: number, top: number, half: number, height: number) => {
    const foot = 0.34
    box(g, height, x - half, top, half * 2, foot - top)
    // Battlements overhang the wall, with a shadow line beneath.
    const wide = half * 1.28
    box(g, height + 0.14, x - wide, top - 0.05, wide * 2, 0.07)
    const tooth = (wide * 2) / 5
    for (const i of [0, 2, 4]) box(g, height + 0.14, x - wide + i * tooth, top - 0.115, tooth, 0.07)
    box(g, height - 0.25, x - half, top + 0.022, half * 2, 0.014)
  }
  // Curtain wall, side towers, then the keep in front.
  box(g, 0.5, -0.46, 0.06, 0.92, 0.28)
  for (let i = 0; i < 12; i += 2) box(g, 0.5, -0.46 + (i * 0.92) / 11, 0.0, 0.92 / 11, 0.07)
  tower(-0.37, -0.12, 0.095, 0.62)
  tower(0.37, -0.12, 0.095, 0.62)
  tower(0, -0.25, 0.165, 0.82)
  // Courses of stone.
  for (let row = 0; row < 7; row++) {
    const y = -0.17 + row * 0.072
    box(g, 0.66, -0.165, y, 0.33, 0.009)
    for (let i = 0; i < 4; i++) box(g, 0.66, -0.165 + ((i + (row % 2) * 0.5) * 0.33) / 4, y, 0.009, 0.072)
  }
  // Gate and windows.
  const arch = (height: number, x: number, sill: number, half: number, rise: number) => {
    g.fillStyle = grey(height)
    g.beginPath()
    g.moveTo(x - half, sill)
    g.lineTo(x - half, sill - rise)
    g.arc(x, sill - rise, half, Math.PI, 0)
    g.lineTo(x + half, sill)
    g.closePath()
    g.fill()
  }
  arch(1, 0, 0.34, 0.105, 0.13)
  arch(0.06, 0, 0.34, 0.075, 0.13)
  for (const x of [-0.035, 0.03]) box(g, 0.4, x - 0.005, 0.15, 0.013, 0.19)
  box(g, 0.4, -0.075, 0.24, 0.15, 0.013)
  arch(0.1, 0, -0.06, 0.03, 0.05)
  for (const x of [-0.37, 0.37]) arch(0.1, x, 0.06, 0.022, 0.05)
  // The banner.
  box(g, 0.9, -0.009, -0.6, 0.018, 0.25)
  shape(g, 0.95, [[0.009, -0.595], [0.2, -0.56], [0.13, -0.515], [0.2, -0.46], [0.009, -0.48]])
  // The mound it stands on.
  shape(g, 0.78, [[-0.54, 0.34], [0.54, 0.34], [0.5, 0.385], [-0.5, 0.385]])
  for (const [x, half] of [[0, 0.36], [0, 0.2]] as const) {
    const y = half === 0.36 ? 0.435 : 0.495
    box(g, 0.55, x - half, y, half * 2, 0.022)
  }
  for (const [x, y] of [[-0.4, -0.38], [0.42, -0.36], [-0.2, -0.53]] as const) {
    shape(g, 0.7, Array.from({ length: 8 }, (_, i): Point => {
      const r = i % 2 ? 0.014 : 0.05
      return [x + Math.sin((i * TAU) / 8) * r, y - Math.cos((i * TAU) / 8) * r]
    }))
  }
}

/** Letters standing round the ring, tops outward above and inward below, so both read upright. */
function drawLegend(g: G, text: string, below: boolean, step: number) {
  const r = (RING_INNER + RING_OUTER) / 2
  g.fillStyle = '#fff'
  g.textAlign = 'center'
  g.textBaseline = 'alphabetic'
  // Canvas fonts are laid out in whole pixels, so letters are set large and scaled down.
  const size = 0.158
  g.font = `700 100px ${getComputedStyle(document.documentElement).getPropertyValue('--font-display') || 'Georgia, serif'}`
  const cap = g.measureText('H').actualBoundingBoxAscent
  ;[...text].forEach((letter, i) => {
    const along = (i - (text.length - 1) / 2) * step
    g.save()
    g.rotate(below ? -along : along)
    g.translate(0, below ? r : -r)
    g.scale(size / 100, size / 100)
    g.fillText(letter, 0, cap / 2)
    g.restore()
  })
}

function canvas(): G {
  const c = document.createElement('canvas')
  c.width = c.height = SIZE
  const g = c.getContext('2d', { willReadFrequently: true })!
  g.fillStyle = '#000'
  g.fillRect(0, 0, SIZE, SIZE)
  g.translate(SIZE / 2, SIZE / 2)
  g.scale(SIZE / 2, SIZE / 2)
  return g
}

function heights(g: G): Float32Array {
  const { data } = g.getImageData(0, 0, SIZE, SIZE)
  return Float32Array.from({ length: SIZE * SIZE }, (_, i) => data[i * 4]! / 255)
}

/** Two box passes each way: near enough a Gaussian. */
function blurred(source: Float32Array, radius: number): Float32Array {
  let from = source
  for (const step of [1, SIZE, 1, SIZE]) {
    const to = new Float32Array(from.length)
    const across = step === 1 ? SIZE : 1
    for (let line = 0; line < SIZE; line++) {
      const start = line * across
      const at = (i: number) => from[start + Math.min(SIZE - 1, Math.max(0, i)) * step]!
      let sum = 0
      for (let i = -radius; i <= radius; i++) sum += at(i)
      for (let i = 0; i < SIZE; i++) {
        to[start + i * step] = sum / (radius * 2 + 1)
        sum += at(i + radius + 1) - at(i - radius)
      }
    }
    from = to
  }
  return from
}

export interface Relief {
  readonly size: number
  /** Per texel: slope right, slope up (both around 128), enamel, and how raised it stands. */
  readonly texels: Uint8Array
}

function strike(heads: boolean): Relief {
  const g = canvas()
  ;(heads ? drawHelm : drawKeep)(g)
  const emblem = heights(g)
  const ring = canvas()
  drawLegend(ring, 'ARGENTUM', false, 0.262)
  drawLegend(ring, heads ? 'HEADS' : 'TAILS', true, 0.235)
  // Beads fill the ring between the two legends.
  for (const side of [-1, 1]) for (const i of [-1, 0, 1]) {
    const angle = (side * Math.PI) / 2 + i * 0.17 + side * 0.24
    dot(ring, 1, Math.sin(angle) * 0.7825, -Math.cos(angle) * 0.7825, i ? 0.018 : 0.03)
  }
  const letters = heights(ring)
  const raised = emblem.map((h, i) => Math.max(h, letters[i]! * 0.8))
  const [crisp, soft, wide] = [blurred(raised, 1), blurred(raised, 4), blurred(raised, 12)]
  const height = crisp.map((h, i) => h * 0.45 + soft[i]! * 0.75 + wide[i]! * 0.6)
  const texels = new Uint8Array(SIZE * SIZE * 4)
  for (let y = 0; y < SIZE; y++)
    for (let x = 0; x < SIZE; x++) {
      const i = y * SIZE + x
      const right = height[y * SIZE + Math.min(SIZE - 1, x + 1)]! - height[y * SIZE + Math.max(0, x - 1)]!
      const up = height[Math.max(0, y - 1) * SIZE + x]! - height[Math.min(SIZE - 1, y + 1) * SIZE + x]!
      const r = Math.hypot(x - SIZE / 2 + 0.5, y - SIZE / 2 + 0.5) / (SIZE / 2)
      const inRing = Math.min(1, Math.max(0, (r - RING_INNER) * 200)) * Math.min(1, Math.max(0, (RING_OUTER - r) * 200))
      texels[i * 4] = 128 - Math.max(-127, Math.min(127, right * 420))
      texels[i * 4 + 1] = 128 - Math.max(-127, Math.min(127, up * 420))
      texels[i * 4 + 2] = 255 * inRing * (1 - letters[i]!)
      // Against its surroundings: below them is a crevice, above them a worn highlight.
      texels[i * 4 + 3] = Math.max(0, Math.min(255, 128 + (crisp[i]! - wide[i]!) * 150))
    }
  return { size: SIZE, texels }
}

const struck = new Map<boolean, Relief>()
/** One side's relief. Striking it takes a few dozen milliseconds, so it is done once. */
export function reliefOf(heads: boolean): Relief {
  let relief = struck.get(heads)
  if (!relief) struck.set(heads, (relief = strike(heads)))
  return relief
}

/** The coin's outline from the middle of a face to its waist: radius, height, and the facing of each run. */
const H = HALF_THICKNESS
const PROFILE: readonly { from: Point; to: Point }[] = [
  { from: [0, H * 0.72], to: [0.89, H * 0.72] },
  { from: [0.89, H * 0.72], to: [0.915, H] },
  { from: [0.915, H], to: [0.972, H] },
  { from: [0.972, H], to: [1, H * 0.72] },
  { from: [1, H * 0.72], to: [1, -H * 0.72] },
]
const SEGMENTS = 128

/** Triangles of the blank coin: position 3, normal 3. */
export function buildCoin(): Float32Array {
  const out: number[] = []
  const quad = (a: Vec3, b: Vec3, c: Vec3, d: Vec3, na: Vec3, nb: Vec3) =>
    out.push(...a, ...na, ...b, ...nb, ...c, ...nb, ...a, ...na, ...c, ...nb, ...d, ...na)
  for (const side of [1, -1] as const)
    for (const { from, to } of PROFILE) {
      const wall = from[0] === to[0]
      if (wall && side === -1) continue
      const length = Math.hypot(to[0] - from[0], to[1] - from[1])
      const outward = (from[1] - to[1]) / length
      const upward = ((to[0] - from[0]) / length) * side
      for (let i = 0; i < SEGMENTS; i++) {
        const [a, b] = [(i / SEGMENTS) * TAU, ((i + 1) / SEGMENTS) * TAU]
        const at = ([r, y]: Point, angle: number): Vec3 => [Math.cos(angle) * r, y * side, Math.sin(angle) * r]
        const facing = (angle: number): Vec3 => [Math.cos(angle) * outward, upward, Math.sin(angle) * outward]
        if (side === 1) quad(at(from, a), at(from, b), at(to, b), at(to, a), facing(a), facing(b))
        else quad(at(from, b), at(from, a), at(to, a), at(to, b), facing(b), facing(a))
      }
    }
  return new Float32Array(out)
}
