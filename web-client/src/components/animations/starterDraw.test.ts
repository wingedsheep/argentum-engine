import { expect, it } from 'vitest'
import { hopsToStarter } from './starterDraw'

it.each([[0, 2], [1, 2], [3, 4], [2, 6]])('runs round the table and stops at seat %i of %i', (starter, seats) => {
  const hops = hopsToStarter(starter, seats)
  expect(hops[hops.length - 1]!.seat).toBe(starter)
  expect(new Set(hops.map((h) => h.seat)).size).toBe(seats)
  expect(hops.every((h, i) => i === 0 || h.at > hops[i - 1]!.at)).toBe(true)
  expect(hops[hops.length - 1]!.at).toBeLessThan(1400)
})
