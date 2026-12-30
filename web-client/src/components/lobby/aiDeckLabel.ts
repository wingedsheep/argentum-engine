/** How an AI seat's deck choice is named on the lobby roster. */
import { commandersOf } from '@/store/deckLibrary'
import type { AiDeckSpecView } from '@/types'

/** The commanders a hand-picked AI deck is led by: none, one, or a partner pair. */
export function aiDeckCommanders(aiDeck: AiDeckSpecView | null | undefined): string[] {
  return aiDeck?.kind === 'deck' ? commandersOf(aiDeck) : []
}

/**
 * The roster-row summary: what this seat is bringing, short enough to sit beside a name. A
 * Commander deck is known by who leads it, so there the commanders are the name — a legend's
 * title after the comma is left off, and the row's tooltip has the full names.
 */
export function aiDeckSummary(aiDeck: AiDeckSpecView | null | undefined, commanderRules = false): string {
  if (!aiDeck) return 'Auto'
  switch (aiDeck.kind) {
    case 'sets':
      return aiDeck.setCodes?.length ? aiDeck.setCodes.join(', ') : 'Auto'
    case 'deck': {
      const leaders = commanderRules ? aiDeckCommanders(aiDeck).map((name) => name.split(',')[0]) : []
      const name = leaders.length > 0 ? `♛ ${leaders.join(' + ')}` : (aiDeck.label ?? 'Chosen deck')
      return aiDeck.cardCount ? `${name} (${aiDeck.cardCount})` : name
    }
    default:
      return 'Auto'
  }
}
