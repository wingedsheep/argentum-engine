import type { EntityId } from '@/types'
import { useLifeOnceKnown } from './useLifeOnceKnown'

/** A life total that keeps still while what changes it is still on its way. */
export function LifeOnceKnown({ playerId, life }: { playerId: EntityId; life: number }) {
  return <>{useLifeOnceKnown(playerId, life)}</>
}
