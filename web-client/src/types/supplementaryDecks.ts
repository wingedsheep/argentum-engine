import type { DeckEntry } from './messages'

/** Outside the main deck and sideboard. Attraction printings determine which lights are lit. */
export interface SupplementaryDecks {
  attractions?: readonly DeckEntry[]
  stickerSheets?: readonly number[]
}

export function supplementaryDecks(deck?: SupplementaryDecks): SupplementaryDecks {
  return {
    ...(deck?.attractions?.length ? { attractions: deck.attractions } : {}),
    ...(deck?.stickerSheets?.length ? { stickerSheets: deck.stickerSheets } : {}),
  }
}

/** Shared links are untrusted. The server still validates sheet numbers, deck size and printings. */
export function parseSupplements(field: string): SupplementaryDecks {
  const data: unknown = JSON.parse(field)
  if (!data || typeof data !== 'object') throw new Error('Invalid supplementary decks')
  const { attractions, stickerSheets } = data as SupplementaryDecks
  if ((attractions !== undefined && (!Array.isArray(attractions) ||
    !attractions.every(row => row && typeof row.name === 'string' &&
      (!row.printing || (typeof row.printing.setCode === 'string' && typeof row.printing.collectorNumber === 'string'))))) ||
    (stickerSheets !== undefined && (!Array.isArray(stickerSheets) || !stickerSheets.every(Number.isInteger)))) {
    throw new Error('Invalid supplementary decks')
  }
  return supplementaryDecks(data as SupplementaryDecks)
}
