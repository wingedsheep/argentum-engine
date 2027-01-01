import type { CardSummary } from '@/components/deckbuilder/cardFilter'

let catalog: Promise<CardSummary[]> | null = null

/**
 * Every implemented card (`/api/cards`), downloaded and parsed once per page load and shared by every
 * screen: it is tens of megabytes of JSON, so a second copy costs real time and memory. Treat the
 * list as read-only. Rejects when it can't be loaded, and the next caller tries again.
 */
export function loadCardCatalog(): Promise<CardSummary[]> {
  catalog ??= fetch('/api/cards')
    .then((r) => (r.ok ? (r.json() as Promise<CardSummary[]>) : Promise.reject(new Error(`HTTP ${r.status}`))))
    .catch((error: unknown) => {
      catalog = null
      throw error
    })
  return catalog
}
