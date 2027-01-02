import { qAxisAngle, qMul, smoothstep, type Quat, type Vec3 } from '../dice/diceMath'
import type { Pose } from '../dice/diceThrow'

/** Half the coin's thickness, in radii. */
export const HALF_THICKNESS = 0.085

const GRAVITY = 46
/** Seconds in the air, in the one bounce, and rattling round on its rim. */
const FLIGHT = 1.02
const BOUNCE = 0.34
const RATTLE = 0.62
/** The side is plain to see this long before the coin is quite still. */
const READS_EARLY = 0.24
const UP: Vec3 = [0, 1, 0]

/** Which way up the coin is modelled: heads on +y, and tails on -y, upright once turned over sideways-on. */
const HEADS_UP: Quat = [0, 0, 0, 1]
const TAILS_UP: Quat = qAxisAngle([1, 0, 0], Math.PI)

export interface CoinThrow {
  /** Seconds until the coin lies still. */
  readonly duration: number
  /** Seconds until a player can tell which side it is. */
  readonly reads: number
  /** Where it is, relative to where it comes to rest. */
  poseAt(seconds: number): Pose
}

/** How high the middle of a coin sits when it touches the table tilted by `angle`. */
export const contactHeight = (angle: number): number =>
  Math.abs(Math.sin(angle)) + Math.abs(Math.cos(angle)) * HALF_THICKNESS

/**
 * A thumb-flicked coin: up towards the viewer, end over end, one bounce, then a rattle round its
 * rim. Worked back from the side the server flipped, so it lands on it without a correction.
 */
export function flipCoin(heads: boolean, fromFar: boolean, random: () => number = Math.random): CoinThrow {
  const spread = (size: number) => (random() - 0.5) * 2 * size
  // Thrown away from a player sitting at +z, so it tumbles towards -z; from across the table, the reverse.
  const way = fromFar ? 1 : -1
  const lean = spread(0.4)
  const axis: Vec3 = [Math.cos(lean), 0, Math.sin(lean)]
  const face = heads ? HEADS_UP : TAILS_UP
  const twist = spread(0.7)
  const aside = spread(0.9)
  const halfTurns = 8 + Math.floor(random() * 3)
  const circling = random() < 0.5 ? 1 : -1

  // Turning still to come at each touch: it leaves the hand flat, and both touches are on the rim.
  const atRelease = -Math.PI * halfTurns
  const atLanding = -Math.PI - 0.6 - random() * 0.12
  const atRattle = -0.36 - random() * 0.08
  const bounceEnd = FLIGHT + BOUNCE
  const duration = bounceEnd + RATTLE

  const arc = (from: number, to: number, t: number, total: number) =>
    from + (to - from) * (t / total) + (GRAVITY / 2) * t * (total - t)

  return {
    duration,
    reads: duration - READS_EARLY,
    poseAt(seconds) {
      const t = Math.min(duration, Math.max(0, seconds))
      const settle = smoothstep(FLIGHT, duration, t)
      const facing = qMul(qAxisAngle(UP, twist * (1 - settle)), face)
      if (t < bounceEnd) {
        const flying = t < FLIGHT
        const u = flying ? t / FLIGHT : (t - FLIGHT) / BOUNCE
        const angle = flying
          ? atRelease + (atLanding - atRelease) * u
          : atLanding + (atRattle - atLanding) * u
        const height = flying
          ? arc(0.4, contactHeight(atLanding), t, FLIGHT)
          : arc(contactHeight(atLanding), contactHeight(atRattle), t - FLIGHT, BOUNCE)
        const along = flying ? 4.4 + (0.75 - 4.4) * u : 0.75 + (0.1 - 0.75) * u
        return {
          rotation: qMul(qAxisAngle(axis, way * angle), facing),
          position: [aside * (along / 4.4), Math.max(height, contactHeight(angle)), -way * along],
        }
      }
      // Like any dropped coin, it circles faster the flatter it lies.
      const u = (t - bounceEnd) / RATTLE
      const tilt = atRattle * (1 - u) ** 1.15
      const round = lean + circling * Math.PI * 5 * u ** 1.5
      const left = 0.1 * (1 - smoothstep(0, 1, u))
      return {
        rotation: qMul(qAxisAngle([Math.cos(round), 0, Math.sin(round)], way * tilt), facing),
        position: [aside * (left / 4.4), contactHeight(tilt), -way * left],
      }
    },
  }
}
