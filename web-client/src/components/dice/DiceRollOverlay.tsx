import { useCallback, useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { useGameStore, type DiceRoll } from '@/store/gameStore.ts'
import { identitySeatColor, selectGameState } from '@/store/selectors.ts'
import type { EntityId } from '@/types'
import { describeRoll } from './diceCaption'
import { smoothstep } from './diceMath'
import { DiceRenderer, TABLE_FORESHORTENING, type DieFrame, type Tint } from './diceRenderer'
import { labelOf, shapeFor } from './diceShapes'
import { throwDice } from './diceThrow'
import styles from './DiceRollOverlay.module.css'

/** More than this at once is a pile, not a throw; the caption still lists every result. */
const MAX_DICE = 24
/** Seconds between one die leaving the hand and the next. */
const STAGGER = 0.06
const HOLD = 1.5
const HOLD_PER_EXTRA_DIE = 0.12
const MAX_HOLD = 2.6
/** How long a result stays up once another roll is waiting, or the player has clicked on. */
const SHORT_HOLD = 0.55
const LEAVE = 0.28
/** A tab left in the background catches up on its rolls in the log, not here. */
const STALE_MS = 8000

/** In a two-player game, yours are sapphire and your opponent's garnet. */
const YOURS: Tint = [0.03, 0.13, 0.66]
const THEIRS: Tint = [0.5, 0.012, 0.035]

function tintFromHex(hex: string): Tint {
  const channel = (i: number) => (parseInt(hex.slice(i, i + 2), 16) / 255) ** 2.2 * 0.85
  return [channel(1), channel(3), channel(5)]
}

interface Layout {
  readonly width: number
  readonly height: number
  readonly radius: number
  readonly lane: number
  readonly centreY: number
  readonly captionY: number
  /** Screen position of each die, relative to the throw's centre. */
  readonly spots: readonly { x: number; y: number }[]
}

function layOut(count: number): Layout {
  const width = window.innerWidth
  const height = window.innerHeight
  const room = Math.min(width - 32, 1100)
  const perRow = Math.min(count, Math.max(1, Math.floor(room / Math.min(96, room / Math.min(count, 4)))))
  const rows = Math.ceil(count / perRow)
  const lane = Math.min(176, room / perRow, (height * 0.5) / rows)
  const radius = Math.min(74, lane * 0.42)
  const rowHeight = Math.max(lane * 0.98, radius * 2 + 26)
  const centreY = height * 0.44
  return {
    width, height, radius, lane, centreY,
    captionY: centreY + ((rows - 1) / 2) * rowHeight + radius * 0.68 + 36,
    spots: Array.from({ length: count }, (_, i) => {
      const row = Math.floor(i / perRow)
      const inRow = Math.min(perRow, count - row * perRow)
      return { x: ((i % perRow) - (inRow - 1) / 2) * lane, y: (row - (rows - 1) / 2) * rowHeight }
    }),
  }
}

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
  const teams = useGameStore((s) => s.teamByPlayerId)
  const shown = useMemo(() => roll.dice.slice(0, MAX_DICE), [roll])
  const [layout, setLayout] = useState(() => layOut(shown.length))
  const [landed, setLanded] = useState(false)
  const [leaving, setLeaving] = useState(false)
  const [flat, setFlat] = useState(false)
  const stageRef = useRef<HTMLDivElement>(null)
  const layoutRef = useRef(layout)
  const hurryRef = useRef(waiting)
  useLayoutEffect(() => { layoutRef.current = layout }, [layout])
  useEffect(() => { if (waiting) hurryRef.current = true }, [waiting])

  const nameOf = (player: EntityId) => gameState?.players.find((p) => p.playerId === player)?.name ?? 'Opponent'
  const caption = describeRoll(roll.dice, nameOf)
  const [tints] = useState(() =>
    shown.map((die) => {
      const players = gameState?.players ?? []
      if (players.length <= 2) return die.isYours ? YOURS : THEIRS
      const seat = players.findIndex((p) => p.playerId === die.playerId)
      return tintFromHex(identitySeatColor(teams ?? {}, die.playerId, seat).base)
    }),
  )

  useEffect(() => {
    const resize = () => setLayout(layOut(shown.length))
    const hurry = () => { hurryRef.current = true }
    window.addEventListener('resize', resize)
    window.addEventListener('pointerdown', hurry, true)
    return () => {
      window.removeEventListener('resize', resize)
      window.removeEventListener('pointerdown', hurry, true)
    }
  }, [shown.length])

  useEffect(() => {
    if (Date.now() - roll.createdAt > STALE_MS) {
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
    const still = !renderer || prefersReducedMotion()
    // Where each die rests, in die radii. A resized window scales the whole table with it.
    const restAt = (i: number, { spots, radius }: Layout) => {
      const spot = spots[i]!
      return { x: spot.x / radius, z: spot.y / (radius * TABLE_FORESHORTENING) }
    }
    const throws = renderer ? throwDice(shown.map((die, i) => ({
      shape: shapeFor(die.sides),
      slot: labelOf(die.sides, die.natural),
      fromFar: !die.isYours,
      start: i * STAGGER,
      ...restAt(i, layoutRef.current),
    }))) : []
    const rest = still ? 0 : Math.max(...throws.map((t, i) => i * STAGGER + t.duration))
    const hold = Math.min(MAX_HOLD, HOLD + HOLD_PER_EXTRA_DIE * (shown.length - 1))

    let clock = 0
    let last: number | null = null
    let sized: Layout | null = null
    let phase: 'rolling' | 'landed' | 'leaving' = 'rolling'
    let request = 0
    const tick = (now: number) => {
      // Clicking on while the dice are in the air speeds them up rather than cutting them off.
      const pace = phase === 'rolling' && hurryRef.current ? 2.2 : 1
      clock += last === null ? 0 : Math.min(0.1, (now - last) / 1000) * pace
      last = now
      if (phase === 'rolling' && clock >= rest) {
        phase = 'landed'
        setLanded(true)
      }
      const end = rest + (hurryRef.current ? SHORT_HOLD : hold)
      if (phase === 'landed' && clock >= end) {
        phase = 'leaving'
        clock = Math.max(clock, end)
        last = now
        setLeaving(true)
        window.setTimeout(onDone, LEAVE * 1000)
      }
      if (renderer) {
        const current = layoutRef.current
        if (sized !== current) {
          renderer.resize(current.width, current.height, current.radius, current.centreY)
          sized = current
        }
        renderer.render(shown.map((die, i): DieFrame => {
          const thrown = throws[i]!
          const t = still ? thrown.duration : clock - i * STAGGER
          const pose = thrown.poseAt(t)
          const { x, z } = restAt(i, current)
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
      request = requestAnimationFrame(tick)
    }
    request = requestAnimationFrame(tick)
    return () => {
      cancelAnimationFrame(request)
      renderer?.dispose()
      canvas.remove()
    }
  }, [roll, shown, tints, onDone])

  const best = roll.dice.length === 1 && roll.dice[0]!.sides === 20 && roll.dice[0]!.natural === 20
  const spread = Math.max(...layout.spots.map((s) => Math.abs(s.x)))
  const scrim = {
    '--scrim-w': `${spread + layout.radius * 4.2}px`,
    '--scrim-h': `${layout.captionY - layout.centreY + 90 + layout.radius * 1.9}px`,
    '--scrim-y': `${(layout.centreY + layout.captionY) / 2}px`,
    '--lane': `${layout.lane}px`,
  } as React.CSSProperties

  return (
    <div className={`${styles.overlay} ${leaving ? styles.leaving : ''}`} style={scrim} data-testid="dice-roll">
      <div className={styles.scrim} />
      <div ref={stageRef} className={styles.stage} aria-hidden />
      {landed && shown.map((die, i) => {
        const note = flat && caption.results === null
          ? `${caption.notes[i]}: ${die.result}`
          : caption.notes[i]
        const spot = layout.spots[i]!
        return note && (
          <div
            key={i}
            className={`${styles.note} ${die.ignored ? styles.noteIgnored : ''}`}
            style={{ left: layout.width / 2 + spot.x, top: layout.centreY + spot.y + layout.radius * 0.68 }}
          >
            {note}
          </div>
        )
      })}
      <div role="status">
        {landed && (
          <div className={styles.caption} style={{ top: layout.captionY }}>
            {caption.results && (
              <div className={`${styles.results} ${roll.dice.length > 6 ? styles.many : ''} ${best ? styles.best : ''}`}>
                {caption.results}
              </div>
            )}
            <div className={styles.line}>{caption.line}</div>
          </div>
        )}
      </div>
    </div>
  )
}
