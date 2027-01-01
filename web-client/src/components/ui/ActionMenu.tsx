import { useEffect, useCallback, useMemo, useRef, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { useCardActions } from '@/hooks/useLegalActions.ts'
import { useInteraction } from '@/hooks/useInteraction.ts'
import { useHasHover } from '@/hooks/useHasHover.ts'
import type { LegalActionInfo } from '@/types'
import { ManaCost, AbilityText } from './ManaSymbols'
import { ManaCostProgress } from './ManaCostProgress'
import { useViewingPlayer } from '@/store/selectors.ts'
import { isManaPoolEmpty } from '@/types'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { buildActionOptions, type ActionOption } from '@/utils/actionOptions.ts'
import { useViewportSize } from '@/hooks/useResponsive.ts'
import { actionMenuLayout } from './actionMenuLayout'
import styles from './ActionMenu.module.css'

/**
 * Action menu displayed when a card with multiple actions is selected.
 * Shows as a centered modal when multiple actions are available.
 */
export function ActionMenu() {
  const selectedCardId = useGameStore((state) => state.selectedCardId)
  const gameState = useGameStore((state) => state.gameState)
  const cardActions = useCardActions(selectedCardId)
  const hoverCard = useGameStore((state) => state.hoverCard)
  const hasHover = useHasHover()
  const { width, height } = useViewportSize()
  const { executeAction, cancelAction } = useInteraction()

  // Get card info for modal display
  const cardInfo = selectedCardId ? gameState?.cards[selectedCardId] ?? null : null

  // Build all action options (available + unavailable)
  const actionOptions = useMemo(
    () => buildActionOptions(cardInfo, cardActions),
    [cardInfo, cardActions]
  )

  // A card offering its back face here (Mila // Lukka, Pinnacle Monk // Mystic Peak) shows both
  // faces side by side, each over the options that play it.
  const offersBothFaces = actionOptions.some((o) => o.face === 'back')

  // Check if we should show the modal
  // Show modal when there are multiple options OR when there's at least one action
  // (so user can see mana cost and confirm their choice)
  const hasMultiplePotentialOptions = actionOptions.length > 1
  const hasSingleAction = actionOptions.length === 1
  const hasAnyLegalAction = cardActions.length > 0
  // A device that can't hover has no other way to read a card, so the menu doubles as the route to
  // the zoomed preview: it carries a "View card" row, and it opens for cards with nothing to do at
  // all (an opponent's creature, a land already played this turn). The 120px thumbnail in this
  // panel is not that view — it's too small on a phone to read rules text off.
  const showViewCard = !hasHover
  // Show the nice modal for any actionable card click
  const shouldShowModal = hasMultiplePotentialOptions || hasSingleAction || showViewCard

  // Debug logging - always log when card is selected
  if (import.meta.env.DEV && selectedCardId) {
    console.log('ActionMenu render:', {
      selectedCardId,
      cardActionsCount: cardActions.length,
      cardActionTypes: cardActions.map(a => a.action.type),
      actionOptionsCount: actionOptions.length,
      actionOptionKeys: actionOptions.map(o => o.key),
    })
  }

  // Handle Escape key to cancel
  const handleKeyDown = useCallback(
    (e: KeyboardEvent) => {
      if (e.key === 'Escape' && selectedCardId && shouldShowModal) {
        cancelAction()
      }
    },
    [selectedCardId, shouldShowModal, cancelAction]
  )

  useEffect(() => {
    if (selectedCardId && shouldShowModal) {
      window.addEventListener('keydown', handleKeyDown)
      return () => window.removeEventListener('keydown', handleKeyDown)
    }
  }, [selectedCardId, shouldShowModal, handleKeyDown])

  // A spell resolving off the stack — or a permanent dying — takes the menu's subject with it.
  // The menu used to close on its own because it required a legal action, and the vanished card
  // has none; now that "View card" alone can hold it open, the selection has to be dropped
  // explicitly or the player is left with a menu for a card that no longer exists.
  useEffect(() => {
    if (selectedCardId && gameState && !cardInfo) cancelAction()
  }, [selectedCardId, gameState, cardInfo, cancelAction])

  // Don't show if no card selected, the card is gone, or there is nothing to offer for it
  if (!selectedCardId || !cardInfo || (!hasAnyLegalAction && !showViewCard)) {
    return null
  }

  // Show floating action panel (subtle, no full overlay)
  if (shouldShowModal) {
    const cardImageUrl = getCardImageUrl(cardInfo.name, cardInfo.imageUri, 'large')
    const imageRotation = cardInfo.cardFaces?.length === 2 ? 90 : 0

    const rowCount = actionOptions.length + (showViewCard ? 1 : 0)
    const layout = offersBothFaces ? 'faces' : actionMenuLayout(width, height, rowCount)

    const runOption = (option: ActionOption) => {
      if (option.isAvailable && option.action) executeAction(option.action)
    }
    const renderOption = (option: ActionOption) => (
      <ActionOptionButton key={option.key} option={option} onClick={() => runOption(option)} />
    )

    return (
      <div className={styles.container}>
        <div className={styles.panel} data-layout={layout}>
          {/* Large card image — rotated landscape for split-layout cards (CR 709):
              Rooms and classic split spells like Pain // Suffering are printed portrait
              with the two halves stacked. */}
          {!offersBothFaces && cardImageUrl && (
            <div className={styles.cardImageColumn} data-card-surface="">
              <CardImage
                imageUrl={cardImageUrl}
                cardName={cardInfo.name}
                rotateDeg={imageRotation}
              />
            </div>
          )}

          <div className={styles.actionsColumn}>
          {/* Action buttons */}
          <ScrollableActions resetKey={selectedCardId}>
            {offersBothFaces && (
              <div className={styles.faces}>
                <CardFaceColumn
                  name={cardInfo.name}
                  imageUri={cardInfo.imageUri ?? null}
                  options={actionOptions.filter((o) => o.face === 'front')}
                  clickable={hasHover}
                  onChoose={runOption}
                  renderOption={renderOption}
                />
                <CardFaceColumn
                  name={cardInfo.backFaceName ?? cardInfo.name}
                  imageUri={cardInfo.backFaceImageUri ?? null}
                  options={actionOptions.filter((o) => o.face === 'back')}
                  clickable={hasHover}
                  onChoose={runOption}
                  renderOption={renderOption}
                />
              </div>
            )}

            {/* Everything that isn't one particular face: cycling, foretell, morph… */}
            {actionOptions.filter((o) => !offersBothFaces || !o.face).map(renderOption)}

            {/* The touch stand-in for desktop hover. The menu deliberately stays open underneath
                the preview (which sits on the tooltip layer, above it): dismissing the zoomed card
                drops the player back on the same list of actions rather than making them re-tap
                the card to play what they just read. */}
            {showViewCard && (
              <button
                className={styles.viewCardButton}
                onClick={() => hoverCard(selectedCardId)}
              >
                View card
              </button>
            )}
          </ScrollableActions>

          {/* Cancel button — outside the scrolling list, so it never scrolls away */}
          <button onClick={cancelAction} className={styles.cancelButton}>
            {hasHover ? 'Cancel (Esc)' : 'Cancel'}
          </button>
          </div>
        </div>
      </div>
    )
  }

  // Fallback (shouldn't reach here normally)
  return (
    <div className={styles.fallbackContainer}>
      <span className={styles.fallbackLabel}>
        Choose action:
      </span>

      {cardActions.map((action, index) => (
        <ActionButton
          key={index}
          action={action}
          onClick={() => executeAction(action)}
        />
      ))}

      <button onClick={cancelAction} className={styles.fallbackCancelButton}>
        Cancel
      </button>
    </div>
  )
}

/**
 * The action list, scrolling inside the panel once it outgrows the viewport. Edges that hide more
 * rows fade out (`data-more-above` / `data-more-below`), so a clipped list reads as "there's more"
 * rather than as the whole menu — the cue a hidden overlay scrollbar (macOS, touch) doesn't give.
 */
function ScrollableActions({ children, resetKey }: { children: React.ReactNode; resetKey: string }) {
  const ref = useRef<HTMLDivElement>(null)
  const [moreAbove, setMoreAbove] = useState(false)
  const [moreBelow, setMoreBelow] = useState(false)

  const measure = useCallback(() => {
    const el = ref.current
    if (!el) return
    setMoreAbove(el.scrollTop > 1)
    setMoreBelow(el.scrollTop + el.clientHeight < el.scrollHeight - 1)
  }, [])

  // A newly selected card opens its menu at the top, not where the last one was scrolled to.
  useEffect(() => {
    if (ref.current) ref.current.scrollTop = 0
    measure()
  }, [resetKey, measure])

  useEffect(() => {
    const el = ref.current
    if (!el || typeof ResizeObserver === 'undefined') return
    const observer = new ResizeObserver(measure)
    observer.observe(el)
    // Rows change height as their images and mana symbols load, without the list itself resizing.
    for (const child of Array.from(el.children)) observer.observe(child)
    return () => observer.disconnect()
  }, [measure, children])

  return (
    <div
      ref={ref}
      className={styles.actionsContainer}
      onScroll={measure}
      data-more-above={moreAbove || undefined}
      data-more-below={moreBelow || undefined}
    >
      {children}
    </div>
  )
}

/**
 * Mana-font loyalty icon for planeswalker abilities.
 *   +N → `ms-loyalty-up ms-loyalty-N`  (green upward chevron with "+N")
 *   -N → `ms-loyalty-down ms-loyalty-N` (red downward chevron with "-N")
 *    0 → `ms-loyalty-zero` (neutral)
 *
 * Magnitude > 20 falls back to the plain chevron (mana-font ships variants up to 20).
 */
function LoyaltyIcon({ change, variable = false }: { change: number; variable?: boolean }) {
  const magnitude = Math.abs(change)
  const direction = variable ? 'down' : change > 0 ? 'up' : change < 0 ? 'down' : 'zero'
  // mana-font ships ms-loyalty-{0..20,25} digit overlays; combine with the direction class
  // so 0-cost abilities render the neutral marker with a "0" inside, matching ±N styling.
  const hasNumberVariant = (direction === 'zero' && magnitude === 0) || (magnitude >= 1 && magnitude <= 20)
  const className = variable
    ? 'ms ms-loyalty-down ms-loyalty-x'
    : hasNumberVariant
    ? `ms ms-loyalty-${direction} ms-loyalty-${magnitude}`
    : `ms ms-loyalty-${direction}`
  return (
    <span
      aria-hidden
      className={className}
      style={{ fontSize: 22, marginRight: 6, flexShrink: 0 }}
    />
  )
}

/**
 * Time-counter glyph for the impending cast option (CR 702.176). Mirrors the battlefield
 * time-counter badge (mana-font `ms ms-counter-time` + count) so the player recognizes that
 * casting for impending makes the permanent enter with `time` time counters.
 */
function ImpendingTimeIcon({ time }: { time: number }) {
  return (
    <span
      aria-label={`Enters with ${time} time counters`}
      title={`Enters with ${time} time counters`}
      style={{ display: 'inline-flex', alignItems: 'center', gap: 2, marginRight: 6, flexShrink: 0 }}
    >
      <i className="ms ms-counter-time" style={{ fontSize: 18 }} aria-hidden />
      <span style={{ fontWeight: 700, fontSize: 13 }}>{time}</span>
    </span>
  )
}

/**
 * Get the style class for an action type.
 */
function getActionStyleClass(actionType: ActionOption['actionType'], isAvailable: boolean): string {
  if (!isAvailable) {
    return styles.actionDisabled ?? ''
  }
  switch (actionType) {
    case 'cast':
      return styles.actionCast ?? ''
    case 'castFaceDown':
      return styles.actionCastFaceDown ?? ''
    case 'castWithKicker':
      return styles.actionCastWithKicker ?? ''
    case 'cycle':
      return styles.actionCycle ?? ''
    case 'plot':
      return styles.actionCycle ?? ''
    case 'foretell':
      return styles.actionCycle ?? ''
    case 'suspend':
      return styles.actionCycle ?? ''
    case 'playLand':
      return styles.actionPlayLand ?? ''
    case 'activate':
      return styles.actionActivate ?? ''
    case 'turnFaceUp':
      return styles.actionTurnFaceUp ?? ''
    default:
      return styles.actionDisabled ?? ''
  }
}

/**
 * One printed face of a double-faced card, over the options that play it. Where a mouse is present
 * the picture is itself the button when the face has exactly one way to be played; on touch a tap on
 * the art is how people try to read it, so there it does nothing.
 */
function CardFaceColumn({
  name,
  imageUri,
  options,
  clickable,
  onChoose,
  renderOption,
}: {
  name: string
  imageUri: string | null
  options: readonly ActionOption[]
  clickable: boolean
  onChoose: (option: ActionOption) => void
  renderOption: (option: ActionOption) => React.ReactNode
}) {
  const setAutoTapPreview = useGameStore((state) => state.setAutoTapPreview)
  const available = options.filter((o) => o.isAvailable)
  const choice = clickable && available.length === 1 ? available[0]! : null
  const imageUrl = getCardImageUrl(name, imageUri, 'large')

  return (
    <div className={styles.face} role="group" aria-label={name}>
      {/* Pointer-only shortcut: keyboard and screen readers use the labelled button below. */}
      <div
        className={styles.faceArt}
        data-card-surface=""
        data-unavailable={available.length === 0 || undefined}
        data-clickable={choice !== null || undefined}
        onClick={choice ? () => onChoose(choice) : undefined}
        onMouseEnter={() => {
          if (choice?.action?.autoTapPreview) setAutoTapPreview(choice.action.autoTapPreview)
        }}
        onMouseLeave={() => setAutoTapPreview(null)}
      >
        <CardImage imageUrl={imageUrl} cardName={name} />
      </div>
      <div className={styles.faceOptions}>
        {options.length > 0
          ? options.map(renderOption)
          : <span className={styles.faceUnavailable}>Not available now</span>}
      </div>
    </div>
  )
}

/**
 * Action option button for the cast method selection.
 * Compact design with mana costs.
 */
function ActionOptionButton({
  option,
  onClick,
}: {
  option: ActionOption
  onClick: () => void
}) {
  const setAutoTapPreview = useGameStore((state) => state.setAutoTapPreview)
  const startManaSelection = useGameStore((state) => state.startManaSelection)
  const startPipeline = useGameStore((state) => state.startPipeline)
  const viewingPlayer = useViewingPlayer()
  const manaPool = viewingPlayer?.manaPool
  const hasFloatingMana = manaPool != null && !isManaPoolEmpty(manaPool)
  const styleClass = getActionStyleClass(option.actionType, option.isAvailable)
  // Flashback and harmonize labels can name the base payment. The server price
  // includes kicker and other modifiers, even on a disabled option.
  const inlineCost = option.label.includes('{')
  const graveyardCast = option.action?.sourceZone === 'GRAVEYARD' && option.action.action.type === 'CastSpell'
  const showSeparateCost = option.manaCost && (!inlineCost || graveyardCast)
  // Mana pips for a cost, showing progress against floating mana when the player has any.
  const renderCost = (cost: string | null) =>
    hasFloatingMana && manaPool
      ? <ManaCostProgress
          cost={cost}
          manaPool={manaPool}
          eligibleRestrictedMana={option.action?.eligibleRestrictedMana ?? []}
          size={16}
          gap={2}
        />
      : <ManaCost cost={cost} size={16} gap={2} />
  // Show mana selection icon for actions that have mana sources available
  // Delve and Convoke spells handle mana selection after their selector, so don't show the icon
  const hasManaSelection = option.isAvailable && option.action?.availableManaSources != null && option.action.availableManaSources.length > 0 && !option.action.hasDelve && !option.action.hasConvoke

  return (
    <div style={{ display: 'flex', alignItems: 'stretch', gap: 0 }}>
      <button
        onClick={onClick}
        disabled={!option.isAvailable}
        className={`${styles.actionButton} ${styleClass} ${option.inert ? styles.actionInert : ''}`}
        style={hasManaSelection ? { borderTopRightRadius: 0, borderBottomRightRadius: 0 } : undefined}
        onMouseEnter={() => {
          if (option.action?.autoTapPreview) {
            setAutoTapPreview(option.action.autoTapPreview)
          }
        }}
        onMouseLeave={() => {
          setAutoTapPreview(null)
        }}
      >
        <span className={styles.actionButtonLeading}>
          {option.loyaltyChange !== undefined && (
            <LoyaltyIcon change={option.loyaltyChange} variable={option.loyaltyX ?? false} />
          )}
          {option.impendingTime !== undefined && (
            <ImpendingTimeIcon time={option.impendingTime} />
          )}
          <span className={styles.actionButtonLabelStack}>
            <span className={styles.actionButtonLabel}>
              <AbilityText text={option.label} size={14} />
            </span>
            {option.hint && (
              <span className={option.inert ? styles.actionButtonWarning : styles.actionButtonHint}>{option.hint}</span>
            )}
          </span>
        </span>
        {showSeparateCost && (
          <span className={styles.actionButtonCostReduction}>
            {inlineCost && <span className={styles.actionButtonCostNote}>Total</span>}
            {option.manaCostReducedTo && (
              <>
                <span className={styles.actionButtonCostBefore}>
                  <ManaCost cost={option.manaCost} size={13} gap={1} />
                </span>
                <span aria-hidden className={styles.actionButtonCostArrow}>→</span>
                <span className={styles.actionButtonCostNote}>as low as</span>
              </>
            )}
            {renderCost(option.manaCostReducedTo ?? option.manaCost)}
          </span>
        )}
      </button>
      {hasManaSelection && option.action && (
        <button
          onClick={(e) => {
            e.stopPropagation()
            // X-cost spells must pick X before land selection so the mana phase
            // can pre-select enough sources for the total cost. Route through the
            // pipeline (xSelection → manaSource) rather than opening mana selection
            // directly with xValue=0.
            if (option.action!.hasXCost) {
              startPipeline(option.action!, { forceManualTap: true })
            } else {
              startManaSelection(option.action!)
            }
          }}
          className={styles.manaSelectionButton}
          title="Choose which lands to tap"
          onMouseEnter={() => {
            if (option.action?.autoTapPreview) {
              setAutoTapPreview(option.action.autoTapPreview)
            }
          }}
          onMouseLeave={() => {
            setAutoTapPreview(null)
          }}
        >
          <i className="ms ms-land" style={{ fontSize: 12 }} />
        </button>
      )}
    </div>
  )
}

/**
 * Individual action button (fallback style).
 */
function ActionButton({
  action,
  onClick,
}: {
  action: LegalActionInfo
  onClick: () => void
}) {
  const getActionColorClass = () => {
    // Handle special action types first (these have actionType different from action.type)
    if (action.actionType === 'CastFaceDown') {
      return styles.fallbackCastFaceDown
    }
    if (action.actionType === 'CastWithKicker') {
      return styles.fallbackCastWithKicker
    }
    if (action.actionType === 'TurnFaceUp') {
      return styles.fallbackTurnFaceUp
    }

    switch (action.action.type) {
      case 'PlayLand':
        return styles.fallbackPlayLand
      case 'CastSpell':
        return styles.fallbackCast
      case 'CycleCard':
        return styles.fallbackCycle
      case 'PlotCard':
        return styles.fallbackCycle
      case 'ForetellCard':
        return styles.fallbackCycle
      case 'PutCompanionIntoHand':
        return styles.fallbackCast
      case 'SuspendCardFromHand':
        return styles.fallbackCycle
      case 'ActivateAbility':
        return styles.fallbackActivate
      case 'TurnFaceUp':
        return styles.fallbackTurnFaceUp
      case 'PassPriority':
        return styles.fallbackPass
      default:
        return styles.fallbackDefault
    }
  }

  // Get user-friendly label for action type
  const getActionLabel = () => {
    switch (action.actionType) {
      case 'CastFaceDown':
        return 'Cast Face-Down ({3})'
      case 'CastWithKicker':
        // The server's description already names the mechanic ("… (Bargained)"); only fall back to
        // a bare cast label when it's missing.
        return action.description || `Cast (${action.manaCostString ?? ''})`
      case 'TurnFaceUp':
        return `Turn Face-Up (${action.manaCostString ?? ''})`
      default:
        return action.description
    }
  }

  return (
    <button
      onClick={onClick}
      className={`${styles.fallbackActionButton} ${getActionColorClass()}`}
    >
      <div className={styles.fallbackActionLabel}>
        <AbilityText text={getActionLabel()} size={14} />
      </div>
    </button>
  )
}

/**
 * Card image display for the action menu.
 * Shows a large card image with loading state and error fallback.
 */
function CardImage({
  imageUrl,
  cardName,
  rotateDeg = 0,
}: {
  imageUrl: string
  cardName: string
  rotateDeg?: 0 | 90 | 180 | 270
}) {
  const [imageLoaded, setImageLoaded] = useState(false)
  const [imageError, setImageError] = useState(false)
  // The menu can move to another card in place; one failed image must not blank the next.
  useEffect(() => setImageError(false), [imageUrl])

  // For sideways-printed layouts (Rooms), swap the container to landscape and absolutely
  // position the image at its original portrait dimensions, rotated to fit. Same approach
  // as HoverCardPreview's `imageRotateDeg`. Both dimensions follow the responsive thumbnail.
  const isLandscape = rotateDeg === 90 || rotateDeg === 270
  const containerStyle: React.CSSProperties = isLandscape
    ? { width: 'var(--art-height)', height: 'var(--art-width)' }
    : {}
  const imageStyle: React.CSSProperties = rotateDeg
    ? {
        position: 'absolute',
        top: '50%',
        left: '50%',
        width: 'var(--art-width)',
        height: 'var(--art-height)',
        transform: `translate(-50%, -50%) rotate(${rotateDeg}deg)`,
        objectFit: 'cover',
      }
    : {}

  return (
    <div className={styles.cardImageContainer} style={containerStyle}>
      {!imageLoaded && !imageError && (
        <div className={styles.loadingIndicator}>
          Loading...
        </div>
      )}
      {imageError ? (
        <div className={styles.errorFallback}>
          {cardName}
        </div>
      ) : (
        <img
          src={imageUrl}
          alt={cardName}
          className={`${styles.cardImage} ${imageLoaded ? styles.cardImageLoaded : styles.cardImageLoading}`}
          style={imageStyle}
          onLoad={() => setImageLoaded(true)}
          onError={() => setImageError(true)}
        />
      )}
    </div>
  )
}
