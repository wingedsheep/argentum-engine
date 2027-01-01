import { create } from 'zustand'

type Position = { readonly x: number; readonly y: number }

/**
 * Where the cursor is over the hovered card; null when the preview wasn't opened by a mouse.
 *
 * Its own store rather than a field on the game store: it changes on every frame the mouse moves,
 * and a game-store write runs every card's selectors for a value only the preview reads.
 */
export const useHoverPosition = create<{ position: Position | null }>(() => ({ position: null }))

/**
 * A mouse can fire far more moves than the screen has frames. The preview only needs the latest
 * position, so moves are coalesced to one write per animation frame.
 */
let pending: Position | null = null
let frame: number | null = null

/** Apply a position now, dropping any queued move so it can't land afterwards (on leaving a card, say). */
export function setHoverPosition(position: Position | null): void {
  if (frame !== null) cancelAnimationFrame(frame)
  frame = null
  pending = null
  if (useHoverPosition.getState().position !== position) useHoverPosition.setState({ position })
}

/** Follow the cursor, at most once per frame. */
export function moveHoverPosition(position: Position): void {
  pending = position
  if (frame !== null) return
  frame = requestAnimationFrame(() => {
    frame = null
    const next = pending
    pending = null
    if (next) useHoverPosition.setState({ position: next })
  })
}
