import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import type { EntityId } from '@/types'
import { SECRET_OUT_MS } from './tableReveal'

/**
 * [life] as the table may know it: while secret choices are still face down, or trample damage is
 * still on its way from the blocker, what it was before them.
 */
export function useLifeOnceKnown(playerId: EntityId, life: number): number {
  const secret = useGameStore((s) => (s.tableReveal?.kind === 'secret' ? s.tableReveal.id : null))
  const blow = useGameStore((s) => s.damageAnimations.find((a) => a.targetId === playerId && a.trampled !== undefined))
  const event = secret ?? blow?.id ?? null
  const wait = secret !== null ? SECRET_OUT_MS : blow?.afterMs ?? 0
  const [out, setOut] = useState<string | null>(null)
  const [before, setBefore] = useState(life)
  const waiting = event !== null && wait > 0 && out !== event && !prefersReducedMotion()

  useEffect(() => {
    if (!waiting) return
    const timer = setTimeout(() => setOut(event), wait)
    return () => clearTimeout(timer)
  }, [waiting, event, wait])
  useEffect(() => { if (!waiting) setBefore(life) }, [waiting, life])

  return waiting ? before : life
}
