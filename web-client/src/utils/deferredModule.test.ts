import { afterEach, describe, expect, it, vi } from 'vitest'
import { deferredModule } from './deferredModule'

afterEach(() => vi.restoreAllMocks())

describe('deferredModule', () => {
  it('downloads once for concurrent users and notifies them', async () => {
    const load = vi.fn().mockResolvedValue({ value: 1 })
    const deferred = deferredModule<{ value: number }>(load)
    const notify = vi.fn()
    deferred.subscribe(notify)
    expect(deferred.get()).toBeNull()
    await Promise.all([deferred.ensure(), deferred.ensure()])
    await deferred.ensure()
    expect(load).toHaveBeenCalledTimes(1)
    expect(notify).toHaveBeenCalledTimes(1)
    expect(deferred.get()).toEqual({ value: 1 })
  })

  it('survives a failed download and retries on the next use', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => {})
    const load = vi.fn().mockRejectedValueOnce(new Error('offline')).mockResolvedValue('ready')
    const deferred = deferredModule<string>(load)
    await deferred.ensure()
    expect(deferred.get()).toBeNull()
    await deferred.ensure()
    expect(deferred.get()).toBe('ready')
  })
})
