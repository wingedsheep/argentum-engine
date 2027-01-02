import { expect, it } from 'vitest'
import { lungeDistance } from './fights'

const card = (left: number, top: number, width = 100, height = 140) => ({ left, top, width, height }) as DOMRect

it('brings two creatures edge to edge, whatever way they face each other', () => {
  // 300 between the centres, 140 of it card: each covers half the gap, and a little more to touch.
  expect(lungeDistance(card(0, 0), card(0, 300))).toBe(86)
  expect(lungeDistance(card(0, 0), card(300, 0))).toBe(106)
})

it('still moves creatures that stand side by side', () => {
  expect(lungeDistance(card(0, 0), card(104, 0))).toBe(10)
})
