import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useGameStore, type DiceRoll } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { TableShow } from '../tabletop/TableShow'
import {
  MAX_PIECES, isStale, prefersStill, restingPlace, runShow, usePieceTints, useTable,
  type PieceSize, type TableLayout,
} from '../tabletop/throwShow'
import { describeRoll } from './diceCaption'
import { smoothstep } from './diceMath'
import { DiceRenderer, type DieFrame } from './diceRenderer'
import { labelOf, shapeFor } from './diceShapes'
import { throwDice } from './diceThrow'

/** Seconds between one die leaving the hand and the next. */
const STAGGER = 0.06
const SIZE: PieceSize = { maxRadius: 74, maxLane: 176, foot: 0.68 }

/**
 * Shows each dice roll as dice thrown across the board from the roller's side. Purely a display:
 * the board stays clickable underneath, and clicking on hurries the dice along.
 */
export function DiceRollOverlay() {
  const roll = useGameStore((s) => s.diceRolls[0])
  const waiting = useGameStore((s) => s.diceRolls.length > 1)
  const remove = useGameStore((s) => s.removeDiceRoll)
  const id = roll?.id
  const done = useCallback(() => { if (id) remove(id) }, [id, remove])
  if (!roll) return null
  return <DiceThrowView key={roll.id} roll={roll} waiting={waiting} onDone={done} />
}

function DiceThrowView({ roll, waiting, onDone }: { roll: DiceRoll; waiting: boolean; onDone: () => void }) {
  const gameState = useGameStore(selectGameState)
  const shown = useMemo(() => roll.dice.slice(0, MAX_PIECES), [roll])
  const { layout, layoutRef, hurryRef } = useTable(shown.length, SIZE, waiting)
  const [landed, setLanded] = useState(false)
  const [leaving, setLeaving] = useState(false)
  const [flat, setFlat] = useState(false)
  const stageRef = useRef<HTMLDivElement>(null)
  const tints = usePieceTints(shown)

  const nameOf = (player: EntityId) => gameState?.players.find((p) => p.playerId === player)?.name ?? 'Opponent'
  const caption = describeRoll(roll.dice, nameOf)

  useEffect(() => {
    if (isStale(roll.createdAt)) {
      onDone()
      return
    }
    // A fresh canvas per run: a disposed WebGL context can't be revived on the old one.
    const canvas = document.createElement('canvas')
    stageRef.current!.append(canvas)
    const renderer = DiceRenderer.create(
      canvas, shown.map((die, i) => ({ sides: die.sides, natural: die.natural, tint: tints[i]! })),
    )
    setFlat(!renderer)
    const still = !renderer || prefersStill()
    const throws = renderer ? throwDice(shown.map((die, i) => ({
      shape: shapeFor(die.sides),
      slot: labelOf(die.sides, die.natural),
      fromFar: !die.isYours,
      start: i * STAGGER,
      ...restingPlace(layoutRef.current, i),
    }))) : []
    const rest = still ? 0 : Math.max(...throws.map((t, i) => i * STAGGER + t.duration))

    let sized: TableLayout | null = null
    const draw = (clock: number) => {
      if (!renderer) return
      const current = layoutRef.current
      if (sized !== current) {
        renderer.resize(current.width, current.height, current.radius, current.centreY)
        sized = current
      }
      renderer.render(shown.map((die, i): DieFrame => {
        const thrown = throws[i]!
        const t = still ? thrown.duration : clock - i * STAGGER
        const pose = thrown.poseAt(t)
        const { x, z } = restingPlace(current, i)
        const since = clock - rest
        const natural20 = die.sides === 20 && die.natural === 20 && !die.ignored
        const flash = Math.exp(-Math.max(0, since) * 2.6)
        return {
          pose: {
            rotation: pose.rotation,
            position: [pose.position[0] + x, pose.position[1], pose.position[2] + z],
          },
          opacity: still ? 1 : smoothstep(0, 0.12, t),
          glow: since < 0 || die.ignored ? 0 : smoothstep(0, 0.12, since) * (0.35 + flash * 0.65) * (natural20 ? 1.5 : 1),
          faded: die.ignored ? smoothstep(0, 0.3, since) : 0,
          burst: natural20 && since >= 0 && !still ? since : -1,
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
  }, [roll, shown, tints, layoutRef, hurryRef, onDone])

  const best = roll.dice.length === 1 && roll.dice[0]!.sides === 20 && roll.dice[0]!.natural === 20
  return (
    <TableShow
      layout={layout}
      stageRef={stageRef}
      landed={landed}
      leaving={leaving}
      notes={shown.map((die, i) => {
        const note = caption.notes[i]
        if (!note) return null
        return {
          text: flat && caption.results === null ? `${note}: ${die.result}` : note,
          tone: die.ignored ? 'muted' : null,
        }
      })}
      results={caption.results}
      tone={best ? 'best' : null}
      many={roll.dice.length > 6}
      line={caption.line}
      testId="dice-roll"
    />
  )
}
