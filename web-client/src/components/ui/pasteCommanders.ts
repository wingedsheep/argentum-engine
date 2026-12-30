/**
 * Which cards of a pasted list lead it, kept out of the component so it can be tested on its own.
 *
 * A pasted list may name its commander (a `Commander` header, a site's marker) or not: many sites
 * export a flat list of 100 cards. The text's own designation is the default, and the player can
 * override it with the Paste tab's commander control.
 */
import type { CardSummary } from '../deckbuilder/cardFilter'
import {
  canCardBeCommander,
  canPairAsCommanders,
  deckIdentityOf,
  isWithinIdentity,
} from '../deckbuilder/commanderPairing'

export type CardLookup = (name: string) => CardSummary | undefined

/** A commander the player picked by hand, and the designation in the text it was picked over. */
export interface CommanderOverride {
  readonly over: readonly string[]
  readonly names: readonly string[]
}

const sameNames = (a: readonly string[], b: readonly string[]) =>
  a.length === b.length && a.every((name, i) => name === b[i])

/**
 * The commanders in force: the player's pick, else what the text says. A pick lapses once the text
 * designates someone else (a new list was pasted) or no longer holds a picked card.
 */
export function effectiveCommanders(
  fromText: readonly string[],
  override: CommanderOverride | null,
  cards: Readonly<Record<string, number>>,
): readonly string[] {
  if (!override || !sameNames(override.over, fromText)) return fromText
  return override.names.every((name) => (cards[name] ?? 0) > 0) ? override.names : fromText
}

export interface CommanderOptions {
  /** Cards that can lead the deck and whose colour identity covers all of it. */
  readonly covering: readonly string[]
  /** Cards that can lead a deck, but not this one without a partner or some cuts. */
  readonly others: readonly string[]
}

/**
 * The cards of a list that can be its commander, those whose colours fit the whole deck apart from
 * the rest: a Commander deck usually holds a dozen legends and only a few that could lead it. A
 * display aid only; the server checks the deck against the commander that is chosen.
 */
export function commanderOptions(
  cards: Readonly<Record<string, number>>,
  lookup: CardLookup,
): CommanderOptions {
  const names = Object.keys(cards).filter((name) => (cards[name] ?? 0) > 0)
  const deck = names.map(lookup).filter((card): card is CardSummary => card !== undefined)
  const covering: string[] = []
  const others: string[] = []
  for (const name of names) {
    const card = lookup(name)
    if (!card || !canCardBeCommander(card)) continue
    const identity = deckIdentityOf([card], deck)
    const covers = identity === null || deck.every((c) => isWithinIdentity(c, identity))
    ;(covers ? covering : others).push(name)
  }
  const byName = (a: string, b: string) => a.localeCompare(b)
  return { covering: covering.sort(byName), others: others.sort(byName) }
}

/** The cards of a list that can join [commander] as a second commander (CR 702.124). */
export function partnerOptions(
  commander: string,
  cards: Readonly<Record<string, number>>,
  lookup: CardLookup,
): string[] {
  const first = lookup(commander)
  if (!first) return []
  return Object.keys(cards)
    .filter((name) => {
      const card = name !== commander && (cards[name] ?? 0) > 0 ? lookup(name) : undefined
      return card !== undefined && canPairAsCommanders(first, card)
    })
    .sort((a, b) => a.localeCompare(b))
}
