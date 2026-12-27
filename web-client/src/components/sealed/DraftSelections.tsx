import { useId, useMemo, useRef, useState } from 'react'
import type { DraftSelections, SealedCardInfo } from '@/types'
import ls from '../draft/limitedScreen.module.css'
import styles from './DraftSelections.module.css'

type Choice = NonNullable<DraftSelections['conspiracies']>[number]
type Counts = Readonly<Record<string, number>>
const basics = new Set(['Plains', 'Island', 'Swamp', 'Mountain', 'Forest'])

/** Build one row per physical card. Ordinals remain stable while the deck is edited. */
function copies(pool: readonly SealedCardInfo[]) {
  const counts = new Map<string, number>()
  return pool.map((card) => {
    const index = counts.get(card.name) ?? 0
    counts.set(card.name, index + 1)
    return { card, index, id: JSON.stringify([card.name, index]) }
  })
}

function accepts(ability: string, card: SealedCardInfo) {
  return card.pregameExile?.includes(ability) ?? false
}

/** The original deck builder and between-games editor submit the same private choices. */
export function useDraftSelections(pool: readonly SealedCardInfo[], deck: Counts, initial?: DraftSelections | null) {
  const dialog = useRef<HTMLDialogElement>(null)
  const listId = useId()
  const rows = useMemo(() => copies(pool), [pool])
  const agendas = rows.filter(({ card }) => card.conspiracy)
  const exileAbilities = useMemo(() => new Set(pool.flatMap((card) => card.pregameExile ?? [])), [pool])
  const sources = rows.filter(({ card, index }) =>
    index === 0 && exileAbilities.has(card.draftAbility ?? '') && (deck[card.name] ?? 0) > 0)
  const [choices, setChoices] = useState<Record<string, Choice | undefined>>(() => Object.fromEntries(
    agendas.map(({ id, card, index }) => [id, initial?.conspiracies?.filter((c) => c.card === card.name)[index]])
  ))
  const [assigned, setAssigned] = useState<Record<string, string | undefined>>(() => {
    const used: Record<string, number> = {}
    const result: Record<string, string> = {}
    for (const [ability, names] of Object.entries(initial?.exiled ?? {})) {
      for (const name of names) {
        const index = used[name] ?? 0
        result[JSON.stringify([name, index])] = ability
        used[name] = index + 1
      }
    }
    return result
  })

  // An agenda names one half of a split card, never the combined name.
  const names = [...new Set(Object.keys(deck).filter((n) => (deck[n] ?? 0) > 0).flatMap((n) => n.split(' // ')))].sort()
  const spelling = new Map(names.map((n) => [n.toLowerCase(), n]))

  const conspiracies: Choice[] = []
  const exiled: Record<string, string[]> = {}
  let reduction = 0
  let error: string | undefined
  const empty = { selections: undefined, reduction, error, control: null }
  if (!agendas.length && !sources.length) return empty
  const counts = new Map<string, number>()
  for (const { card, index } of rows) counts.set(card.name, index + 1)
  const remaining = rows.filter(({ card, index }) =>
    !card.conspiracy && index < (counts.get(card.name) ?? 0) - (deck[card.name] ?? 0))
  const hasBasics = Object.keys(deck).some((n) => basics.has(n) && (deck[n] ?? 0) > 0) ||
    rows.some(({ card }) => /\bBasic\b/.test(card.typeLine) && (deck[card.name] ?? 0) > 0)
  for (const { card, id } of agendas) {
    const choice = choices[id]
    if (!choice) continue
    const chosen = choice.names?.map((n) => spelling.get(n.trim().toLowerCase()) ?? n.trim()) ?? []
    if (chosen.some((n) => !n) || new Set(chosen.map((n) => n.toLowerCase())).size !== chosen.length) {
      error = 'Fill in distinct card names for ' + card.name
    }
    if (hasBasics && card.conspiracy?.excludesBasics) error = 'Remove basic lands to use ' + card.name
    reduction += card.conspiracy?.deckReduction ?? 0
    conspiracies.push({ ...choice, names: chosen })
  }
  const active = new Set(sources.map(({ card }) => card.draftAbility))
  for (const { id, card } of remaining) {
    const ability = assigned[id]
    if (ability && active.has(ability) && accepts(ability, card)) (exiled[ability] ??= []).push(card.name)
  }
  for (const { card } of sources) {
    const count = exiled[card.draftAbility!]?.length ?? 0
    if (card.draftAbility === 'VOLATILE_CHIMERA') {
      if (count && count < 3) error = 'Choose at least three creatures for ' + card.name + ' or clear your choices.'
    } else if (count > (deck[card.name] ?? 0)) error = 'Choose at most one card for each copy of ' + card.name
  }
  const exiledCount = Object.values(exiled).flat().length
  const unused = agendas.length > 0 && conspiracies.length === 0
  const label = agendas.length
    ? `Conspiracies · ${conspiracies.length} of ${agendas.length}${exiledCount ? ` · ${exiledCount} exiled` : ''}`
    : `Pregame exile · ${exiledCount}`
  const control = <>
    <button
      type="button"
      className={`${ls.button} ${unused || error ? styles.attention : ''}`}
      onClick={() => dialog.current?.showModal()}
      title={error ?? (unused ? 'None of your conspiracies will start in the command zone' : undefined)}
    >
      {error ? '⚠ ' : ''}{label}
    </button>
    <dialog ref={dialog} className={styles.modal} aria-label="Pregame choices">
      <div className={styles.top}>
        <h2>Before shuffling</h2>
        <button type="button" className={ls.primary} onClick={() => dialog.current?.close()}>Done</button>
      </div>
      {error && <p role="alert" className={styles.warning}>{error}</p>}
      {agendas.length > 0 && <>
        <p>Check each conspiracy to start it in your command zone. Agenda names stay secret until revealed.</p>
        <datalist id={listId}>{names.map((name) => <option key={name} value={name} />)}</datalist>
        {agendas.map(({ card, id }) => {
          const choice = choices[id]
          const rules = card.conspiracy!
          const set = (value?: Choice) => setChoices((before) => ({ ...before, [id]: value }))
          return <section className={styles.row} key={id}>
            <label>
              <input type="checkbox" checked={!!choice} onChange={(e) => set(e.target.checked ? {
                card: card.name,
                names: Array<string>(rules.hiddenNames ?? 0).fill(''),
                number: rules.numberChoices?.[0] ?? null,
              } : undefined)} />
              <strong>{card.name}</strong>
            </label>
            <p>{card.oracleText}</p>
            {choice?.names?.map((name, index) => <label key={index}>
              Secret name {index + 1}
              <input type="text" list={listId} placeholder="Card name" value={name} onChange={(e) => {
                const updated = [...(choice.names ?? [])]
                updated[index] = e.target.value
                set({ ...choice, names: updated })
              }} />
            </label>)}
            {choice && !!rules.numberChoices?.length && <label>
              Number
              <select value={choice.number ?? rules.numberChoices[0]} onChange={(e) => set({ ...choice, number: Number(e.target.value) })}>
                {rules.numberChoices.map((n) => <option key={n}>{n}</option>)}
              </select>
            </label>}
            {choice && rules.needsEntirePool && (remaining.length > 0 || agendas.length !== conspiracies.length) &&
              <p className={styles.warning}>Your entire pool must start in the library or command zone for this ability to work.</p>}
          </section>
        })}
      </>}
      {sources.map(({ card, id }) => {
        const ability = card.draftAbility!
        const eligible = remaining.filter((r) => accepts(ability, r.card))
        return <section className={styles.row} key={id}>
          <strong>{card.name} × {deck[card.name]}</strong>
          <p>{card.oracleText}</p>
          {eligible.length === 0 ? <p>No matching sideboard cards.</p> : <p>Reveal to exile</p>}
          {eligible.map((row) => {
            const current = assigned[row.id]
            return <label key={row.id}>
              <input type="checkbox" checked={current === ability}
                disabled={!!current && active.has(current) && current !== ability}
                onChange={(e) => setAssigned({ ...assigned, [row.id]: e.target.checked ? ability : undefined })} />
              {row.card.name}
            </label>
          })}
        </section>
      })}
    </dialog>
  </>
  return { control, selections: { conspiracies, exiled }, error, reduction }
}
