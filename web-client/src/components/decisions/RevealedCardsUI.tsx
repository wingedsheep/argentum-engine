import { useLayoutEffect, useRef, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import type { EntityId, PendingDecision } from '@/types'
import { useResponsive, calculateFittingCardWidth } from '@/hooks/useResponsive.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { DecisionCardPreview } from './DecisionComponents'
import { revealAttribution } from './revealAttribution'
import styles from './RevealedCardsUI.module.css'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'

/** Between one card of a search turning up and the next. */
const TURN_GAP_MS = 150
/** However deep the search went, it is over in this time. */
const MAX_TURNING_MS = 1800

/**
 * Keep the card that is turning up in view when the ribbon is wider than the screen, which also
 * leaves it at the end, where the find is.
 */
function useFollowTurning(reveal: string | undefined, cardCount: number, turnMs: number, active: boolean) {
  const ribbon = useRef<HTMLDivElement>(null)
  useLayoutEffect(() => {
    const el = ribbon.current
    if (!el || !active) return
    const overflow = el.scrollWidth - el.clientWidth
    if (overflow <= 0) return
    if (prefersReducedMotion()) { el.scrollTo({ left: overflow, behavior: 'instant' }); return }
    const step = el.scrollWidth / cardCount
    const began = performance.now()
    let frame = requestAnimationFrame(function follow(now: number) {
      // Half a card ahead, so that it turns over fully in view.
      const shown = ((now - began) / turnMs + 1.5) * step
      el.scrollTo({ left: Math.min(overflow, Math.max(0, shown - el.clientWidth)), behavior: 'instant' })
      if (shown - el.clientWidth < overflow) frame = requestAnimationFrame(follow)
    })
    // Whoever scrolls for themselves takes over.
    const stop = () => cancelAnimationFrame(frame)
    el.addEventListener('wheel', stop, { passive: true })
    el.addEventListener('pointerdown', stop)
    return () => {
      stop()
      el.removeEventListener('wheel', stop)
      el.removeEventListener('pointerdown', stop)
    }
    // A new reveal starts over, also when it has as many cards as the last.
  }, [reveal, cardCount, turnMs, active])
  return ribbon
}

/**
 * When the caster's reveal is immediately followed by a SelectCards decision whose
 * selectable + non-selectable options cover every revealed card, suppress the
 * reveal overlay for the caster — the selection modal itself is the reveal for
 * them (opponent still sees the reveal normally via their own gameplay update).
 *
 * Used for combined reveal+select flows like Aurora Awakener's Vivid ETB.
 */
function isRevealCoveredByDecision(
  revealedIds: readonly EntityId[] | null | undefined,
  decision: PendingDecision | null
): boolean {
  if (!revealedIds || revealedIds.length === 0 || !decision) return false
  if (decision.type !== 'SelectCardsDecision') return false
  const covered = new Set<EntityId>([
    ...decision.options,
    ...(decision.nonSelectableOptions ?? []),
  ])
  return revealedIds.every((id) => covered.has(id))
}

/**
 * Build a human-readable action label for zone-transition reveals. When a card
 * moves from a publicly visible zone back to a hidden one (e.g., graveyard →
 * hand via Morcant's Loyalist), we surface the transition instead of a bare
 * "Revealed".
 */
function zoneTransitionLabel(
  fromZone: string | null | undefined,
  toZone: string | null | undefined
): string | null {
  if (!fromZone || !toZone) return null
  const from = fromZone.toLowerCase()
  const to = toZone.toLowerCase()
  if (from === 'graveyard' && to === 'hand') return 'Returned to hand from graveyard'
  if (from === 'exile' && to === 'hand') return 'Returned to hand from exile'
  if (from === 'graveyard' && to === 'library') return 'Shuffled into library from graveyard'
  if (from === 'exile' && to === 'library') return 'Put into library from exile'
  if (from === 'graveyard' && to === 'battlefield') return 'Returned to battlefield from graveyard'
  if (from === 'exile' && to === 'battlefield') return 'Returned to battlefield from exile'
  return null
}

/**
 * Overlay that shows revealed cards - either from a "look at hand" / "reveal hand"
 * effect or from a library reveal effect (e.g., Animal Magnetism, Sylvan Tutor).
 *
 * Can be minimized to "View Battlefield" so the player can see the board state
 * while the reveal is active.
 */
export function RevealedCardsUI() {
  const revealedCardsInfo = useGameStore((state) => state.revealedCardsInfo)
  const revealedHandCardIds = useGameStore((state) => state.revealedHandCardIds)
  const gameState = useGameStore((state) => state.gameState)
  const pendingDecision = useGameStore((state) => state.pendingDecision)
  const dismissRevealedCards = useGameStore((state) => state.dismissRevealedCards)
  const dismissRevealedHand = useGameStore((state) => state.dismissRevealedHand)
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsive()
  const [hoveredCardId, setHoveredCardId] = useState<EntityId | null>(null)
  const [isHoveringSource, setIsHoveringSource] = useState(false)
  const [minimized, setMinimized] = useState(false)
  const count = revealedCardsInfo?.cardIds.length ?? 0
  const turnMs = Math.min(TURN_GAP_MS, MAX_TURNING_MS / Math.max(1, count))
  const ribbon = useFollowTurning(revealedCardsInfo?.cardIds.join(), count, turnMs, revealedCardsInfo?.soughtIds !== undefined)

  // Determine which reveal mode is active
  const isHandReveal = !!revealedHandCardIds
  const isCardReveal = !!revealedCardsInfo

  if ((!isHandReveal && !isCardReveal) || !gameState) return null

  // Combined reveal+select UX: when the caster is about to pick from the revealed
  // cards (e.g., Aurora Awakener's Vivid ETB), the selection modal already shows
  // every revealed card — so skip the redundant reveal overlay for that player.
  if (
    isCardReveal &&
    revealedCardsInfo!.isYourReveal &&
    isRevealCoveredByDecision(revealedCardsInfo!.cardIds, pendingDecision)
  ) {
    return null
  }

  // Build card list depending on the reveal type
  const cards = isHandReveal
    ? revealedHandCardIds
        .map((cardId) => gameState.cards[cardId])
        .filter((card) => card != null)
    : revealedCardsInfo!.cardIds.map((cardId, index) => {
        const card = gameState.cards[cardId]
        // Prefer the event's imageUri over gameState — the event carries the exact per-entity
        // image (important for basic lands with multiple art variants), while the gameState
        // version may use a different variant from the card registry.
        const eventImageUri = revealedCardsInfo!.imageUris[index] ?? null
        return card
          ? { ...card, imageUri: eventImageUri ?? card.imageUri }
          : {
              id: cardId,
              name: revealedCardsInfo!.cardNames[index] ?? 'Unknown Card',
              imageUri: eventImageUri,
              typeLine: null,
            }
      })

  const onDismiss = isHandReveal ? dismissRevealedHand : dismissRevealedCards

  // Card owners — present when the revealed cards aren't all the revealing player's own (clash,
  // Psychic Battle, "target player reveals"). With more than one opponent, "Opponent" is
  // ambiguous, so badges and the title name the player instead.
  const cardOwnerIsYours = isCardReveal ? revealedCardsInfo!.cardOwnerIsYours : undefined
  const cardOwnerIds = isCardReveal ? revealedCardsInfo!.cardOwnerIds : undefined
  const isMultiplayer = gameState.players.length > 2
  const opponentLabel = (ownerId: EntityId | undefined): string =>
    (isMultiplayer && ownerId
      ? gameState.players.find((p) => p.playerId === ownerId)?.name
      : undefined) ?? 'Opponent'

  // Title and subtitle
  const attribution = isHandReveal
    ? null
    : revealAttribution({
        transitionLabel: zoneTransitionLabel(revealedCardsInfo!.fromZone, revealedCardsInfo!.toZone),
        isYourReveal: revealedCardsInfo!.isYourReveal,
        revealingPlayerId: revealedCardsInfo!.revealingPlayerId,
        multipleRevealers: revealedCardsInfo!.multipleRevealers ?? false,
        cardOwnerIds,
        cardOwnerIsYours,
        opponentLabel,
      })
  const title = attribution === null
    ? "Opponent's Hand"
    : `${attribution.heading}${revealedCardsInfo!.source ? ` — ${revealedCardsInfo!.source}` : ''}`

  // A search that went card by card is shown that way: what it passed over steps back, the find lights up.
  const sought = isCardReveal ? revealedCardsInfo!.soughtIds : undefined
  const turning = sought !== undefined && !prefersReducedMotion()
  const allTurned = `${Math.round(cards.length * turnMs + 160)}ms`

  const subtitle = isHandReveal
    ? cards.length === 0
      ? 'Opponent has no cards in hand'
      : `${cards.length} card${cards.length !== 1 ? 's' : ''}`
    : sought
      ? revealedCardsInfo!.cardNames.filter((_, i) => sought.includes(revealedCardsInfo!.cardIds[i]!)).join(', ') || (cards.length === 1 ? '1 card' : `${cards.length} cards`)
      : revealedCardsInfo!.cardNames.join(', ')

  // Calculate card size that fits all cards
  const availableWidth = responsive.viewportWidth - responsive.containerPadding * 2 - 64
  const gap = responsive.isMobile ? 8 : 12
  const maxCardWidth = responsive.isMobile ? 120 : 180
  const cardWidth = calculateFittingCardWidth(
    Math.min(cards.length || 1, 6),
    availableWidth,
    gap,
    maxCardWidth,
    80
  )
  const cardHeight = Math.round(cardWidth * 1.4)

  // Handle hover using global store (for the CardPreview component)
  const handleMouseEnter = (cardId: EntityId, e: React.MouseEvent) => {
    setHoveredCardId(cardId)
    hoverCard(cardId, { x: e.clientX, y: e.clientY })
  }

  const handleMouseLeave = () => {
    setHoveredCardId(null)
    hoverCard(null)
  }

  // When minimized, show floating button to restore
  if (minimized) {
    return (
      <button
        onClick={() => setMinimized(false)}
        className={styles.restoreButton}
      >
        {isHandReveal ? "↑ Return to Opponent's Hand" : '↑ Return to Revealed Cards'}
      </button>
    )
  }

  // Source card image (the card that triggered the reveal)
  const sourceCardName = !isHandReveal ? revealedCardsInfo!.source : null
  const sourceCardImageUrl = sourceCardName ? getCardImageUrl(sourceCardName) : null

  return (
    <div className={styles.overlay} data-reveal-open>
      {/* Header */}
      <div className={styles.header}>
        {sourceCardImageUrl && (
          <img
            src={sourceCardImageUrl}
            alt={sourceCardName!}
            className={styles.sourceCard}
            onMouseEnter={() => setIsHoveringSource(true)}
            onMouseLeave={() => setIsHoveringSource(false)}
          />
        )}
        <h2 className={styles.title}>{title}</h2>
        {/* It names the find, so it waits for the card itself. */}
        <p key={revealedCardsInfo?.cardIds.join()} className={styles.subtitle} data-turning={turning} style={{ '--all-turned': allTurned } as React.CSSProperties}>{subtitle}</p>
      </div>

      {/* Card ribbon */}
      {cards.length > 0 && (
        <div ref={ribbon} className={styles.cardRibbon} style={{ gap }} data-turning={turning}>
          {cards.map((card, index) => {
            const isHovered = hoveredCardId === card.id
            const cardImageUrl = getCardImageUrl(card.name, card.imageUri)
            const ownerIsYours = attribution?.showOwnerBadges ? cardOwnerIsYours?.[index] : undefined

            return (
              <div
                key={card.id}
                onMouseEnter={(e) => handleMouseEnter(card.id, e)}
                onMouseLeave={handleMouseLeave}
                className={styles.card}
                data-sought={sought ? sought.includes(card.id) : undefined}
                style={{
                  ...(sought ? { '--turned-at': `${Math.round(index * turnMs)}ms`, '--all-turned': allTurned } as React.CSSProperties : {}),
                  position: 'relative',
                  width: cardWidth,
                  height: cardHeight,
                  borderColor: isHovered ? 'var(--color-highlight)' : undefined,
                  transform: isHovered ? 'translateY(-4px) scale(1.02)' : undefined,
                  boxShadow: isHovered ? '0 8px 20px var(--color-highlight-shadow)' : undefined,
                }}
              >
                {ownerIsYours !== undefined && (
                  <span
                    style={{
                      position: 'absolute',
                      top: 4,
                      left: 4,
                      zIndex: 1,
                      padding: '2px 6px',
                      borderRadius: 4,
                      fontSize: 11,
                      fontWeight: 700,
                      color: '#fff',
                      background: ownerIsYours
                        ? 'rgba(37, 99, 235, 0.9)'
                        : 'rgba(220, 38, 38, 0.9)',
                      pointerEvents: 'none',
                    }}
                  >
                    {ownerIsYours ? 'You' : opponentLabel(cardOwnerIds?.[index])}
                  </span>
                )}
                <img
                  src={cardImageUrl}
                  alt={card.name}
                  className={styles.cardImage}
                  onError={(e) => {
                    e.currentTarget.style.display = 'none'
                    const fallback = e.currentTarget.nextElementSibling as HTMLElement
                    if (fallback) fallback.style.display = 'flex'
                  }}
                />
                {/* Fallback when image fails */}
                <div className={styles.cardFallback}>
                  <span className={styles.cardFallbackName}>
                    {card.name}
                  </span>
                  {card.typeLine && (
                    <span className={styles.cardFallbackType}>
                      {card.typeLine}
                    </span>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Action buttons */}
      <div className={styles.buttonRow}>
        <button onClick={() => setMinimized(true)} className={styles.viewBattlefieldButton}>
          View Battlefield
        </button>
        <button onClick={onDismiss} className={styles.okButton}>
          OK
        </button>
      </div>
      {/* Revealed card previews are handled by the global CardPreview component in GameBoard. */}
      {isHoveringSource && sourceCardName && !responsive.isMobile && (
        <DecisionCardPreview cardName={sourceCardName} />
      )}
    </div>
  )
}
