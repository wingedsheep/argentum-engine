import { describe, expect, it } from 'vitest'
import { loopOrder, pickTimings, planSweep, SETTLE_MS } from './plan'

const row = (n: number) => Array.from({ length: n }, (_, i) => ({ x: i * 100, y: i % 2 ? 0 : 300 }))

describe('planSweep', () => {
  it('always ends on the chosen target, in time, without stopping twice in a row on one', () => {
    for (let n = 2; n <= 30; n++) {
      for (let chosen = 0; chosen < n; chosen++) {
        for (const roll of [0, 0.5, 0.999]) {
          const stops = planSweep(row(n), chosen, 1900, () => roll)
          expect(stops[stops.length - 1]!.index).toBe(chosen)
          expect(stops[stops.length - 1]!.at).toBeCloseTo(1900 - SETTLE_MS)
          stops.slice(1).forEach((stop, i) => expect(stop.index).not.toBe(stops[i]!.index))
        }
      }
    }
  })

  it('slows down with every hop', () => {
    const stops = planSweep(row(6), 2, 1900, () => 0)
    const gaps = stops.slice(1).map((s, i) => s.at - stops[i]!.at)
    gaps.slice(1).forEach((gap, i) => expect(gap).toBeGreaterThan(gaps[i]!))
  })

  it('goes straight to the target without a sweep', () => {
    expect(planSweep(row(4), 3, 0)).toEqual([{ index: 3, at: 0 }])
  })
})

it('loops around the board instead of zigzagging across it', () => {
  // Two rows of two: top-left, top-right, bottom-left, bottom-right.
  const order = loopOrder([{ x: 0, y: 0 }, { x: 100, y: 0 }, { x: 0, y: 100 }, { x: 100, y: 100 }])
  expect(order).toEqual([0, 1, 3, 2])
})

it('keeps many picks in one update from taking over the game', () => {
  const end = (count: number) => pickTimings(count, false)[count - 1]!.end
  expect(end(1)).toBeLessThan(3000)
  expect(end(8)).toBeLessThan(8000)
  expect(pickTimings(1, true)[0]!.end).toBeLessThan(1000)
})
