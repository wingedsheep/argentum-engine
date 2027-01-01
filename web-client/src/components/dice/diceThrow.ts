import {
  add, qAxisAngle, qBetween, qLerp, qMul, qNormalize, qRotate, scale, smoothstep,
  IDENTITY, type Quat, type Vec3,
} from './diceMath'
import { ROUNDING, type DieShape } from './diceShapes'

export interface Pose {
  readonly position: Vec3
  readonly rotation: Quat
}

export interface DieThrow {
  /** Seconds from release until the die lies still. */
  readonly duration: number
  /** Where it is, relative to where it comes to rest. */
  poseAt(seconds: number): Pose
  /** Just the position, cheaply. */
  positionAt(seconds: number): Vec3
}

const STEP = 1 / 240
const MAX_STEPS = 2.4 / STEP
const GRAVITY = 34
const BOUNCE = 0.42
const FRICTION = 0.32
/** Inertia of a solid ball of the die's size; close enough for every one of these solids. */
const INERTIA = 0.36
const UP: Vec3 = [0, 1, 0]
const CANDIDATES = 24
/** Good enough to stop looking. */
const PLEASING = 0.6
/** Distance between the middles of two dice that don't touch. */
const CLEARANCE = 1.9
/** No corner is further than this from the middle. */
const REACH = 1.4

interface Simulated {
  readonly poses: readonly Pose[]
  readonly settled: boolean
}

/** A toss under gravity on a flat table. Plain numbers throughout: it runs thousands of steps per roll. */
function simulate(shape: DieShape, random: () => number): Simulated {
  const spread = (size: number) => (random() - 0.5) * 2 * size
  // Released towards -z: away from a player sitting at +z.
  let px = 0, py = 2.4 + random(), pz = 0
  let vx = spread(1.2), vy = -1 - random() * 3, vz = -8.5 - random() * 2.5
  let [qx, qy, qz, qw] = qNormalize([spread(1), spread(1), spread(1), spread(1)])
  let wx = -11 - random() * 7, wy = spread(5), wz = spread(8)
  const corners = shape.core
  const arms = new Float64Array(corners.length * 3)
  const poses: Pose[] = [{ position: [px, py, pz], rotation: [qx, qy, qz, qw] }]
  let quiet = 0

  for (let i = 0; i < MAX_STEPS; i++) {
    vy -= GRAVITY * STEP
    px += vx * STEP
    py += vy * STEP
    pz += vz * STEP
    // q += (spin * q) dt / 2
    const h = STEP / 2
    const nx = qx + h * (wx * qw + wy * qz - wz * qy)
    const ny = qy + h * (wy * qw + wz * qx - wx * qz)
    const nz = qz + h * (wz * qw + wx * qy - wy * qx)
    const nw = qw - h * (wx * qx + wy * qy + wz * qz)
    const size = Math.sqrt(nx * nx + ny * ny + nz * nz + nw * nw)
    qx = nx / size; qy = ny / size; qz = nz / size; qw = nw / size

    let touching = 0
    let depth = 0
    if (py < REACH) {
      for (const [x, y, z] of corners) {
        const tx = 2 * (qy * z - qz * y), ty = 2 * (qz * x - qx * z), tz = 2 * (qx * y - qy * x)
        const ay = y + qw * ty + qz * tx - qx * tz - ROUNDING
        if (py + ay >= 0.004) continue
        depth = Math.max(depth, -(py + ay))
        arms[touching++] = x + qw * tx + qy * tz - qz * ty
        arms[touching++] = ay
        arms[touching++] = z + qw * tz + qx * ty - qy * tx
      }
    }
    if (depth > 0) {
      for (let pass = 0; pass < 4; pass++)
        for (let k = 0; k < touching; k += 3) {
          const ax = arms[k]!, ay = arms[k + 1]!, az = arms[k + 2]!
          const down = vy + wz * ax - wx * az
          if (down >= 0) continue
          const bounce = pass === 0 && down < -1.2 ? BOUNCE : 0
          const normal = (-down * (1 + bounce)) / (1 + (ax * ax + az * az) / INERTIA)
          vy += normal
          wx -= (az * normal) / INERTIA
          wz += (ax * normal) / INERTIA
          // Friction, against the way the touching corner slides.
          const sx = vx + wy * az - wz * ay
          const sz = vz + wx * ay - wy * ax
          const speed = Math.sqrt(sx * sx + sz * sz)
          if (speed < 1e-5) continue
          const dx = -sx / speed, dz = -sz / speed
          const lx = ay * dz, ly = az * dx - ax * dz, lz = -ay * dx
          const grip = Math.min(FRICTION * normal, speed / (1 + (lx * lx + ly * ly + lz * lz) / INERTIA))
          vx += dx * grip
          vz += dz * grip
          wx += (lx * grip) / INERTIA
          wy += (ly * grip) / INERTIA
          wz += (lz * grip) / INERTIA
        }
      py += depth
      const spinLoss = 1 - 1.6 * STEP
      const slideLoss = 1 - 1.1 * STEP
      wx *= spinLoss; wy *= spinLoss; wz *= spinLoss
      vx *= slideLoss; vz *= slideLoss
    }
    poses.push({ position: [px, py, pz], rotation: [qx, qy, qz, qw] })
    const still = depth > 0 && vx * vx + vy * vy + vz * vz < 0.12 && wx * wx + wy * wy + wz * wz < 0.2
    quiet = still ? quiet + 1 : 0
    if (quiet > 10) return { poses, settled: true }
  }
  return { poses, settled: false }
}

/** The outcome of a toss that lands showing `slot`, its numeral upright for a reader at +z. */
interface Landing {
  readonly symmetry: Quat
  readonly level: Quat
  readonly yaw: Quat
  readonly lean: number
  readonly turn: number
}

/**
 * Number the die after the fact: whatever the toss left on top, pick the symmetry of the solid
 * that puts `slot` there. The solid looks the same, so nothing about the tumble gives it away.
 */
function land(shape: DieShape, final: Quat, slot: number): Landing {
  const wanted = shape.restings.find((r) => r.label === slot)!
  const tops = shape.restings.map((r) => qRotate(final, r.top))
  const top = tops.reduce((a, b) => (b[1] > a[1] ? b : a))
  const level = qBetween(top, UP)
  const flat = qMul(level, final)
  let best: { symmetry: Quat; turn: number } | null = null
  for (const symmetry of shape.symmetries) {
    const q = qMul(flat, symmetry)
    if (qRotate(q, wanted.top)[1] < 0.999) continue
    const away = qRotate(q, wanted.away)
    // The turn about y that takes `away` to -z.
    const turn = Math.atan2(away[0], -away[2])
    if (!best || Math.abs(turn) < Math.abs(best.turn)) best = { symmetry, turn }
  }
  const { symmetry, turn } = best ?? { symmetry: IDENTITY, turn: 0 }
  return { symmetry, turn, level, yaw: qAxisAngle(UP, turn), lean: Math.acos(Math.min(1, top[1])) }
}

/** One die to throw: which number it must show, from which side, when, and where it ends up. */
export interface ThrowPlan {
  readonly shape: DieShape
  readonly slot: number
  readonly fromFar: boolean
  readonly start: number
  readonly x: number
  readonly z: number
}

/** Throw several dice so that each lands on its number and none passes through another. */
export function throwDice(plans: readonly ThrowPlan[], random: () => number = Math.random): DieThrow[] {
  const thrown: DieThrow[] = []
  for (const plan of plans) {
    let best: { thrown: DieThrow; score: number } | null = null
    for (let i = 0; i < CANDIDATES && !(best && best.score < PLEASING); i++) {
      const candidate = toss(plan, random)
      let score = candidate.score
      thrown.forEach((other, j) => { score += overlap(candidate.thrown, plan, other, plans[j]!) * 6 })
      if (!best || score < best.score) best = { thrown: candidate.thrown, score }
    }
    thrown.push(best!.thrown)
  }
  return thrown
}

/** How deep two dice get into each other, in radii; dice that come to rest side by side never count. */
function overlap(a: DieThrow, planA: ThrowPlan, b: DieThrow, planB: ThrowPlan): number {
  const resting = Math.hypot(planA.x - planB.x, planA.z - planB.z)
  const room = Math.min(CLEARANCE, resting)
  let deepest = 0
  const end = Math.max(planA.start + a.duration, planB.start + b.duration)
  for (let t = Math.max(planA.start, planB.start); t < end; t += 1 / 30) {
    const p = a.positionAt(t - planA.start)
    const q = b.positionAt(t - planB.start)
    const gap = Math.hypot(p[0] + planA.x - q[0] - planB.x, p[1] - q[1], p[2] + planA.z - q[2] - planB.z)
    deepest = Math.max(deepest, room - gap)
  }
  return deepest
}

/** One simulated toss, numbered to suit, and how far it is from a good-looking one (0 is ideal). */
function toss({ shape, slot, fromFar }: ThrowPlan, random: () => number): { thrown: DieThrow; score: number } {
  const simulated = simulate(shape, random)
  const settled = simulated.settled
  // A die thrown from across the table: the same toss, seen from the other side.
  const half = qAxisAngle(UP, Math.PI)
  const poses = fromFar
    ? simulated.poses.map((p) => ({ position: qRotate(half, p.position), rotation: qMul(half, p.rotation) }))
    : simulated.poses
  const landing = land(shape, poses.at(-1)!.rotation, slot)
  const last = poses.at(-1)!
  const duration = (poses.length - 1) * STEP
  const restingHeight = (rotation: Quat) =>
    ROUNDING - Math.min(...shape.core.map((v) => qRotate(rotation, v)[1]))
  const finalRotation = qNormalize(qMul(qMul(landing.yaw, qMul(landing.level, last.rotation)), landing.symmetry))
  const finalPose: Pose = { position: [0, restingHeight(finalRotation), 0], rotation: finalRotation }

  // The turn swings the whole throw round: a little is variety, more would come in from the side.
  const turn = Math.abs(landing.turn)
  const score = (settled ? 0 : 10) + landing.lean * 12 + turn + (turn > 0.9 ? 5 : 0) +
    Math.max(0, duration - 1.35) * 2 + Math.max(0, 0.95 - duration) * 2

  const indexAt = (seconds: number) => Math.min(poses.length - 1, Math.max(0, seconds) / STEP)
  const thrown: DieThrow = {
    duration,
    positionAt(seconds) {
      const p = poses[Math.round(indexAt(seconds))]!.position
      const flat = qRotate(landing.yaw, [p[0] - last.position[0], 0, p[2] - last.position[2]])
      return [flat[0], p[1], flat[2]]
    },
    poseAt(seconds) {
      if (seconds >= duration) return finalPose
      const at = indexAt(seconds)
      const a = poses[Math.floor(at)]!
      const b = poses[Math.min(poses.length - 1, Math.floor(at) + 1)]!
      const t = at - Math.floor(at)
      // The last hint of lean goes as the die rocks to a stop.
      const settle = smoothstep(duration - 0.22, duration, seconds)
      const level = qLerp(IDENTITY, landing.level, settle)
      const rotation = qNormalize(qMul(qMul(landing.yaw, qMul(level, qLerp(a.rotation, b.rotation, t))), landing.symmetry))
      const p = add(scale(a.position, 1 - t), scale(b.position, t))
      const flat = qRotate(landing.yaw, [p[0] - last.position[0], 0, p[2] - last.position[2]])
      return { position: [flat[0], p[1] + (finalPose.position[1] - last.position[1]) * settle, flat[2]], rotation }
    },
  }
  return { thrown, score }
}
