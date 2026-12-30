import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { trackCardPress } from './useCardInspection'

vi.mock('@/store/gameStore', () => ({ useGameStore: { subscribe: () => () => {} } }))
vi.mock('@/utils/ghostMouse', () => ({ noteTouchInteraction: vi.fn() }))

const origin = { clientX: 100, clientY: 110, identifier: 2 }
const surface = () => Object.assign(new EventTarget(), { isConnected: true }) as HTMLElement
function move(px: number) {
  document.dispatchEvent(Object.assign(new Event('touchmove'), {
    touches: [{ ...origin, clientX: origin.clientX + px }],
  }))
}
function release() {
  const event = new Event('touchend', { cancelable: true })
  document.dispatchEvent(event)
  return event.defaultPrevented
}

describe('card inspection on touch screens', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    vi.stubGlobal('document', new EventTarget())
    vi.stubGlobal('window', new EventTarget())
  })
  afterEach(() => {
    vi.useRealTimers()
    vi.unstubAllGlobals()
  })

  it('allows finger jitter, opens once, suppresses only the hold release and never starts a drag', () => {
    const preview = vi.fn()
    const startDrag = vi.fn()
    const card = surface()
    trackCardPress(card, origin, preview, { startDrag })
    move(4)
    vi.advanceTimersByTime(400)
    move(50)
    vi.advanceTimersByTime(900)
    expect(preview.mock.calls).toEqual([[true]])
    expect(startDrag).not.toHaveBeenCalled()
    expect(card.dispatchEvent(new Event('contextmenu', { cancelable: true }))).toBe(false)
    expect(release()).toBe(true)
    expect(card.dispatchEvent(new Event('contextmenu', { cancelable: true }))).toBe(true)
    trackCardPress(card, origin, preview, {})
    expect(release()).toBe(false)
    vi.runAllTimers()
    expect(preview.mock.calls).toEqual([[true], [false]])
  })

  it('scrolling a ribbon cancels the hold without selecting a card', () => {
    const preview = vi.fn()
    trackCardPress(surface(), origin, preview, {})
    move(20)
    vi.runAllTimers()
    expect(release()).toBe(true)
    expect(preview).not.toHaveBeenCalled()
  })

  it('starts a drag only after deliberate movement and cancels it on interruption', () => {
    const startDrag = vi.fn()
    const cancelDrag = vi.fn()
    const preview = vi.fn()
    trackCardPress(surface(), origin, preview, { startDrag, cancelDrag })
    move(12)
    expect(startDrag).not.toHaveBeenCalled()
    move(35)
    move(50)
    expect(startDrag.mock.calls).toEqual([[origin]])
    document.dispatchEvent(new Event('touchcancel'))
    vi.runAllTimers()
    expect(cancelDrag).toHaveBeenCalledTimes(1)
    expect(preview).not.toHaveBeenCalled()
  })

  it.each(['touchcancel', 'touchstart', 'visibilitychange'])('closes on %s and tolerates cleanup twice', type => {
    const preview = vi.fn()
    const cancel = trackCardPress(surface(), origin, preview, {})
    vi.advanceTimersByTime(450)
    document.dispatchEvent(new Event(type))
    expect(preview.mock.calls).toEqual([[true], [false]])
    cancel()
    expect(release()).toBe(false)
    expect(preview).toHaveBeenCalledTimes(2)
  })

  it('does not reopen after a quick tap, rotation or removal', () => {
    const preview = vi.fn()
    const card = surface()
    trackCardPress(card, origin, preview, {})
    expect(release()).toBe(false)
    trackCardPress(card, origin, preview, {})
    window.dispatchEvent(new Event('orientationchange'))
    vi.runAllTimers()
    trackCardPress(surface(), origin, preview, {})()
    vi.runAllTimers()
    expect(preview).not.toHaveBeenCalled()
  })
})
