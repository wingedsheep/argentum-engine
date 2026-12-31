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
  if (standalone.matches || (navigator as Navigator & { standalone?: boolean }).standalone) return
  const ios = /iPhone|iPad|iPod/.test(navigator.userAgent) ||
    (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)
  if (!ios && !/Android/.test(navigator.userAgent)) return

  useInstall.setState({ platform: ios ? 'ios' : 'android' })
  window.addEventListener('beforeinstallprompt', (event) => {
    event.preventDefault()
    useInstall.setState({ prompt: event as InstallPrompt })
  })
  window.addEventListener('appinstalled', installed)
  standalone.addEventListener('change', () => {
    if (standalone.matches) installed()
  })
}
