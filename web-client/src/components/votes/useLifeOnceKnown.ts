import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { SECRET_OUT_MS } from './tableReveal'

/** [life] as the table may know it: while secret choices are still face down, what it was before them. */
export function useLifeOnceKnown(life: number): number {
  const secret = useGameStore((s) => (s.tableReveal?.kind === 'secret' ? s.tableReveal.id : null))
  const [out, setOut] = useState<string | null>(null)
  const [before, setBefore] = useState(life)
  const waiting = secret !== null && out !== secret && !prefersReducedMotion()

  useEffect(() => {
    if (!waiting) return
    const timer = setTimeout(() => setOut(secret), SECRET_OUT_MS)
    return () => clearTimeout(timer)
  }, [waiting, secret])
  useEffect(() => { if (!waiting) setBefore(life) }, [waiting, life])

  return waiting ? before : life
}
