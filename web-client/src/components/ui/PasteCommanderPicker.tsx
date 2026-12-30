/**
 * The Paste tab's commander control: which card of the pasted list leads it, and its partner when
 * the list holds one. Shown under Commander rules, or when the list names a commander itself.
 */
import { useMemo } from 'react'
import { type CardLookup, commanderOptions, partnerOptions } from './pasteCommanders'
import styles from './DeckPicker.module.css'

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
  const { covering, others } = useMemo(() => commanderOptions(cards, lookup), [cards, lookup])
  const first = commanders[0]
  const second = commanders[1]
  const partners = useMemo(
    () => (first ? partnerOptions(first, cards, lookup) : []),
    [first, cards, lookup],
  )
  // A designation the options don't offer (a card that can't lead a deck) still has to show as what
  // is selected: the deck's issues list says what is wrong with it.
  const unlisted = first && !covering.includes(first) && !others.includes(first) ? first : null
  const unlistedPartner = second && !partners.includes(second) ? second : null
  const hasOptions = covering.length > 0 || others.length > 0 || unlisted !== null

  if (loading && !first) {
    return <p className={styles.helperText} role="status">Finding the cards that can be your commander…</p>
  }
  if (!hasOptions) {
    return (
      <p className={styles.commanderHint} role="status">
        No card in this list can be a commander. Add a legendary creature, or a legendary Vehicle or
        Spacecraft with power and toughness.
      </p>
    )
  }

  const chooseFirst = (name: string) => {
    if (!name) return onChange([])
    const keepsPartner = second && second !== name && partnerOptions(name, cards, lookup).includes(second)
    onChange(keepsPartner ? [name, second] : [name])
  }

  return (
    <div className={styles.commander} data-missing={(required && !first) || undefined}>
      <label className={styles.commanderField}>
        <span className={styles.commanderLabel}><span aria-hidden>♛</span> Commander</span>
        <select
          className={styles.commanderSelect}
          value={first ?? ''}
          onChange={(e) => chooseFirst(e.target.value)}
          disabled={disabled}
          data-testid="paste-commander"
        >
          <option value="">{required ? 'Choose your commander…' : 'None'}</option>
          {unlisted && <option value={unlisted}>{unlisted}</option>}
          {covering.length > 0 && (
            <optgroup label="Fits this deck’s colours">
              {covering.map((name) => <option key={name} value={name}>{name}</option>)}
            </optgroup>
          )}
          {others.length > 0 && (
            <optgroup label="Deck has cards outside its colours">
              {others.map((name) => <option key={name} value={name}>{name}</option>)}
            </optgroup>
          )}
        </select>
      </label>
      {first && (partners.length > 0 || unlistedPartner) && (
        <label className={styles.commanderField}>
          <span className={styles.commanderLabel}>Second commander</span>
          <select
            className={styles.commanderSelect}
            value={second ?? ''}
            onChange={(e) => onChange(e.target.value ? [first, e.target.value] : [first])}
            disabled={disabled}
            data-testid="paste-second-commander"
          >
            <option value="">None</option>
            {unlistedPartner && <option value={unlistedPartner}>{unlistedPartner}</option>}
            {partners.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        </label>
      )}
      {required && !first && (
        <p className={styles.commanderHint} role="status">
          This lobby plays Commander, and the list doesn’t say which card is your commander.
        </p>
      )}
    </div>
  )
}
