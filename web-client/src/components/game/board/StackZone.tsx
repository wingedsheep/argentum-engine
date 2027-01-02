import type React from 'react'
import { useState } from 'react'
import { useIsSpectating } from '@/contexts/SpectatorContext'
import { useGameStore } from '@/store/gameStore.ts'
import { useStackCards, useHighlightableIds, useViewerEliminated, selectGameState, selectTeamMap, identitySeatColor } from '@/store/selectors.ts'
import { CounterType, type EntityId } from '@/types'
import type { ClientAbilityIdentity, ClientCard } from '@/types/gameState'
import { getCardImageUrl, faceDownImageUrl } from '@/utils/cardImages.ts'
import { railReservedWidth } from '../OpponentRail'
import { ActiveEffectBadges } from '../card/CardOverlays'
import { AbilityArtTile, isArtlessAbility } from '../card/AbilityArtTile'
import { AbilityText, ManaCost } from '../../ui/ManaSymbols'
import { useOpenCardMenuOnTap } from '@/hooks/useOpenCardMenuOnTap.ts'
import { useInteraction } from '@/hooks/useInteraction.ts'
import { TARGET_COLOR, TARGET_GLOW, TARGET_SHADOW } from '@/styles/targetingColors.ts'
import { counterManaClass } from '@/assets/icons/keywords'
import { useResponsiveContext, handleImageError, listCardCounters } from './shared'
import { styles, passiveCounterBadgeStyle } from './styles'
import { chosenModeGroupsForStack, groupStackCards, type StackGroup } from './stackGrouping'
import { zoneCardTargetLabels } from './graveyardTargets'
import { YieldContextMenu } from './YieldContextMenu'
import motion from './StackZone.module.css'
import { findYield, yieldTags, YIELD_TONE } from '../yields'

/**
 * Stack display - shows spells/abilities waiting to resolve.
 * Cards stack on top of each other like a physical pile.
 * Also shows a combat trigger indicator when a YesNo decision is pending.
 *
 * Contiguous runs of identical items (storm/copy effects, swarms of the same trigger) collapse
 * into a single pile with a `×N` count, expandable on click. This is display-only — see
 * {@link groupStackCards}. The full stack order, targeting, and resolution are unaffected.
 */
export function StackDisplay() {
  const stackCards = useStackCards()
  const [expandedFor, setExpandedFor] = useState<string | null>(null)
  const responsive = useResponsiveContext()
  const hoverCard = useGameStore((state) => state.hoverCard)
  const openCardMenuOnTap = useOpenCardMenuOnTap()
  const targetingState = useGameStore((state) => state.targetingState)
  const addTarget = useGameStore((state) => state.addTarget)
  const removeTarget = useGameStore((state) => state.removeTarget)
  const decisionSelectionState = useGameStore((state) => state.decisionSelectionState)
  const toggleDecisionSelection = useGameStore((state) => state.toggleDecisionSelection)
  const pendingDecision = useGameStore((state) => state.pendingDecision)
  // A spell can have an ability of its own that works while it is on the stack (Lightning Storm):
  // the server lists it like any card's, and the spell glows and opens the same action menu.
  const { handleCardClick } = useInteraction()
  const selectCard = useGameStore((state) => state.selectCard)
  const selectedCardId = useGameStore((state) => state.selectedCardId)
  const highlightableIds = useHighlightableIds()
  const isChoosingSomething = useGameStore((state) =>
    state.targetingState != null || state.decisionSelectionState != null || state.pendingDecision != null
    || state.pipelineState != null || state.tapForPowerSelectionState != null)
  const isActivatable = (cardId: EntityId) => !isChoosingSomething && highlightableIds.has(cardId)
  const gameState = useGameStore(selectGameState)
  const isSpectating = useIsSpectating()
  const viewerEliminated = useViewerEliminated()
  // Which collapsible piles the player has manually expanded (by groupId = first member's id).
  const [expandedGroups, setExpandedGroups] = useState<ReadonlySet<EntityId>>(() => new Set())
  // Yield menu (MTGO-style persistent yields — backlog §C), anchored to a stack ability. Opened by
  // right-click on any ability, its yield marker, or the "Yield" button under the top of the stack.
  const [yieldMenu, setYieldMenu] = useState<{ identity: ClientAbilityIdentity; sourceName: string; ownAbility: boolean; x: number; y: number } | null>(null)
  const activeYields = gameState?.activeYields
  // Yields belong to a seat still in the game: a spectator, a replay viewer or an eliminated player
  // is never asked about an ability, so there is nothing for them to yield to.
  const canYieldTo = (card: ClientCard) => card.abilityIdentity != null && !isSpectating && !viewerEliminated
  const openYieldMenuAt = (card: ClientCard, x: number, y: number) => {
    if (!card.abilityIdentity) return
    const ownAbility = card.controllerId === gameState?.viewingPlayerId
    setYieldMenu({ identity: card.abilityIdentity, sourceName: card.name, ownAbility, x, y })
  }
  const openYieldMenu = (card: ClientCard, e: React.MouseEvent) => {
    if (!canYieldTo(card)) return
    e.preventDefault()
    openYieldMenuAt(card, e.clientX, e.clientY)
  }
  // From a button: the stack hugs the left edge, so the menu opens to the button's right.
  const openYieldMenuBeside = (card: ClientCard, e: React.MouseEvent<HTMLElement>) => {
    e.stopPropagation()
    const rect = e.currentTarget.getBoundingClientRect()
    openYieldMenuAt(card, rect.right + 8, rect.top - 8)
  }
  const toggleGroup = (groupId: EntityId) =>
    setExpandedGroups((prev) => {
      const next = new Set(prev)
      if (next.has(groupId)) next.delete(groupId)
      else next.add(groupId)
      return next
    })
  // Multiplayer: stack items are wrapped in their caster's seat color (full border + glow) and
  // tagged with the caster's name, so "whose spell is that" reads at a glance. 2-player games
  // have only one possible caster per side, so this stays off.
  const players = useGameStore((state) => selectGameState(state)?.players)
  const teamMap = useGameStore(selectTeamMap)
  const isMulti = (players?.length ?? 0) > 2
  const seatMetaFor = (controllerId: EntityId) => {
    if (!isMulti || !players) return null
    const idx = players.findIndex((p) => p.playerId === controllerId)
    if (idx < 0) return null
    // Identity colour (team hue in 2HG) so the stack agrees with the rail and the plates.
    return { name: players[idx]?.name ?? 'Player', seat: identitySeatColor(teamMap, controllerId, idx) }
  }
  // With two players the same question is answered in the colours of the life totals: a stripe down
  // each item's edge, which is all that shows of a covered one, and a line under the top item.
  const ownerFor = (controllerId: EntityId) => {
    if (isMulti) return null
    const mine = controllerId === gameState?.viewingPlayerId
    const name = players?.find((p) => p.playerId === controllerId)?.name ?? 'Opponent'
    return { label: mine && !isSpectating ? 'You' : name, color: mine ? '#4a9aea' : '#ff9e46' }
  }
  const seatBorderFor = (controllerId: EntityId): React.CSSProperties => {
    const meta = seatMetaFor(controllerId)
    if (!meta) return {}
    return {
      border: `1.5px solid ${meta.seat.base}`,
      borderLeft: `4px solid ${meta.seat.base}`,
      borderRadius: 6,
      boxShadow: `0 0 7px 1px ${meta.seat.soft}`,
    }
  }

  // Trigger YesNo: show source card in stack area when a triggered ability has a triggering entity
  const isTriggerYesNo = pendingDecision?.type === 'YesNoDecision'
    && !!pendingDecision.context.triggeringEntityId

  const showStack = stackCards.length > 0 || isTriggerYesNo
  if (!showStack) return null

  const handleStackItemClick = (cardId: EntityId) => {
    // Decision-time targeting (e.g., cycling Complicate → ChooseTargetsDecision for stack spells)
    if (decisionSelectionState) {
      const isValidOption = decisionSelectionState.validOptions.includes(cardId)
      if (isValidOption) {
        toggleDecisionSelection(cardId)
      }
      return
    }

    // Cast-time targeting (e.g., casting a counterspell targeting a stack spell)
    if (!targetingState) return

    const isValidTarget = targetingState.validTargets.includes(cardId)
    const isSelectedTarget = targetingState.selectedTargets.includes(cardId)

    if (isSelectedTarget) {
      removeTarget(cardId)
    } else if (isValidTarget) {
      addTarget(cardId)
    }
  }

  /**
   * A tap/click on a stack item. Targeting and decision selection own it whenever either is
   * running, then an ability of the spell's own. Otherwise the gesture only ever means "let me read
   * this", which without hover has to go through the action menu's "View card" row — the same route
   * as any other card the player can't do anything with.
   */
  const handleStackItemTap = (cardId: EntityId) => {
    if (targetingState || decisionSelectionState) {
      handleStackItemClick(cardId)
      return
    }
    if (isActivatable(cardId)) {
      if (selectedCardId === cardId) selectCard(null)
      else handleCardClick(cardId)
      return
    }
    openCardMenuOnTap?.(cardId)
  }

  // A card the player can currently target/select — such a card must never be hidden inside a
  // collapsed pile, so we force-expand any group containing one.
  const isTargetableOrSelectable = (card: ClientCard): boolean =>
    (targetingState?.validTargets.includes(card.id) ?? false)
    || (targetingState?.selectedTargets.includes(card.id) ?? false)
    || (decisionSelectionState?.validOptions.includes(card.id) ?? false)
    || (decisionSelectionState?.selectedOptions.includes(card.id) ?? false)

  // The resolving spell's text can cover the very permanent the player must tap.
  // Keep stack choices visible, and allow inspection during board-only decisions.
  const foldFor = responsive.isMobile && responsive.viewportHeight > responsive.viewportWidth &&
    decisionSelectionState && !stackCards.some(isTargetableOrSelectable)
    ? decisionSelectionState.decisionId : null
  const stackToggle = foldFor && (
    <button type="button" aria-expanded={expandedFor === foldFor}
      onClick={() => setExpandedFor(expandedFor === foldFor ? null : foldFor)}
      style={{
        position: 'fixed', top: 4, left: '50%', transform: 'translateX(-50%)', zIndex: 51,
        minHeight: 40, paddingInline: 12, color: 'white', background: '#302044',
        border: '1px solid #8864af', borderRadius: 10,
      }}>
      {expandedFor === foldFor ? 'Hide stack' : `Stack (${stackCards.length})`}
    </button>
  )
  if (foldFor && expandedFor !== foldFor) return stackToggle

  // Offset between cards - shows a sliver of each card below
  const cardOffset = 25
  // Top of stack (most recently cast, resolves first) is last in the array
  const topCard = stackCards[stackCards.length - 1]

  // Get source card info for combat trigger
  const sourceCard = isTriggerYesNo && pendingDecision?.type === 'YesNoDecision'
    ? (() => {
        const sourceId = pendingDecision.context.sourceId
        return sourceId ? gameState?.cards[sourceId] : null
      })()
    : null
  // A landscape phone has tablet width but little room for a stack card and its text.
  const shortPod = isMulti && responsive.viewportHeight < 560
  const portraitPod = isMulti && responsive.isMobile && responsive.viewportHeight >= 760
  const compactStack = responsive.isMobile || shortPod
  // With two players it has the width for readable text, but a full-size card pushes its name out of view.
  const isShort = responsive.viewportHeight < 560
  const stackImageWidth = compactStack ? (isMulti ? 70 : 55) : isShort ? 76 : 140
  const stackImageHeight = Math.round(stackImageWidth * 1.4)
  // A sideways-printed card (split layout, Room, battle) keeps its full card size and is turned
  // to lie landscape: `stackImageHeight` wide and `stackImageWidth` tall. The column widens to fit
  // it rather than the card shrinking to the column, which left a battle too small to read.
  const slotHeightOf = (card: ClientCard) => (card.isLandscapeFace === true ? stackImageWidth : stackImageHeight)

  /**
   * Render one card slot in the fanned pile. `renderIndex` is the slot's position across the whole
   * fan (drives overlap + z-order). `opts` adds the collapsed-pile affordances.
   */
  const renderStackCard = (
    card: ClientCard,
    renderIndex: number,
    opts: {
      domKey: string
      /** Show a "×N" pip — this slot represents a collapsed pile of N identical items. */
      countBadge?: number
      /** Layered "deck" shadow implying more cards behind. */
      stacked?: boolean
      /** Override the default click (targeting) — used to expand a collapsed pile. */
      onClick?: () => void
      /** Show a "⊟ N" re-collapse chip (first member of an expanded pile). */
      collapseControl?: { count: number; onCollapse: () => void }
      /** On-screen height of the slot below this one, which this slot overlaps. */
      prevSlotHeight?: number
    },
  ) => {
    const isValidTarget = (targetingState?.validTargets.includes(card.id) ?? false)
      || (decisionSelectionState?.validOptions.includes(card.id) ?? false)
    const isSelectedTarget = (targetingState?.selectedTargets.includes(card.id) ?? false)
      || (decisionSelectionState?.selectedOptions.includes(card.id) ?? false)

    const activatable = isActivatable(card.id)
    const isClickable = isValidTarget || activatable || opts.onClick != null

    const pileShadow = '5px 5px 0 -2px rgba(40, 22, 64, 0.9), 9px 9px 0 -3px rgba(40, 22, 64, 0.6), 0 2px 8px rgba(0, 0, 0, 0.5)'
    const highlight: React.CSSProperties = isValidTarget && !isSelectedTarget
      ? { boxShadow: `0 0 0 2px ${TARGET_COLOR}, 0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`, borderRadius: 6 }
      : isSelectedTarget
        ? { boxShadow: '0 0 12px 4px rgba(0, 255, 100, 0.8)', borderRadius: 6 }
        : activatable
          ? { boxShadow: `0 0 0 2px ${TARGET_COLOR}, 0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`, borderRadius: 6 }
          : opts.stacked
            ? { boxShadow: pileShadow, borderRadius: 6 }
            : card.copyIndex != null
              ? { boxShadow: '0 0 8px 2px rgba(60, 140, 255, 0.5)', borderRadius: 6 }
              : {}

    // Badges sharing the top-left corner stack downwards in a fixed order, so adding one never
    // silently parks it on top of another. `topOf` returns the row a badge occupies, given which
    // of the ones above it are showing.
    const counters = listCardCounters(card)
    const caster = seatMetaFor(card.controllerId)
    const owner = ownerFor(card.controllerId)
    const giftRecipient = isMulti && card.giftRecipient
      ? players?.find((player) => player.playerId === card.giftRecipient)?.name
      : undefined
    const topLeftBadges = [
      caster ? 'caster' : null,
      card.castProvenanceLabel ? 'provenance' : null,
      card.costSacrificeLabel ? 'costSacrifice' : null,
      card.optionalCostLabel ? 'optionalCost' : null,
      card.giftPromised ? 'gift' : null,
      card.wasBlightPaid ? 'blight' : null,
    ].filter((b): b is string => b !== null)
    const topOf = (badge: string) => 4 + Math.max(0, topLeftBadges.indexOf(badge)) * 22

    // Counters on the spell itself (Lightning Storm's charge counters). They move up into the top badge
    // row when a later item covers the rest of the card.
    const isCovered = renderIndex < slots.length - 1
    const counterBadges = counters.length > 0 && (
      <div style={{ display: 'flex', gap: 3, pointerEvents: 'auto' }}>
        {counters.map(({ type, label, count }) => (
          <div
            key={type}
            title={`${label} counters: ${count}`}
            style={{
              ...(type === CounterType.CHARGE ? styles.chargeCounterBadge : passiveCounterBadgeStyle(type)),
              position: 'static',
              fontSize: compactStack ? 9 : 12,
              padding: '1px 5px',
            }}
          >
            <i className={`ms ms-${counterManaClass[type]}`} />
            <span>{count}</span>
          </div>
        ))}
      </div>
    )

    return (
      <div
        key={opts.domKey}
        data-card-id={card.id}
        data-stack-item=""
        className={motion.item}
        style={{
          ...styles.stackItem,
          // Overlap the slot below, showing cardOffset pixels of it. Slots differ in height once a
          // landscape card is in the pile, so the overlap is measured against that slot's own height.
          marginTop: renderIndex === 0 ? 0 : -(opts.prevSlotHeight ?? stackImageHeight) + cardOffset,
          zIndex: renderIndex + 1, // Later cards (higher index = cast later) on top
          ...seatBorderFor(card.controllerId),
          ...highlight,
        }}
        onClick={opts.onClick ?? (() => handleStackItemTap(card.id))}
        onContextMenu={(e) => openYieldMenu(card, e)}
        /* Pointer events with a touch guard, as on GameCard: a tap synthesizes mouseenter and
           never the matching mouseleave, which used to open the preview on top of whatever the
           same tap opened and leave it stranded there. */
        onPointerEnter={(e) => { if (e.pointerType !== 'touch') hoverCard(card.id, { x: e.clientX, y: e.clientY }) }}
        onPointerLeave={(e) => { if (e.pointerType !== 'touch') hoverCard(null) }}
      >
        {(() => {
          // A sideways-printed card (split layout, Room, battle) reads landscape only once rotated
          // 90°: the full-size portrait image is turned inside a landscape slot, so its name bar is
          // the strip the next card up leaves showing.
          const isLandscape = card.isLandscapeFace === true
          const dimmed = card.sourceZone === 'GRAVEYARD'
            ? { opacity: 0.7, filter: 'saturate(0.6)' }
            : {}
          // A spell cast face down (morph, disguise) is drawn as its mechanic's helper card on the
          // stack, the same as the permanent it becomes — the morph helmet, or "A Mysterious
          // Creature" for disguise. Its controller still sees the real card on hover, exactly as
          // for their own face-down permanents.
          const faceDown = card.isFaceDown === true
          const image = !faceDown && isArtlessAbility(card) ? (
            <AbilityArtTile
              name={card.name}
              typeLine={card.typeLine}
              width={stackImageWidth}
              height={stackImageHeight}
              fontSize={compactStack ? 8 : 12}
              style={{ cursor: isClickable ? 'pointer' : 'default' }}
            />
          ) : (
            <img
              src={faceDown
                ? faceDownImageUrl(card.faceDownMode)
                : getCardImageUrl(card.name, card.imageUri, 'small')}
              alt={faceDown ? 'Face-down spell' : card.name}
              style={{
                ...styles.stackItemImage,
                width: stackImageWidth,
                height: stackImageHeight,
                ...(isLandscape
                  ? {
                      position: 'absolute' as const,
                      top: '50%',
                      left: '50%',
                      transform: 'translate(-50%, -50%) rotate(90deg)',
                    }
                  : {}),
                cursor: isClickable ? 'pointer' : 'default',
                ...dimmed,
              }}
              title={faceDown ? undefined : card.name}
              onError={(e) => { if (!faceDown) handleImageError(e, card.name, 'small') }}
            />
          )
          if (!isLandscape) return image
          return (
            <div style={{ position: 'relative', width: stackImageHeight, height: stackImageWidth, borderRadius: 6 }}>
              {image}
            </div>
          )
        })()}
        {owner && (
          <span
            title={owner.label === 'You' ? 'Yours' : `Controlled by ${owner.label}`}
            style={{ position: 'absolute', left: 0, top: 0, bottom: 0, width: 4, borderRadius: '6px 0 0 6px', background: owner.color, zIndex: 4 }}
          />
        )}
        {/* Yield marker — the viewer told the game to stop asking about this ability. Sits in the
            top strip, the part of a buried card that stays visible. Click to change or revoke. */}
        {(() => {
          const active = findYield(activeYields, card.abilityIdentity)
          const tag = active ? yieldTags(active)[0] : undefined
          if (!tag) return null
          const tone = YIELD_TONE[tag.tone]
          const crowded = opts.countBadge != null || opts.collapseControl != null
          return (
            <button
              type="button"
              title={`${yieldTags(active!).map((t) => t.detail).join(' · ')} — click to change`}
              onClick={(e) => openYieldMenuBeside(card, e)}
              style={{
                position: 'absolute',
                top: 4,
                right: crowded ? 42 : 4,
                zIndex: 12,
                display: 'inline-flex',
                alignItems: 'center',
                gap: 3,
                maxWidth: stackImageWidth - 12,
                padding: '1px 6px',
                borderRadius: 999,
                background: 'rgba(14, 10, 22, 0.88)',
                border: `1px solid ${tone.border}`,
                color: tone.fg,
                fontSize: compactStack ? 7 : 9,
                fontWeight: 800,
                letterSpacing: '0.02em',
                whiteSpace: 'nowrap',
                cursor: 'pointer',
                boxShadow: '0 2px 5px rgba(0, 0, 0, 0.5)',
              }}
            >
              <span aria-hidden>{tag.tone === 'pass' ? '»' : tag.tone === 'yes' ? '✓' : '✕'}</span>
              <span style={{ overflow: 'hidden', textOverflow: 'ellipsis' }}>{tag.label}</span>
            </button>
          )
        })()}
        {/* Collapsed-pile count pip */}
        {opts.countBadge != null && (
          <div style={styles.stackCountBadge} title={`${opts.countBadge} identical items`}>
            ×{opts.countBadge}
          </div>
        )}
        {/* Re-collapse chip on an expanded pile */}
        {opts.collapseControl && (
          <div
            style={styles.stackCollapseChip}
            title="Collapse identical items"
            onClick={(e) => {
              e.stopPropagation()
              opts.collapseControl!.onCollapse()
            }}
          >
            <span aria-hidden>⊟</span>
            <span>{opts.collapseControl.count}</span>
          </div>
        )}
        {/* Caster tag (multiplayer) — names whose spell/ability this is, in their seat color */}
        {caster && (
          <div
            title={`Cast by ${caster.name}`}
            style={{
              position: 'absolute',
              top: 3,
              left: 3,
              maxWidth: stackImageWidth - 10,
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              padding: '1px 6px 1px 4px',
              borderRadius: 4,
              background: 'rgba(8, 10, 16, 0.82)',
              border: `1px solid ${caster.seat.base}`,
              zIndex: 3,
              pointerEvents: 'none',
            }}
          >
            <span aria-hidden style={{ width: 7, height: 7, borderRadius: '50%', background: caster.seat.base, boxShadow: `0 0 4px ${caster.seat.base}`, flexShrink: 0 }} />
            <span style={{ fontSize: 9, fontWeight: 800, letterSpacing: '0.02em', color: caster.seat.bright, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {caster.name}
            </span>
          </div>
        )}
        {/* Show chosen X value for X spells */}
        {card.chosenX != null && (
          <div style={styles.stackXBadge}>
            X={card.chosenX}
          </div>
        )}
        {/* The top badge row: how the spell was cast ("Disturb · Graveyard") on the left, and the
            mana that actually paid on the right — the printed pips on an alternative-cost cast were
            never what was spent. One flex row, so the two share the width instead of overlapping:
            the provenance label gives way (ellipsis) and the pips never do. It's the one row that
            stays visible when a cast trigger or a later spell covers the rest of this card, so the
            tooltip carries the whole story. Ends short of the corner when an X badge owns it. */}
        {(card.castProvenanceLabel || card.manaPaidCost || (counterBadges && isCovered)) && (
          <div
            style={{
              ...styles.stackTopBadgeRow,
              top: topOf('provenance'),
              right: card.chosenX != null ? 44 : 4,
            }}
          >
            {card.castProvenanceLabel && (
              <div
                style={styles.stackCastProvenanceBadge}
                title={[
                  `Cast: ${card.castProvenanceLabel}`,
                  card.costSacrificeLabel,
                  card.manaPaidCost && `Paid ${card.manaPaidCost}`,
                ].filter(Boolean).join(' · ')}
              >
                {card.castProvenanceLabel}
              </div>
            )}
            {card.manaPaidCost && (
              <div style={styles.stackManaPaidBadge} title={`Paid ${card.manaPaidCost}`}>
                {/* The word only fits when it has the row to itself. */}
                {!card.castProvenanceLabel && <span style={{ opacity: 0.75 }}>Paid</span>}
                <ManaCost cost={card.manaPaidCost} size={9} gap={1} />
              </div>
            )}
            {counterBadges && isCovered && (
              <div style={{ marginLeft: card.manaPaidCost ? 0 : 'auto' }}>{counterBadges}</div>
            )}
          </div>
        )}
        {/* What the alternative cost ate — "Sacrificed Niblis of the Urn". Emerge (CR 702.119a)
            prices itself off that creature's mana value, so without this the cheap cast has no
            visible cause from the other seat. */}
        {card.costSacrificeLabel && (
          <div
            style={{ ...styles.stackCostSacrificeBadge, top: topOf('costSacrifice') }}
            title={card.costSacrificeLabel}
          >
            {card.costSacrificeLabel}
          </div>
        )}
        {/* Show the declared optional additional cost — Kicked / Bargained / Offspring */}
        {card.optionalCostLabel && (
          <div style={{ ...styles.stackKickedBadge, top: topOf('optionalCost') }}>
            {card.optionalCostLabel}
          </div>
        )}
        {/* Show gift badge when the caster promised a gift (Bloomburrow) */}
        {card.giftPromised && (
          <div
            style={{
              ...styles.stackGiftBadge,
              top: topOf('gift'),
              maxWidth: 'calc(100% - 8px)',
              boxSizing: 'border-box',
              paddingInline: compactStack ? 2 : 6,
            }}
            title={giftRecipient ? `Gift promised to ${giftRecipient}` : 'Gift promised'}
          >
            <i className="ms ms-ability-gift" style={{ fontSize: compactStack ? 9 : 12 }} />
            <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {giftRecipient ? (compactStack ? giftRecipient : `Gift to ${giftRecipient}`) : 'Gift'}
            </span>
          </div>
        )}
        {/* Show blight-paid badge when the optional Blight additional cost was paid (Lorwyn Eclipsed) */}
        {card.wasBlightPaid && (
          <div
            style={{ ...styles.stackBlightPaidBadge, top: topOf('blight') }}
            title="Blight cost paid"
          >
            <i className="ms ms-counter-minus" style={{ fontSize: 12 }} />
            <span>Blight</span>
          </div>
        )}
        {/* Show copy badge for storm/copy effects */}
        {card.copyIndex != null && card.copyTotal != null && (
          <div style={styles.stackCopyBadge}>
            Copy {card.copyIndex}/{card.copyTotal}
          </div>
        )}
        {counterBadges && !isCovered && (
          <div style={{ position: 'absolute', bottom: 4, right: 4, zIndex: 10 }}>{counterBadges}</div>
        )}
        {/* Show chosen creature type for spells like Aphetto Dredging */}
        {card.chosenCreatureType && (
          <div style={{
            position: 'absolute',
            bottom: 4,
            left: 4,
            backgroundColor: 'rgba(80, 60, 30, 0.9)',
            color: '#f0d890',
            fontSize: 9,
            padding: '1px 4px',
            borderRadius: 3,
            border: '1px solid rgba(200, 170, 80, 0.6)',
            whiteSpace: 'nowrap',
            pointerEvents: 'none',
            zIndex: 5,
          }}>
            {card.chosenCreatureType}
          </div>
        )}
        {/* Show sacrificed creature types for spells like Endemic Plague */}
        {card.sacrificedCreatureTypes && card.sacrificedCreatureTypes.length > 0 && (
          <div style={{
            position: 'absolute',
            bottom: card.chosenCreatureType ? 20 : 4,
            left: 4,
            backgroundColor: 'rgba(80, 30, 30, 0.9)',
            color: '#f0a0a0',
            fontSize: 9,
            padding: '1px 4px',
            borderRadius: 3,
            border: '1px solid rgba(200, 80, 80, 0.6)',
            whiteSpace: 'nowrap',
            pointerEvents: 'none',
            zIndex: 5,
          }}>
            {card.sacrificedCreatureTypes.join(', ')}
          </div>
        )}
        {/* Show text modification badges (e.g., Artificial Evolution) */}
        {card.activeEffects && card.activeEffects.length > 0 && (
          <div style={styles.stackActiveEffects}>
            <ActiveEffectBadges effects={card.activeEffects} />
          </div>
        )}
      </div>
    )
  }

  // Fold contiguous identical items into piles, then flatten into render slots: a collapsed pile
  // is one slot; an expanded (or single, or targetable) pile contributes one slot per member.
  const groups = groupStackCards(stackCards)
  type RenderSlot =
    | { kind: 'collapsed'; group: StackGroup }
    | { kind: 'card'; card: ClientCard; collapse?: { count: number; groupId: EntityId } }
  const slots: RenderSlot[] = []
  for (const group of groups) {
    const collapsible = group.items.length >= 2
    const forceExpanded = group.items.some(isTargetableOrSelectable)
    const expanded = expandedGroups.has(group.groupId) || forceExpanded
    if (collapsible && !expanded) {
      slots.push({ kind: 'collapsed', group })
    } else {
      group.items.forEach((card, i) => {
        slots.push({
          kind: 'card',
          card,
          // Offer re-collapse on the first member of an expanded pile (not while targeting).
          ...(collapsible && !forceExpanded && i === 0
            ? { collapse: { count: group.items.length, groupId: group.groupId } }
            : {}),
        })
      })
    }
  }

  return (
    <>
    {stackToggle}
    <div data-learn="stack" style={{
      position: 'fixed',
      // Keep caster and recipient clear of the seat rail on short multiplayer boards.
      left: portraitPod ? '50%' : isMulti && responsive.viewportHeight < 760
        ? railReservedWidth(responsive)
        : compactStack ? 12 : responsive.viewportWidth < 1200 ? 16 : 120,
      top: portraitPod ? 8 : '50%',
      transform: portraitPod ? 'translateX(-50%)' : 'translateY(-50%)',
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      gap: 6,
      zIndex: 50,
      maxHeight: '80vh',
    }}>
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      padding: compactStack ? '4px 6px' : '8px 12px 10px',
      background: 'var(--chrome-panel-bg)',
      borderRadius: 12,
      border: '1px solid rgba(170, 140, 220, 0.34)',
      boxShadow: '0 8px 24px rgba(0, 0, 0, 0.4)',
      maxHeight: isShort ? '70vh' : '60vh',
      overflowY: 'auto',
      maxWidth: 'calc(100vw - 32px)',
    }}>
      {/* Regular stack items */}
      {stackCards.length > 0 && (
        <>
          <div style={{
            ...styles.stackHeader,
            fontSize: responsive.fontSize.small,
          }}>
            {stackCards.length > 1 ? `Stack · ${stackCards.length}` : 'Stack'}
          </div>
          <div style={styles.stackItems}>
            {slots.map((slot, index) => {
              const prev = index > 0 ? slots[index - 1] : undefined
              const prevCard = prev
                ? (prev.kind === 'collapsed' ? prev.group.items[prev.group.items.length - 1] : prev.card)
                : undefined
              const prevSlotHeight = prevCard ? slotHeightOf(prevCard) : undefined
              if (slot.kind === 'collapsed') {
                // The top-of-run member represents the pile (all members are identical).
                const rep = slot.group.items[slot.group.items.length - 1]!
                return renderStackCard(rep, index, {
                  domKey: `grp-${slot.group.groupId}`,
                  countBadge: slot.group.items.length,
                  stacked: true,
                  onClick: () => toggleGroup(slot.group.groupId),
                  ...(prevSlotHeight != null ? { prevSlotHeight } : {}),
                })
              }
              return renderStackCard(slot.card, index, {
                domKey: slot.card.id,
                ...(prevSlotHeight != null ? { prevSlotHeight } : {}),
                ...(slot.collapse
                  ? { collapseControl: { count: slot.collapse.count, onCollapse: () => toggleGroup(slot.collapse!.groupId) } }
                  : {}),
              })
            })}
            {/* Which item goes next, what it is and whose: the three things to know before passing. */}
            {topCard && (() => {
              const owner = ownerFor(topCard.controllerId)
              return (
                <div style={{
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 1,
                  marginTop: compactStack ? 4 : 7,
                  textAlign: 'center',
                  maxWidth: compactStack ? 84 : Math.max(stackImageWidth, 110),
                  lineHeight: 1.25,
                }}>
                  {stackCards.length > 1 && !compactStack && (
                    <span style={{ color: '#aab2c3', fontSize: 11 }}>Resolves first</span>
                  )}
                  <span style={{ color: '#fff', fontSize: compactStack ? 10 : 13, fontWeight: 600 }}>{topCard.name}</span>
                  {owner && (
                    <span style={{ color: owner.color, fontSize: compactStack ? 9 : 11, fontWeight: 600, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {owner.label}
                    </span>
                  )}
                </div>
              )
            })()}
            {/* The visible way into yields (right-click still works on every ability). Offered for
                the top ability only — the one you're being asked about right now — and only while you
                hold priority over it, not behind a decision that covers the board. */}
            {topCard && canYieldTo(topCard) && !targetingState && !decisionSelectionState && !pendingDecision && (() => {
              const active = findYield(activeYields, topCard.abilityIdentity)
              return (
                <button
                  type="button"
                  onClick={(e) => openYieldMenuBeside(topCard, e)}
                  title="Stop being asked about this ability — auto-pass it, or always answer its “you may”"
                  aria-haspopup="menu"
                  style={{
                    marginTop: 6,
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: 5,
                    padding: compactStack ? '2px 7px' : '3px 10px',
                    borderRadius: 999,
                    background: active ? 'rgba(110, 80, 190, 0.35)' : 'rgba(30, 18, 50, 0.85)',
                    border: `1px solid ${active ? 'rgba(170, 140, 250, 0.7)' : 'rgba(150, 100, 200, 0.45)'}`,
                    color: active ? '#d9cbff' : '#c8b8e0',
                    fontSize: compactStack ? 9 : 11,
                    fontWeight: 700,
                    cursor: 'pointer',
                    whiteSpace: 'nowrap',
                    boxShadow: '0 2px 6px rgba(0, 0, 0, 0.35)',
                  }}
                >
                  <span aria-hidden style={{ fontSize: compactStack ? 10 : 12, lineHeight: 1 }}>»</span>
                  <span>{active ? 'Yielding' : 'Yield…'}</span>
                </button>
              )
            })()}
          </div>
        </>
      )}

      {/* Trigger indicator - shows source card and prompt when YesNo is pending */}
      {isTriggerYesNo && pendingDecision?.type === 'YesNoDecision' && (
        <div style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          gap: 6,
          marginTop: stackCards.length > 0 ? 12 : 0,
        }}>
          {/* "Resolving" header */}
          <div style={{
            ...styles.stackHeader,
            fontSize: responsive.fontSize.small,
            color: '#ff8c42',
            marginBottom: 0,
          }}>
            Resolving
          </div>

          {/* Source card image */}
          {sourceCard && (
            <div
              onPointerEnter={(e) => { if (e.pointerType !== 'touch' && sourceCard) hoverCard(pendingDecision.context.sourceId!, { x: e.clientX, y: e.clientY }) }}
              onPointerLeave={(e) => { if (e.pointerType !== 'touch') hoverCard(null) }}
              onClick={() => handleStackItemTap(pendingDecision.context.sourceId!)}
              style={{ cursor: openCardMenuOnTap ? 'pointer' : 'default' }}
            >
              {/* A Siege's defeat trigger ("you may cast it transformed") resolves with the battle
                  as its source, so a landscape source is turned the same way as on the pile. */}
              <div style={sourceCard.isLandscapeFace === true
                ? { position: 'relative', width: stackImageHeight, height: stackImageWidth, borderRadius: 6, boxShadow: '0 0 12px 4px rgba(255, 107, 53, 0.6)' }
                : undefined}>
                <img
                  src={getCardImageUrl(sourceCard.name, sourceCard.imageUri, 'small')}
                  alt={sourceCard.name}
                  style={{
                    ...styles.stackItemImage,
                    width: stackImageWidth,
                    height: stackImageHeight,
                    borderRadius: 6,
                    cursor: 'default',
                    ...(sourceCard.isLandscapeFace === true
                      ? { position: 'absolute' as const, top: '50%', left: '50%', transform: 'translate(-50%, -50%) rotate(90deg)' }
                      : { boxShadow: '0 0 12px 4px rgba(255, 107, 53, 0.6)' }),
                  }}
                  onError={(e) => handleImageError(e, sourceCard.name, 'small')}
                />
              </div>
            </div>
          )}

          {/* Source name */}
          <div style={{
            ...styles.stackItemName,
            fontSize: responsive.fontSize.small,
            color: '#ff8c42',
            fontWeight: 600,
          }}>
            {pendingDecision.context.sourceName ?? 'Trigger'}
          </div>

          {/* Prompt text describing what the trigger does */}
          <div style={{
            color: '#ccc',
            fontSize: compactStack ? 9 : 10,
            textAlign: 'center',
            maxWidth: 100,
            lineHeight: 1.3,
          }}>
            {pendingDecision.prompt}
          </div>
        </div>
      )}
    </div>

    {/* Ability text in a separate box below the stack */}
    {/* stackText = server-provided contextual text for spells (null means "don't show") */}
    {/* For abilities (activated/triggered), use oracleText which already contains specific ability text */}
    {(() => {
      if (!topCard) return null
      const isAbility = topCard.typeLine === 'Ability' || topCard.typeLine === 'Triggered Ability'

      // Modal spells and triggered abilities render their chosen modes (and any targets) below,
      // so opponents can see exactly what's been committed before responding. Triggered modes are
      // chosen as the ability is put on the stack, just like a modal spell's cast-time choice.
      const perModeGroups = chosenModeGroupsForStack(topCard)
      if (perModeGroups.length > 0) {
        return (
          <div style={{
            padding: compactStack ? '4px 6px' : '6px 10px',
            background: 'var(--chrome-panel-bg)',
            borderRadius: 10,
            border: '1px solid var(--chrome-panel-border)',
            maxWidth: shortPod ? 94 : compactStack ? 140 : 200,
            boxShadow: '0 2px 8px rgba(0, 0, 0, 0.4)',
            display: 'flex',
            flexDirection: 'column',
            gap: 4,
          }}>
            {perModeGroups.map((group, i) => (
              <div key={i} style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <div style={{
                  color: '#fff',
                  fontSize: compactStack ? 9 : 12,
                  lineHeight: 1.35,
                  fontWeight: 600,
                  display: 'flex',
                  gap: 4,
                }}>
                  <span style={{ color: '#b8a8cc' }}>•</span>
                  <span style={{ flex: 1 }}>
                    <AbilityText text={group.modeDescription} size={compactStack ? 9 : 12} />
                  </span>
                </div>
                {group.targetNames.length > 0 && (
                  <div style={{
                    color: '#ffcc66',
                    fontSize: compactStack ? 9 : 11,
                    lineHeight: 1.3,
                    paddingLeft: 10,
                                      }}>
                    → {group.targetNames.join(', ')}
                  </div>
                )}
              </div>
            ))}
          </div>
        )
      }

      const displayText = isAbility ? topCard.oracleText : topCard.stackText
      // A card targeted in a graveyard or exile is a thumbnail in a pile at best, so name it here.
      const zoneTargets = gameState
        ? zoneCardTargetLabels(
            topCard,
            gameState.cards,
            // Nobody's graveyard is "yours" to a spectator, so every label names its owner.
            isSpectating ? null : gameState.viewingPlayerId,
            (id) => gameState.players.find((p) => p.playerId === id)?.name ?? 'Unknown',
          )
        : []
      if (!displayText && zoneTargets.length === 0) return null
      return (
        <div style={{
          padding: compactStack ? '4px 6px' : '6px 10px',
          background: 'var(--chrome-panel-bg)',
          borderRadius: 10,
          border: '1px solid var(--chrome-panel-border)',
          maxWidth: compactStack ? 120 : 180,
          boxShadow: '0 2px 8px rgba(0, 0, 0, 0.4)',
        }}>
          {/* Never clamped: a cut-off rules sentence ("triggers only once..") reads as a different
              rule. Ordinary abilities show whole; a rare wall of text scrolls inside the box rather
              than pushing the board around, and the full text is on hover either way. */}
          <div
            title={displayText ?? undefined}
            style={{
              color: '#dfe4ee',
              fontSize: compactStack ? 9 : 12,
              lineHeight: 1.35,
              textAlign: 'center',
              whiteSpace: 'pre-line',
              maxHeight: '14em',
              overflowY: 'auto',
              overscrollBehavior: 'contain',
              scrollbarWidth: 'thin',
            }}
          >
            {displayText && <AbilityText text={displayText} size={compactStack ? 9 : 12} />}
          </div>
          {zoneTargets.length > 0 && (
            <div style={{
              marginTop: displayText ? 4 : 0,
              color: '#ffcc66',
              fontSize: compactStack ? 9 : 11,
              lineHeight: 1.3,
              textAlign: 'center',
                          }}>
              → {zoneTargets.join(', ')}
            </div>
          )}
        </div>
      )
    })()}
    </div>
    {yieldMenu && (
      <YieldContextMenu
        identity={yieldMenu.identity}
        sourceName={yieldMenu.sourceName}
        position={{ x: yieldMenu.x, y: yieldMenu.y }}
        existing={findYield(activeYields, yieldMenu.identity)}
        ownAbility={yieldMenu.ownAbility}
        onClose={() => setYieldMenu(null)}
      />
    )}
    </>
  )
}
