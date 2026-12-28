import { useEffect, useRef, useState } from 'react'
import { supplementaryDecks, type SupplementaryDecks } from '@/types/supplementaryDecks'
import styles from './SupplementPicker.module.css'

interface Face {
  collectorNumber: string
  lights: number[]
  imageUri: string
}

interface Catalog {
  attractions: { name: string; faces: Face[] }[]
  stickerSheets: { number: number; name: string; imageUri: string }[]
}

export function SupplementButton({ value, onClick }: { value: SupplementaryDecks; onClick: () => void }) {
  const count = (value.attractions?.length ?? 0) + (value.stickerSheets?.length ?? 0)
  return (
    <button type="button" className={styles.open} onClick={onClick}>
      Attractions &amp; sticker sheets <span>{count || '+'}</span>
    </button>
  )
}

export function SupplementPicker({ value, focus, onChange, onClose }: {
  value: SupplementaryDecks
  focus: string
  onChange: (value: SupplementaryDecks) => void
  onClose: () => void
}) {
  const dialog = useRef<HTMLDialogElement>(null)
  const [catalog, setCatalog] = useState<Catalog>()
  const [error, setError] = useState(false)
  const [sheets, setSheets] = useState(!focus && !value.attractions?.length && !!value.stickerSheets?.length)
  const [query, setQuery] = useState(focus)
  const [preview, setPreview] = useState<string>()
  const { attractions = [], stickerSheets = [] } = value

  useEffect(() => {
    const modal = dialog.current!
    modal.showModal()
    const abort = new AbortController()
    fetch('/api/unfinity', { signal: abort.signal })
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json() as Promise<Catalog>
      })
      .then(setCatalog)
      .catch(() => { if (!abort.signal.aborted) setError(true) })
    return () => { abort.abort(); modal.close() }
  }, [])

  const matches = (name: string) => name.toLowerCase().includes(query.trim().toLowerCase())
  const options = sheets ? catalog?.stickerSheets : catalog?.attractions
  const selectTab = (next: boolean) => { setSheets(next); setQuery(''); setPreview(undefined) }
  const setAttraction = (name: string, face?: Face) => {
    const rest = attractions.filter(entry => entry.name !== name)
    onChange(supplementaryDecks({
      ...value,
      attractions: face ? [...rest, { name, printing: { setCode: 'UNF', collectorNumber: face.collectorNumber } }] : rest,
    }))
  }
  return (
    <dialog ref={dialog} className={styles.dialog} aria-label="Attractions and sticker sheets"
      onCancel={event => { event.preventDefault(); if (preview) setPreview(undefined); else onClose() }}>
      <header>
        <h2>Attractions &amp; sticker sheets</h2>
        <button className={styles.done} onClick={onClose}>Done</button>
      </header>
      <div className={styles.tabs}>
        <button aria-pressed={!sheets} onClick={() => selectTab(false)}>Attractions · {attractions.length}</button>
        <button aria-pressed={sheets} onClick={() => selectTab(true)}>Sticker sheets · {stickerSheets.length}</button>
      </div>
      <p>{sheets
        ? 'Choose at least 10 different sheets to use stickers. Each game starts with three at random.'
        : 'Choose at least 10 different Attractions to build a deck. Pick the lit numbers for each printing.'}</p>
      <div className={styles.tools}>
        <input type="search" aria-label="Filter by name" placeholder="Filter by name" value={query}
          onChange={event => setQuery(event.target.value)} />
        <button disabled={sheets ? !stickerSheets.length : !attractions.length}
          onClick={() => onChange(supplementaryDecks(sheets ? { attractions } : { stickerSheets }))}>Clear {sheets ? 'sheets' : 'Attractions'}</button>
      </div>
      <div key={sheets ? 'sheets' : 'attractions'} className={styles.grid}>
        {options && !options.some(row => matches(row.name)) && <p>No matches found.</p>}
        {error ? <p role="alert">Could not load the catalog. Close and reopen to retry.</p> : !catalog
          ? <p>Loading…</p>
          : sheets ? catalog.stickerSheets.filter(row => matches(row.name)).map(({ name, number, imageUri }) => {
            const selected = stickerSheets.includes(number)
            return (
              <article key={number}>
                <button className={styles.art} aria-label={'Preview ' + name} onClick={() => setPreview(imageUri)}>
                  <img src={imageUri} alt="" loading="lazy" />
                </button>
                <button aria-pressed={selected} onClick={() => onChange(supplementaryDecks({
                  ...value, stickerSheets: selected ? stickerSheets.filter(n => n !== number) : [...stickerSheets, number],
                }))}>{selected ? '✓ ' : '+ '}{name}</button>
              </article>
            )
          }) : catalog.attractions.filter(row => matches(row.name)).map(({ name, faces }) => {
            const entry = attractions.find(card => card.name === name)
            const face = faces.find(f => f.collectorNumber === entry?.printing?.collectorNumber) ?? faces[0]
            if (!face) return null
            return (
              <article key={name}>
                <button className={styles.art} aria-label={'Preview ' + name} onClick={() => setPreview(face.imageUri)}>
                  <img src={face.imageUri} alt="" loading="lazy" />
                </button>
                <button aria-pressed={!!entry} onClick={() => setAttraction(name, entry ? undefined : face)}>
                  {entry ? '✓ ' : '+ '}{name}
                </button>
                <select aria-label={'Lights for ' + name} value={face.collectorNumber}
                  onChange={event => setAttraction(name, faces.find(f => f.collectorNumber === event.target.value))}>
                  {faces.map(f => <option key={f.collectorNumber} value={f.collectorNumber}>
                    {f.lights.join(' · ')} (#{f.collectorNumber})
                  </option>)}
                </select>
              </article>
            )
          })}
      </div>
      {preview && <button className={styles.preview} onClick={() => setPreview(undefined)} aria-label="Close preview">
        <img src={preview} alt="Card preview" />
      </button>}
    </dialog>
  )
}
