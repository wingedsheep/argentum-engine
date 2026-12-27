/**
 * Floats a card preview that follows the cursor while a row/tile is hovered.
 * The position state lives here, not on the parent panel — so mouse motion
 * doesn't re-render the (potentially large) sibling list. The parent only
 * re-renders when the *hovered card* changes.
 */
import { useEffect, useState } from 'react'
import { useHasHover } from '@/hooks/useHasHover'
import { HoverCardPreview } from '@/components/ui/HoverCardPreview'

export function HoverFollowPreview({
  name,
  imageUri,
  overlay,
  hint,
  imageRotateDeg = 0,
}: {
  name: string | null
  imageUri: string | null
  overlay?: React.ReactNode
  hint?: React.ReactNode
  imageRotateDeg?: 0 | 90
}) {
  // A tap can synthesize mouseenter and mousemove without a matching mouseleave.
  const hasHover = useHasHover()
  const [pos, setPos] = useState<{ x: number; y: number } | null>(null)
  useEffect(() => {
    if (!hasHover || !name) {
      setPos(null)
      return
    }
    let pending: { x: number; y: number } | null = null
    let rafId: number | null = null
    const flush = () => {
      rafId = null
      if (pending) setPos(pending)
    }
    const onMove = (e: MouseEvent) => {
      pending = { x: e.clientX, y: e.clientY }
      if (rafId === null) rafId = requestAnimationFrame(flush)
    }
    window.addEventListener('mousemove', onMove)
    return () => {
      window.removeEventListener('mousemove', onMove)
      if (rafId !== null) cancelAnimationFrame(rafId)
    }
  }, [hasHover, name])
  if (!hasHover || !name || !pos) return null
  return (
    <HoverCardPreview
      name={name}
      imageUri={imageUri}
      pos={pos}
      overlay={overlay}
      hint={hint}
      imageRotateDeg={imageRotateDeg}
    />
  )
}
