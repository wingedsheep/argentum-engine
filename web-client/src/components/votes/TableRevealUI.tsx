import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { getCardImageUrl, getScryfallArtCropUrl } from '@/utils/cardImages.ts'
import { drawSteps, type TableReveal } from './tableReveal'
import { Voter } from './VoteBoardUI'
import board from './VoteBoardUI.module.css'
import styles from './TableRevealUI.module.css'

/** Face down for a breath, so that everybody is looking when they turn. */
const SECRET_MS = 520
const SECRET_HOLD_MS = 2300
const DRAWN_HOLD_MS = 1300
const FADE_MS = 260

/** Secret choices turned over together, or a number or mode being drawn at random. */
export function TableRevealUI() {
  const reveal = useGameStore((s) => s.tableReveal)
  const inGame = useGameStore((s) => selectGameState(s) !== null)
  return reveal && inGame ? <Reveal key={reveal.id} reveal={reveal} /> : null
}

function Reveal({ reveal }: { reveal: TableReveal }) {
  const dismiss = useGameStore((s) => s.dismissTableReveal)
  const [still] = useState(prefersReducedMotion)
  const [steps] = useState(() => {
    if (reveal.kind === 'secret') return []
    const all = drawSteps(reveal.options.length, reveal.options.indexOf(reveal.chosen))
    return still ? all.slice(-1).map((s) => ({ ...s, at: 0 })) : all
  })
  const known = reveal.kind === 'secret' ? (still ? 0 : SECRET_MS) : steps.at(-1)?.at ?? 0
  const gone = known + (reveal.kind === 'secret' ? SECRET_HOLD_MS : DRAWN_HOLD_MS)
  const elapsed = useElapsed(gone)

  useEffect(() => { if (elapsed >= gone) dismiss() }, [elapsed, gone, dismiss])
  const settled = elapsed >= known
  // The result waits for nobody: a click or a key moves on.
  useEffect(() => {
    if (!settled) return
    window.addEventListener('pointerdown', dismiss)
    window.addEventListener('keydown', dismiss)
    return () => {
      window.removeEventListener('pointerdown', dismiss)
      window.removeEventListener('keydown', dismiss)
    }
  }, [settled, dismiss])

  return (
    <div className={board.board} data-leaving={elapsed >= gone - FADE_MS} role="status" data-testid="table-reveal">
      {reveal.sourceName && (
        <div className={board.source}>
          <img src={getScryfallArtCropUrl(reveal.sourceName)} alt="" />
          <span>{reveal.sourceName}</span>
        </div>
      )}
      {reveal.kind === 'secret'
        ? <SecretChoices choices={reveal.choices} shown={settled} />
        : <Draw options={reveal.options} lit={steps.filter((s) => s.at <= elapsed).at(-1)?.index ?? 0} settled={settled} />}
    </div>
  )
}

/** Milliseconds since this appeared, until [end]. */
function useElapsed(end: number): number {
  const [elapsed, setElapsed] = useState(0)
  useEffect(() => {
    const began = Date.now()
    const timer = setInterval(() => {
      const now = Date.now() - began
      setElapsed(now)
      if (now >= end) clearInterval(timer)
    }, 25)
    return () => clearInterval(timer)
  }, [end])
  return elapsed
}

function SecretChoices({ choices, shown }: { choices: Extract<TableReveal, { kind: 'secret' }>['choices']; shown: boolean }) {
  const cards = useGameStore((s) => selectGameState(s)?.cards)
  const players = useGameStore((s) => selectGameState(s)?.players)
  return (
    <div className={styles.row}>
      {choices.map((choice, i) => {
        const image = choice.entityId ? cards?.[choice.entityId]?.imageUri : null
        const answer = choice.answer ?? 'Nothing'
        return (
          <div key={i} className={styles.secret}>
            <div className={styles.card} data-shown={shown} aria-label={shown ? answer : 'Hidden'}>
              <span className={styles.back} />
              <span className={styles.front} data-long={answer.length > 3}>
                {image ? <img src={getCardImageUrl(answer, image)} alt={answer} /> : answer}
              </span>
            </div>
            <span className={styles.who}>
              <Voter playerId={choice.playerId} small />
              {players?.find((p) => p.playerId === choice.playerId)?.name}
            </span>
          </div>
        )
      })}
    </div>
  )
}

function Draw({ options, lit, settled }: { options: readonly string[]; lit: number; settled: boolean }) {
  const long = options.some((o) => o.length > 14)
  return (
    <div className={styles.options} data-long={long}>
      {options.map((option, i) => (
        <span key={i} className={styles.option} data-lit={i === lit} data-settled={settled}>{option}</span>
      ))}
    </div>
  )
}
