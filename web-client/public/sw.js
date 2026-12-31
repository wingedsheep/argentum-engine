// Only the offline screen is stored. Always load the current client from the server:
// game state, credentials, invites and API responses must never enter this cache.
const prefix = 'argentum-offline-'
// Bump when changing the fallback page, its script or icon.
const cacheName = prefix + 'v1'
const offlineAssets = ['/offline.html', '/offline.js', '/icons/argentum-192.png']

self.addEventListener('install', (event) => {
  event.waitUntil(caches.open(cacheName).then((cache) =>
    cache.addAll(offlineAssets.map((path) => new Request(path, { cache: 'reload' })))
  ))
})

// Let an update wait for existing games to close. Never reload an active table.
self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const keys = await caches.keys()
    await Promise.all(keys.filter((key) => key.startsWith(prefix) && key !== cacheName).map((key) => caches.delete(key)))
    await self.clients.claim()
  })())
})

self.addEventListener('fetch', (event) => {
  const { request } = event
  if (request.method !== 'GET') return
  const url = new URL(request.url)
  if (url.origin !== self.location.origin) return

  if (offlineAssets.includes(url.pathname) && !url.search) {
    event.respondWith(caches.match(request, { cacheName }).then((cached) => cached ?? fetch(request)))
    return
  }
  if (request.mode !== 'navigate' || /^\/(api|game|contribute|assets|images|login)(\/|$)/.test(url.pathname)) return

  // Keep the original address for a retry, and preserve real HTTP error responses.
  event.respondWith(fetch(request).catch(async () =>
    (await caches.match('/offline.html', { cacheName })) ?? Response.error()
  ))
})
