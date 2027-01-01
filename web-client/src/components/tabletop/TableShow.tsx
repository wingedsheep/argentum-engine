import type { RefObject } from 'react'
import type { TableLayout } from './throwShow'
import styles from './TableShow.module.css'

export type Tone = 'good' | 'bad' | 'best' | 'muted' | null

export interface PieceNote {
  readonly text: string
  readonly tone: Tone
}

interface Props {
  readonly layout: TableLayout
  readonly stageRef: RefObject<HTMLDivElement | null>
  readonly landed: boolean
  readonly leaving: boolean
  /** One per piece, null where the piece says it all. */
  readonly notes: readonly (PieceNote | null)[]
  readonly results: string | null
  readonly tone: Tone
  /** Set the results smaller: there are a lot of them. */
  readonly many: boolean
  readonly line: string
  readonly testId: string
}

const TONES: Record<NonNullable<Tone>, string | undefined> = {
  good: styles.good, bad: styles.bad, best: styles.best, muted: styles.muted,
}
const toneClass = (tone: Tone) => (tone && TONES[tone]) ?? ''

/** What surrounds a throw: the dimmed board, the stage its canvas goes in, and the result in words. */
export function TableShow({ layout, stageRef, landed, leaving, notes, results, tone, many, line, testId }: Props) {
  const spread = Math.max(...layout.spots.map((s) => Math.abs(s.x)))
  const scrim = {
    '--scrim-w': `${spread + layout.radius * 4.2}px`,
    '--scrim-h': `${layout.captionY - layout.centreY + 90 + layout.radius * 1.9}px`,
    '--scrim-y': `${(layout.centreY + layout.captionY) / 2}px`,
    '--lane': `${layout.lane}px`,
  } as React.CSSProperties
  return (
    <div className={`${styles.overlay} ${leaving ? styles.leaving : ''}`} style={scrim} data-testid={testId}>
      <div className={styles.scrim} />
      <div ref={stageRef} className={styles.stage} aria-hidden />
      {landed && notes.map((note, i) => {
        const spot = layout.spots[i]
        return note && spot && (
          <div
            key={i}
            className={`${styles.note} ${toneClass(note.tone)}`}
            style={{ left: layout.width / 2 + spot.x, top: layout.centreY + spot.y + layout.footY }}
          >
            {note.text}
          </div>
        )
      })}
      <div role="status">
        {landed && (
          <div className={styles.caption} style={{ top: layout.captionY }}>
            {results && (
              <div className={`${styles.results} ${many ? styles.many : ''} ${toneClass(tone)}`}>{results}</div>
            )}
            <div className={styles.line}>{line}</div>
          </div>
        )}
      </div>
    </div>
  )
}
