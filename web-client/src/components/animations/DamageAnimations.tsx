import { useLayoutEffect, useRef } from 'react'
import { useGameStore, type DamageAnimation } from '@/store/gameStore.ts'
import { keywordManaClass } from '@/assets/icons/keywords'
import { battlefieldCardElement } from '@/utils/cardAnchor.ts'
import { prefersReducedMotion } from '../game/board/battlefieldLayout'
import styles from './DamageAnimations.module.css'

/**
 * A player's life swing is the most important number in the game and gets a little more room.
 * Damage on a permanent is bookkeeping by comparison — several can land at once in one combat —
 * so it runs shorter and smaller.
 */
const PLAYER_MS = 900
const PERMANENT_MS = 700
const HIT_MS = 380

/** Near the top of the screen there is no room above the anchor, so the number drops out of it. */
const HEADROOM = 64

/** The orb takes the blow: it gives a little and its rim lights up, once. */
function answer(anchor: Element, gain: boolean, delay: number) {
  const rim = gain ? '126, 226, 160' : '255, 104, 92'
  anchor.animate(
    [
      { scale: '1', boxShadow: `0 0 0 0 rgba(${rim}, 0)` },
      { scale: gain ? '1.05' : '0.94', boxShadow: `0 0 0 3px rgba(${rim}, 0.55), 0 0 18px rgba(${rim}, 0.45)`, offset: 0.25 },
      { scale: '1' },
    ],
    { duration: HIT_MS, delay, easing: 'cubic-bezier(0.2, 0.7, 0.3, 1)' },
  )
}

/** One life change or damage number, rising from the player or permanent it belongs to. */
function FloatingNumber({ animation }: { animation: DamageAnimation }) {
  const remove = useGameStore((state) => state.removeDamageAnimation)
  const ref = useRef<HTMLDivElement>(null)
  const { id, targetId, targetIsPlayer, isLifeGain, amount } = animation

  useLayoutEffect(() => {
    const el = ref.current
    if (!el) return
    const anchorNow = () => (targetIsPlayer
      ? document.querySelector(`[data-life-display="${targetId}"]`)
      : battlefieldCardElement(targetId))
    const first = anchorNow()
    // A permanent that is gone — bounced, or killed by something that resolved after the damage —
    // takes its number with it; a number with nothing under it says nothing.
    if (!first && !targetIsPlayer) return remove(id)

    const still = prefersReducedMotion()
    const delay = Math.max(0, animation.startTime - Date.now()) + (animation.afterMs ?? 0)
    const below = targetIsPlayer && (first?.getBoundingClientRect().top ?? HEADROOM) < HEADROOM
    el.dataset.label = below || !targetIsPlayer ? 'below' : 'above'
    const travel = still ? 0 : (targetIsPlayer ? 30 : 20) * (below ? 1 : -1)
    if (first && targetIsPlayer && !still) answer(first, isLifeGain, delay)

    const duration = targetIsPlayer ? PLAYER_MS : PERMANENT_MS
    const float = el.animate(
      [
        { opacity: 0, transform: `translate(-50%, -50%) translateY(${-travel * 0.25}px) scale(${still ? 1 : 0.7})`, easing: 'cubic-bezier(0.2, 0.9, 0.3, 1)' },
        { opacity: 1, transform: `translate(-50%, -50%) translateY(${travel * 0.45}px) scale(1)`, offset: 0.18, easing: 'linear' },
        { opacity: 1, transform: `translate(-50%, -50%) translateY(${travel * 0.75}px) scale(1)`, offset: 0.65, easing: 'ease-in' },
        { opacity: 0, transform: `translate(-50%, -50%) translateY(${travel}px) scale(1)` },
      ],
      { duration, delay, fill: 'both' },
    )
    float.onfinish = () => remove(id)

    // Anchors move: a card slides and resizes as the board reflows around what left it. Read anew
    // every frame, or the number drifts onto the neighbour that took its card's place. A card that
    // can't be found for a moment leaves the number where it was.
    let frame = 0
    const follow = () => {
      const rect = anchorNow()?.getBoundingClientRect()
      if (rect) {
        el.style.left = `${rect.left + rect.width / 2}px`
        el.style.top = `${targetIsPlayer ? (below ? rect.bottom : rect.top) : rect.top + rect.height / 2}px`
      }
      frame = requestAnimationFrame(follow)
    }
    follow()
    return () => {
      cancelAnimationFrame(frame)
      float.onfinish = null
      float.cancel()
    }
  }, [id, targetId, targetIsPlayer, isLifeGain, animation.startTime, animation.afterMs, remove])

  return (
    <div ref={ref} className={styles.number} data-kind={isLifeGain ? 'gain' : 'loss'} data-on={targetIsPlayer ? 'player' : 'permanent'}>
      {isLifeGain ? '+' : '−'}{amount}
      {animation.trampled !== undefined && (
        <span className={styles.via}>
          <i className={`ms ms-${keywordManaClass.TRAMPLE}`} aria-hidden />
          {animation.trampled < amount ? `${animation.trampled} trample` : 'Trample'}
        </span>
      )}
    </div>
  )
}

/**
 * Container for all active damage/life gain animations.
 */
export function DamageAnimations() {
  const damageAnimations = useGameStore((state) => state.damageAnimations)
  // What a clash leads to (Lash Out's damage) plays on the board once the clash screen is gone.
  const clashShowing = useGameStore((state) => state.clashInfo !== null)
  if (clashShowing) return null
  return damageAnimations.map((animation) => <FloatingNumber key={animation.id} animation={animation} />)
}
