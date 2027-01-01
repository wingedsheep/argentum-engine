import { afterEach, describe, expect, it, vi } from 'vitest'
import { loadCardCatalog } from './cardCatalog'

afterEach(() => vi.unstubAllGlobals())

describe('loadCardCatalog', () => {
  it('retries after a failure, then shares one download', async () => {
    const cards = [{ name: 'Forest' }]
    const fetch = vi.fn()
      .mockResolvedValueOnce({ ok: false, status: 503 })
      .mockResolvedValue({ ok: true, json: () => Promise.resolve(cards) })
    vi.stubGlobal('fetch', fetch)
    await expect(loadCardCatalog()).rejects.toThrow('HTTP 503')
    const [a, b] = await Promise.all([loadCardCatalog(), loadCardCatalog()])
    expect(a).toBe(cards)
    expect(b).toBe(cards)
    expect(fetch).toHaveBeenCalledTimes(2)
  })
})
