/**
 * The Paste tab's commander choice: which card of the pasted list leads it, and its partner when
 * the list holds one. Cards are offered by their art, because that is how players know their
 * commander; once chosen, it takes the panel's banner. Shown under Commander rules, or when the
 * list names a commander itself.
 */
import { useMemo, useState } from 'react'
import { ManaSymbol } from './ManaSymbols'
import { COLOR_PIP_SYMBOL } from './DeckSummary'
import { heroArtUrl } from '../deck/DeckTile'
import { type CardLookup, commanderOptions, partnerOptions } from './pasteCommanders'
import styles from './PasteCommanderPicker.module.css'

const COLOR_ORDER = ['WHITE', 'BLUE', 'BLACK', 'RED', 'GREEN']

export function PasteCommanderPicker({
  cards,
  lookup,
  loading,
  commanders,
  required,
  disabled,
  onChange,
}: {
  cards: Readonly<Record<string, number>>
  lookup: CardLookup
  /** The card catalogue hasn't arrived, so which cards can lead a deck isn't known yet. */
  loading: boolean
  commanders: readonly string[]
  /** The lobby plays Commander rules, so the deck can't be played without one. */
  required: boolean
  disabled: boolean
  onChange: (commanders: string[]) => void
}) {
  /** Which commander the open list is choosing, when one is already set. */
  const [choosing, setChoosing] = useState<'first' | 'second' | null>(null)
  const [showOthers, setShowOthers] = useState(false)
  const { covering, others } = useMemo(() => commanderOptions(cards, lookup), [cards, lookup])
  const first = commanders[0]
  const second = commanders[1]
  const partners = useMemo(
    () => (first ? partnerOptions(first, cards, lookup) : []),
    [first, cards, lookup],
  )

  const chooseFirst = (name: string) => {
    const keepsPartner =
      second !== undefined && second !== name && partnerOptions(name, cards, lookup).includes(second)
    onChange(keepsPartner ? [name, second] : [name])
    setChoosing(null)
  }

  if (first && choosing === null) {
    return (
      <section className={styles.panel} aria-label="Commander">
        <Banner
          name={first}
          lookup={lookup}
          action="Change"
          actionLabel="Change commander"
          disabled={disabled}
          onAction={() => setChoosing('first')}
        />
        {second ? (
          <Banner
            name={second}
            lookup={lookup}
            action="Remove"
            actionLabel="Remove second commander"
            disabled={disabled}
            onAction={() => onChange([first])}
          />
        ) : partners.length > 0 && (
          <button
            type="button"
            className={styles.textButton}
            onClick={() => setChoosing('second')}
            disabled={disabled}
            data-testid="paste-second-commander"
          >
            Add a second commander
          </button>
        )}
      </section>
    )
  }

  if (loading) {
    return (
      <section className={styles.panel} aria-label="Commander">
        <h4 className={styles.title}>Choose your commander</h4>
        <p className={styles.hint} role="status">Finding the cards that can lead this deck…</p>
      </section>
    )
  }

  if (first && choosing === 'second') {
    return (
      <section className={styles.panel} aria-label="Second commander">
        <Heading title="Choose a second commander" onCancel={() => setChoosing(null)} />
        <OptionList
          names={partners}
          lookup={lookup}
          selected={second}
          disabled={disabled}
          onPick={(name) => { onChange([first, name]); setChoosing(null) }}
        />
      </section>
    )
  }

  if (covering.length + others.length === 0) {
    return (
      <section className={styles.panel} aria-label="Commander" data-attention={required || undefined}>
        <h4 className={styles.title}>No commander in this list</h4>
        <p className={styles.hint} role="status">
          Add a legendary creature, or a legendary Vehicle or Spacecraft with power and toughness.
        </p>
      </section>
    )
  }

  // With nothing in the deck's colours, the rest are the whole answer rather than a footnote.
  const othersOpen = showOthers || covering.length === 0
  return (
    <section
      className={styles.panel}
      aria-label="Commander"
      data-attention={(required && !first) || undefined}
      data-testid="paste-commander"
    >
      <Heading
        title="Choose your commander"
        onCancel={first ? () => setChoosing(null) : undefined}
      />
      {!first && <p className={styles.hint}>Your list doesn’t say which card leads the deck.</p>}
      <div className={styles.scroll}>
        <OptionList names={covering} lookup={lookup} selected={first} disabled={disabled} onPick={chooseFirst} />
        {others.length > 0 && (othersOpen ? (
          <>
            <p className={styles.groupLabel}>Don’t cover all of the deck’s colours</p>
            <OptionList names={others} lookup={lookup} selected={first} disabled={disabled} onPick={chooseFirst} />
          </>
        ) : (
          <button type="button" className={styles.textButton} onClick={() => setShowOthers(true)}>
            Show {others.length} other{others.length === 1 ? '' : 's'}
          </button>
        ))}
      </div>
    </section>
  )
}

function Heading({ title, onCancel }: { title: string; onCancel?: (() => void) | undefined }) {
  return (
    <div className={styles.heading}>
      <h4 className={styles.title}>{title}</h4>
      {onCancel && <button type="button" className={styles.textButton} onClick={onCancel}>Cancel</button>}
    </div>
  )
}

function artStyle(name: string, lookup: CardLookup) {
  const url = heroArtUrl(lookup(name) ?? null)
  // Quoted: a card name can contain an apostrophe, which breaks an unquoted url().
  return url ? { backgroundImage: `url("${url}")` } : undefined
}

function Identity({ name, lookup }: { name: string; lookup: CardLookup }) {
  const identity = lookup(name)?.colorIdentity ?? []
  const colors = COLOR_ORDER.filter((color) => identity.includes(color))
  return (
    <span className={styles.identity}>
      {colors.length > 0
        ? colors.map((color) => <ManaSymbol key={color} symbol={COLOR_PIP_SYMBOL[color] ?? 'C'} size={14} />)
        : <ManaSymbol symbol="C" size={14} />}
    </span>
  )
}

/** A chosen commander, under its own art. */
function Banner({
  name, lookup, action, actionLabel, disabled, onAction,
}: {
  name: string
  lookup: CardLookup
  action: string
  actionLabel: string
  disabled: boolean
  onAction: () => void
}) {
  return (
    <div className={styles.banner} style={artStyle(name, lookup)} data-testid="chosen-commander">
      <div className={styles.bannerText}>
        <span className={styles.bannerName}>{name}</span>
        <span className={styles.bannerMeta}>Commander <Identity name={name} lookup={lookup} /></span>
      </div>
      <button
        type="button"
        className={styles.bannerAction}
        onClick={onAction}
        disabled={disabled}
        aria-label={actionLabel}
      >
        {action}
      </button>
    </div>
  )
}

function OptionList({
  names, lookup, selected, disabled, onPick,
}: {
  names: readonly string[]
  lookup: CardLookup
  selected: string | undefined
  disabled: boolean
  onPick: (name: string) => void
}) {
  return (
    <ul className={styles.options}>
      {names.map((name) => (
        <li key={name}>
          <button
            type="button"
            className={styles.option}
            aria-pressed={name === selected}
            onClick={() => onPick(name)}
            disabled={disabled}
          >
            <span className={styles.thumb} style={artStyle(name, lookup)} aria-hidden />
            <span className={styles.optionName}>{name}</span>
            <Identity name={name} lookup={lookup} />
          </button>
        </li>
      ))}
    </ul>
  )
}
