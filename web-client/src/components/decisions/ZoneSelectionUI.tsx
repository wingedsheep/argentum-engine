import { useCardInspection } from '@/hooks/useCardInspection'
import { compatibleSelectionPool } from '@/utils/selectionGroups'
import { useState, useMemo } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import type { EntityId } from '@/types'
import type { SelectionTotalCap } from '@/store/slices/types'
import { calculateFittingCardWidth, type ResponsiveSizes } from '@/hooks/useResponsive.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { totalCapSum, wouldExceedTotalCaps } from '@/utils/targeting.ts'

/**
 * Card info for zone selection - works with both visible cards and hidden cards.
 */
export interface ZoneCardInfo {
  id: EntityId
  name: string
  typeLine?: string | undefined
  manaCost?: string | undefined
  imageUri?: string | null | undefined
  /** Card's mana value, used to enforce an aggregate "total mana value ≤ cap" selection limit. */
  manaValue?: number | undefined
}

interface ZoneSelectionUIProps {
  /** Title shown at the top (e.g., "Search Your Library", "Choose from Graveyard") */
  title: string
  /** Prompt describing what to select */
  prompt: string
  /** Optional helper text explaining what the selected cards do */
  helperText?: string
  /** Cards available for selection */
  cards: ZoneCardInfo[]
  /** Minimum number of cards to select */
  minSelections: number
  /** Maximum number of cards to select */
  maxSelections: number
  /** Cards to pre-select on mount (e.g. picks restored by stepping Back into a target requirement) */
  initialSelection?: readonly EntityId[]
  selectionGroups?: readonly (readonly EntityId[])[] | null
  exclusiveGroups?: readonly (readonly EntityId[])[] | null
  /** Each candidate's claimable categories; picks must each claim a different one ("of each color"). */
  distinctCategories?: Readonly<Record<EntityId, readonly string[]>> | null
  /** "... with total mana value / power N or less": a pick that would push a cap's running sum over
   * it is blocked, and each cap's tally is shown beside the count. */
  totalCaps?: readonly SelectionTotalCap[]
  /** Responsive sizing info */
  responsive: ResponsiveSizes
  /** Called when selection is confirmed */
  onConfirm: (selectedCards: EntityId[]) => void
  /** Optional filter description (e.g., "Basic land card") */
  filterDescription?: string
  /** Whether to show "Fail to Find" button (when minSelections is 0) */
  showFailToFind?: boolean
  /** Text for the confirm button */
  confirmText?: string
  /** Text for the fail to find button */
  failToFindText?: string
  /** If true, the confirm button stays disabled until at least one card is selected */
  confirmRequiresSelection?: boolean
  /** Whether to sort cards by type */
  sortByType?: boolean
  /** Use global hover preview (for cards that exist in gameState) */
  useGlobalHover?: boolean
  /** Called when cancel is clicked (if supported) */
  onCancel?: (() => void) | undefined
  /** Text for the cancel button */
  cancelText?: string | undefined
  /**
   * Overrides the default "View Battlefield" behaviour (minimise into a floating re-open button)
   * for a caller that owns the board-side UI itself — a mixed `battlefield ∪ pile` target
   * requirement, where dismissing this picker hands control back to the targeting banner. The
   * current selection travels with it so both halves accumulate into the same requirement.
   */
  onViewBattlefield?: ((selected: readonly EntityId[]) => void) | undefined
}

/**
 * Shared UI for selecting cards from a zone (library, graveyard, etc.).
 *
 * Features:
 * - Full-screen dark overlay
 * - Horizontal scrolling ribbon of cards
 * - Cards optionally sorted by type/name
 * - Selection counter showing progress
 * - "Fail to Find" button (optional)
 * - "Confirm" button enabled when selection is valid
 * - Selected cards pop up with golden border
 */
export function ZoneSelectionUI({
  selectionGroups,
  exclusiveGroups,
  distinctCategories,
  totalCaps = [],
  title,
  prompt,
  helperText,
  cards,
  minSelections,
  maxSelections,
  initialSelection = [],
  responsive,
  onConfirm,
  filterDescription,
  showFailToFind = false,
  confirmText = 'Confirm Selection',
  failToFindText = 'Fail to Find',
  confirmRequiresSelection = false,
  sortByType = true,
  useGlobalHover = false,
  onCancel,
  cancelText = 'Cancel',
  onViewBattlefield,
}: ZoneSelectionUIProps) {
  const [selectedCards, setSelectedCards] = useState<EntityId[]>(() => [...initialSelection])
  const [hoveredCardId, setHoveredCardId] = useState<EntityId | null>(null)
  const [heldId, setHeldId] = useState<EntityId | null>(null)
  const [minimized, setMinimized] = useState(false)
  const hoverCard = useGameStore((s) => s.hoverCard)

  // Handle hover - use global store if enabled
  const handleMouseEnter = (cardId: EntityId, e: React.MouseEvent) => {
    setHoveredCardId(cardId)
    if (useGlobalHover) {
      hoverCard(cardId, { x: e.clientX, y: e.clientY })
    }
  }

  const handleMouseLeave = () => {
    setHoveredCardId(null)
    if (useGlobalHover) {
      hoverCard(null)
    }
  }

  // Sort cards by type then name for better browsing
  const sortedCards = useMemo(() => {
    if (!sortByType) return cards

    return [...cards].sort((a, b) => {
      const typeOrder = (typeLine?: string) => {
        if (!typeLine) return 5
        const lower = typeLine.toLowerCase()
        if (lower.includes('land')) return 0
        if (lower.includes('creature')) return 1
        if (lower.includes('instant')) return 2
        if (lower.includes('sorcery')) return 3
        return 4
      }

      const typeCompare = typeOrder(a.typeLine) - typeOrder(b.typeLine)
      if (typeCompare !== 0) return typeCompare

      return a.name.localeCompare(b.name)
    })
  }, [cards, sortByType])

  // Check if selection is valid
  const canConfirm = selectedCards.length >= minSelections &&
    selectedCards.length <= maxSelections &&
    (!confirmRequiresSelection || selectedCards.length > 0)

  // Get hovered card info
  const hoveredCard = cards.find((c) => c.id === (heldId ?? hoveredCardId))

  // Calculate card size that fits available width
  const availableWidth = responsive.viewportWidth - responsive.containerPadding * 2 - 64
  const gap = responsive.isMobile ? 8 : 12
  const maxCardWidth = responsive.isMobile ? 100 : 140
  const cardWidth = calculateFittingCardWidth(
    Math.min(sortedCards.length, 8), // Show up to 8 cards without scrolling
    availableWidth,
    gap,
    maxCardWidth,
    60
  )

  const toggleCard = (cardId: EntityId) => {
    setSelectedCards((prev) => {
      if (prev.includes(cardId)) {
        return prev.filter((id) => id !== cardId)
      }
      if ((maxSelections > 1 || distinctCategories) && !compatibleSelectionPool(cards.map((c) => c.id), selectionGroups, maxSelections > 1 ? prev : [], exclusiveGroups, distinctCategories).includes(cardId)) return prev
      const kept = prev.length >= maxSelections && maxSelections === 1 ? [] : prev
      if (wouldExceedTotalCaps(totalCaps, kept, cardId)) return prev
      if (prev.length >= maxSelections) {
        // Single-select at its cap: clicking a different card replaces the pick rather than being
        // ignored — the same rule the board path uses (toggleDecisionSelection), and the only way a
        // mixed `battlefield ∪ pile` requirement stays usable, since the pick carried in from the
        // board fills the slot but isn't shown in this ribbon to deselect.
        return maxSelections === 1 ? [cardId] : prev
      }
      return [...prev, cardId]
    })
  }

  const handleConfirm = () => {
    onConfirm(selectedCards)
    setSelectedCards([])
  }

  const handleFailToFind = () => {
    onConfirm([])
    setSelectedCards([])
  }

  // When minimized, show floating button to restore
  if (minimized) {
    return (
      <button
        onClick={() => setMinimized(false)}
        style={{
          position: 'fixed',
          bottom: 70,
          left: '50%',
          transform: 'translateX(-50%)',
          padding: responsive.isMobile ? '10px 16px' : '12px 24px',
          fontSize: responsive.fontSize.normal,
          backgroundColor: '#1e40af',
          color: 'white',
          border: 'none',
          borderRadius: 8,
          cursor: 'pointer',
          fontWeight: 600,
          boxShadow: '0 4px 12px rgba(0,0,0,0.4)',
          zIndex: 100,
          display: 'flex',
          alignItems: 'center',
          gap: 8,
        }}
      >
        ↑ Return to {title}
      </button>
    )
  }

  return (
    <div
      className="card-pick-overlay"
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.92)',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'safe center',
        gap: responsive.isMobile ? 16 : 24,
        padding: responsive.containerPadding,
        pointerEvents: 'auto',
        zIndex: 1000,
      }}
    >
      {/* Header */}
      <div style={{ textAlign: 'center' }}>
        <h2
          style={{
            color: 'white',
            margin: 0,
            fontSize: responsive.isMobile ? 20 : 28,
            fontWeight: 600,
          }}
        >
          {title}
        </h2>
        <p
          style={{
            color: '#aaa',
            margin: '8px 0 0',
            fontSize: responsive.fontSize.normal,
          }}
        >
          {prompt}
        </p>
        {helperText && (
          <p
            style={{
              color: '#fbbf24',
              margin: '8px 0 0',
              fontSize: responsive.fontSize.small,
              fontWeight: 600,
              maxWidth: 560,
              lineHeight: 1.35,
            }}
          >
            {helperText}
          </p>
        )}
      </div>

      {/* Selection counter */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 16,
          color: '#888',
          fontSize: responsive.fontSize.normal,
        }}
      >
        <span>
          Selected:{' '}
          <span
            style={{
              color: canConfirm ? '#4ade80' : selectedCards.length > 0 ? '#fbbf24' : '#888',
              fontWeight: 600,
            }}
          >
            {selectedCards.length}
          </span>
          {' / '}
          {maxSelections}
        </span>
        {totalCaps.map((c) => (
          <span key={c.label}>
            Total {c.label}:{' '}
            <span style={{ fontWeight: 600 }}>
              {totalCapSum(c, selectedCards)}
            </span>
            {' / '}
            {c.cap}
          </span>
        ))}
        {filterDescription && (
          <>
            <span style={{ color: '#666' }}>|</span>
            <span style={{ color: '#666' }}>
              {filterDescription}
            </span>
          </>
        )}
      </div>

      {/* Card ribbon */}
      <div
        style={{
          display: 'flex',
          gap,
          padding: responsive.isMobile ? 12 : 24,
          justifyContent: 'safe center',
          flexShrink: 0,
          overflowX: 'auto',
          maxWidth: '100%',
          scrollBehavior: 'smooth',
        }}
      >
        {sortedCards.map((card) => (
          <ZoneCard
            key={card.id}
            card={card}
            isSelected={selectedCards.includes(card.id)}
            isHovered={hoveredCardId === card.id}
            onClick={() => toggleCard(card.id)}
            cardWidth={cardWidth}
            isMobile={responsive.isMobile}
            localPreview={useGlobalHover ? undefined : setHeldId}
            onMouseEnter={(e: React.MouseEvent) => handleMouseEnter(card.id, e)}
            onMouseLeave={handleMouseLeave}
          />
        ))}
      </div>

      {/* No cards message */}
      {sortedCards.length === 0 && (
        <p style={{ color: '#666', fontSize: responsive.fontSize.normal }}>
          No cards available.
        </p>
      )}

      {responsive.isMobile && cards.length > 0 && (
        <div className="card-pick-hint">Tap to select · Hold to inspect</div>
      )}
      {/* Action buttons */}
      <div
        className="card-pick-actions"
        style={{
          display: 'flex',
          gap: 16,
          marginTop: 8,
        }}
      >
        {/* View Battlefield button */}
        <button
          className="card-pick-view"
          onClick={() => (onViewBattlefield ? onViewBattlefield(selectedCards) : setMinimized(true))}
          style={{
            padding: responsive.isMobile ? '10px 20px' : '12px 28px',
            fontSize: responsive.fontSize.normal,
            backgroundColor: 'var(--chrome-bg)',
            color: 'var(--chrome-text)',
            border: '1px solid var(--chrome-border)',
            borderRadius: 8,
            cursor: 'pointer',
            transition: 'all 0.15s',
          }}
        >
          View Battlefield
        </button>

        {/* Fail to Find button */}
        {showFailToFind && (
          <button
            onClick={handleFailToFind}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
              transition: 'all 0.15s',
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.backgroundColor = '#444'
              e.currentTarget.style.color = '#fff'
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.backgroundColor = '#333'
              e.currentTarget.style.color = '#aaa'
            }}
          >
            {failToFindText}
          </button>
        )}

        {/* Confirm button */}
        <button
          onClick={handleConfirm}
          disabled={!canConfirm}
          style={{
            padding: responsive.isMobile ? '10px 24px' : '12px 36px',
            fontSize: responsive.fontSize.large,
            backgroundColor: canConfirm ? '#16a34a' : '#333',
            color: canConfirm ? 'white' : '#666',
            border: 'none',
            borderRadius: 8,
            cursor: canConfirm ? 'pointer' : 'not-allowed',
            fontWeight: 600,
            transition: 'all 0.15s',
          }}
        >
          {selectedCards.length === 0 && minSelections === 0 && !confirmRequiresSelection ? 'Decline' : confirmText}
        </button>

        {onCancel && (
          <button
            onClick={onCancel}
            style={{
              padding: responsive.isMobile ? '10px 24px' : '12px 36px',
              fontSize: responsive.fontSize.large,
              backgroundColor: '#333',
              color: '#aaa',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
              fontWeight: 600,
              transition: 'all 0.15s',
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.backgroundColor = '#444'
              e.currentTarget.style.color = '#fff'
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.backgroundColor = '#333'
              e.currentTarget.style.color = '#aaa'
            }}
          >
            {cancelText}
          </button>
        )}
      </div>

      {/* Hidden-zone choices carry their own image rather than a public game-state card. */}
      {hoveredCard && (heldId || !responsive.isMobile) && !useGlobalHover && (
        <ZoneCardPreview card={hoveredCard} held={!!heldId} />
      )}
    </div>
  )
}

/**
 * Individual card in the zone selection UI.
 */
function ZoneCard({
  card,
  isSelected,
  isHovered,
  onClick,
  cardWidth,
  isMobile,
  localPreview,
  onMouseEnter,
  onMouseLeave,
}: {
  card: ZoneCardInfo
  isSelected: boolean
  isHovered: boolean
  onClick: () => void
  cardWidth: number
  isMobile: boolean
  localPreview: ((id: EntityId | null) => void) | undefined
  onMouseEnter?: (e: React.MouseEvent) => void
  onMouseLeave?: () => void
}) {
  const cardImageUrl = getCardImageUrl(card.name, card.imageUri)

  const inspect = useCardInspection()
  const inspection = inspect(card.id, localPreview ? { preview: localPreview } : {})
  const cardRatio = 1.4
  const cardHeight = Math.round(cardWidth * cardRatio)

  // Determine visual state
  const showHoverEffect = isHovered && !isSelected

  return (
    <div
      onClick={onClick}
      onPointerEnter={(e) => { if (e.pointerType !== 'touch') onMouseEnter?.(e) }}
      onPointerLeave={(e) => { if (e.pointerType !== 'touch') onMouseLeave?.() }}
      data-card-surface=""
      onTouchStart={inspection.onTouchStart}
      style={{
        width: cardWidth,
        height: cardHeight,
        backgroundColor: isSelected ? '#1a3320' : '#1a1a1a',
        border: isSelected
          ? '3px solid #fbbf24'
          : showHoverEffect
            ? '2px solid #666'
            : '2px solid #333',
        borderRadius: isMobile ? 6 : 10,
        display: 'flex',
        flexDirection: 'column',
        overflow: 'hidden',
        cursor: 'pointer',
        transition: 'all 0.2s ease-out',
        transform: isMobile ? 'none' : isSelected
          ? 'translateY(-12px) scale(1.05)'
          : showHoverEffect
            ? 'translateY(-4px) scale(1.02)'
            : 'none',
        boxShadow: isSelected
          ? '0 12px 28px rgba(251, 191, 36, 0.4), 0 0 20px rgba(251, 191, 36, 0.2)'
          : showHoverEffect
            ? '0 8px 20px rgba(255, 255, 255, 0.15)'
            : '0 4px 12px rgba(0, 0, 0, 0.6)',
        flexShrink: 0,
        position: 'relative',
      }}
    >
      {/* Card image */}
      <img
        src={cardImageUrl}
        alt={card.name}
        style={{
          width: '100%',
          height: '100%',
          objectFit: 'cover',
        }}
        onError={(e) => {
          e.currentTarget.style.display = 'none'
          const fallback = e.currentTarget.nextElementSibling as HTMLElement
          if (fallback) fallback.style.display = 'flex'
        }}
      />

      {/* Fallback when image fails */}
      <div
        style={{
          position: 'absolute',
          inset: 0,
          backgroundColor: '#1a1a1a',
          display: 'none',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          padding: isMobile ? '6px' : '10px',
          gap: 4,
        }}
      >
        <span
          style={{
            color: 'white',
            fontSize: isMobile ? 10 : 12,
            fontWeight: 600,
            textAlign: 'center',
            lineHeight: 1.2,
          }}
        >
          {card.name}
        </span>
        {card.typeLine && (
          <span
            style={{
              color: '#888',
              fontSize: isMobile ? 8 : 10,
              textAlign: 'center',
            }}
          >
            {card.typeLine}
          </span>
        )}
        {card.manaCost && (
          <span
            style={{
              color: '#666',
              fontSize: isMobile ? 8 : 10,
            }}
          >
            {card.manaCost}
          </span>
        )}
      </div>

      {/* Selection indicator */}
      {isSelected && (
        <div
          style={{
            position: 'absolute',
            top: 6,
            right: 6,
            width: 24,
            height: 24,
            backgroundColor: '#fbbf24',
            borderRadius: '50%',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#1a1a1a',
            fontWeight: 'bold',
            fontSize: 14,
            boxShadow: '0 2px 8px rgba(0, 0, 0, 0.4)',
          }}
        >
          &#10003;
        </div>
      )}
    </div>
  )
}

/**
 * Card preview overlay - shows enlarged card when hovering.
 */
function ZoneCardPreview({ card, held }: { card: ZoneCardInfo; held: boolean }) {
  const cardImageUrl = getCardImageUrl(card.name, card.imageUri, 'large')

  const previewWidth = held ? 'min(280px, 78vw, 65dvh)' : 280

  return (
    <div
      style={{
        position: 'fixed',
        ...(held ? { inset: 0, display: 'grid', placeItems: 'center', background: '#000a' } : { top: 20, right: 20 }),
        pointerEvents: 'none',
        zIndex: 1001,
      }}
    >
      <div
        style={{
          width: previewWidth,
          aspectRatio: '63 / 88',
          borderRadius: 12,
          overflow: 'hidden',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.6)',
        }}
      >
        <img
          src={cardImageUrl}
          alt={card.name}
          style={{
            width: '100%',
            height: '100%',
            objectFit: 'cover',
          }}
        />
      </div>
    </div>
  )
}
