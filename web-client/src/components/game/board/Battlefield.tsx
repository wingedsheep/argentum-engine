import { useContext, useEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { useBattlefieldCards, selectViewingPlayerId } from '@/store/selectors.ts'
import { useGameStore } from '@/store/gameStore.ts'
import { useInteraction } from '@/hooks/useInteraction.ts'
import { ResponsiveContext, PooledBattlefieldLayoutContext, useResponsiveContext, useSlotSizedResponsive, handleImageError, attachmentStackLayout } from './shared'
import { useBoardGroups } from './useBoardGroups'
import { dividerFor, rowMinHeightFor } from './battlefieldLayout'
import type { ResponsiveSizes } from '@/hooks/useResponsive'
import { styles } from './styles'
import { CardStack } from '../card'
import { GameCard } from '../card'
import { CounterAllocationControls } from '../card/CounterAllocationControls'
import { GroupedCard } from '@/store/selectors.ts'
import type { ClientCard, EntityId } from '@/types'
import { getCardImageUrl, viewableFace } from '@/utils/cardImages.ts'
import { RenderProfiler } from '@/utils/renderProfiler'
import {
  TARGET_COLOR,
  TARGET_GLOW,
  TARGET_SHADOW,
  SELECTED_COLOR,
  SELECTED_GLOW,
} from '@/styles/targetingColors'

const EMPTY_ATTACHMENTS: readonly ClientCard[] = []

type AttachmentKind = 'attachment' | 'linkedExile'
type TaggedAttachment = { card: ClientCard; kind: AttachmentKind }
const EMPTY_TAGGED: readonly TaggedAttachment[] = []
// At this many attachments, the peek stack gets too tall and starts clipping
// other UI (turn bar, opposing row). Collapse to a badge + browser overlay instead.
const ATTACHMENT_COLLAPSE_THRESHOLD = 3

/**
 * Battlefield area with two rows per player, each using a 3-column grid:
 *
 *   Front row: [planeswalkers (right-aligned)] | [creatures (centered)] | [spacer]
 *   Back row:  [enchantments/artifacts (right-aligned)] | [lands (centered)] | [spacer]
 *
 * For player: front row on top (toward center), back row on bottom (near hand).
 * For opponent: back row on top (near hand), front row on bottom (toward center).
 *
 * The outer wrapper measures its bounded slot (sized by the board grid in
 * styles.ts) and overrides ResponsiveContext with slot-derived card sizes
 * via useSlotSizedResponsive — so cards never overflow into the center HUD.
 */
export function Battlefield({ isOpponent, playerId, spectatorMode = false }: {
  isOpponent: boolean
  /**
   * Scope this battlefield to one seat's permanents. For an opponent board (multiplayer
   * strip cells): omitted → all non-viewing-player permanents (the 2-player shape; in a
   * 2-player game the two are identical). For the player side it renders another seat's
   * board in the bottom half (eliminated spectator's chosen bottom seat).
   */
  playerId?: EntityId
  spectatorMode?: boolean
}) {
  const slotRef = useRef<HTMLDivElement>(null)
  // Grouped into rendered stacks (see useBoardGroups) — the fit constraints
  // below must count stacks, not raw cards.
  const {
    lands: groupedLands,
    creatures: groupedCreatures,
    planeswalkers: groupedPlaneswalkers,
    other: groupedOther,
    stats,
  } = useBoardGroups(isOpponent, playerId)

  // Two-player board: GameBoard has solved both battlefields together over the
  // height the grid gives the pair (one shared width, each side the height its
  // rows need). Multiplayer strip cells and spectator bottom seats get no pooled
  // layout and size themselves from their own slot.
  const pooledLayout = useContext(PooledBattlefieldLayoutContext)
  const pooled = pooledLayout ? (isOpponent ? pooledLayout.opponent : pooledLayout.player) : null
  const { sizes, backSizes, frontRowLines, backRowLines, compact } = useSlotSizedResponsive(slotRef, stats, pooled)
  return (
    <div
      ref={slotRef}
      style={{
        // Fill the playerMainArea slot so the ResizeObserver reads the
        // grid-bounded available height, not the cards' natural height.
        width: '100%',
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        minHeight: 0,
        // Hard guarantee: even when a pathological board exceeds what the
        // sizing math can fit (cards already at ABSOLUTE_MIN_CARD_WIDTH),
        // battlefield content must never paint over the center HUD or the
        // hand — clip it at the slot boundary instead.
        overflow: 'clip',
      }}
    >
      <ResponsiveContext.Provider value={sizes}>
        <BattlefieldContent
          isOpponent={isOpponent}
          spectatorMode={spectatorMode}
          groupedLands={groupedLands}
          groupedCreatures={groupedCreatures}
          groupedPlaneswalkers={groupedPlaneswalkers}
          groupedOther={groupedOther}
          frontRowLines={frontRowLines}
          backRowLines={backRowLines}
          backSizes={backSizes}
          compact={compact}
        />
      </ResponsiveContext.Provider>
    </div>
  )
}

function BattlefieldContent({
  isOpponent,
  spectatorMode = false,
  groupedLands,
  groupedCreatures,
  groupedPlaneswalkers,
  groupedOther,
  frontRowLines,
  backRowLines,
  backSizes,
  compact,
}: {
  isOpponent: boolean
  spectatorMode?: boolean
  groupedLands: readonly GroupedCard[]
  groupedCreatures: readonly GroupedCard[]
  groupedPlaneswalkers: readonly GroupedCard[]
  groupedOther: readonly GroupedCard[]
  /** Wrap lines each row is budgeted for; 0 for an empty row (which then reserves no height). */
  frontRowLines: number
  backRowLines: number
  /** Sizes for the back row — the context sizes unless BACK_ROW_SCALE renders lands smaller. */
  backSizes: ResponsiveSizes
  /** Render the compact spacing the solver budgeted for a crowded board (see `SlotLayout.compact`). */
  compact: boolean
}) {
  const { attachmentsByCardId } = useBattlefieldCards()
  const responsive = useResponsiveContext()

  const hasCreatures = groupedCreatures.length > 0
  const hasPlaneswalkers = groupedPlaneswalkers.length > 0
  const hasLands = groupedLands.length > 0
  const hasOther = groupedOther.length > 0
  const hasFrontRow = hasCreatures || hasPlaneswalkers
  const hasBackRow = hasLands || hasOther
  const showDivider = hasFrontRow && hasBackRow

  const viewingPlayerId = useGameStore(selectViewingPlayerId)
  const interactive = !spectatorMode && !isOpponent

  // Parent card whose attachments the user is currently browsing in the overlay.
  // Only one at a time per battlefield instance (player / opponent each have their own).
  const [browsingAttachmentsOf, setBrowsingAttachmentsOf] = useState<ClientCard | null>(null)

  // Used to highlight the attachment count pill when something inside the collapsed stack is actionable.
  const legalActions = useGameStore((state) => state.legalActions)
  const targetingState = useGameStore((state) => state.targetingState)
  const decisionSelectionState = useGameStore((state) => state.decisionSelectionState)
  // An activation, or paying to ignore the permanent's static effect (CR 116.2d, Leonin Arbiter) —
  // both offered on another seat's permanent too.
  const hasServerActivation = (cardId: EntityId): boolean => legalActions.some(
    ({ action }) => (action.type === 'ActivateAbility' || action.type === 'IgnoreStaticEffect') && action.sourceId === cardId,
  )

  // How much of each attachment card peeks out from behind its parent
  const attachmentPeek = responsive.isMobile ? 12 : 16

  const hasActionableAttachment = (attachmentList: readonly TaggedAttachment[]): boolean => {
    const ids = new Set(attachmentList.map((a) => a.card.id))
    if (targetingState && targetingState.validTargets.some((id) => ids.has(id))) return true
    if (decisionSelectionState && decisionSelectionState.validOptions.some((id) => ids.has(id))) return true
    return legalActions.some((info) => {
      const a = info.action
      switch (a.type) {
        case 'ActivateAbility':
        case 'TurnFaceUp':
        case 'IgnoreStaticEffect':
          return ids.has(a.sourceId)
        case 'CrewVehicle':
          return ids.has(a.vehicleId)
        case 'SaddleMount':
          return ids.has(a.mountId)
        case 'CastSpell':
          return ids.has(a.cardId)
        default:
          return false
      }
    })
  }

  /**
   * Renders a permanent with any attached cards (auras, equipment) stacked underneath.
   * Works for any permanent type - creatures, lands, planeswalkers, etc.
   *
   * Attachments peek vertically from above the parent card. Each card rotates itself
   * when tapped, so orientation is per-card: tapping the equipped creature leaves an
   * untapped Equipment upright (it's a separate permanent, CR 301.5d, and is still
   * available to tap), and a tapped Equipment reads as tapped on an untapped host.
   */
  const renderWithAttachments = (group: GroupedCard, rowSizes: ResponsiveSizes = responsive) => {
    // Activation permission comes from the server even when the source is on another seat's row.
    const groupInteractive = interactive || (!spectatorMode && group.cardIds.some(hasServerActivation))
    const resolved = attachmentsByCardId.get(group.card.id)
    const attachmentCards = resolved?.attachments ?? EMPTY_ATTACHMENTS
    const linkedExileCards = resolved?.linkedExile ?? EMPTY_ATTACHMENTS
    const attachments: readonly TaggedAttachment[] =
      attachmentCards.length === 0 && linkedExileCards.length === 0
        ? EMPTY_TAGGED
        : [
            ...attachmentCards.map((card) => ({ card, kind: 'attachment' as const })),
            ...linkedExileCards.map((card) => ({ card, kind: 'linkedExile' as const })),
          ]
    if (attachments.length === 0) {
      return (
        <CardStack
          key={group.cardIds[0]}
          group={group}
          interactive={groupInteractive}
          isOpponentCard={isOpponent}
        />
      )
    }

    const parentTapped = group.card.isTapped
    // When attachments exceed the threshold, only the first still peeks — the rest collapse
    // into a "+N" badge that opens a browser overlay. Keeps the stack height bounded while
    // still signalling that attachments exist.
    const collapsed = attachments.length >= ATTACHMENT_COLLAPSE_THRESHOLD
    const visibleAttachments = collapsed ? attachments.slice(0, 1) : attachments
    const cardWidth = rowSizes.battlefieldCardWidth
    const layout = attachmentStackLayout({
      cardWidth,
      cardHeight: rowSizes.battlefieldCardHeight,
      peek: attachmentPeek,
      hostTapped: parentTapped,
      attachmentsTapped: visibleAttachments.map((tagged) => tagged.card.isTapped === true),
      // A sideways card is much wider than an upright one, so the default row gap feels
      // tight next to upright neighbours — reserve a little extra beside it.
      gutter: responsive.isMobile ? 18 : 28,
    })
    const { containerWidth, containerHeight, columnLeft } = layout
    const tabHeight = responsive.isMobile ? 14 : 16
    const actionable = hasActionableAttachment(attachments)
    // Show the tab (and click-catcher) whenever browsing is the right path:
    // either too many attachments to peek individually, or a linked-exile card
    // is present (those need the browser to be cast — the peek itself is an
    // unclickable ghost).
    const hasLinkedExile = linkedExileCards.length > 0
    const showBrowserAffordance = collapsed || hasLinkedExile

    return (
      <div
        key={group.cardIds[0]}
        style={{
          position: 'relative',
          width: containerWidth,
          height: containerHeight,
        }}
      >
        {/* Attachments peek above the main card.
         * When collapsed, the visible peek is non-interactive — clicks go through the overlay
         * catcher below so the attachments browser is the single selection path. */}
        {visibleAttachments.map((tagged, index) => {
          const { card: attachment, kind } = tagged
          // Attachments controlled by the player are interactive even on the opponent's battlefield
          // (e.g., aura cast on opponent's creature — caster can still activate abilities)
          const attachmentInteractive = !collapsed && !spectatorMode &&
            (attachment.controllerId === viewingPlayerId || hasServerActivation(attachment.id))
          const box = layout.attachments[index]
          return (
            <div
              key={attachment.id}
              style={{
                position: 'absolute',
                left: box?.left ?? columnLeft,
                top: box?.top ?? index * attachmentPeek,
                zIndex: index,
                pointerEvents: 'none',
              }}
            >
              <GameCard
                card={attachment}
                interactive={attachmentInteractive}
                battlefield
                isOpponentCard={isOpponent}
                hideKeywordIcons
                isGhost={kind === 'linkedExile'}
              />
            </div>
          )
        })}
        {showBrowserAffordance && (
          <div
            onClick={(e) => {
              e.stopPropagation()
              setBrowsingAttachmentsOf(group.card)
            }}
            title={`${attachments.length} attached — click to browse`}
            style={{
              position: 'absolute',
              left: columnLeft,
              top: 0,
              width: cardWidth,
              height: attachmentPeek + 6,
              zIndex: visibleAttachments.length,
              cursor: 'pointer',
              pointerEvents: 'auto',
            }}
          />
        )}
        {/* Main card, on top of the peeking attachments */}
        <div style={{
          position: 'absolute',
          left: layout.host.left,
          top: layout.host.top,
          zIndex: visibleAttachments.length + 1,
          pointerEvents: 'none',
        }}>
          <GameCard
            card={group.card}
            // A face-down permanent (morph/manifest) must keep rendering as a card back
            // even once it gains an attachment — the no-attachment path (CardStack) passes
            // this too; omitting it here flips an enchanted/equipped morph face-up for its
            // controller, who receives the real card data + isFaceDown from the server.
            faceDown={group.card.isFaceDown}
            interactive={groupInteractive}
            battlefield
            isOpponentCard={isOpponent}
          />
        </div>
        {showBrowserAffordance && (
          <button
            onClick={(e) => {
              e.stopPropagation()
              setBrowsingAttachmentsOf(group.card)
            }}
            title={
              actionable
                ? `${attachments.length} attached — action available`
                : `${attachments.length} attached — click to browse`
            }
            style={{
              position: 'absolute',
              // A pill on the right end of the first peeking attachment's strip, on the upright
              // column axis so it stays put when the host taps and rotates underneath it. It
              // stays inside the stack's box: the battlefield slot clips at its edge, and a
              // compact (padding-free) row puts anything hung above the stack outside it.
              top: Math.max(0, (attachmentPeek - tabHeight) / 2),
              left: columnLeft + cardWidth - 6,
              transform: 'translateX(-100%)',
              height: tabHeight,
              minWidth: tabHeight + 4,
              background: 'rgba(124, 58, 237, 0.95)',
              color: 'white',
              fontWeight: 700,
              fontSize: responsive.isMobile ? 10 : 11,
              padding: '0 8px',
              borderRadius: 999,
              border: actionable
                ? `2px solid ${TARGET_COLOR}`
                : '1px solid rgba(255, 255, 255, 0.35)',
              cursor: 'pointer',
              pointerEvents: 'auto',
              zIndex: visibleAttachments.length + 2,
              boxShadow: actionable
                ? `0 0 4px ${TARGET_GLOW}, 0 0 10px ${TARGET_SHADOW}`
                : '0 1px 3px rgba(0, 0, 0, 0.45)',
              userSelect: 'none',
              lineHeight: 1,
              whiteSpace: 'nowrap',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            {attachments.length}
          </button>
        )}
      </div>
    )
  }

  /**
   * Renders a row as two centered flex sub-groups side-by-side:
   *   [center items] [divider] [side items]
   * Each sub-group wraps internally, so when the center column (lands /
   * creatures) overflows, those items stack within their own column
   * instead of pushing the side items (enchantments / planeswalkers)
   * onto a new line below. The two sub-groups are centered as a whole,
   * keeping the row's visual weight at the viewport center.
   *
   * `lines` is the wrap-line budget from useSlotSizedResponsive. When > 1
   * and the center group is all single cards, the group gets a maxWidth
   * sized for ceil(n / lines) cards so flex-wrap breaks into evenly filled
   * lines instead of greedily stuffing the first line and orphaning the
   * remainder (21 + 1 instead of 11 + 11). The cap fits a worst-case
   * tapped mix per line, so it can never force *more* lines than budgeted.
   * Skipped for grouped stacks (lands) — their footprint per item varies
   * with stack size, so a count-based cap could wrap them an extra time.
   */
  const renderGridRow = (
    centerItems: readonly GroupedCard[],
    sideItems: readonly GroupedCard[],
    lines: number,
    rowSizes: ResponsiveSizes,
    extra?: React.CSSProperties,
  ) => {
    const hasCenter = centerItems.length > 0
    const hasSide = sideItems.length > 0
    const showDividerBetween = hasCenter && hasSide
    const balancedMaxWidth = (() => {
      if (lines <= 1) return undefined
      if (centerItems.some((g) => g.count > 1)) return undefined
      const perLine = Math.ceil(centerItems.length / lines)
      if (perLine >= centerItems.length) return undefined
      const tapped = centerItems.reduce((sum, g) => sum + (g.card.isTapped ? 1 : 0), 0)
      const tappedPerLine = Math.min(tapped, perLine)
      const cw = rowSizes.battlefieldCardWidth
      // Mirrors the per-line width model in useSlotSizedResponsive: tapped
      // cards occupy 1.4 × width + 8 (rotated container).
      return Math.ceil(
        perLine * cw +
        tappedPerLine * (0.4 * cw + 8) +
        (perLine - 1) * rowSizes.cardGap,
      ) + 2
    })()
    const rowElement = (
      <div style={{
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'flex-end',
        flexWrap: 'nowrap',
        gap: rowSizes.cardGap,
        width: '100%',
        ...extra,
      }}>
        {hasCenter && (
          <div style={{
            display: 'flex',
            flexWrap: 'wrap',
            alignItems: 'flex-end',
            justifyContent: 'center',
            gap: rowSizes.cardGap,
            minWidth: 0,
            ...(balancedMaxWidth !== undefined ? { maxWidth: balancedMaxWidth } : {}),
          }}>
            {centerItems.map((group) => renderWithAttachments(group, rowSizes))}
          </div>
        )}
        {showDividerBetween && (
          <div style={{
            width: 24,
            alignSelf: 'stretch',
            background: 'radial-gradient(ellipse at center, rgba(120, 140, 180, 0.12) 0%, rgba(120, 140, 180, 0.04) 45%, transparent 75%)',
            pointerEvents: 'none',
            flexShrink: 0,
          }} />
        )}
        {hasSide && (
          <div style={{
            display: 'flex',
            flexWrap: 'wrap',
            alignItems: 'flex-end',
            gap: rowSizes.cardGap,
            minWidth: 0,
          }}>
            {sideItems.map((group) => renderWithAttachments(group, rowSizes))}
          </div>
        )}
      </div>
    )
    // A row rendered at its own size (BACK_ROW_SCALE < 1) re-provides the
    // responsive context so its cards, badges and attachment stacks all scale.
    return rowSizes === responsive
      ? rowElement
      : <ResponsiveContext.Provider value={rowSizes}>{rowElement}</ResponsiveContext.Provider>
  }

  // Scales with the card actually rendered, and collapses to a plain line gap on
  // a crowded board — exactly what the solver budgeted (see dividerFor).
  const divider = dividerFor(responsive.battlefieldCardHeight, compact)
  const renderDivider = () => showDivider ? (
    <div
      style={{
        width: '70%',
        height: divider.strip,
        margin: `${divider.margin}px 0`,
        background: 'radial-gradient(ellipse at center, rgba(120, 140, 180, 0.12) 0%, rgba(120, 140, 180, 0.04) 45%, transparent 75%)',
        pointerEvents: 'none',
      }}
    />
  ) : null

  // Each row reserves the vertical space its budgeted wrap lines need
  // (cardHeight per line + the flex gap between lines, + padding). Without
  // this, when one row wraps, flex shrinking lets the other row's container
  // collapse to 0 — but the cards inside don't shrink, so they visually
  // overflow into the divider / wrapped row's territory. The line counts come
  // from useSlotSizedResponsive, which already sized cards so the combined
  // reservation fits the slot.
  // An empty row reserves nothing (rowMinHeightFor) — it costs no line, so a
  // lands-only turn-1 board renders its lands at the full slot height.
  const rowMinHeight = (lines: number, rowSizes: ResponsiveSizes) =>
    rowMinHeightFor(lines, rowSizes.battlefieldCardHeight, rowSizes.cardGap, compact)
  const frontRow = renderGridRow(
    groupedCreatures,
    groupedPlaneswalkers,
    frontRowLines,
    responsive,
    { minHeight: rowMinHeight(frontRowLines, responsive) },
  )
  const backRow = renderGridRow(
    groupedLands,
    groupedOther,
    backRowLines,
    backSizes,
    { minHeight: rowMinHeight(backRowLines, backSizes) },
  )

  return (
    <RenderProfiler id={isOpponent ? 'Battlefield(opponent)' : 'Battlefield(player)'}>
    <div
      data-zone={isOpponent ? 'opponent-battlefield' : 'player-battlefield'}
      style={{
        ...styles.battlefieldArea,
        justifyContent: isOpponent ? 'flex-start' : 'flex-end',
        gap: 0,
      }}
    >
      {/* For player: front row (top, toward center), then back row (bottom, near hand) */}
      {!isOpponent && (
        <>
          {frontRow}
          {renderDivider()}
          {backRow}
        </>
      )}

      {/* For opponent: back row (top, near hand), then front row (bottom, toward center) */}
      {isOpponent && (
        <>
          {backRow}
          {renderDivider()}
          {frontRow}
        </>
      )}
      {browsingAttachmentsOf && (() => {
        const resolved = attachmentsByCardId.get(browsingAttachmentsOf.id)
        const attachments = resolved?.attachments ?? []
        const linkedExile = resolved?.linkedExile ?? []
        if (attachments.length === 0 && linkedExile.length === 0) {
          // Attachments cleared out while the overlay was open — close it.
          setBrowsingAttachmentsOf(null)
          return null
        }
        return (
          <AttachmentsBrowser
            parentName={browsingAttachmentsOf.name}
            attachments={attachments}
            linkedExile={linkedExile}
            onClose={() => setBrowsingAttachmentsOf(null)}
          />
        )
      })()}
    </div>
    </RenderProfiler>
  )
}

/**
 * Full-screen overlay for browsing cards attached / linked-exiled to a battlefield permanent.
 * Opened by clicking the "+N" badge that replaces the attachment peek-stack when it gets too tall.
 */
function AttachmentsBrowser({
  parentName,
  attachments,
  linkedExile,
  onClose,
}: {
  parentName: string
  attachments: readonly ClientCard[]
  linkedExile: readonly ClientCard[]
  onClose: () => void
}) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  // Both targeting flows: spell-cast pipeline (targetingState + addTarget/removeTarget)
  // and decision modal like ChooseTargetsDecision (decisionSelectionState + toggleDecisionSelection).
  const targetingState = useGameStore((state) => state.targetingState)
  const addTarget = useGameStore((state) => state.addTarget)
  const removeTarget = useGameStore((state) => state.removeTarget)
  const decisionSelectionState = useGameStore((state) => state.decisionSelectionState)
  const toggleDecisionSelection = useGameStore((state) => state.toggleDecisionSelection)
  // Normal battlefield interactions (activate abilities, cast from hand, etc.) route through
  // useInteraction just like GameCard does — so clicking an aura in the overlay behaves
  // exactly as if it were clickable on the battlefield directly.
  const { handleCardClick } = useInteraction()
  const legalActions = useGameStore((state) => state.legalActions)
  const responsive = useResponsiveContext()

  const hasInteractiveAction = (cardId: EntityId): boolean =>
    legalActions.some((info) => {
      const a = info.action
      switch (a.type) {
        case 'ActivateAbility':
        case 'TurnFaceUp':
        case 'IgnoreStaticEffect':
          return a.sourceId === cardId
        case 'CrewVehicle':
          return a.vehicleId === cardId
        case 'SaddleMount':
          return a.mountId === cardId
        case 'CastSpell':
          return a.cardId === cardId
        default:
          return false
      }
    })

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose])

  const onCardClick = (cardId: EntityId) => {
    // Targeting / selection modes take precedence — same precedence GameCard uses.
    if (decisionSelectionState?.validOptions.includes(cardId)) {
      toggleDecisionSelection(cardId)
      // A repeated-unit allocation needs several gestures and must remain correctable here.
      if (decisionSelectionState.selectionLimits == null) onClose()
      return
    }
    if (targetingState?.validTargets.includes(cardId)) {
      if (targetingState.selectedTargets.includes(cardId)) {
        removeTarget(cardId)
      } else {
        addTarget(cardId)
      }
      onClose()
      return
    }
    // Otherwise fall through to normal battlefield interaction (ability activation, etc.)
    handleCardClick(cardId)
    onClose()
  }

  const isValidTarget = (cardId: EntityId) =>
    decisionSelectionState?.validOptions.includes(cardId) ||
    targetingState?.validTargets.includes(cardId)

  const isSelectedTarget = (cardId: EntityId) =>
    decisionSelectionState?.selectedOptions.includes(cardId) ||
    targetingState?.selectedTargets.includes(cardId)

  const renderCard = (card: ClientCard, kind: AttachmentKind) => {
    const valid = isValidTarget(card.id)
    const selected = isSelectedTarget(card.id)
    const hasAction = !valid && !selected && hasInteractiveAction(card.id)
    const clickable = valid || selected || hasAction
    // Match the standard on-battlefield card highlight: ice-blue border + soft cyan glow
    // for actionable / valid-target cards, green for confirmed-selected.
    const isExile = kind === 'linkedExile'
    const face = viewableFace(card)
    const ringColor = selected
      ? SELECTED_COLOR
      : valid || hasAction
      ? TARGET_COLOR
      : undefined
    const ringGlow = selected
      ? `0 0 12px ${SELECTED_GLOW}, 0 0 24px ${SELECTED_GLOW}`
      : valid || hasAction
      ? `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
      : undefined
    const ghostBorder = isExile && !ringColor ? '2px solid #6644aa' : undefined
    const ghostShadow = isExile && !ringColor ? '0 0 8px rgba(102, 68, 170, 0.4), 0 0 16px rgba(102, 68, 170, 0.2)' : undefined
    return (
      <div
        key={card.id}
        style={{
          position: 'relative',
          width: cardWidth,
          height: cardHeight,
          borderRadius: 6,
          flexShrink: 0,
          cursor: clickable ? 'pointer' : 'default',
          border: ringColor ? `2px solid ${ringColor}` : ghostBorder,
          boxShadow: ringGlow ?? ghostShadow,
          transition: 'border-color 120ms ease, box-shadow 120ms ease',
        }}
        onClick={() => { if (clickable) onCardClick(card.id) }}
        onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
        onMouseLeave={() => hoverCard(null)}
      >
        <img
          src={getCardImageUrl(face.name, face.imageUri, 'normal')}
          alt={face.name}
          style={{
            width: '100%',
            height: '100%',
            objectFit: 'cover',
            borderRadius: 4,
            display: 'block',
            opacity: isExile ? 0.55 : 1,
          }}
          onError={(e) => handleImageError(e, face.name, 'normal')}
        />
        {!isExile && <CounterAllocationControls cardId={card.id} cardName={card.name} cardWidth={cardWidth} />}
        {selected && (
          <div
            aria-hidden
            style={{
              position: 'absolute',
              top: 6,
              right: 6,
              width: 22,
              height: 22,
              borderRadius: '50%',
              background: SELECTED_COLOR,
              color: '#0a2a1a',
              fontSize: 14,
              fontWeight: 800,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              boxShadow: '0 1px 3px rgba(0, 0, 0, 0.5)',
            }}
          >
            ✓
          </div>
        )}
      </div>
    )
  }

  const renderSection = (kind: AttachmentKind, cards: readonly ClientCard[]) => {
    if (cards.length === 0) return null
    const isExile = kind === 'linkedExile'
    const accent = isExile ? '#a855f7' : '#22d3ee'
    const sectionBg = isExile ? 'rgba(88, 28, 135, 0.25)' : 'rgba(14, 116, 144, 0.20)'
    const label = isExile ? 'Linked Exile' : 'Attachments'
    return (
      <div
        key={kind}
        style={{
          borderRadius: 10,
          border: `1px solid ${accent}55`,
          background: sectionBg,
          padding: '12px 14px 14px',
          display: 'flex',
          flexDirection: 'column',
          gap: 10,
        }}
      >
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 10,
            color: accent,
            fontSize: 13,
            fontWeight: 700,
            letterSpacing: 0.5,
            textTransform: 'uppercase',
          }}
        >
          <span
            aria-hidden
            style={{
              display: 'inline-block',
              width: 10,
              height: 10,
              borderRadius: '50%',
              background: accent,
              boxShadow: `0 0 6px ${accent}`,
            }}
          />
          {label}
          <span style={{ color: '#e5e7eb', fontWeight: 600, opacity: 0.8 }}>({cards.length})</span>
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10, justifyContent: 'flex-start' }}>
          {cards.map((card) => renderCard(card, kind))}
        </div>
      </div>
    )
  }

  // Portalled to <body>: this fixed full-screen overlay renders from inside a
  // battlefield that may sit in the multiplayer board strip, whose translateX
  // transform would otherwise make `fixed` resolve against the (clipped, possibly
  // off-screen) cell — same trap the ZonePiles browsers portal around.
  return createPortal(
    <div style={styles.exileOverlay} onClick={onClose}>
      <div style={styles.exileBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.exileBrowserHeader}>
          <h2 style={styles.exileBrowserTitle}>Attached to {parentName}</h2>
          <button aria-label="Close attachments" style={styles.exileCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14, overflowY: 'auto' }}>
          {renderSection('attachment', attachments)}
          {renderSection('linkedExile', linkedExile)}
        </div>
      </div>
    </div>,
    document.body,
  )
}
