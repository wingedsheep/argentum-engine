import { create } from 'zustand'

interface InstallPrompt extends Event {
  prompt(): Promise<void>
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed' }>
}

type InstallState = {
  platform: 'ios' | 'android' | null
  prompt: InstallPrompt | null
  pending: boolean
}

// Keep the one-shot prompt in memory across route changes. Preferences is lazy-loaded
// and the browser can offer installation long before the player opens it.
export const useInstall = create<InstallState>(() => ({ platform: null, prompt: null, pending: false }))

function installed() {
  useInstall.setState({ platform: null, prompt: null, pending: false })
}

export async function installApp() {
  const { prompt } = useInstall.getState()
  if (!prompt) return
  useInstall.setState({ prompt: null, pending: true })
  try {
    await prompt.prompt()
    if ((await prompt.userChoice).outcome === 'accepted') installed()
  } catch {
    // The browser may revoke an offer. Fall back to its menu instructions.
  } finally {
    useInstall.setState({ pending: false })
  }
}

export function initPwa() {
  if (!window.isSecureContext) return

  // Dev and test servers should never leave a worker in charge of subsequent builds.
  if (import.meta.env.PROD && 'serviceWorker' in navigator) {
    void navigator.serviceWorker.register('/sw.js', { updateViaCache: 'none' }).catch((error) => {
      console.warn('Argentum offline screen unavailable', error)
    })
  }

  const standalone = window.matchMedia('(display-mode: standalone)')
  const ios = /iPhone|iPad|iPod/.test(navigator.userAgent) ||
    (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)
  if (!ios && !/Android/.test(navigator.userAgent)) return

  // Only an installed phone/tablet has a fixed game viewport. Browser tabs keep
  // their usual zoom controls, including after an install offer is accepted.
  const inApp = standalone.matches || (navigator as Navigator & { standalone?: boolean }).standalone
  if (inApp) {
    lockAppViewport()
    return
  }

  useInstall.setState({ platform: ios ? 'ios' : 'android' })
  window.addEventListener('beforeinstallprompt', (event) => {
    event.preventDefault()
    useInstall.setState({ prompt: event as InstallPrompt })
  })
  window.addEventListener('appinstalled', installed)
  standalone.addEventListener('change', () => {
    if (standalone.matches) {
      installed()
      lockAppViewport()
    }
  })
}

function lockAppViewport() {
  document.documentElement.dataset.mobileApp = 'true'
  document.querySelector('meta[name="viewport"]')?.setAttribute(
    'content', 'width=device-width, initial-scale=1, minimum-scale=1, maximum-scale=1, user-scalable=no',
  )
  // WebKit can ignore viewport limits. Cancel its page-scale gesture without
  // intercepting single-finger scrolling, card drags or long presses.
  document.addEventListener('gesturestart', preventPageZoom, { passive: false })
}

function preventPageZoom(event: Event) {
  event.preventDefault()
}
