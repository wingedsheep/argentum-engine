import { useEffect, useLayoutEffect, useRef, useState, type RefObject } from 'react'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { useGameStore } from '@/store/gameStore.ts'
import { identitySeatColor, selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { TABLE_FORESHORTENING, type Tint } from './tableGl'

/** More than this at once is a pile, not a throw; the caption still tells every result. */
export const MAX_PIECES = 24
const HOLD = 1.5
const HOLD_PER_EXTRA_PIECE = 0.12
const MAX_HOLD = 2.6
/** How long a result stays up once another throw is waiting, or the player has clicked on. */
const SHORT_HOLD = 0.55
const LEAVE = 0.28
/** A tab left in the background catches up on its throws in the log, not here. */
const STALE_MS = 8000

/** In a two-player game, yours are sapphire and your opponent's garnet. */
const YOURS: Tint = [0.03, 0.13, 0.66]
const THEIRS: Tint = [0.5, 0.012, 0.035]

function tintFromHex(hex: string): Tint {
  const channel = (i: number) => (parseInt(hex.slice(i, i + 2), 16) / 255) ** 2.2 * 0.85
  return [channel(1), channel(3), channel(5)]
}

/** The colour of each thrown piece: whose it is. Fixed for the length of the throw. */
export function usePieceTints(pieces: readonly { playerId: EntityId; isYours: boolean }[]): readonly Tint[] {
  const gameState = useGameStore(selectGameState)
  const teams = useGameStore((s) => s.teamByPlayerId)
  const [tints] = useState(() =>
    pieces.map((piece) => {
      const players = gameState?.players ?? []
      if (players.length <= 2) return piece.isYours ? YOURS : THEIRS
      const seat = players.findIndex((p) => p.playerId === piece.playerId)
      return tintFromHex(identitySeatColor(teams ?? {}, piece.playerId, seat).base)
    }),
  )
  return tints
}

/** How big the pieces may get, in CSS pixels. */
export interface PieceSize {
  readonly maxRadius: number
  readonly maxLane: number
  /** How far a resting piece reaches down the screen from its middle, in radii. */
  readonly foot: number
}

export interface TableLayout {
  readonly width: number
  readonly height: number
  readonly radius: number
  readonly lane: number
  readonly centreY: number
  readonly captionY: number
  readonly footY: number
  /** Screen position of each piece, relative to the throw's centre. */
  readonly spots: readonly { x: number; y: number }[]
}

function layOut(count: number, { maxRadius, maxLane, foot }: PieceSize): TableLayout {
  const width = window.innerWidth
  const height = window.innerHeight
  const room = Math.min(width - 32, 1100)
  const perRow = Math.min(count, Math.max(1, Math.floor(room / Math.min(96, room / Math.min(count, 4)))))
  const rows = Math.ceil(count / perRow)
  const lane = Math.min(maxLane, room / perRow, (height * 0.5) / rows)
  const radius = Math.min(maxRadius, lane * 0.42)
  const rowHeight = Math.max(lane * 0.98, radius * 2 + 26)
  const centreY = height * 0.44
  const footY = radius * foot
  return {
    width, height, radius, lane, centreY, footY,
    captionY: centreY + ((rows - 1) / 2) * rowHeight + footY + 36,
    spots: Array.from({ length: count }, (_, i) => {
      const row = Math.floor(i / perRow)
      const inRow = Math.min(perRow, count - row * perRow)
      return { x: ((i % perRow) - (inRow - 1) / 2) * lane, y: (row - (rows - 1) / 2) * rowHeight }
    }),
  }
}

/** Where piece `i` rests on the table, in radii. A resized window scales the whole table with it. */
export function restingPlace({ spots, radius }: TableLayout, i: number): { x: number; z: number } {
  const spot = spots[i]!
  return { x: spot.x / radius, z: spot.y / (radius * TABLE_FORESHORTENING) }
}

export interface Table {
  readonly layout: TableLayout
  readonly layoutRef: RefObject<TableLayout>
  /** Set once the player clicks on, or another throw is waiting. */
  readonly hurryRef: RefObject<boolean>
}

/** The table's layout, kept to the window, and whether the throw should hurry along. */
export function useTable(count: number, size: PieceSize, waiting: boolean): Table {
  const [layout, setLayout] = useState(() => layOut(count, size))
  const layoutRef = useRef(layout)
  const hurryRef = useRef(waiting)
  useLayoutEffect(() => { layoutRef.current = layout }, [layout])
  useEffect(() => { if (waiting) hurryRef.current = true }, [waiting])
  useEffect(() => {
    const resize = () => setLayout(layOut(count, size))
    const hurry = () => { hurryRef.current = true }
    window.addEventListener('resize', resize)
    window.addEventListener('pointerdown', hurry, true)
    return () => {
      window.removeEventListener('resize', resize)
      window.removeEventListener('pointerdown', hurry, true)
    }
  }, [count, size])
  return { layout, layoutRef, hurryRef }
}

export const isStale = (createdAt: number): boolean => Date.now() - createdAt > STALE_MS
export const prefersStill = prefersReducedMotion

interface Show {
  readonly count: number
  /** Seconds from the start until every piece has landed. */
  readonly rest: number
  readonly hurryRef: RefObject<boolean>
  draw(clock: number): void
  onLanded(): void
  onLeaving(): void
  onDone(): void
}

/** Runs a throw's clock: in the air, landed, leaving. Returns how to stop it. */
export function runShow({ count, rest, hurryRef, draw, onLanded, onLeaving, onDone }: Show): () => void {
  const hold = Math.min(MAX_HOLD, HOLD + HOLD_PER_EXTRA_PIECE * (count - 1))
  let clock = 0
  let last: number | null = null
  let phase: 'flying' | 'landed' | 'leaving' = 'flying'
  let request = 0
  const tick = (now: number) => {
    // Clicking on while the pieces are in the air speeds them up rather than cutting them off.
    const pace = phase === 'flying' && hurryRef.current ? 2.2 : 1
    clock += last === null ? 0 : Math.min(0.1, (now - last) / 1000) * pace
    last = now
    if (phase === 'flying' && clock >= rest) {
      phase = 'landed'
      onLanded()
    }
    if (phase === 'landed' && clock >= rest + (hurryRef.current ? SHORT_HOLD : hold)) {
      phase = 'leaving'
      onLeaving()
      window.setTimeout(onDone, LEAVE * 1000)
    }
    draw(clock)
    request = requestAnimationFrame(tick)
  }
  request = requestAnimationFrame(tick)
  return () => cancelAnimationFrame(request)
}
