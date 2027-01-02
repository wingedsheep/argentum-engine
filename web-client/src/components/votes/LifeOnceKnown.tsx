import { useLifeOnceKnown } from './useLifeOnceKnown'

/** A life total that keeps still while the secret choices that change it are face down. */
export function LifeOnceKnown({ life }: { life: number }) {
  return <>{useLifeOnceKnown(life)}</>
}
