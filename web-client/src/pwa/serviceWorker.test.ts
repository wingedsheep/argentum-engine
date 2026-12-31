import { readFileSync } from 'node:fs'
import { runInNewContext } from 'node:vm'
import { describe, expect, it, vi } from 'vitest'

const worker = readFileSync(new URL('../../public/sw.js', import.meta.url), 'utf8')
const origin = 'https://argentum.test'

// Run the shipped worker with a network and Cache Storage we can observe.
function setup() {
  const self = Object.assign(new EventTarget(), { location: new URL(origin) })
  const fetch = vi.fn().mockRejectedValue(new Error('offline'))
  const fallback = new Response('offline')
  const caches = { match: vi.fn().mockResolvedValue(fallback) }
  runInNewContext(worker, { self, caches, fetch, URL, Response })
  function request(path: string, mode = 'navigate', method = 'GET') {
    const respondWith = vi.fn()
    self.dispatchEvent(Object.assign(new Event('fetch'), {
      request: { url: new URL(path, origin).href, method, mode }, respondWith,
    }))
    return respondWith.mock.calls[0]?.[0]
  }
  return { request, fetch, caches, fallback }
}

describe('offline fallback', () => {
  it('leaves game traffic, private data, external images and writes alone', () => {
    const { request, fetch, caches } = setup()
    for (const url of ['/api/cards', '/game', '/login/verify?token=private', '/contribute/', 'https://other.test/']) {
      expect(request(url)).toBeUndefined()
    }
    expect(request('/cards', 'cors')).toBeUndefined()
    expect(request('/join/abc', 'navigate', 'POST')).toBeUndefined()
    expect(fetch).not.toHaveBeenCalled()
    expect(caches.match).not.toHaveBeenCalled()
  })

  it('preserves HTTP errors and only serves the static fallback on a failed navigation', async () => {
    const { request, fetch, caches, fallback } = setup()
    const error = new Response(null, { status: 503 })
    fetch.mockResolvedValueOnce(error)
    expect(await request('/')).toBe(error)
    expect(caches.match).not.toHaveBeenCalled()
    expect(await request('/join/private')).toBe(fallback)
    expect(caches.match).toHaveBeenCalledWith('/offline.html', { cacheName: expect.any(String) })
  })
})
