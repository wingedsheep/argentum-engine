import { useEffect, useRef, type PointerEvent, type TouchEvent as ReactTouchEvent } from 'react'
import { useGameStore } from '@/store/gameStore'
import type { EntityId } from '@/types'
import { noteTouchInteraction } from '@/utils/ghostMouse'
import './cardInspection.css'

type Point = { clientX: number; clientY: number }
type Inspection = {
  preview?: (id: EntityId | null) => void
  startDrag?: (origin: Point) => void
  cancelDrag?: () => void
}

const HOLD_MS = 400
const MOVE_PX = 10
export const CARD_DRAG_PX = 30

/**
 * Only the touched card listens for the rest of the gesture. React's passive touch listeners
 * cannot prevent a compatibility click on release. A non-passive touchend can suppress exactly
 * that click, without swallowing the next real tap when Safari never sends a click.
 */
export function trackCardPress(
  target: HTMLElement, origin: Point & { identifier: number }, preview: (open: boolean) => void,
  { startDrag, cancelDrag }: Inspection,
) {
  const controller = new AbortController()
  const { signal } = controller
  let phase: 'waiting' | 'holding' | 'moving' | 'dragging' = 'waiting'
  const timer = setTimeout(() => {
    if (!target.isConnected) return cancel()
    phase = 'holding'
    preview(true)
  }, HOLD_MS)

  function finish(cancelled: boolean) {
    if (signal.aborted) return
    controller.abort()
    clearTimeout(timer)
    noteTouchInteraction()
    if (phase === 'holding') preview(false)
    if (cancelled && phase === 'dragging') cancelDrag?.()
  }
  function cancel() { finish(true) }

  document.addEventListener('touchmove', event => {
    const finger = event.touches[0]
    if (event.touches.length !== 1 || finger?.identifier !== origin.identifier) return cancel()
    if (phase === 'holding' || phase === 'dragging') return
    const distance = Math.hypot(finger.clientX - origin.clientX, finger.clientY - origin.clientY)
    if (distance < MOVE_PX) return
    clearTimeout(timer)
    phase = 'moving'
    // Match the board's drop threshold. A little drift can cancel inspection
    // without accidentally committing an attack, cast or block.
    if (startDrag && distance >= CARD_DRAG_PX) {
      phase = 'dragging'
      startDrag(origin)
    }
  }, { signal, passive: true })
  document.addEventListener('touchend', event => {
    if (phase !== 'waiting' && event.cancelable) event.preventDefault()
    finish(false)
  }, { signal, capture: true, passive: false })
  document.addEventListener('touchcancel', cancel, { signal, capture: true })
  document.addEventListener('touchstart', cancel, { signal, capture: true })
  document.addEventListener('visibilitychange', cancel, { signal })
  window.addEventListener('blur', cancel, { signal })
  window.addEventListener('orientationchange', cancel, { signal })
  // Suppress a native menu only during this card gesture. Stack yield menus are separate.
  target.addEventListener('contextmenu', event => event.preventDefault(), { signal })
  const unsubscribe = useGameStore.subscribe((state, previous) => {
    if (state.pendingDecision?.id !== previous.pendingDecision?.id) cancel()
  })
  signal.addEventListener('abort', unsubscribe, { once: true })
  return cancel
}

/** May be shared by a row of cards. Only one finger can inspect at a time. */
export function useCardInspection() {
  const cancel = useRef<(() => void) | undefined>(undefined)
  useEffect(() => () => cancel.current?.(), [])

  return (id: EntityId | undefined, options: Inspection = {}) => ({
    'data-card-surface': '',
    onTouchStart(event: ReactTouchEvent<HTMLElement>) {
      noteTouchInteraction()
      cancel.current?.()
      const finger = event.touches[0]
      if (!id || event.touches.length !== 1 || !finger) return
      cancel.current = trackCardPress(event.currentTarget, finger, open => {
        if (options.preview) return options.preview(open ? id : null)
        const store = useGameStore.getState()
        if (open) store.hoverCard(id, undefined, true)
        else if (store.isCardHeld && store.hoveredCardId === id) store.hoverCard(null)
      }, options)
    },
    onPointerEnter(event: PointerEvent) {
      if (id && event.pointerType !== 'touch') {
        useGameStore.getState().hoverCard(id, { x: event.clientX, y: event.clientY })
      }
    },
    onPointerLeave(event: PointerEvent) {
      const store = useGameStore.getState()
      if (event.pointerType !== 'touch' && !store.isCardHeld && store.hoveredCardId === id) store.hoverCard(null)
    },
  })
}
