// This script runs only on the fallback page. A live game handles its own reconnects.
function retry() {
  if (location.pathname === '/offline.html') location.replace('/')
  else location.reload()
}
document.querySelector('button').addEventListener('click', retry)

// A server outage or a change of networks may never fire an online event. While the
// fallback is visible, probe the public root without credentials or the player's URL.
let delay = 2500
let timer
let checking = false
async function checkConnection() {
  clearTimeout(timer)
  if (checking || document.hidden) return
  checking = true
  try {
    const response = await fetch('/', { method: 'HEAD', cache: 'no-store', credentials: 'omit', redirect: 'error' })
    if (response.ok) return retry()
  } catch {
    // Still unreachable. Keep the manual retry available.
  } finally {
    checking = false
  }
  delay = Math.min(delay * 2, 30000)
  timer = setTimeout(checkConnection, delay)
}
timer = setTimeout(checkConnection, delay)
window.addEventListener('online', checkConnection)
document.addEventListener('visibilitychange', checkConnection)
