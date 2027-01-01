/**
 * In-game help. A slide-over drawer rather than a route, because navigating to `/help` mid-game
 * would unmount the app and drop the WebSocket.
 *
 * Mount it once per screen that needs in-game help; mounting also tells {@link HelpTip} to send
 * "Read more" here instead of to the `/help` page.
 */
import { useEffect } from 'react'
import { useHelpUi } from '@/help/helpStore'
import { deferredModule } from '@/utils/deferredModule'
import styles from './help.module.css'

const helpDrawerPanel = deferredModule(() => import('./HelpDrawerPanel'))

export function HelpDrawer() {
  const setMounted = useHelpUi((s) => s.setMounted)
  const panel = helpDrawerPanel.useModule()

  useEffect(() => {
    setMounted(true)
    return () => setMounted(false)
  }, [setMounted])

  return panel && <panel.HelpDrawerPanel />
}

/** The persistent `?` entry point. Opens the drawer when one is mounted. */
export function HelpDrawerButton({ className }: { className?: string }) {
  const openDrawer = useHelpUi((s) => s.openDrawer)
  return (
    <button
      type="button"
      className={`${styles.helpEntryButton} ${className ?? ''}`}
      onClick={() => openDrawer()}
      title="Help — priority modes, stops, yields, shortcuts"
    >
      ? Help
    </button>
  )
}
