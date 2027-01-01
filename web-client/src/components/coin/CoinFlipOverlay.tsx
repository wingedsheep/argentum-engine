import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useGameStore, type CoinFlip } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { smoothstep } from '../dice/diceMath'
import { TableShow } from '../tabletop/TableShow'
import {
  MAX_PIECES, isStale, prefersStill, restingPlace, runShow, usePieceTints, useTable,
  type PieceSize, type TableLayout,
} from '../tabletop/throwShow'
import { describeFlip, outcomeOf } from './coinCaption'
import { CoinRenderer, type CoinFrame } from './coinRenderer'
import { flipCoin } from './coinThrow'

/** Seconds between one coin leaving the thumb and the next. */
const STAGGER = 0.1
const SIZE: PieceSize = { maxRadius: 92, maxLane: 220, foot: 0.98 }
/** How long the shutter stays open, and how many moments of it are drawn. */
const SHUTTER = 0.011
const MOMENTS = 9

/**
 * Shows each coin flip as coins flicked into the air from the flipper's side. Purely a display:
 * the board stays clickable underneath, and clicking on hurries the coins along.
 */
export function CoinFlipOverlay() {
  const flip = useGameStore((s) => s.coinFlips[0])
  const waiting = useGameStore((s) => s.coinFlips.length > 1)
  // Dice and coins share the middle of the table, so they take turns.
  const diceRolling = useGameStore((s) => s.diceRolls.length > 0)
  const remove = useGameStore((s) => s.removeCoinFlip)
  const id = flip?.id
  const done = useCallback(() => { if (id) remove(id) }, [id, remove])
  if (!flip || diceRolling) return null
  return <CoinFlipView key={flip.id} flip={flip} waiting={waiting} onDone={done} />
}

function CoinFlipView({ flip, waiting, onDone }: { flip: CoinFlip; waiting: boolean; onDone: () => void }) {
  const gameState = useGameStore(selectGameState)
  const shown = useMemo(() => flip.coins.slice(0, MAX_PIECES), [flip])
  const { layout, layoutRef, hurryRef } = useTable(shown.length, SIZE, waiting)
  const [landed, setLanded] = useState(false)
  const [leaving, setLeaving] = useState(false)
  const stageRef = useRef<HTMLDivElement>(null)
  const tints = usePieceTints(shown)

  const nameOf = (player: EntityId) => gameState?.players.find((p) => p.playerId === player)?.name ?? 'Opponent'
  const caption = describeFlip(flip.coins, nameOf)

  useEffect(() => {
    if (isStale(flip.createdAt)) {
      onDone()
      return
    }
    // A fresh canvas per run: a disposed WebGL context can't be revived on the old one.
    const canvas = document.createElement('canvas')
    stageRef.current!.append(canvas)
    const renderer = CoinRenderer.create(canvas, tints)
    const still = !renderer || prefersStill()
    const throws = shown.map((coin) => flipCoin(coin.heads, !coin.isYours))
    const rest = still ? 0 : Math.max(...throws.map((t, i) => i * STAGGER + t.reads))

    let sized: TableLayout | null = null
    const draw = (clock: number) => {
      if (!renderer) return
      const current = layoutRef.current
      if (sized !== current) {
        renderer.resize(current.width, current.height, current.radius, current.centreY)
        sized = current
      }
      const since = clock - rest
      renderer.render(shown.map((coin, i): CoinFrame => {
        const thrown = throws[i]!
        const { x, z } = restingPlace(current, i)
        const t = still ? thrown.duration : clock - i * STAGGER
        const moments = t < thrown.duration ? MOMENTS : 1
        return {
          poses: Array.from({ length: moments }, (_, m) => {
            const pose = thrown.poseAt(t - (SHUTTER * (moments - 1 - m)) / MOMENTS)
            const [px, py, pz] = pose.position
            return { rotation: pose.rotation, position: [px + x, py, pz + z] }
          }),
          opacity: still ? 1 : smoothstep(0, 0.1, t),
          faded: coin.ignored ? smoothstep(0, 0.3, since) : 0,
          gleam: still || coin.ignored ? 9 : -2 + Math.max(0, since - 0.2 - i * 0.05) * 4.2,
          since: coin.ignored ? -1 : still ? 9 : since,
          outcome: outcomeOf(coin),
        }
      }))
    }
    const stop = runShow({
      count: shown.length, rest, hurryRef, draw, onDone,
      onLanded: () => setLanded(true),
      onLeaving: () => setLeaving(true),
    })
    return () => {
      stop()
      renderer?.dispose()
      canvas.remove()
    }
  }, [flip, shown, tints, layoutRef, hurryRef, onDone])

  return (
    <TableShow
      layout={layout}
      stageRef={stageRef}
      landed={landed}
      leaving={leaving}
      notes={caption.notes.slice(0, MAX_PIECES)}
      results={caption.results}
      tone={caption.tone}
      many={false}
      line={caption.line}
      testId="coin-flip"
    />
  )
}
