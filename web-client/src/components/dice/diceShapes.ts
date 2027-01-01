import {
  add, cross, dot, length, mix, normalize, perpendicular, qBetween, qAxisAngle, qMul, qRotate, scale, sub,
  type Quat, type Vec3,
} from './diceMath'

interface Face {
  /** Corner indices, counter-clockwise seen from outside. */
  readonly corners: readonly number[]
  readonly normal: Vec3
}

/** One way the die can come to rest: what points up, and which way is "away from the reader". */
interface Resting {
  readonly top: Vec3
  readonly away: Vec3
  readonly label: number
}

export interface DieShape {
  readonly faces: readonly Face[]
  /** Corners of the sharp solid, circumradius about 1. */
  readonly corners: readonly Vec3[]
  /** Corners of the inner solid: the die is this, swollen by [ROUNDING]. */
  readonly core: readonly Vec3[]
  readonly restings: readonly Resting[]
  /** Every rotation that leaves the solid looking the same, ignoring its numbers. */
  readonly symmetries: readonly Quat[]
  /** The d4 is read off its top corner, so its numbers sit in the corners of each face. */
  readonly readsCorner: boolean
  /** Height of a numeral, in die radii. */
  readonly numeralSize: number
}

/** Radius of the rounded edges, in die radii. */
export const ROUNDING = 0.085

type Solid = 4 | 6 | 8 | 10 | 12 | 20
const PHI = (1 + Math.sqrt(5)) / 2
const SIGNS = [-1, 1] as const

function solidCorners(solid: Solid): Vec3[] {
  const cyclic = (a: number, b: number): Vec3[] =>
    SIGNS.flatMap((s) => SIGNS.flatMap((t): Vec3[] => [[0, a * s, b * t], [a * s, b * t, 0], [b * t, 0, a * s]]))
  const cube = SIGNS.flatMap((x) => SIGNS.flatMap((y) => SIGNS.map((z): Vec3 => [x, y, z])))
  switch (solid) {
    case 4: return [[1, 1, 1], [1, -1, -1], [-1, 1, -1], [-1, -1, 1]]
    case 6: return cube
    case 8: return SIGNS.flatMap((s): Vec3[] => [[s, 0, 0], [0, s, 0], [0, 0, s]])
    case 10: {
      // A pentagonal trapezohedron: its kites are only flat at this ratio of belt to pole height.
      const c = Math.cos(Math.PI / 5)
      const pole = 1.02
      const belt = (pole * (1 - c)) / (1 + c)
      const ring = Array.from({ length: 10 }, (_, i): Vec3 => [
        Math.cos((i * Math.PI) / 5), i % 2 ? -belt : belt, Math.sin((i * Math.PI) / 5),
      ])
      return [...ring, [0, pole, 0], [0, -pole, 0]]
    }
    case 12: return [...cube, ...cyclic(1 / PHI, PHI)]
    case 20: return cyclic(1, PHI)
  }
}

function findFaces(corners: readonly Vec3[]): Face[] {
  const faces: Face[] = []
  for (let a = 0; a < corners.length; a++)
    for (let b = a + 1; b < corners.length; b++)
      for (let c = b + 1; c < corners.length; c++) {
        let n = normalize(cross(sub(corners[b]!, corners[a]!), sub(corners[c]!, corners[a]!)))
        if (dot(n, corners[a]!) < 0) n = scale(n, -1)
        const d = dot(n, corners[a]!)
        if (d < 1e-6 || corners.some((v) => dot(n, v) > d + 1e-6)) continue
        if (faces.some((f) => dot(f.normal, n) > 1 - 1e-6)) continue
        const on = corners.flatMap((v, i) => (dot(n, v) > d - 1e-6 ? [i] : []))
        const mid = scale(on.reduce<Vec3>((s, i) => add(s, corners[i]!), [0, 0, 0]), 1 / on.length)
        const x = normalize(sub(corners[on[0]!]!, mid))
        const y = cross(n, x)
        const angle = (i: number) => Math.atan2(dot(sub(corners[i]!, mid), y), dot(sub(corners[i]!, mid), x))
        faces.push({ normal: n, corners: on.sort((i, j) => angle(i) - angle(j)) })
      }
  return faces
}

export function faceCentre(points: readonly Vec3[], face: Face): Vec3 {
  return scale(face.corners.reduce<Vec3>((s, i) => add(s, points[i]!), [0, 0, 0]), 1 / face.corners.length)
}

/** Numbers 1..n with opposite faces adding up to n + 1, as on a real die. */
function numberFaces(faces: readonly Face[]): number[] {
  const n = faces.length
  const labels = new Array<number>(n).fill(0)
  let pair = 0
  for (let i = 0; i < n; i++) {
    if (labels[i]) continue
    const opposite = faces.findIndex((f) => dot(f.normal, faces[i]!.normal) < -1 + 1e-6)
    // Alternate high and low so neighbours differ.
    const low = ((pair * 3) % (n / 2)) + 1
    const distinct = (n / 2) % 3 === 0 ? pair + 1 : low
    const label = pair % 2 ? n + 1 - distinct : distinct
    labels[i] = label
    labels[opposite] = n + 1 - label
    pair++
  }
  return labels
}

function findSymmetries(corners: readonly Vec3[], restings: readonly Resting[], fold: number): Quat[] {
  const from = restings[0]!
  const found: Quat[] = []
  for (const to of restings) {
    const tip = qBetween(from.top, to.top)
    const carried = qRotate(tip, from.away)
    const turn = Math.atan2(dot(cross(carried, to.away), to.top), dot(carried, to.away))
    for (let k = 0; k < fold; k++) {
      const q = qMul(qAxisAngle(to.top, turn + (k * 2 * Math.PI) / fold), tip)
      const fits = corners.every((v) => {
        const r = qRotate(q, v)
        return corners.some((w) => length(sub(r, w)) < 1e-4)
      })
      if (fits) found.push(q)
    }
  }
  return found
}

function buildShape(solid: Solid): DieShape {
  const raw = solidCorners(solid)
  const radius = Math.max(...raw.map(length))
  // Same circumradius makes a d4 look small and a d20 bulky, so even them out by eye.
  const size = { 4: 1.18, 6: 1.06, 8: 1.06, 10: 1.06, 12: 0.98, 20: 1 }[solid]
  const corners = raw.map((v) => scale(v, size / radius))
  const faces = findFaces(corners)
  const inradius = dot(faces[0]!.normal, corners[faces[0]!.corners[0]!]!)
  const core = corners.map((v) => scale(v, 1 - ROUNDING / inradius))
  const readsCorner = solid === 4
  const labels = readsCorner ? [] : numberFaces(faces)
  const restings: Resting[] = readsCorner
    ? corners.map((v, i) => {
        const top = normalize(v)
        const towardReader = faces.find((f) => f.corners.includes(i))!.normal
        return { top, away: scale(perpendicular(towardReader, top), -1), label: i + 1 }
      })
    : faces.map((face, i) => ({ top: face.normal, away: numeralUp(solid, corners, face), label: labels[i]! }))
  return {
    faces, corners, core, restings, readsCorner,
    symmetries: findSymmetries(corners, restings, readsCorner ? 3 : faces[0]!.corners.length),
    numeralSize: { 4: 0.5, 6: 0.86, 8: 0.66, 10: 0.56, 12: 0.58, 20: 0.42 }[solid],
  }
}

function numeralUp(solid: Solid, corners: readonly Vec3[], face: Face): Vec3 {
  const centre = faceCentre(corners, face)
  if (solid === 6) return normalize(sub(mix(corners[face.corners[0]!]!, corners[face.corners[1]!]!, 0.5), centre))
  // A kite reads towards its pole; the regular faces read towards any corner.
  const tip = solid === 10 ? face.corners.find((i) => i >= 10)! : face.corners[0]!
  return normalize(sub(corners[tip]!, centre))
}

const shapes = new Map<Solid, DieShape>()

/** The solid a die with this many sides is drawn as; sizes nobody makes borrow the nearest one that fits. */
export function shapeFor(sides: number): DieShape {
  const solids: readonly Solid[] = [4, 6, 8, 10, 12, 20]
  // A d2 or d3 is a d6 with its numbers repeated, as people roll them at a table.
  const solid: Solid = sides < 4 ? 6 : solids.find((s) => s >= sides) ?? 20
  let shape = shapes.get(solid)
  if (!shape) shapes.set(solid, (shape = buildShape(solid)))
  return shape
}

/** What is engraved at each of the shape's label slots (slot 1 first), always including `natural`. */
export function engravings(sides: number, natural: number): number[] {
  const slots = shapeFor(sides).restings.length
  if (sides <= slots) return Array.from({ length: slots }, (_, i) => (i % sides) + 1)
  const values = Array.from({ length: slots }, (_, i) => Math.round(((i + 1) * sides) / slots))
  if (!values.includes(natural)) values[(natural * 7) % slots] = natural
  return values
}

/** The label slot (from 1) that carries `natural`. */
export function labelOf(sides: number, natural: number): number {
  return engravings(sides, natural).indexOf(natural) + 1
}

export interface DieMesh {
  /** position 3, normal 3, tangent (numeral right) 3, uv 2, slot 1 */
  readonly vertices: Float32Array
  readonly count: number
}
export const FLOATS_PER_VERTEX = 12

/** Triangles of the rounded solid: flat faces carrying numerals, rolled edges, and ball corners. */
export function buildMesh(shape: DieShape): DieMesh {
  const out: number[] = []
  const NO_LABEL = -1
  const push = (p: Vec3, n: Vec3, t: Vec3, u: number, v: number, slot: number) =>
    out.push(...p, ...n, ...t, u, v, slot)
  const plain = (at: Vec3, n: Vec3) => push(add(at, scale(n, ROUNDING)), n, [0, 0, 0], -1, -1, NO_LABEL)

  shape.faces.forEach((face, faceIndex) => {
    const n = face.normal
    const points = face.corners.map((i) => add(shape.core[i]!, scale(n, ROUNDING)))
    const centre = scale(points.reduce(add), 1 / points.length)
    const region = (polygon: readonly Vec3[], at: Vec3, up: Vec3, slot: number) => {
      const right = cross(up, n)
      const vertex = (p: Vec3) => {
        const d = scale(sub(p, at), 1 / shape.numeralSize)
        push(p, n, right, 0.5 + dot(d, right), 0.5 + dot(d, up), slot)
      }
      for (let i = 1; i + 1 < polygon.length; i++) [polygon[0]!, polygon[i]!, polygon[i + 1]!].forEach(vertex)
    }
    if (!shape.readsCorner) {
      const { away, label } = shape.restings[faceIndex]!
      region(points, centre, away, label - 1)
      return
    }
    points.forEach((p, i) => {
      const before = mix(points[(i + points.length - 1) % points.length]!, p, 0.5)
      const after = mix(p, points[(i + 1) % points.length]!, 0.5)
      region([centre, before, p, after], mix(centre, p, 0.47), normalize(sub(p, centre)), face.corners[i]!)
    })
  })

  const STEPS = 5
  shape.faces.forEach((face, f) => {
    face.corners.forEach((a, i) => {
      const b = face.corners[(i + 1) % face.corners.length]!
      const other = shape.faces.findIndex((g, j) => j !== f && g.corners.includes(a) && g.corners.includes(b))
      if (other < f) return
      const n0 = face.normal
      const n1 = shape.faces[other]!.normal
      for (let s = 0; s < STEPS; s++) {
        const from = normalize(mix(n0, n1, s / STEPS))
        const to = normalize(mix(n0, n1, (s + 1) / STEPS))
        const [p, q] = [shape.core[a]!, shape.core[b]!]
        plain(p, from); plain(p, to); plain(q, from)
        plain(q, from); plain(p, to); plain(q, to)
      }
    })
  })

  shape.core.forEach((corner, c) => {
    const axis = normalize(corner)
    const x = perpendicular(Math.abs(axis[0]) < 0.9 ? [1, 0, 0] : [0, 1, 0], axis)
    const y = cross(axis, x)
    const around = shape.faces
      .filter((f) => f.corners.includes(c))
      .map((f) => f.normal)
      .sort((m, n) => Math.atan2(dot(m, y), dot(m, x)) - Math.atan2(dot(n, y), dot(n, x)))
    around.forEach((n0, i) => {
      const n1 = around[(i + 1) % around.length]!
      const at = (u: number, v: number) =>
        normalize(add(add(scale(axis, STEPS - u - v), scale(n0, u)), scale(n1, v)))
      for (let u = 0; u < STEPS; u++)
        for (let v = 0; u + v < STEPS; v++) {
          plain(corner, at(u, v)); plain(corner, at(u + 1, v)); plain(corner, at(u, v + 1))
          if (u + v + 1 < STEPS) {
            plain(corner, at(u + 1, v)); plain(corner, at(u + 1, v + 1)); plain(corner, at(u, v + 1))
          }
        }
    })
  })
  return { vertices: new Float32Array(out), count: out.length / FLOATS_PER_VERTEX }
}
