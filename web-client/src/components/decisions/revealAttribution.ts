import type { EntityId } from '@/types'

export interface RevealAttributionInput {
  /** "Returned to hand from graveyard" and the like; null for a plain reveal. */
  readonly transitionLabel: string | null
  /** The viewing player's own spell or ability caused the reveal. */
  readonly isYourReveal: boolean
  readonly revealingPlayerId: EntityId | undefined
  /** Several players' reveals share this overlay, so [revealingPlayerId] speaks for only one. */
  readonly multipleRevealers: boolean
  /** Owner of each card; absent when every card is the revealing player's own. */
  readonly cardOwnerIds: readonly EntityId[] | undefined
  /** Parallel to [cardOwnerIds]: is that owner the viewing player? */
  readonly cardOwnerIsYours: readonly boolean[] | undefined
  /** Display label for a player other than the viewer. */
  readonly opponentLabel: (playerId: EntityId | undefined) => string
}

export interface RevealAttribution {
  /** Who did what, e.g. "Opponent Revealed", "You Revealed", "Revealed". */
  readonly heading: string
  /** The heading doesn't say whose cards these are, so each card needs its own owner badge. */
  readonly showOwnerBadges: boolean
}

/**
 * Whose cards a reveal overlay is showing.
 *
 * The player whose effect revealed the cards is often not the player they belong to: Ignite
 * Memories makes its *target* reveal. A plain reveal is therefore headed by the cards' owner. A
 * zone transition is headed by the player who moved the cards, with the owner on a badge when that
 * is someone else. Cards revealed from several owners, or moved by several players, get a neutral
 * heading and a badge each.
 */
export function revealAttribution({
  transitionLabel,
  isYourReveal,
  revealingPlayerId,
  multipleRevealers,
  cardOwnerIds,
  cardOwnerIsYours,
  opponentLabel,
}: RevealAttributionInput): RevealAttribution {
  const action = transitionLabel ?? 'Revealed'
  const hasOwners = !!cardOwnerIds && cardOwnerIds.length > 0
  const mixedOwners = hasOwners && new Set(cardOwnerIds).size > 1
  if (mixedOwners && (!transitionLabel || multipleRevealers)) return { heading: action, showOwnerBadges: true }
  if (hasOwners && !transitionLabel) {
    const who = cardOwnerIsYours?.[0] ? 'You' : opponentLabel(cardOwnerIds[0])
    return { heading: `${who} ${action}`, showOwnerBadges: false }
  }
  return {
    heading: isYourReveal ? action : `${opponentLabel(revealingPlayerId)} ${action}`,
    showOwnerBadges: hasOwners && cardOwnerIds.some((id) => id !== revealingPlayerId),
  }
}
