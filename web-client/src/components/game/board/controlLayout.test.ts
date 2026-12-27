import { expect, it } from 'vitest'
import { controlLayout, CORNER_WIDTH, fanSpacing } from './controlLayout'

it('reserves a separate row until rotation would squeeze the battlefield', () => {
  expect(controlLayout(320, 568, false)).toBe('row')
  expect(controlLayout(768, 1024, false)).toBe('row')
  expect(controlLayout(844, 390, false)).toBe('corner')
  expect(controlLayout(390, 844, true)).toBe('floating')
  expect(controlLayout(1440, 900, false)).toBe('floating')
})

it.each([568, 667, 844, 932])('keeps both ends of a seven-card fan clear at width %i', width => {
  const available = width - 2 * CORNER_WIDTH
  const spacing = fanSpacing(7, 45, available)
  expect(spacing).toBeGreaterThan(0)
  expect(6 * spacing + 45).toBeLessThanOrEqual(available)
})

it('preserves normal spacing when there is room and handles singletons', () => {
  expect(fanSpacing(4, 100, 500)).toBe(75)
  expect(fanSpacing(1, 45, 45)).toBe(0)
})
