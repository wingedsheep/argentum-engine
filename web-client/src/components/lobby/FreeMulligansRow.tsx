import { useState } from 'react'
import { SettingsLabel } from '../ui/SettingsLabel'
import styles from '../ui/GameUI.module.css'
import { MAX_FINITE_MULLIGANS, UNLIMITED_MULLIGANS } from './freeMulligans'
import lobby from './Lobby.module.css'

export function FreeMulligansRow({ count, onChange }: {
  count: number | undefined
  onChange: (count: number) => void
}) {
  const [draft, setDraft] = useState<string | null>(null)
  const custom = count != null && count > 2
  return (
    <div className={styles.settingsRow}>
      <SettingsLabel topicId="mulligan">Free mulligans</SettingsLabel>
      <div className={styles.variantGroup}>
        <div className={styles.settingsButtons} role="group" aria-label="Free mulligans per player">
          {[0, 1, 2, UNLIMITED_MULLIGANS].map((value) => (
            <button
              key={value}
              type="button"
              className={`${styles.settingsButton} ${count === value ? styles.settingsButtonActive : ''}`}
              aria-pressed={count === value}
              onClick={() => onChange(value)}
            >
              {value === UNLIMITED_MULLIGANS ? 'Unlimited' : value}
            </button>
          ))}
          <input
            className={`${styles.settingsButton} ${lobby.mulliganCount} ${custom ? styles.settingsButtonActive : ''}`}
            type="number"
            inputMode="numeric"
            aria-label="Custom number of free mulligans"
            min={0}
            max={MAX_FINITE_MULLIGANS}
            step={1}
            placeholder="Custom"
            value={draft ?? (custom ? count : '')}
            onChange={(event) => setDraft(event.target.value)}
            onBlur={(event) => {
              const input = event.currentTarget
              if (draft != null && input.value !== '' && input.validity.valid && input.valueAsNumber !== count) {
                onChange(input.valueAsNumber)
              }
              setDraft(null)
            }}
            onKeyDown={(event) => {
              if (event.key === 'Enter') {
                event.preventDefault()
                if (event.currentTarget.reportValidity()) event.currentTarget.blur()
              }
              if (event.key === 'Escape') setDraft(null)
            }}
          />
        </div>
        <div className={styles.variantCaption}>
          {count == null
            ? 'Default is 0 in duels and 1 with three or more players.'
            : count === UNLIMITED_MULLIGANS
              ? 'Everyone can redraw until they keep a full hand.'
              : 'Each player bottoms one card per mulligan beyond this limit.'}
        </div>
      </div>
    </div>
  )
}
