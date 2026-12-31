import { afterEach, describe, expect, it, vi } from 'vitest'
import { initPwa, installApp, useInstall } from './install'

function browser(userAgent: string, standalone = false) {
  const target = Object.assign(new EventTarget(), {
    isSecureContext: true,
    matchMedia: () => Object.assign(new EventTarget(), { matches: standalone }),
  })
  vi.stubGlobal('window', target)
  vi.stubGlobal('navigator', { userAgent })
  initPwa()
  return target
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
