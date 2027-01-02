import type { CSSProperties, ReactNode } from 'react'
import styles from './Prompt.module.css'

/**
 * Picks the number a cast asks for before anything else: X, extra mana, life, blight.
 *
 * It sits low over the player's own hand rather than in the middle, because what X should be is
 * usually read off the creatures in play.
 */
export function AmountDialog({
  title, source, label, value, min, max, onChange, children, onCancel, onConfirm, confirmLabel, blockBoard = false,
}: {
  title: string
  source: ReactNode
  label: string
  value: number
  min: number
  max: number
  onChange: (value: number) => void
  /** What the chosen number costs or does, and why it can't go higher. */
  children?: ReactNode
  onCancel: () => void
  onConfirm: () => void
  confirmLabel: string
  /** Lightly dim the board and hold its clicks until the number is settled. */
  blockBoard?: boolean
}) {
  const fill = max > min ? ((value - min) / (max - min)) * 100 : 0
  return (
    <div className={styles.amountLayer} data-block={blockBoard || undefined}>
      <div className={styles.dialog} role="dialog" aria-label={title}>
        <h2 className={styles.dialogTitle}>{title}</h2>
        <p className={styles.dialogSource}>{source}</p>

        <div className={styles.dialogValue}>
          <span>{label}</span>
          <strong>{value}</strong>
        </div>

        <div className={styles.sliderRow}>
          <button type="button" className={styles.step} aria-label="One less"
            onClick={() => onChange(value - 1)} disabled={value <= min}>−</button>
          <input
            type="range"
            aria-label={title}
            min={min}
            max={max}
            value={value}
            disabled={max <= min}
            onChange={(e) => onChange(parseInt(e.target.value, 10))}
            className={styles.slider}
            style={{ '--fill': `${fill}%` } as CSSProperties}
          />
          <button type="button" className={styles.step} aria-label="One more"
            onClick={() => onChange(value + 1)} disabled={value >= max}>+</button>
        </div>

        {children}

        <div className={styles.dialogButtons}>
          <button type="button" onClick={onCancel} className={styles.secondary}>Cancel</button>
          <button type="button" onClick={onConfirm} className={styles.primary}>{confirmLabel}</button>
        </div>
      </div>
    </div>
  )
}
