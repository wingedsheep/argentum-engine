import { pageStyles as p } from '@/components/ui/PageShell'
import { installApp, useInstall } from './install'
import s from './InstallApp.module.css'

export function InstallApp() {
  const { platform, prompt, pending } = useInstall()
  if (!platform) return null

  return (
    <section className={`${p.panel} ${s.install}`} aria-labelledby="install-title">
      <img src="/icons/argentum-192.png" alt="" width="48" height="48" />
      <div>
        <h2 id="install-title">Argentum on your home screen</h2>
        {prompt || pending ? (
          <>
            <p>Open Argentum in its own window, straight from your home screen.</p>
            <button className={p.buttonPrimary} type="button" disabled={pending} onClick={installApp}>
              {pending ? 'Installing…' : 'Install Argentum'}
            </button>
          </>
        ) : platform === 'ios' ? (
          <p>In Safari, tap <strong>Share</strong> and choose <strong>Add to Home Screen</strong>. Turn on <strong>Open as Web App</strong> if shown, then tap <strong>Add</strong>.</p>
        ) : (
          <p>In Chrome, open the <strong>⋮ menu</strong> and tap <strong>Add to Home screen</strong>. Choose <strong>Install</strong> if offered.</p>
        )}
      </div>
    </section>
  )
}
