import { useEffect, useRef, useState } from 'react'
import { useGameStore } from '@/store/gameStore'
import { STOPPABLE_STEPS } from '@/store/preferencesStore'
import { StepShortNames, type Step } from '@/types'
import { MODE_OPTIONS } from './priorityModes'
import css from './PriorityControls.module.css'

export function PriorityControls() {
  const mode = useGameStore(s => s.priorityMode)
  const pending = useGameStore(s => s.stopsPending)
  const [open, setOpen] = useState(false)
  const option = MODE_OPTIONS.find(o => o.value === mode)!
  return (
    <>
      <button type="button" data-learn="priority-mode" className={css.mode} data-mode={mode}
        title={option.hint} aria-haspopup="dialog" onClick={() => setOpen(true)}>
        {option.label}{pending ? ' …' : ' ▾'}
      </button>
      {open && <PriorityDialog onClose={() => setOpen(false)} />}
    </>
  )
}

/** A separate control so the icon row clears the hand even on a narrow phone. */
export function NextResponseButton() {
  const fast = useGameStore(s => s.priorityMode === 'fast')
  const armed = useGameStore(s => s.nextResponseArmed)
  const toggle = useGameStore(s => s.toggleNextResponse)
  if (!fast) return null
  return (
    <button type="button" className={css.next} aria-pressed={armed} onClick={toggle}
      aria-label="Next response"
      title={armed ? 'Cancel next response' : 'Pause once for an opponent’s spell or ability this turn'}>
      {armed ? '✓ Armed' : 'Next response'}
    </button>
  )
}

export function PriorityDialog({ initialStep, onClose }: { initialStep?: Step; onClose: () => void }) {
  const dialog = useRef<HTMLDialogElement>(null)
  const mode = useGameStore(s => s.priorityMode)
  const select = useGameStore(s => s.setPriorityMode)
  const stops = useGameStore(s => s.stopOverrides)
  const toggle = useGameStore(s => s.toggleStopOverride)
  const pending = useGameStore(s => s.stopsPending)
  const [editing, setEditing] = useState(initialStep != null)
  useEffect(() => {
    const node = dialog.current!
    node.showModal()
    return () => node.close()
  }, [])

  const steps = initialStep ? [initialStep] : STOPPABLE_STEPS
  const title = editing ? 'Step stops' : 'Priority mode'
  return (
    <dialog ref={dialog} className={css.dialog} aria-label={title} onCancel={onClose}
      onClick={e => { e.stopPropagation(); if (e.target === e.currentTarget) onClose() }}>
      <div className={css.inner}>
        <header className={css.header}>
          <h2>{title}</h2>
          <button type="button" onClick={onClose}>Done</button>
        </header>
        {editing ? (
          <>
            <p>Stops carry over to future games. In Fast, a marked step pauses for every response, even over a yield.</p>
            <div className={css.grid}>
              <span role="status">{pending ? 'Saving…' : 'Step'}</span>
              <span>My turn</span><span>Opponent</span>
              {steps.map(step => (
                <div className={css.row} key={step}>
                  <span>{StepShortNames[step]}</span>
                  {([true, false] as const).map(mine => (
                    <label key={String(mine)}>
                      <input type="checkbox" aria-label={StepShortNames[step] + (mine ? ' on my turn' : ' on opponent turn')}
                        checked={stops[mine ? 'myTurnStops' : 'opponentTurnStops'].includes(step)}
                        onChange={() => toggle(step, mine)} />
                    </label>
                  ))}
                </div>
              ))}
            </div>
          </>
        ) : (
          <>
            {MODE_OPTIONS.map(({ value, label, hint }) => (
              <button type="button" key={value} className={css.choice} aria-pressed={mode === value}
                onClick={() => { if (mode !== value) select(value); onClose() }}>
                <strong>{label}{value === mode ? ' ✓' : ''}</strong>
                <span>{hint}</span>
              </button>
            ))}
            <p>In Fast, use <strong>Next response</strong> to pause once for an opponent’s spell or ability this turn. Press again to cancel.</p>
            <button type="button" className={css.edit} onClick={() => setEditing(true)}>Edit step stops</button>
          </>
        )}
      </div>
    </dialog>
  )
}
