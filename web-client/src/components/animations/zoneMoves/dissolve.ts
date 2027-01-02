/**
 * A card dissolving along a glowing edge, as CSS masks.
 *
 * A noise field is thresholded into a strip of frames once, on first use; playing it back is only a
 * stepped `mask-position`, so a board wipe costs the compositor and nothing else. No canvas is drawn
 * per frame and the card stays ordinary DOM — counters, power/toughness and all.
 */
const FRAMES = 24
const W = 80
const H = 112

export type DissolveShape =
  /** Eats upward from the bottom edge. */
  | 'rise'
  /** Opens outward from the middle. */
  | 'burst'

interface Strips { readonly body: string; readonly edge: string }
const strips = new Map<DissolveShape, Strips | null>()

/** Deterministic value noise, so every dissolve of a shape is the same well-behaved pattern. */
function noiseField(): Float32Array {
  const hash = (x: number, y: number) => {
    const n = Math.sin(x * 127.1 + y * 311.7) * 43758.5453
    return n - Math.floor(n)
  }
  const smooth = (t: number) => t * t * (3 - 2 * t)
  const at = (x: number, y: number) => {
    const xi = Math.floor(x), yi = Math.floor(y), fx = smooth(x - xi), fy = smooth(y - yi)
    const top = hash(xi, yi) * (1 - fx) + hash(xi + 1, yi) * fx
    const bottom = hash(xi, yi + 1) * (1 - fx) + hash(xi + 1, yi + 1) * fx
    return top * (1 - fy) + bottom * fy
  }
  const out = new Float32Array(W * H)
  for (let y = 0; y < H; y++) {
    for (let x = 0; x < W; x++) {
      out[y * W + x] = at(x / 16, y / 16) * 0.55 + at(x / 7 + 40, y / 7) * 0.3 + at(x / 3 + 90, y / 3) * 0.15
    }
  }
  return out
}

/** When each pixel goes, 0 first to 1 last: mostly the shape, roughened by the noise. */
function order(shape: DissolveShape): Float32Array {
  const noise = noiseField()
  const raw = noise.map((n, i) => {
    const x = (i % W) / (W - 1), y = Math.floor(i / W) / (H - 1)
    const sweep = shape === 'rise' ? 1 - y : Math.hypot((x - 0.5) * 1.1, (y - 0.5) * 1.3) / 0.85
    return sweep * 0.55 + n * 0.6
  })
  let lo = Infinity, hi = -Infinity
  for (const v of raw) { lo = Math.min(lo, v); hi = Math.max(hi, v) }
  return raw.map((v) => (v - lo) / (hi - lo))
}

const ramp = (edge0: number, edge1: number, v: number) => {
  const t = Math.min(1, Math.max(0, (v - edge0) / (edge1 - edge0)))
  return t * t * (3 - 2 * t)
}

function paint(field: Float32Array, alpha: (ahead: number) => number): string | null {
  const canvas = document.createElement('canvas')
  canvas.width = W * FRAMES
  canvas.height = H
  const ctx = canvas.getContext('2d')
  if (!ctx) return null
  const image = ctx.createImageData(canvas.width, H)
  for (let f = 0; f < FRAMES; f++) {
    // Run a little past both ends so the first frame is whole and the last one empty.
    const front = -0.08 + (f / (FRAMES - 1)) * 1.24
    for (let y = 0; y < H; y++) {
      for (let x = 0; x < W; x++) {
        const i = (y * canvas.width + f * W + x) * 4
        image.data[i] = image.data[i + 1] = image.data[i + 2] = 255
        image.data[i + 3] = Math.round(alpha(field[y * W + x]! - front) * 255)
      }
    }
  }
  ctx.putImageData(image, 0, 0)
  return `url(${canvas.toDataURL()})`
}

function stripsFor(shape: DissolveShape): Strips | null {
  const known = strips.get(shape)
  if (known !== undefined) return known
  const field = order(shape)
  const body = paint(field, (ahead) => ramp(0, 0.045, ahead))
  // Brightest at the front, gone a little way into what is still there.
  const edge = paint(field, (ahead) => (ahead < 0 ? ramp(-0.05, 0, ahead) : 1 - ramp(0, 0.13, ahead)))
  const made = body && edge ? { body, edge } : null
  strips.set(shape, made)
  return made
}

/** Paint the strips ahead of time, so the first card to die doesn't pay for them. */
export function prepareDissolves(): void {
  stripsFor('rise')
  stripsFor('burst')
}

function masked(el: HTMLElement, strip: string, timing: KeyframeAnimationOptions) {
  Object.assign(el.style, { maskImage: strip, maskSize: `${FRAMES * 100}% 100%`, maskRepeat: 'no-repeat' })
  el.animate([{ maskPosition: '0% 0' }, { maskPosition: '100% 0' }], { ...timing, easing: `steps(${FRAMES - 1}, end)`, fill: 'both' })
}

/** Dissolve everything in `box`, its edge glowing in `color` at `strength` (0–1). */
export function dissolve(
  box: HTMLElement,
  { shape, color, strength, duration, delay = 0 }: { shape: DissolveShape; color: string; strength: number; duration: number; delay?: number },
): void {
  const strip = stripsFor(shape)
  const timing = { duration, delay }
  const body = box.firstElementChild
  if (!strip || !(body instanceof HTMLElement)) {
    box.animate([{ opacity: 1 }, { opacity: 0 }], { ...timing, fill: 'both' })
    return
  }
  const holder = document.createElement('div')
  Object.assign(holder.style, { position: 'absolute', inset: '0', overflow: 'hidden', borderRadius: '5px' })
  holder.append(body)
  box.append(holder)
  masked(holder, strip.body, timing)
  for (const [blur, opacity] of [[7, strength * 0.9], [0.4, strength]] as const) {
    // The blur sits outside the mask: blurring the masked layer itself would only blur its fill.
    const bloom = document.createElement('div')
    Object.assign(bloom.style, { position: 'absolute', inset: '0', filter: `blur(${blur}px)`, opacity: String(opacity), mixBlendMode: 'plus-lighter' })
    const light = document.createElement('div')
    Object.assign(light.style, { position: 'absolute', inset: '0', borderRadius: '5px', background: color })
    masked(light, strip.edge, timing)
    bloom.append(light)
    box.append(bloom)
  }
}
