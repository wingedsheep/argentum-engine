import type { ClientGameState, EntityId } from '@/types'

/**
 * The DOM node a permanent is drawn as, on any battlefield the viewer can see.
 *
 * Scoped to the battlefield zones so it can't latch onto the same card id rendered somewhere else —
 * a hover preview, a zone browser, the graveyard pile it lands in after it dies.
 *
 * Overlays anchored to a permanent have to re-read this rather than remember a position: the board
 * reflows whenever a card leaves it, and the solver resizes every remaining card around the gap.
 * A remembered point doesn't just go stale, it becomes wrong — the neighbour that slid into the
 * vacated slot is now sitting under a number that belongs to a different card.
 */
export function battlefieldCardElement(cardId: string): Element | null {
  if (typeof document === 'undefined') return null
  return document.querySelector(`[data-zone$="-battlefield"] [data-card-id="${cardId}"]`)
}

/** The badge, orb or rail chip a player is drawn as. */
export function playerAnchorElement(playerId: string): Element | null {
  return document.querySelector(`[data-player-id="${playerId}"]`)
}

/**
 * Find the battlefield permanent that "owns" this card — either the creature the card
 * is attached to (auras, equipment), or the permanent whose linked-exile list contains
 * the card (e.g., Keen-Eyed Curator). Returns null if the card isn't parented.
 */
function findParentHost(cardId: EntityId, gameState: ClientGameState): EntityId | null {
  const card = gameState.cards[cardId]
  if (card?.attachedTo) return card.attachedTo
  // Linked exile has no reverse pointer on the exiled card — scan the cards map.
  for (const c of Object.values(gameState.cards)) {
    if (c.linkedExile?.includes(cardId)) return c.id
  }
  return null
}

/**
 * Multiplayer: a card on a slid-away opponent board has an off-viewport anchor —
 * remap it to its controller's rail chip (which carries `data-player-id`) so whatever points at it
 * says "whose" instead of pointing off the screen edge.
 * In a 2-player game nothing is off-screen and this is a no-op.
 */
function onScreenAnchor(element: Element, cardId: EntityId, gameState: ClientGameState | null): Element {
  if (!gameState || gameState.players.length <= 2) return element
  const rect = element.getBoundingClientRect()
  const x = rect.left + rect.width / 2
  if (x >= -4 && x <= window.innerWidth + 4) return element
  const controller = gameState.cards[cardId]?.controllerId
  return (controller && playerAnchorElement(controller)) || element
}

/**
 * The node to point at for a card. Falls back to the card's parent host when the
 * attachment/linked-exile is collapsed and not rendered directly in the DOM — without the
 * fallback, arrows silently drop for targets inside a collapsed stack.
 */
export function cardAnchorElement(cardId: EntityId, gameState: ClientGameState | null): Element | null {
  const direct = document.querySelector(`[data-card-id="${cardId}"]`)
  if (direct) return onScreenAnchor(direct, cardId, gameState)
  const parentId = gameState && findParentHost(cardId, gameState)
  const parent = parentId && document.querySelector(`[data-card-id="${parentId}"]`)
  return parent ? onScreenAnchor(parent, parentId, gameState) : null
}

/** The node to point at for anything that can be a target: a player, or a card in any zone on screen. */
export function targetAnchorElement(id: EntityId, gameState: ClientGameState | null): Element | null {
  return playerAnchorElement(id) ?? cardAnchorElement(id, gameState)
}
