import { afterEach, describe, expect, it, vi } from 'vitest'
import { initPwa, installApp, useInstall } from './install'

function browser(userAgent: string, standalone = false, iosStandalone = false) {
  const viewport = { setAttribute: vi.fn() }
  vi.stubGlobal('document', Object.assign(new EventTarget(), {
    documentElement: { dataset: {} },
    querySelector: (selector: string) => selector === 'meta[name="viewport"]' ? viewport : null,
  }))
  const target = Object.assign(new EventTarget(), {
    isSecureContext: true,
    matchMedia: () => Object.assign(new EventTarget(), { matches: standalone }),
  })
  vi.stubGlobal('window', target)
  vi.stubGlobal('navigator', { userAgent, standalone: iosStandalone })
  initPwa()
  return Object.assign(target, { viewport })
}

afterEach(() => {
  useInstall.setState(useInstall.getInitialState())
  vi.unstubAllGlobals()
})

describe('mobile installation', () => {
  it('offers instructions on iOS, but hides them in the installed app', () => {
    browser('iPhone')
    expect(useInstall.getState().platform).toBe('ios')
    useInstall.setState(useInstall.getInitialState())
    browser('iPhone', true)
    expect(useInstall.getState().platform).toBeNull()
  })

  it('does not change the desktop install flow', () => {
    const event = new Event('beforeinstallprompt', { cancelable: true })
    browser('Desktop').dispatchEvent(event)
    expect(event.defaultPrevented).toBe(false)
    expect(useInstall.getState().platform).toBeNull()
  })

  it('uses each browser offer only once and returns to instructions on dismissal', async () => {
    const target = browser('Android')
    const prompt = vi.fn()
    const offer = Object.assign(new Event('beforeinstallprompt', { cancelable: true }), {
      prompt, userChoice: Promise.resolve({ outcome: 'dismissed' }),
    })
    target.dispatchEvent(offer)
    expect(offer.defaultPrevented).toBe(true)
    expect(prompt).not.toHaveBeenCalled()
    await Promise.all([installApp(), installApp()])
    expect(prompt).toHaveBeenCalledTimes(1)
    expect(useInstall.getState()).toEqual({ platform: 'android', prompt: null, pending: false })
    target.dispatchEvent(new Event('appinstalled'))
    expect(useInstall.getState().platform).toBeNull()
  })
})

describe('installed game viewport', () => {
  it.each([
    ['Android', true, false],
    ['iPhone', false, true],
    ['iPad', true, false],
  ] as const)('locks page scale in the installed %s app without blocking scrolling', (agent, standalone, ios) => {
    const { viewport } = browser(agent, standalone, ios)
    expect(document.documentElement.dataset.mobileApp).toBe('true')
    expect(viewport.setAttribute).toHaveBeenCalledWith('content', expect.stringContaining('maximum-scale=1'))
    expect(document.dispatchEvent(new Event('gesturestart', { cancelable: true }))).toBe(false)
    expect(document.dispatchEvent(new Event('touchmove', { cancelable: true }))).toBe(true)
  })

  it.each([
    ['Android', false],
    ['iPhone', false],
    ['Desktop', true],
  ] as const)('keeps normal zoom in %s outside the mobile app', (agent, standalone) => {
    const target = browser(agent, standalone)
    target.dispatchEvent(new Event('appinstalled'))
    expect(document.documentElement.dataset.mobileApp).toBeUndefined()
    expect(target.viewport.setAttribute).not.toHaveBeenCalled()
    expect(document.dispatchEvent(new Event('gesturestart', { cancelable: true }))).toBe(true)
  })
})
