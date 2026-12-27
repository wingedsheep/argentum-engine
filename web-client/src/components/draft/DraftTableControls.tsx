import type { DraftTableView } from '@/types'
import { ManaSymbol } from '../ui/ManaSymbols'
import ls from './limitedScreen.module.css'
import styles from './DraftTableControls.module.css'

const colorSymbols: Readonly<Record<string, string>> = { WHITE: 'W', BLUE: 'U', BLACK: 'B', RED: 'R', GREEN: 'G' }

interface Props {
  table: DraftTableView
  hasPack: boolean
  onChoose: (index: number) => void
}

/** Choices and history are private to the viewing seat. Only the server knows the other packs. */
export function DraftTableControls({ table, hasPack, onChoose }: Props) {
  const { entries, faceUp, prompt, actions, notes = [] } = table
  const latest = entries.at(-1)
  if (!prompt && !actions.length && !latest && !faceUp.length && !notes.length) return null

  return (
    <section className={styles.table} data-choosing={!hasPack && !!actions.length} aria-label="Draft abilities">
      {prompt && <h3 role="status">{prompt}</h3>}
      {actions.length > 0 && (
        <div className={styles.actions}>
          {actions.map((action, index) => (
            <button type="button" key={index} className={ls.button} onClick={() => onChoose(index)}>
              {colorSymbols[action]
                ? <><ManaSymbol symbol={colorSymbols[action]} size={18} />{action[0]}{action.slice(1).toLowerCase()}</>
                : action}
            </button>
          ))}
        </div>
      )}
      <div className={styles.row}>
        <details className={styles.details}>
          <summary>Draft table</summary>
          {faceUp.length > 0 && <h4>Face up</h4>}
          {faceUp.map((line, i) => <p key={i}>{line}</p>)}
          {notes.length > 0 && <h4>Draft notes</h4>}
          {notes.map((line, i) => <p key={i}>{line}</p>)}
          {entries.length > 0 && <h4>Recent events</h4>}
          {[...entries].reverse().map((line, i) => <p key={i}>{line}</p>)}
        </details>
        <span className={styles.latest} aria-live="polite">{latest}</span>
      </div>
    </section>
  )
}
