/**
 * The paste box's text ↔ deck conversion, kept out of the component so it can be tested on its own.
 *
 * The lobby picker accepts the same Arena / Moxfield / plain-text shapes as the deckbuilder's
 * import — it delegates the line parsing to {@link parseArenaDeckList} — and adds two things the
 * textarea has always tolerated: a bare card name meaning one copy, and rendering a deck back out
 * for editing.
 */
import {
  type ParsedEntry,
  designatedCommanders,
  inferCommanders,
  parseArenaDeckList,
} from '@/components/deckbuilder/parseArenaDeck'
import { stripCommanderFromCards } from '@/store/deckLibrary'
import type { CardSummary } from '@/components/deckbuilder/cardFilter'

export interface ParsedPaste {
  cards: Record<string, number>
  /**
   * The `Sideboard` / `SB:` section, card name → copies. The constructed sideboard lives
   * "outside the game" (CR 400.11a) and is only reachable through wish effects, so it is kept
   * apart from `cards` rather than merged in — merging it would deal the sideboard into the
   * library and inflate the deck past its legal size.
   */
  sideboard: Record<string, number>
  /** The first card under a `Companion` header — the deck's companion (CR 702.139), also on `sideboard`. */
  companion?: string
  /**
   * The deck's commander, or both of a partner pair (CR 702.124) — still counted in `cards`. From a
   * `Commander` section, or one an export left implicit (see {@link inferCommanders}).
   */
  commanders: string[]
  deckName?: string
}

export interface PasteOptions {
  /** Whether the deck is for a Commander game, so a commander may be read off an implicit block. */
  readonly commanderDeck?: boolean
  /** Card lookup by name, as the catalogue spells it. Without one only an explicit section counts. */
  readonly lookup?: (name: string) => CardSummary | undefined
}

export function parseDeckText(text: string, options: PasteOptions = {}): ParsedPaste {
  // Delegate to the shared Arena/Moxfield/plain-text parser so section headers
  // (`About`, `Deck`, `Sideboard`, …) and Arena's `Name <deck-name>` metadata
  // line don't end up as bogus card entries.
  const lookup = options.lookup ?? (() => undefined)
  const { parsed } = inferCommanders(parseArenaDeckList(text), {
    commanderFormat: options.commanderDeck ?? false,
    lookup,
  })
  // The designation is matched against the deck by name, so a commander is counted as spelled there.
  const canonical = (name: string) => lookup(name)?.name ?? name
  const cards: Record<string, number> = {}
  const sideboard: Record<string, number> = {}
  // A commander is counted among the deck's cards as well as designated; a companion
  // starts outside the game (CR 702.139a), so it rides on the sideboard. A maybeboard is dropped.
  for (const entry of parsed.commander) {
    const name = canonical(entry.name)
    cards[name] = (cards[name] ?? 0) + entry.count
  }
  for (const entry of parsed.entries) {
    cards[entry.name] = (cards[entry.name] ?? 0) + entry.count
  }
  for (const entry of [...parsed.sideboard, ...parsed.companion]) {
    sideboard[entry.name] = (sideboard[entry.name] ?? 0) + entry.count
  }
  // Tolerate the "bare card name = 1 copy" shorthand the old parser supported, since the
  // picker's textarea never required a leading count. Read `cleaned`, not `raw`: `raw` still
  // carries the `SB:` prefix and any Moxfield decorations, which would become part of the card
  // name and then fail to resolve. The rescued line stays on whichever board it was written under.
  const bareCommanders: ParsedEntry[] = []
  for (const err of parsed.errors) {
    if (err.reason !== 'unrecognised line format') continue
    const name = err.cleaned.trim()
    if (!name) continue
    if (err.section === 'excluded') continue
    const board = err.section === 'side' || err.section === 'companion' ? sideboard : cards
    if (err.section === 'commander') {
      const commander = canonical(name)
      cards[commander] = (cards[commander] ?? 0) + 1
      bareCommanders.push({ count: 1, name: commander, raw: err.raw, line: err.line })
      continue
    }
    board[name] = (board[name] ?? 0) + 1
  }
  const companion = parsed.companion[0]?.name
  return {
    cards,
    sideboard,
    ...(companion ? { companion } : {}),
    commanders: designatedCommanders([...parsed.commander, ...bareCommanders], canonical),
    ...(parsed.deckName !== undefined ? { deckName: parsed.deckName } : {}),
  }
}

function formatDeckLines(cards: Record<string, number>): string {
  return Object.entries(cards)
    .filter(([, n]) => n > 0)
    .map(([name, n]) => `${n} ${name}`)
    .join('\n')
}

/**
 * Render a deck back into the paste textarea. Its commanders — counted in [cards], as everywhere in
 * the picker — come first under a `Commander` header, both of them for a partner pair. A companion is emitted under a `Companion` header
 * and the rest of the sideboard under a `Sideboard`
 * header — the same shape {@link parseDeckText} reads — so editing a saved deck that has one
 * round-trips instead of silently dropping it.
 */
export function formatDeckText(
  cards: Record<string, number>,
  sideboard?: Record<string, number>,
  companion?: string | null,
  commanders: readonly string[] = [],
): string {
  const leaders = commanders.filter((name) => (cards[name] ?? 0) > 0)
  const main = formatDeckLines(stripCommanderFromCards(cards, ...leaders))
  // A companion is written under its own `Companion` header (one copy taken off the sideboard),
  // so the paste reads it back as the deck's companion.
  const board = { ...(sideboard ?? {}) }
  const hasCompanion = !!companion && (board[companion] ?? 0) > 0
  if (hasCompanion) board[companion!] = board[companion!]! - 1
  const side = formatDeckLines(board)
  const parts = leaders.length > 0
    ? [`Commander\n${leaders.map((name) => `1 ${name}`).join('\n')}`, `Deck\n${main}`]
    : [main]
  if (hasCompanion) parts.push(`Companion\n1 ${companion}`)
  if (side) parts.push(`Sideboard\n${side}`)
  return parts.join('\n\n')
}
