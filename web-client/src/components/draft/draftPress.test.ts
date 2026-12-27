import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { draftPress } from './draftPress'

beforeEach(() => { vi.useFakeTimers() })
afterEach(() => { vi.useRealTimers() })

it('lets a tap select once and cancels the pending preview', () => {
  const press = draftPress()
  const inspect = vi.fn()
  press.begin(10, 10, inspect)
  vi.advanceTimersByTime(150)
  press.end()
  expect(press.allowClick()).toBe(true)
  vi.runAllTimers()
  expect(inspect).not.toHaveBeenCalled()
})

it('allows finger jitter during a hold and consumes the release click', () => {
  const press = draftPress()
  const inspect = vi.fn()
  press.begin(10, 10, inspect)
  press.move(13, 8)
  vi.advanceTimersByTime(500)
  press.end()
  expect(inspect).toHaveBeenCalledTimes(1)
  expect(press.allowClick()).toBe(false)
  expect(press.allowClick()).toBe(true)
})

it.each(['scroll', 'cancel'])('prevents inspection and selection on %s', reason => {
  const press = draftPress()
  const inspect = vi.fn()
  press.begin(10, 10, inspect)
  if (reason === 'scroll') press.move(10, 52)
  else press.cancel()
  press.end()
  vi.runAllTimers()
  expect(inspect).not.toHaveBeenCalled()
  expect(press.allowClick()).toBe(false)
})

it('accepts a fresh tap even if the browser never sent a compatibility click', () => {
  const press = draftPress()
  press.begin(0, 0, vi.fn())
  vi.advanceTimersByTime(400)
  press.end()
  press.begin(0, 0, vi.fn())
  press.end()
  expect(press.allowClick()).toBe(true)
})
