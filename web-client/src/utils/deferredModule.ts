import { useEffect, useSyncExternalStore } from 'react'

/**
 * A module that loads after the component using it has painted, for bulky text and data (help
 * topics, set profiles, the news feed) that must not hold up the first screen.
 *
 * Unlike `React.lazy`, nothing suspends and a failed download never throws: callers see `null`
 * until the module arrives and render without it. A failure is retried the next time a component
 * using it mounts.
 */
export function deferredModule<T>(load: () => Promise<T>) {
  let module: T | null = null
  let pending: Promise<void> | null = null
  const listeners = new Set<() => void>()

  const ensure = (): Promise<void> => {
    if (module !== null) return Promise.resolve()
    pending ??= load()
      .then(
        (loaded) => {
          module = loaded
          listeners.forEach((notify) => notify())
        },
        (error: unknown) => console.warn('Optional content failed to load', error),
      )
      .finally(() => { pending = null })
    return pending
  }
  const get = () => module
  const subscribe = (notify: () => void) => {
    listeners.add(notify)
    return () => { listeners.delete(notify) }
  }

  const useModule = (): T | null => {
    useEffect(() => { void ensure() }, [])
    return useSyncExternalStore(subscribe, get, get)
  }
  return { ensure, get, subscribe, useModule }
}
