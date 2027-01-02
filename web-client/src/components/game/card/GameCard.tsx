import { CARD_DRAG_PX, useCardInspection } from '@/hooks/useCardInspection'
import { distributeAccent } from '@/utils/divisionUnit.ts'
import { CounterAllocationControls } from './CounterAllocationControls'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { moveHoverPosition } from '@/store/hoverPosition'
import { useHasLegalActions } from '@/store/selectors.ts'
import type { ClientCard, EntityId, LegalActionInfo } from '@/types'
import { Color, ColorSymbols, CounterType } from '@/types/enums'
import { isBattle } from '@/utils/combatTargets'
import { getCardImageUrl, getScryfallFallbackUrl, faceDownImageUrl } from '@/utils/cardImages.ts'
import { useInteraction } from '@/hooks/useInteraction.ts'
import { useOpenCardMenuOnTap } from '@/hooks/useOpenCardMenuOnTap.ts'
import { isGhostMouseEvent } from '@/utils/ghostMouse.ts'
import { ManaCost, ManaSymbol } from '@/components/ui/ManaSymbols.tsx'
import { HoverCardPreview } from '@/components/ui/HoverCardPreview.tsx'
import {
  useResponsiveContext,
  shouldShowCastModal as computeShouldShowCastModal,
  getPTColor,
  getCounterStatModifier,
  hasStatCounters,
  getGoldCounters,
  getPlagueCounters,
  getChargeCounters,
  getGemCounters,
  getDepletionCounters,
  getTrapCounters,
  getLoyaltyCounters,
  getTokenFrameGradient,
  getTokenFrameTextColor,
  getCardFallbackColor,
  getLoreCounters,
  getStunCounters,
  getShieldCounters,
  getFinalityCounters,
  getSupplyCounters,
  getStashCounters,
  getFlyingCounters,
  getFirstStrikeCounters,
  getDoubleStrikeCounters,
  getVigilanceCounters,
  getDeathtouchCounters,
  getLifelinkCounters,
  getReachCounters,
  getHasteCounters,
  getMenaceCounters,
  getBlightCounters,
  getDecayedCounters,
  getFloodCounters,
  getCoinCounters,
  getChorusCounters,
  getDreamCounters,
  getQuestCounters,
  getHourglassCounters,
  getGrowthCounters,
  getFeatherCounters,
  getTimeCounters,
  getFadeCounters,
  getCounterCount,
  PASSIVE_COUNTER_TYPES,
} from '../board/shared'
import { CARD_COUNTER_ROTATE_TRANSITION, CARD_REDUCED_MOTION_TRANSITION, CARD_RESIZE_TRANSITION, prefersReducedMotion } from '../board/battlefieldLayout'
import { nextStationLevel } from '@/utils/stationLevel'
import { styles, bandColorFor, passiveCounterBadgeStyle, UNTAP_FROST_RIM, UNTAP_FROST_FILL } from '../board/styles'
import {
  TARGET_COLOR, TARGET_COLOR_BRIGHT, TARGET_GLOW, TARGET_GLOW_BRIGHT, TARGET_GLOW_OUTER, TARGET_SHADOW,
  SELECTED_COLOR, SELECTED_GLOW, SELECTED_SHADOW,
} from '@/styles/targetingColors.ts'
import { KeywordIcons, ActiveEffectBadges } from './CardOverlays'
import { untapRestrictionOf } from './untapRestriction'
import { counterManaClass, counterSvgIcon } from '@/assets/icons/keywords'
import { SvgGlyph } from '@/assets/icons/SvgGlyph'
import { RenderProfiler } from '@/utils/renderProfiler'
import { useCardInteractionState } from './useCardInteractionState'
import { buildActionOptions, handCostRange } from '@/utils/actionOptions.ts'
import { getRemainingCostAfterConvoke, parseManaCost, pickConvokeColor, priceAgainstPrinted } from '@/utils/manaCost.ts'

/** Shared empty list for cards that can never be played from where they are — see GameCardImpl. */
const NO_LEGAL_ACTIONS: readonly LegalActionInfo[] = Object.freeze([])

/** A chip inside the bottom-right stat cluster: the cluster's column lays it out, not its own corner offsets. */
const STAT_CLUSTER_ITEM: React.CSSProperties = { position: 'static', top: undefined, right: undefined, bottom: undefined, left: undefined }

/**
 * Accent shared by the toughness-damage chip and the toughness figure it comes from, so the eye
 * links the two: "this creature hits for its toughness" (Tapestry Warden, Doran the Siege Tower).
 */
const TOUGHNESS_DAMAGE_ACCENT = '#ffb27a'

/** Crossed swords — the "combat damage" glyph on the toughness-damage chip. */
function DamageSwordIcon({ size }: { size: number }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 16 16"
      aria-hidden
      fill="none"
      stroke="currentColor"
      strokeLinecap="round"
      style={{ display: 'block', flexShrink: 0 }}
    >
      {/* blades */}
      <path d="M2.5 2.5 L10.5 10.5 M13.5 2.5 L5.5 10.5" strokeWidth={1.9} />
      {/* crossguards */}
      <path d="M8.6 12.2 L12.2 8.6 M3.8 8.6 L7.4 12.2" strokeWidth={1.6} />
      {/* grips */}
      <path d="M11.4 11.4 L13.6 13.6 M4.6 11.4 L2.4 13.6" strokeWidth={1.9} />
    </svg>
  )
}

/** Soft halo colors for the chosen-color gem, keyed by MTG color (see grantedColors). */
const COLOR_GLOW: Record<Color, string> = {
  [Color.WHITE]: 'rgba(245, 240, 210, 0.9)',
  [Color.BLUE]: 'rgba(74, 144, 217, 0.9)',
  [Color.BLACK]: 'rgba(150, 120, 165, 0.9)',
  [Color.RED]: 'rgba(214, 74, 58, 0.9)',
  [Color.GREEN]: 'rgba(74, 168, 90, 0.9)',
}

interface GameCardProps {
  card: ClientCard
  count?: number
  faceDown?: boolean
  interactive?: boolean
  small?: boolean
  battlefield?: boolean
  overrideWidth?: number
  /** Use the face’s printed orientation for cards beside the battlefield. */
  inCommandZone?: boolean
  isOpponentCard?: boolean
  inHand?: boolean
  /** Force tapped visual (e.g. for attachments of tapped permanents) */
  forceTapped?: boolean
  /** Suppress the built-in tap rotation even when the card is tapped. Used when an outer
   * wrapper is rotating the entire attachment stack so this card doesn't double-rotate. */
  suppressTapRotation?: boolean
  /** Hide the keyword-ability icon overlay. Used for peeking attachments where only a
   * sliver of the card is visible and the icons just clutter the parent underneath. */
  hideKeywordIcons?: boolean
  /** Ghost card from graveyard (translucent, purple glow) */
  isGhost?: boolean
  /**
   * Allow dragging this card to cast it even when it's not in hand. Used by the command zone
   * widget so commanders can be cast with the same drag-to-play gesture as hand cards. Drop
   * heuristic (above the hand top = cast) is unchanged — dragging the commander toward the
   * battlefield casts it; dropping anywhere along the bottom cancels.
   */
  enableDragToCast?: boolean
}

/** The three-point coronet shared by the commander crown and both legend chips. */
const CROWN_PATH = 'M1.5 12 L1.5 9 L4.5 5 L8 8 L12 2 L16 8 L19.5 5 L22.5 9 L22.5 12 Z'

/**
 * Pill badge that floats over a battlefield card's top edge, carrying a crown glyph and a label.
 * Used for the two legend chips, which say opposite things about the same supertype and so must
 * look like one another's mirror — sharing the geometry here is what keeps them aligned as the
 * card scales, and stops a third variant from being a third copy of ~50 lines of inline style.
 */
function LegendChip({
  width,
  bandTop,
  label,
  title,
  gradient,
  textColor,
  crownFill,
  struckThrough = false,
}: {
  width: number
  bandTop: number
  label: string
  title: string
  gradient: string
  textColor: string
  crownFill: string
  struckThrough?: boolean
}) {
  const chipHeight = Math.max(10, Math.round(width * 0.12))
  const crownW = Math.round(chipHeight * 0.95)
  const crownH = Math.round(chipHeight * 0.55)
  return (
    <div
      aria-label={label}
      title={title}
      style={{
        position: 'absolute',
        top: bandTop - Math.round(chipHeight * 0.55),
        left: '50%',
        transform: 'translateX(-50%)',
        height: chipHeight,
        padding: `0 ${Math.max(4, Math.round(chipHeight * 0.6))}px`,
        display: 'flex',
        alignItems: 'center',
        gap: 4,
        background: gradient,
        color: textColor,
        fontSize: Math.max(8, Math.round(chipHeight * 0.62)),
        fontWeight: 800,
        letterSpacing: '0.08em',
        textTransform: 'uppercase',
        borderRadius: chipHeight,
        border: '1px solid rgba(0, 0, 0, 0.55)',
        boxShadow: '0 1px 2px rgba(0, 0, 0, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.18)',
        pointerEvents: 'none',
        zIndex: 6,
        whiteSpace: 'nowrap',
        lineHeight: 1,
      }}
    >
      <span style={{ position: 'relative', width: crownW, height: crownH, display: 'inline-block' }} aria-hidden>
        <svg
          viewBox="0 0 24 13"
          width={crownW}
          height={crownH}
          preserveAspectRatio="none"
          fill={crownFill}
          stroke="rgba(0, 0, 0, 0.6)"
          strokeWidth="0.5"
          strokeLinejoin="round"
          style={{ position: 'absolute', inset: 0 }}
        >
          <path d={CROWN_PATH} />
        </svg>
        {struckThrough && (
          /* Diagonal strike over the crown, so the chip reads "no crown" at a glance. */
          <svg
            viewBox="0 0 24 13"
            width={crownW}
            height={crownH}
            preserveAspectRatio="none"
            style={{ position: 'absolute', inset: 0 }}
          >
            <line x1="2" y1="11.5" x2="22" y2="1.5" stroke="#ff6464" strokeWidth="1.4" strokeLinecap="round" />
          </svg>
        )}
      </span>
      {label}
    </div>
  )
}

/**
 * Single card display.
 */
function GameCardImpl({
  card,
  count = 1,
  faceDown = false,
  interactive = false,
  small = false,
  battlefield = false,
  overrideWidth,
  inCommandZone = false,
  isOpponentCard = false,
  inHand = false,
  forceTapped = false,
  suppressTapRotation = false,
  hideKeywordIcons = false,
  isGhost = false,
  enableDragToCast = false,
}: GameCardProps) {
  const voidActive = useGameStore(
    (state) => (state.spectatingState?.gameState ?? state.gameState)?.voidActive ?? false
  )
  // Store *actions* are never subscribed to here: they never change, yet each subscription still
  // runs on every store write (hover writes included, at up to 60 Hz). Handlers call them through
  // `useGameStore.getState()` instead.
  //
  // Subscribe to the per-card boolean, not the global selectedCardId, so that
  // selecting a card only re-renders the two cards whose selection state flips
  // (Zustand bails out on Object.is-equal selector results) instead of every
  // card on the battlefield.
  const isSelected = useGameStore((state) => state.selectedCardId === card.id)
  // The interaction in progress (targeting, combat, decisions, payment selections), reduced to what
  // it means for this card — see useCardInteractionState. Hotseat's "which row is ours" is folded in.
  const {
    isInTargetingMode, isValidTarget, isSelectedTarget, isBeingCast, isBeingCycled, costIfSacrificed,
    hasPendingDecision, isChooseTargetsDecision, isValidDecisionTarget, isManaPaymentWindow,
    isTriggerYesNo, isDecisionSubject, previouslyChosen,
    hasDecisionSelection, isValidDecisionSelection, isSelectedDecisionOption,
    isDistributeTarget, distributeAllocated, distributePreventsDamage, distributeRemaining, distributeMinPerTarget, distributeMaxForCard,
    counterCreature, counterDistInner, counterDistFull,
    isInManaSelectionMode, isManaValidSource, isManaSelected,
    isInTapForPowerMode, isValidTapForPowerCreature, isSelectedTapForPowerCreature,
    isInConvokeMode, isValidConvokeCreature, isSelectedConvokeCreature,
    isInTapForGenericMode, isValidTapForGenericPermanent, isSelectedTapForGenericPermanent,
    isInHarmonizeMode, isValidHarmonizeCreature, isSelectedHarmonizeCreature,
    isInAttackerMode, isInBlockerMode, isValidAttacker, isSelectedAsAttacker, bandIndex, isBandDropTarget,
    isValidBlocker, isSelectedAsBlocker, isAttackingInBlockerMode, isMustBeBlocked, isBystanderAttacker,
    isValidAttackTargetCard, isAttackTargetWithAttackers, isTargetedByAttacker,
    isDraggingThisBlocker, isDraggingThisAttacker,
  } = useCardInteractionState({
    cardId: card.id,
    isCreature: card.cardTypes.includes('CREATURE'),
    isOpponentCard,
  })
  // `legalActions` is a fresh array on every server update, so subscribing to it re-renders this
  // card whenever *anything* happens anywhere — and on a full board that is most of the cost of
  // a click. It is only ever used to find the ways to play *this* card, which can only exist for
  // a card in hand (or a commander in the command zone); for everything on the battlefield, in a
  // graveyard, or on the stack the filter below is always empty. Handing those cards a shared
  // constant instead lets Zustand's Object.is bail-out skip them entirely.
  const canBePlayedFromHere = inHand || enableDragToCast
  const legalActions = useGameStore((state) =>
    canBePlayedFromHere ? state.legalActions : NO_LEGAL_ACTIONS
  )
  // Per-card boolean rather than the raw id: a plain click on any card writes draggingCardId
  // twice (pointer down, then up), and subscribing to the id itself made every one of those
  // writes re-render every card on the board. Only "is it this card?" is ever asked.
  const isDraggingThisCard = useGameStore((state) => state.draggingCardId === card.id)
  const isBeheldPulsing = useGameStore((state) => state.beholdPulses.some((p) => p.cardId === card.id))
  const responsive = useResponsiveContext()
  const openCardMenuOnTap = useOpenCardMenuOnTap()
  const { handleCardClick, handleDoubleClick, executeAction } = useInteraction()
  const dragStartPos = useRef<{ x: number; y: number } | null>(null)
  const handledByDrag = useRef(false)
  /** Whether the attacker was already selected when drag started (to know if short press = select or deselect) */
  const attackerWasSelected = useRef(false)

  // Hover handlers for card preview — track position via the move handler like the deckbuilder.
  //
  // Pointer events, not mouse events, and only for a device that can actually hover: a tap fires a
  // synthesized mouseenter/mousemove pair before its click, so on a phone the preview opened on top
  // of the action menu that same tap had just opened — and since no mouseleave follows a tap, it
  // stayed there. Touch reaches the preview through the long-press below instead.
  // While an action menu is open the pointer is still over the card that opened it, and the
  // preview would land on top of the menu's buttons — the menu already shows the card full-size.
  const menuOpen = useGameStore((s) => s.selectedCardId !== null)

  // An element that goes away under the pointer gets no leave event: tapping lands to pay regroups
  // them, and the preview of the land under the cursor stayed up over the next decision.
  const openedPreview = useRef(false)
  useEffect(() => () => {
    if (!openedPreview.current) return
    openedPreview.current = false
    const store = useGameStore.getState()
    if (store.hoveredCardId === card.id) store.hoverCard(null)
  }, [card.id])

  const handleHoverEnter = useCallback((e: React.PointerEvent) => {
    if (e.pointerType === 'touch' || menuOpen) return
    openedPreview.current = true
    useGameStore.getState().hoverCard(card.id, { x: e.clientX, y: e.clientY })
  }, [card.id, menuOpen])

  const handleHoverMove = useCallback((e: React.PointerEvent) => {
    if (e.pointerType === 'touch') return
    moveHoverPosition({ x: e.clientX, y: e.clientY })
  }, [])

  // Guarded on touch too: without it a finger straying off the card during a long-press would clear
  // the preview that long-press just opened.
  const handleHoverLeave = useCallback((e: React.PointerEvent) => {
    if (e.pointerType === 'touch') return
    openedPreview.current = false
    useGameStore.getState().hoverCard(null)
  }, [])

  const inspect = useCardInspection()

  // Hover state for the copy-of badge — shows the *original* card preview
  // (e.g. Mockingbird) instead of the copied card's preview (e.g. Glory Seeker).
  const [copyBadgeHoverPos, setCopyBadgeHoverPos] = useState<{ x: number; y: number } | null>(null)

  // Check if card has legal actions (is playable)
  const hasLegalActions = useHasLegalActions(card.id)

  // Per-card boolean selectors (see isSelected above): hover and auto-tap
  // preview change on every mouse move between cards, so subscribing to the
  // raw global values here would re-render the entire battlefield on each
  // hover transition. Selecting the boolean confines re-renders to the cards
  // whose state actually changes.
  const isHovered = useGameStore((state) => state.hoveredCardId === card.id)
  const isInAutoTapPreview = useGameStore((state) => state.autoTapPreview?.includes(card.id) ?? false)

  const isTapped = suppressTapRotation ? false : (card.isTapped || forceTapped)
  const isPhasedOut = card.isPhasedOut === true
  // "Won't untap" — DOESNT_UNTAP / CANT_BECOME_UNTAPPED / exerted, collapsed to the strongest one.
  // Battlefield-only: the restrictions are continuous effects on a permanent, so the same card seen
  // in a graveyard or hand pile must not wear the lock.
  const untapRestriction = battlefield ? untapRestrictionOf(card) : null
  // Sideways-printed cards — Rooms (CR 709.5), other split layouts, battles (CR 310) — are rotated
  // +90° on the battlefield so the image reads landscape (the source orientation matches "tilt head
  // right"). Tap state stacks an additional +90° on top (= 180° upside-down portrait), preserving
  // the standard "tap = +90° from current" semantic. One flag decides it for every such family
  // (server-side `CardDefinition.isLandscapePrint`), and it's per *face*, so a Siege recast as its
  // portrait back face stops being rotated.
  const isLandscapePrint = !faceDown && (!!battlefield || inCommandZone) && card.isLandscapeFace === true
  const totalRotateDeg = (isLandscapePrint ? 90 : 0) + (isTapped ? 90 : 0)
  /** The next "N+" of a permanent with station symbols; null for anything else, and past the last one. */
  const stationLevel = battlefield && !faceDown ? nextStationLevel(card.stationLevels, getChargeCounters(card)) : null
  // Applied wherever a chip counter-rotates by `-totalRotateDeg`: it has to ease alongside the
  // card's own turn instead of snapping to its final angle the instant the permanent taps.
  const counterRotateTransition = battlefield && !prefersReducedMotion() ? CARD_COUNTER_ROTATE_TRANSITION : undefined
  // A battle drawn across the table is still controlled by whoever cast it; the tooltip says who
  // protects it and who controls it, since only one of the two is implied by where it sits.
  const battleTooltip = useGameStore((state) => {
    if (!battlefield || !isBattle(card)) return undefined
    const players = (state.spectatingState?.gameState ?? state.gameState)?.players ?? []
    const nameOf = (id: EntityId | null | undefined) =>
      players.find((p) => p.playerId === id)?.name ?? 'unknown'
    const defense = `Defense ${card.counters[CounterType.DEFENSE] ?? 0}`
    if (!card.protectorId) return defense
    return `${defense} — protected by ${nameOf(card.protectorId)}, controlled by ${nameOf(card.controllerId)}`
  })
  const needsLandscapeContainer = Math.abs(totalRotateDeg) % 180 === 90
  // The bottom-right stat cluster's anchor counter-rotates, so on screen the cluster sits at the
  // corner the card's printed bottom-right turned into; this slides it to the side that faces into
  // the card from there (bottom-left when tapped, top-left upside-down, top-right at 270°).
  const quarterTurns = (((totalRotateDeg / 90) % 4) + 4) % 4
  const statClusterShift = ['', 'translate(100%, 0)', 'translate(100%, 100%)', 'translate(0, 100%)'][quarterTurns] || undefined
  const statClusterOnLeft = quarterTurns === 1 || quarterTurns === 2
  // Emerge (CR 702.119a): while the sacrifice is being picked, the server has priced *every*
  // candidate — the reduction is that creature's mana value off the generic part of the emerge cost.
  // Showing each candidate's resulting cost on the card itself (`costIfSacrificed`) makes the choice
  // comparable before the click; the overlay banner only ever shows the one already selected.

  // Inline counter distribution checks (for RemoveXPlusOnePlusOneCounters cost
  // and Dawnhand Dissident's `RemoveCountersFromYourCreatures` cost). The slice
  // tracks allocation per (entityId, counterType); we render one +/- row per
  // type, so build the row list here from `availableCountersByType`. Single-type
  // creatures get one row; multi-type creatures (e.g. +1/+1 + stun) get one row
  // per type with independent caps.
  const isCounterDistTarget = counterCreature != null
  const counterRows: ReadonlyArray<{ counterType: string; available: number; allocated: number }> =
    isCounterDistTarget && counterCreature
      ? (() => {
          const byType = counterCreature.availableCountersByType
          const types =
            byType && Object.keys(byType).length > 0 ? Object.keys(byType) : ['+1/+1']
          return types
            .map((t) => ({
              counterType: t,
              available: byType?.[t] ?? counterCreature.availableCounters,
              allocated: counterDistInner?.[t] ?? 0,
            }))
            .filter((r) => r.available > 0)
        })()
      : []

  // Inline damage distribution checks
  const distributeColors = distributeAccent(distributePreventsDamage)
  const distributeAtMax = distributeMaxForCard !== undefined && distributeAllocated >= distributeMaxForCard

  // The permanent the pending prompt is currently *about* (`isDecisionSubject`) — Killing Wave asks
  // "pay X life or sacrifice it" once per creature, and the prompts are otherwise identical. Ringing
  // the subject keeps "which creature is this?" answerable after minimizing the modal.

  const isInCombatMode = isInAttackerMode || isInBlockerMode

  // Banding (CR 702.22): which declared band (if any) this creature belongs to. Drives the
  // colored ring + corner badge so the player can see which creatures attack — and are blocked —
  // as a group. During the viewing player's own declare-attackers this comes from the client-side
  // bands being assembled; afterwards (the defender's blocks, combat) it comes from the server's
  // per-attacker bandId so the grouping persists.
  const isBanded = bandIndex >= 0
  const bandColor = isBanded ? bandColorFor(bandIndex) : null

  // `isBandDropTarget`: while one of your attackers is being dragged, this card is a legal band
  // drop target iff it's a valid attacker (other than the dragged one) and the band the drop would
  // make is legal (CR 702.22c: banding, or "bands with other"). Used to highlight the drop target.
  //
  // `isBystanderAttacker` (multiplayer): an attacker in this combat that is attacking a *different*
  // defender — you can't block it (CR 509.1b), so render it dimmed while you declare blocks.
  //
  // `isValidAttackTargetCard`: this permanent can be attacked — an opponent's planeswalker, or a
  // battle (CR 310.5). Deliberately *not* scoped to opponent cards: a Siege's protector is an
  // opponent of its controller (CR 310.12a), so its own controller may attack it (CR 310.9b) and
  // it sits on their side of the board. The server's `validAttackTargets` is the only authority.

  // Show playable highlight for cards that aren't purely combat-role cards.
  // Valid blockers with legal actions (e.g., activated abilities) are still playable since blocking uses drag.
  // Face-down cards can be playable too (for TurnFaceUp action)
  const isCombatRoleCard = isValidAttacker || (isValidBlocker && !hasLegalActions) || isAttackingInBlockerMode
  // A mana-payment decision is the one kind that still leaves actions open: CR 605.3a lets the
  // paying player activate mana abilities, and the server sends exactly those as legal actions
  // while the window is up. Sources already offered in the decision's own menu are excluded —
  // those get the selection highlight and a click toggles them rather than opening a menu.
  const hasActiveDecision = hasPendingDecision && !(isManaPaymentWindow && !isValidDecisionSelection)
  // While targets are being picked a click never opens an action menu, and this highlight is the same
  // blue as a legal target's: a card that merely has an action must not look like something to pick.
  const isPlayable = interactive && hasLegalActions && (!isInCombatMode || !isCombatRoleCard) && !hasActiveDecision &&
    !isInTargetingMode

  const cardImageUrl = faceDown
    ? faceDownImageUrl(card.faceDownMode)
    : getCardImageUrl(card.name, card.imageUri, 'normal')

  // Flip-layout tokens (e.g. the WOE "Cursed" / "Sorcerer" Roles) carry only one Scryfall image,
  // which shows the other face upright; imageRotation (degrees) flips the art to read correctly.
  const imageRotationStyle = !faceDown && card.imageRotation
    ? { transform: `rotate(${card.imageRotation}deg)` }
    : undefined

  // Use responsive sizes, but allow override for fitting cards in hand
  const baseWidth = small
    ? responsive.smallCardWidth
    : battlefield
      ? responsive.battlefieldCardWidth
      : responsive.cardWidth
  const width = overrideWidth ?? baseWidth
  const cardRatio = 1.4
  const height = Math.round(width * cardRatio)

  // Check if this card can be played/cast (for drag-to-play).
  // Memoized so the filter only runs when legalActions actually changes —
  // otherwise re-runs on every unrelated GameCard re-render (hover, etc.).
  const playableActions = useMemo(() => legalActions.filter((a) => {
    const action = a.action
    return (action.type === 'PlayLand' && action.cardId === card.id) ||
           (action.type === 'CastSpell' && action.cardId === card.id) ||
           (action.type === 'CycleCard' && action.cardId === card.id) ||
           (action.type === 'TypecycleCard' && action.cardId === card.id) ||
           (action.type === 'PlotCard' && action.cardId === card.id) ||
           (action.type === 'ForetellCard' && action.cardId === card.id) ||
           (action.type === 'PutCompanionIntoHand' && action.cardId === card.id) ||
           (action.type === 'SuspendCardFromHand' && action.cardId === card.id)
  }), [legalActions, card.id])
  const playableAction = playableActions[0]
  // Open the action menu when the card has more than one way to be played — including cards
  // whose only affordable option is an alternative cast (cycling/typecycling/plot) or whose
  // second price is a keyword alternative cost the server couldn't afford to enumerate
  // (impending, evoke), so the player still sees the grayed-out sibling and can choose
  // deliberately or cancel instead of silently auto-firing the lone affordable action.
  const shouldShowCastModal = computeShouldShowCastModal(playableActions, card)
  const canDragToPlay = (inHand || enableDragToCast) && playableAction && !isInCombatMode && !isInTargetingMode

  // What it costs to play this card from a face-up zone (hand or, for Commander, the command zone).
  //
  // A single number is a lie for most of the interesting cards. An adventure or split card has one
  // cost per face, kicker and offspring have a paid and an unpaid price, and convoke/delve/emerge sit
  // well above their own floor. This used to pick the first "normal" CastSpell out of the list and
  // show only that, which meant an arbitrary face on a split card, nothing at all about a kicker, and
  // the pre-reduction price on a convoke spell. Show the two ends of the span instead, and let the
  // hover preview's ladder name the individual options.
  //
  // Commander tax (CR 903.8) folds in for free because the server's `enumerateCommandZone` enumerator
  // already builds its CastSpell actions with the post-tax `manaCostString`.
  const showCastCostOverlay = inHand || enableDragToCast
  const handCostInfo = useMemo(() => {
    if (!showCastCostOverlay || faceDown || !card.manaCost) return null
    const range = handCostRange(card, buildActionOptions(card, playableActions))
    // Nothing plays the card and the server's current price matches the printed cost.
    if (!range) return { cost: card.manaCost, floor: null, isReduced: false, isIncreased: false }
    // The tint compares the *cheapest* way to play the card against the printed cost, so it says
    // "cheaper or dearer than the card claims". Judging the dear end instead would paint a kicker red
    // for merely offering a pricier mode, when its base price never moved.
    return {
      cost: range.high,
      floor: range.isRange ? range.low : null,
      ...priceAgainstPrinted(card.manaCost, range.low),
    }
  }, [showCastCostOverlay, faceDown, playableActions, card])

  // A touch starts a drag only after movement. A tap goes through handleClick, so
  // reading an attacker cannot select it or start drawing an attack arrow.
  const startDrag = useCallback(({ clientX, clientY }: { clientX: number; clientY: number }) => {
    // Start dragging attacker to assign attack target (planeswalker or player)
    // Works for both already-selected and unselected valid attackers
    // (`isInAttackerMode` already implies a combatState.)
    if (isInAttackerMode && (isSelectedAsAttacker || isValidAttacker)) {
      dragStartPos.current = { x: clientX, y: clientY }
      attackerWasSelected.current = isSelectedAsAttacker
      const store = useGameStore.getState()
      if (!isSelectedAsAttacker) {
        store.toggleAttacker(card.id) // Select it immediately so the arrow shows
      }
      store.startDraggingAttacker(card.id)
      return
    }

    if (isInBlockerMode && isValidBlocker) {
      useGameStore.getState().startDraggingBlocker(card.id)
      return
    }
    // Start dragging card from hand
    if (canDragToPlay) {
      dragStartPos.current = { x: clientX, y: clientY }
      useGameStore.getState().startDraggingCard(card.id)
    }
  }, [isInAttackerMode, isSelectedAsAttacker, isValidAttacker, isInBlockerMode, isValidBlocker, canDragToPlay, card.id])

  const canDrag = !!canDragToPlay || (isInAttackerMode && (isSelectedAsAttacker || isValidAttacker)) ||
    (isInBlockerMode && isValidBlocker)
  const inspection = inspect(card.id, canDrag ? {
    startDrag,
    cancelDrag() {
      const store = useGameStore.getState()
      if (store.draggingCardId === card.id) store.stopDraggingCard()
      if (store.draggingBlockerId === card.id) store.stopDraggingBlocker()
      if (store.draggingAttackerId === card.id) {
        store.stopDraggingAttacker()
        if (!attackerWasSelected.current && store.combatState?.selectedAttackers.includes(card.id)) {
          store.toggleAttacker(card.id)
        }
      }
      dragStartPos.current = null
    },
  } : {})

  // Handle mouse/touch up - drop blocker on attacker
  const handlePointerUp = useCallback(() => {
    if (!isInBlockerMode || !isAttackingInBlockerMode) return
    const store = useGameStore.getState()
    const draggingBlockerId = store.draggingBlockerId
    if (draggingBlockerId) {
      // Dropping on an attacker - assign the blocker
      store.assignBlocker(draggingBlockerId, card.id)
      store.stopDraggingBlocker()
    }
    // Attacker drag drop is handled in the global handler via resolveDropTarget
  }, [isInBlockerMode, isAttackingInBlockerMode, card.id])

  // Global mouse/touch up handler for card dragging (to detect drop outside hand)
  useEffect(() => {
    if (!isDraggingThisCard) return

    const handleGlobalPointerUp = (clientX: number, clientY: number) => {
      // Require minimum drag distance to prevent accidental casts
      const start = dragStartPos.current
      const draggedFarEnough = start != null &&
        Math.hypot(clientX - start.x, clientY - start.y) >= CARD_DRAG_PX
      dragStartPos.current = null

      // Check if dropped outside the hand area - if so, play the card
      // Use the top of the hand zone as a threshold: anything at or below it counts as "over the hand"
      // This way dropping anywhere along the bottom of the screen cancels the cast
      const handEl = document.querySelector('[data-zone="hand"]')
      let isOverHand = false

      if (handEl) {
        const rect = handEl.getBoundingClientRect()
        isOverHand = clientY >= rect.top
      }

      // Mark that drag handled this interaction to prevent duplicate click
      handledByDrag.current = true
      const store = useGameStore.getState()

      if (!draggedFarEnough) {
        // Short drag = click
        store.stopDraggingCard()

        // During combat mode, toggle attacker/blocker selection instead of opening action menu
        if (isInAttackerMode) {
          if (isValidAttacker) {
            store.toggleAttacker(card.id)
          }
          return
        }
        if (isInBlockerMode) {
          if (isValidBlocker && isSelectedAsBlocker) {
            store.removeBlockerAssignment(card.id)
          }
          return
        }

        // Outside combat mode, open action menu
        handleCardClick(card.id)
        return
      }

      if (!isOverHand && playableAction) {
        // If multiple casting methods available, open the modal to let player choose
        if (shouldShowCastModal) {
          store.selectCard(card.id)
          store.stopDraggingCard()
          return
        }

        // Delegate to the shared executeAction flow (handles X costs, convoke, delve,
        // additional costs, targeting, damage distribution, and direct submission)
        executeAction(playableAction)
      }
      useGameStore.getState().stopDraggingCard()
    }

    // The mouseup half must ignore a tap's compatibility sequence, or the touchend above and the
    // ghost mouseup behind it both resolve the same drag.
    const handleMouseUp = (e: MouseEvent) => {
      if (isGhostMouseEvent()) return
      handleGlobalPointerUp(e.clientX, e.clientY)
    }
    const handleTouchEnd = (e: TouchEvent) => {
      const touch = e.changedTouches[0]
      if (touch) handleGlobalPointerUp(touch.clientX, touch.clientY)
    }

    window.addEventListener('mouseup', handleMouseUp)
    window.addEventListener('touchend', handleTouchEnd)
    return () => {
      window.removeEventListener('mouseup', handleMouseUp)
      window.removeEventListener('touchend', handleTouchEnd)
    }
  }, [isDraggingThisCard, card.id, playableAction, shouldShowCastModal, executeAction, handleCardClick, isInAttackerMode, isValidAttacker, isInBlockerMode, isValidBlocker, isSelectedAsBlocker])

  // Only the dragged blocker listens for the drop. Other blockers must not submit it again.
  // For touch, we also detect drop target since touchend fires on the originating element
  useEffect(() => {
    if (!isDraggingThisBlocker) return
    // The dragged blocker, as of the drag starting — what a closure over the subscribed id held.
    const draggingBlockerId = useGameStore.getState().draggingBlockerId
    if (!draggingBlockerId) return

    const handleGlobalMouseUp = () => {
      if (isGhostMouseEvent()) return
      useGameStore.getState().stopDraggingBlocker()
    }

    const handleGlobalTouchEnd = (e: TouchEvent) => {
      const touch = e.changedTouches[0]
      const store = useGameStore.getState()
      if (touch && isInBlockerMode) {
        // Find the element under the touch point
        const elementAtPoint = document.elementFromPoint(touch.clientX, touch.clientY)
        if (elementAtPoint) {
          // Walk up the DOM to find a card element
          const cardEl = elementAtPoint.closest('[data-card-id]')
          if (cardEl) {
            const targetCardId = cardEl.getAttribute('data-card-id')
            if (targetCardId && store.combatState?.attackingCreatures.includes(targetCardId as any)) {
              store.assignBlocker(draggingBlockerId, targetCardId as any)
            }
          }
        }
      }
      store.stopDraggingBlocker()
    }

    window.addEventListener('mouseup', handleGlobalMouseUp)
    window.addEventListener('touchend', handleGlobalTouchEnd)
    return () => {
      window.removeEventListener('mouseup', handleGlobalMouseUp)
      window.removeEventListener('touchend', handleGlobalTouchEnd)
    }
  }, [isDraggingThisBlocker, isInBlockerMode])

  // Global mouse/touch up handler for attacker drag (planeswalker targeting)
  // Uses drag distance to distinguish click (toggle attacker off) from drag (assign target)
  useEffect(() => {
    if (!isDraggingThisAttacker) return
    const draggingAttackerId = card.id

    const resolveDropTarget = (clientX: number, clientY: number) => {
      const elementAtPoint = document.elementFromPoint(clientX, clientY)
      if (!elementAtPoint) return
      const store = useGameStore.getState()
      const combatState = store.combatState

      // Check if dropped on an attackable permanent (planeswalker, battle)
      const cardEl = elementAtPoint.closest('[data-card-id]')
      if (cardEl) {
        const targetCardId = cardEl.getAttribute('data-card-id') as EntityId | null
        if (targetCardId && combatState?.validAttackTargets.includes(targetCardId)) {
          store.setAttackTarget(draggingAttackerId, targetCardId)
          return
        }
        // CR 702.22: drop on another of your valid attackers → form/extend a band.
        // validCreatures is the canonical set of creatures the viewing player can
        // attack with, so checking membership keeps this path scoped to legal targets.
        if (
          targetCardId &&
          targetCardId !== draggingAttackerId &&
          combatState?.mode === 'declareAttackers' &&
          combatState.validCreatures.includes(targetCardId)
        ) {
          // Whether the band may form (CR 702.22c) is decided in the reducer from the store's
          // projected keywords — never from the DOM, where an off-screen member has no element
          // to read and used to count as "no banding". A drop the rule refuses is a no-op.
          store.linkBand(draggingAttackerId, targetCardId)
          return
        }
      }

      // Check if dropped on the opponent's life display → set player as attack target
      const lifeEl = elementAtPoint.closest('[data-life-id]')
      if (lifeEl) {
        const playerId = lifeEl.getAttribute('data-life-id')
        if (playerId) {
          store.setAttackTarget(draggingAttackerId, playerId as EntityId)
          return
        }
      }

      // Dropped anywhere on an opponent's board (the viewed board in multiplayer) or
      // their rail chip → attack that player. Validated against the server's attack
      // targets so a drop on a dead/invalid seat is a no-op.
      const defenderEl = elementAtPoint.closest('[data-opponent-board], [data-rail-chip]')
      if (defenderEl) {
        const playerId = (defenderEl.getAttribute('data-opponent-board')
          ?? defenderEl.getAttribute('data-rail-chip')) as EntityId | null
        if (playerId && combatState?.validAttackTargets.includes(playerId)) {
          store.setAttackTarget(draggingAttackerId, playerId)
        }
      }
    }

    const handleGlobalPointerUp = (clientX: number, clientY: number) => {
      const start = dragStartPos.current
      const draggedFarEnough = start != null &&
        Math.hypot(clientX - start.x, clientY - start.y) >= CARD_DRAG_PX
      dragStartPos.current = null
      handledByDrag.current = true

      if (!draggedFarEnough) {
        // Short press = click
        useGameStore.getState().stopDraggingAttacker()
        if (attackerWasSelected.current) {
          // Was already selected → toggle off (deselect)
          useGameStore.getState().toggleAttacker(card.id)
        }
        // If wasn't selected, we already selected it in handlePointerDown → stays selected
        return
      }

      // Long drag - resolve where we dropped
      resolveDropTarget(clientX, clientY)
      useGameStore.getState().stopDraggingAttacker()
    }

    const handleMouseUp = (e: MouseEvent) => {
      if (isGhostMouseEvent()) return
      handleGlobalPointerUp(e.clientX, e.clientY)
    }
    const handleTouchEnd = (e: TouchEvent) => {
      const touch = e.changedTouches[0]
      if (touch) {
        const start = dragStartPos.current
        const draggedFarEnough = start != null &&
          Math.hypot(touch.clientX - start.x, touch.clientY - start.y) >= CARD_DRAG_PX
        dragStartPos.current = null
        handledByDrag.current = true

        if (draggedFarEnough) {
          resolveDropTarget(touch.clientX, touch.clientY)
        } else if (attackerWasSelected.current) {
          useGameStore.getState().toggleAttacker(card.id)
        }
      }
      useGameStore.getState().stopDraggingAttacker()
    }

    window.addEventListener('mouseup', handleMouseUp)
    window.addEventListener('touchend', handleTouchEnd)
    return () => {
      window.removeEventListener('mouseup', handleMouseUp)
      window.removeEventListener('touchend', handleTouchEnd)
    }
  }, [isDraggingThisAttacker, card.id])

  const handleClick = () => {
    // If the drag handler already processed this interaction, skip
    if (handledByDrag.current) {
      handledByDrag.current = false
      return
    }
    const store = useGameStore.getState()

    // Handle mana selection mode - click to toggle source
    if (isInManaSelectionMode && isManaValidSource) {
      store.toggleManaSource(card.id)
      return
    }

    // Block all other interactions during mana mode
    if (isInManaSelectionMode) return

    // Handle crew selection mode - click to toggle creature
    if (isInTapForPowerMode && isValidTapForPowerCreature) {
      store.toggleTapForPowerCreature(card.id)
      return
    }

    // Handle convoke selection mode - click to toggle creature
    if (isInConvokeMode && isValidConvokeCreature) {
      // If already selected, deselect (payingColor doesn't matter for deselect)
      if (isSelectedConvokeCreature) {
        store.toggleConvokeCreature(card.id, card.name, null)
      } else {
        // Which colour this creature pays is a preference the shared cost estimate picks
        // (`pickConvokeColor`); the server checks the creature actually is that colour. Colours
        // arrive as backend enum names ("WHITE") and go back the same way so kotlinx can read them.
        const convokeSelectionState = store.convokeSelectionState
        if (convokeSelectionState) {
          const creatureInfo = convokeSelectionState.validCreatures.find((c) => c.entityId === card.id)
          const convoked: Record<string, { color: string | null }> = {}
          for (const sel of convokeSelectionState.selectedCreatures) convoked[sel.entityId] = { color: sel.payingColor }
          const remaining = getRemainingCostAfterConvoke(parseManaCost(convokeSelectionState.manaCost), convoked)
          const payingColor = pickConvokeColor(remaining, creatureInfo?.colors ?? [])
          // Nothing left for this creature to pay: the server refuses a tap that pays for nothing. A cost
          // that grows with the number of targets is shown at its cheapest, so it can't be judged here.
          if (!payingColor && !remaining.some((s) => /^\d+$/.test(s)) && !convokeSelectionState.actionInfo.manaCostByTargetCount) return
          store.toggleConvokeCreature(card.id, card.name, payingColor)
        }
      }
      return
    }

    // Handle tap-for-generic selection mode - click to toggle an eligible permanent
    if (isInTapForGenericMode && isValidTapForGenericPermanent) {
      store.toggleTapForGenericPermanent(card.id)
      return
    }

    // Handle harmonize creature-tap mode - click to select/deselect the single creature
    if (isInHarmonizeMode && isValidHarmonizeCreature) {
      store.toggleHarmonizeCreature(card.id)
      return
    }

    // Block all other interactions during crew mode
    if (isInTapForPowerMode) return

    // While counters are being picked only the +/- buttons act: a card must not open its action menu over them.
    if (store.counterDistributionState) return

    // Handle inline distribute mode - click to add damage
    if (isDistributeTarget && distributeRemaining > 0 && !distributeAtMax) {
      store.incrementDistribute(card.id)
      return
    }

    // Handle targeting mode clicks - click to select, click again to unselect
    if (isInTargetingMode) {
      if (isSelectedTarget) {
        store.removeTarget(card.id)
        return
      }
      if (isValidTarget) {
        store.addTarget(card.id)
        return
      }
    }

    // Handle pending ChooseTargetsDecision clicks
    if (isChooseTargetsDecision && isValidDecisionTarget && !hasDecisionSelection) {
      store.submitTargetsDecision(store.pendingDecision!.id, { 0: [card.id] })
      return
    }

    // Handle decision selection mode clicks (SelectCardsDecision with useTargetingUI)
    if (isValidDecisionSelection) {
      store.toggleDecisionSelection(card.id)
      return
    }

    // Handle attacker mode clicks
    if (isInAttackerMode) {
      if (isValidAttacker) {
        store.toggleAttacker(card.id)
        return
      }
      // Clicking an opponent's planeswalker assigns the last selected attacker to it
      const selectedAttackers = store.combatState?.selectedAttackers ?? []
      if (isValidAttackTargetCard && selectedAttackers.length > 0) {
        const lastAttacker = selectedAttackers[selectedAttackers.length - 1]!
        store.setAttackTarget(lastAttacker, card.id)
        return
      }
      // Non-attacker cards fall through to normal selection
    }

    // Handle blocker mode clicks - clicking an assigned blocker removes it
    if (isInBlockerMode) {
      if (isValidBlocker && isSelectedAsBlocker) {
        store.removeBlockerAssignment(card.id)
        return
      }
      if (isAttackingInBlockerMode) {
        return  // Handled by drag-and-drop mouseup
      }
      if (isValidBlocker && !hasLegalActions) {
        return  // Pure blocker with no abilities, handled by drag-and-drop
      }
      // Non-blocker/non-attacker cards fall through to normal selection
    }

    // Normal card selection (outside combat mode)
    // Use handleCardClick which handles X cost spells, targeting, and single-action auto-execute
    if (interactive && !isInTargetingMode) {
      if (isSelected) {
        store.selectCard(null)
      } else {
        handleCardClick(card.id)
      }
      return
    }

    // Without hover there is no other way to read a card, so on touch every card the player can
    // actually see opens the menu — an opponent's permanent is `interactive={false}` and would
    // otherwise swallow the tap, leaving its rules text unreachable. The menu it gets holds only
    // "View card"; a face-down card is skipped because there is nothing to reveal.
    if (openCardMenuOnTap && !faceDown && !isInTargetingMode && !isInCombatMode) {
      openCardMenuOnTap(card.id)
    }
  }

  // Inline Yes/No buttons on a trigger's source: answer the decision pending at click time.
  const submitInlineYesNo = (choice: boolean) => {
    const { pendingDecision, submitYesNoDecision } = useGameStore.getState()
    if (pendingDecision) submitYesNoDecision(pendingDecision.id, choice)
  }

  // Double-click handler - auto-cast if possible
  const handleDoubleClickEvent = () => {
    // Skip if in special modes
    if (isInTargetingMode || isChooseTargetsDecision || isValidDecisionSelection || isInManaSelectionMode) {
      return
    }
    // Skip for combat-role cards during combat (attackers, blockers, attacking creatures)
    if (isInCombatMode && (isValidAttacker || isValidBlocker || isAttackingInBlockerMode)) {
      return
    }

    // Only handle interactive cards
    if (interactive) {
      handleDoubleClick(card.id)
    }
  }

  // Determine border color based on state
  // Priority: attacking > blocking > selected > validTarget > validAttacker/Blocker > playable > default
  let borderStyle = '2px solid #333'
  let boxShadow = '0 2px 8px rgba(0,0,0,0.5)'

  if (isSelectedAsAttacker) {
    // Red for attacking creatures
    borderStyle = '3px solid #ff4444'
    boxShadow = '0 0 16px rgba(255, 68, 68, 0.7), 0 0 32px rgba(255, 68, 68, 0.4)'
  } else if (isSelectedAsBlocker) {
    // Blue for blocking creatures
    borderStyle = '3px solid #4488ff'
    boxShadow = '0 0 16px rgba(68, 136, 255, 0.7), 0 0 32px rgba(68, 136, 255, 0.4)'
  } else if (isMustBeBlocked) {
    // Red pulsing glow for must-be-blocked attackers (Alluring Scent)
    borderStyle = '3px solid #ff3333'
    boxShadow = '0 0 16px rgba(255, 51, 51, 0.8), 0 0 32px rgba(255, 51, 51, 0.5), 0 0 48px rgba(255, 51, 51, 0.3)'
  } else if (isTargetedByAttacker) {
    // Red highlight for planeswalkers currently targeted by an attacker
    borderStyle = '3px solid #ff4444'
    boxShadow = '0 0 16px rgba(255, 68, 68, 0.7), 0 0 32px rgba(255, 68, 68, 0.4)'
  } else if (isAttackingInBlockerMode) {
    // Orange glow for attackers that can be blocked
    borderStyle = '3px solid #ff8800'
    boxShadow = '0 0 12px rgba(255, 136, 0, 0.6), 0 0 24px rgba(255, 136, 0, 0.3)'
  } else if (isSelectedTarget) {
    // Green highlight for selected targets (already chosen in targeting mode)
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isSelectedDecisionOption || (previouslyChosen && !isValidDecisionSelection)) {
    // Green highlight for selected decision options
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isTriggerYesNo) {
    // Orange/gold glow for the trigger creature (matches distribute target style)
    borderStyle = '3px solid #ff6b35'
    boxShadow = '0 0 16px rgba(255, 107, 53, 0.7), 0 0 32px rgba(255, 107, 53, 0.4)'
  } else if (isDecisionSubject) {
    // Same orange as the decision modal's ring around this card — one visual language for
    // "this is the object the current prompt is about".
    borderStyle = '3px solid var(--color-decision-subject)'
    boxShadow = '0 0 16px var(--color-decision-subject-glow), 0 0 32px var(--color-decision-subject-shadow)'
  } else if (isDistributeTarget && distributeAllocated > 0) {
    // Orange for distribute targets with damage allocated, blue when the shares prevent damage
    borderStyle = `3px solid ${distributeColors.border}`
    boxShadow = distributeColors.glow
  } else if (isDistributeTarget) {
    // Dimmer for unallocated distribute targets
    borderStyle = `2px solid ${distributeColors.idleBorder}`
    boxShadow = distributeColors.idleGlow
  } else if (isManaSelected) {
    // Green highlight for selected mana sources
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isManaValidSource && isHovered) {
    // Bright blue highlight when hovering over a valid mana source
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isManaValidSource) {
    // Blue highlight for valid mana sources
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isSelectedTapForPowerCreature) {
    // Green highlight for selected crew creatures
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isValidTapForPowerCreature && isHovered) {
    // Bright blue highlight when hovering over a valid crew creature
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidTapForPowerCreature) {
    // Blue highlight for valid crew creatures
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isSelectedConvokeCreature) {
    // Green highlight for selected convoke creatures
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isValidConvokeCreature && isHovered) {
    // Bright blue highlight when hovering over a valid convoke creature
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidConvokeCreature) {
    // Blue highlight for valid convoke creatures
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isSelectedTapForGenericPermanent) {
    // Green highlight for permanents selected to tap for generic mana
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isValidTapForGenericPermanent && isHovered) {
    // Bright blue highlight when hovering over a tappable permanent
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidTapForGenericPermanent) {
    // Blue highlight for permanents eligible to tap for generic mana
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isSelectedHarmonizeCreature) {
    // Green highlight for the creature tapped for harmonize
    borderStyle = `3px solid ${SELECTED_COLOR}`
    boxShadow = `0 0 20px ${SELECTED_GLOW}, 0 0 40px ${SELECTED_SHADOW}`
  } else if (isValidHarmonizeCreature && isHovered) {
    // Bright blue highlight when hovering over a tappable harmonize creature
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidHarmonizeCreature) {
    // Blue highlight for creatures that can be tapped for harmonize
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isSelected && (!isInCombatMode || !isCombatRoleCard)) {
    borderStyle = '3px solid #ffff00'
    boxShadow = '0 8px 20px rgba(255, 255, 0, 0.4)'
  } else if ((isValidDecisionSelection || isValidTarget || isValidDecisionTarget) && isHovered) {
    // Bright light-blue highlight when hovering over a valid target/option
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidDecisionSelection || isValidTarget || isValidDecisionTarget) {
    // Light-blue highlight for valid targets/options
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if ((isValidAttacker || isValidBlocker) && isHovered) {
    // Bright highlight when hovering over a valid attacker/blocker
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isValidAttacker || isValidBlocker) {
    // Light-blue highlight for valid attackers/blockers
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isAttackTargetWithAttackers && isHovered) {
    // Bright orange highlight when hovering over a valid planeswalker attack target
    borderStyle = '3px solid #ff8800'
    boxShadow = '0 0 16px rgba(255, 136, 0, 0.7), 0 0 32px rgba(255, 136, 0, 0.4)'
  } else if (isAttackTargetWithAttackers) {
    // Orange highlight for valid planeswalker attack targets
    borderStyle = '2px solid #ff8800'
    boxShadow = '0 0 12px rgba(255, 136, 0, 0.5), 0 0 24px rgba(255, 136, 0, 0.3)'
  } else if (isGhost && card.isPreparedSpell && isHovered) {
    // Prepared spell copy (Secrets of Strixhaven): brighter lavender rim matching its creature's
    // "Prepared" badge, so the hand ghost card clearly reads as coming from a prepared creature.
    borderStyle = '3px solid #cdb8ff'
    boxShadow = '0 0 20px rgba(143, 111, 224, 0.95), 0 0 40px rgba(143, 111, 224, 0.5)'
  } else if (isGhost && card.isPreparedSpell) {
    borderStyle = '2px solid #a98bff'
    boxShadow = '0 0 12px rgba(143, 111, 224, 0.7), 0 0 24px rgba(143, 111, 224, 0.35)'
  } else if (isPlayable && isGhost && isHovered) {
    // Bright purple highlight when hovering over a playable ghost card
    borderStyle = '3px solid #aa77ee'
    boxShadow = '0 0 20px rgba(170, 119, 238, 0.9), 0 0 40px rgba(136, 85, 204, 0.5)'
  } else if (isPlayable && isGhost) {
    // Purple highlight for playable ghost cards
    borderStyle = '2px solid #8855cc'
    boxShadow = '0 0 12px rgba(136, 85, 204, 0.5), 0 0 24px rgba(136, 85, 204, 0.3)'
  } else if (isGhost) {
    // Dim purple border for ghost cards that aren't playable
    borderStyle = '2px solid #6644aa'
    boxShadow = '0 0 8px rgba(102, 68, 170, 0.4), 0 0 16px rgba(102, 68, 170, 0.2)'
  } else if (isBeingCast) {
    // Amber border for the card currently being cast (not selectable as a cost target)
    borderStyle = '2px solid #d4a017'
    boxShadow = '0 0 12px rgba(212, 160, 23, 0.5), 0 0 24px rgba(212, 160, 23, 0.3)'
  } else if (isPlayable && isHovered) {
    // Bright cyan highlight when hovering over a playable card
    borderStyle = `3px solid ${TARGET_COLOR_BRIGHT}`
    boxShadow = `0 0 20px ${TARGET_GLOW_BRIGHT}, 0 0 40px ${TARGET_GLOW_OUTER}`
  } else if (isPlayable) {
    // Cyan highlight for playable cards
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  } else if (isInAutoTapPreview) {
    // Cyan highlight for lands that would be auto-tapped
    borderStyle = `2px solid ${TARGET_COLOR}`
    boxShadow = `0 0 12px ${TARGET_GLOW}, 0 0 24px ${TARGET_SHADOW}`
  }

  // Void ability word (Edge of Eternities): when the global void condition is satisfied this
  // turn and this card has a "Void —" ability, render an eerie cosmic halo — a tight dark
  // indigo rim with a soft violet/starlight bloom layered on top of any other state glow.
  // The em dash check covers both U+2014 ("—") and the ASCII fallback "--".
  const hasVoidAbility =
    card.oracleText.includes('Void —') || card.oracleText.includes('Void --')
  const voidEligible = inHand && !faceDown && voidActive && hasVoidAbility
  if (voidEligible) {
    // Inner: razor-thin near-black ring (the "edge of nothing").
    // Mid:   cool violet bloom.
    // Outer: faint cyan-purple starlight diffused into the dark.
    const voidHalo = [
      '0 0 0 1px rgba(8, 4, 20, 0.95)',
      '0 0 8px rgba(60, 22, 120, 0.7)',
      '0 0 22px rgba(96, 44, 180, 0.55)',
      '0 0 44px rgba(150, 100, 230, 0.28)',
      '0 0 72px rgba(80, 60, 200, 0.18)',
    ].join(', ')
    boxShadow = boxShadow ? `${boxShadow}, ${voidHalo}` : voidHalo
  }

  // Determine cursor
  const canInteract = interactive || isValidTarget || isValidDecisionTarget || isValidDecisionSelection || isValidAttacker || isValidBlocker || isAttackingInBlockerMode || isValidAttackTargetCard || canDragToPlay || isDistributeTarget || isManaValidSource || isValidTapForPowerCreature || isValidConvokeCreature || isValidTapForGenericPermanent || isValidHarmonizeCreature
  const baseCursor = canInteract ? 'pointer' : 'default'
  const cursor = isValidBlocker || isValidAttacker || isSelectedAsAttacker || canDragToPlay ? 'grab' : baseCursor

  // Check if currently being dragged (attacker, blocker, or hand card)
  const isBeingDragged = isDraggingThisBlocker || isDraggingThisAttacker || isDraggingThisCard

  // Container dimensions - expand width when the card sits sideways (tapped permanents
  // and Rooms always-landscape) to prevent overlap with neighbours.
  const containerWidth = needsLandscapeContainer && (battlefield || inCommandZone) ? height + 8 : width
  const containerHeight = height

  // A sideways card rotates about its center, so its visible band is only `width` tall and
  // sits (height - width) / 2 inside the box top *and* bottom. Left there it floats: a tapped
  // permanent shares no edge with its upright neighbours in a bottom-aligned row. Drop it so
  // the band's lower edge rests on the container bottom — the line upright cards sit on — and
  // tapping reads as the card lying down in place rather than shrinking toward its middle.
  const landscapeDrop = needsLandscapeContainer && (battlefield || inCommandZone) ? (height - width) / 2 : 0
  // Top edge of the visible band relative to the container, after the drop. The commander
  // crown and non-legendary chip hang off this rather than the box, so they keep hugging the
  // card instead of drifting above it when it turns sideways.
  const bandTop = landscapeDrop * 2

  const cardElement = (
    <div
      data-card-id={card.id}
      {...(isGhost ? { 'data-ghost': 'true' } : {})}
      {...(isTapped ? { 'data-tapped': 'true' } : {})}
      onClick={handleClick}
      onDoubleClick={handleDoubleClickEvent}
      /* Mouse and touch both drive the drag handlers, so every mouse one has to ignore the
         compatibility sequence a tap fires after touchend — see utils/ghostMouse. */
      data-card-surface=""
      onMouseDown={(e) => {
        if (isGhostMouseEvent()) return
        handledByDrag.current = false
        if (canDrag) e.preventDefault()
        startDrag(e)
      }}
      onMouseUp={() => { if (!isGhostMouseEvent()) handlePointerUp() }}
      onTouchStart={(e) => {
        handledByDrag.current = false
        inspection.onTouchStart(e)
      }}
      onPointerEnter={handleHoverEnter}
      onPointerMove={handleHoverMove}
      onPointerLeave={handleHoverLeave}
      style={{
        ...styles.card,
        width,
        height,
        // Battlefield cards resize as the board fills up or empties out (see
        // battlefieldLayout.ts); ease the size change so a card entering play
        // reads as the board settling rather than everything jumping. The same
        // `transform` leg animates the 90deg turn when the permanent taps or untaps.
        ...(battlefield ? { transition: prefersReducedMotion() ? CARD_REDUCED_MOTION_TRANSITION : CARD_RESIZE_TRANSITION } : {}),
        borderRadius: responsive.isMobile ? 4 : 8,
        cursor,
        border: isBeheldPulsing ? '3px solid #eab308' : borderStyle,
        pointerEvents: 'auto',
        // `translateY(landscapeDrop)` is listed first so it applies in screen space, outside
        // the rotation; the selection lift stays after it, as before.
        transform: `${landscapeDrop ? `translateY(${landscapeDrop}px)` : ''} ${totalRotateDeg ? `rotate(${totalRotateDeg}deg)` : ''} ${isSelected && (!isInCombatMode || !isCombatRoleCard) ? 'translateY(-8px)' : ''}`,
        transformOrigin: 'center',
        // Commander gold *glow* — soft halo, deliberately no hard 1–2px rim so it doesn't read
        // like the playable-action outline. Inner halo sits close to the card for readable
        // intensity; outer halo gives the glow some reach without bleeding too far.
        boxShadow: card.isCommander && !faceDown
          ? `${boxShadow}, 0 0 6px 2px rgba(212, 175, 55, 0.6), 0 0 14px 4px rgba(212, 175, 55, 0.3)`
          : boxShadow,
        opacity: isPhasedOut ? 0.4 : isBeingDragged ? 0.6 : (isGhost && card.isPreparedSpell) ? 0.82 : isGhost ? 0.55 : isBystanderAttacker ? 0.45 : (inHand && isInTargetingMode && !isValidTarget && !isBeingCast) ? 0.35 : 1,
        // Phased-out permanents (Rule 702.26) are treated as though they don't exist —
        // desaturate so they read as "not really there" while still showing the board slot.
        ...(isPhasedOut ? { filter: 'grayscale(0.7)' } : {}),
        touchAction: canDrag ? 'pinch-zoom' : 'manipulation',
        ...(voidEligible ? { outline: '1px solid rgba(140, 90, 220, 0.55)', outlineOffset: '2px' } : {}),
        ...(isBeheldPulsing ? { animation: 'beholdPulse 1.1s ease-in-out infinite alternate' } : {}),
        // Warp (CR 702.185): a breathing cosmic halo around a permanent cast for its warp cost. The
        // box-shadow lives on the card div (not a child) so it isn't clipped by `overflow: hidden`;
        // a beheld pulse, when active, wins the single `animation` slot.
        ...(battlefield && card.isWarped && !faceDown && !isBeheldPulsing
          ? { animation: 'warpHaloPulse 2.6s ease-in-out infinite' }
          : {}),
        // Banding: colored ring + glow on every member of a declared band (CR 702.22).
        ...(isBanded && bandColor ? {
          outline: `2px solid ${bandColor.border}`,
          outlineOffset: '1px',
          boxShadow: `${boxShadow}, 0 0 9px 2px ${bandColor.glow}`,
        } : {}),
        // Highlight a legal band drop target while an attacker is being dragged over it.
        ...(isBandDropTarget ? {
          outline: '2px dashed #ffd54f',
          outlineOffset: '2px',
        } : {}),
      }}
    >
      {/* Legacy art-only token images need a generated frame; full token-card images render directly. */}
      {!faceDown && card.isToken && card.imageUri?.includes('/art_crop/') ? (
        <div style={{
          ...styles.tokenFrame,
          background: getTokenFrameGradient(card.colors),
        }}>
          <div style={{
            ...styles.tokenNameBar,
            color: getTokenFrameTextColor(card.colors),
            fontSize: responsive.badges.smallLabelFontSize,
          }}>
            {card.name}
          </div>
          <div style={styles.tokenArtBox}>
            <img
              src={cardImageUrl}
              alt={card.name}
              style={imageRotationStyle ? { ...styles.tokenArtImage, ...imageRotationStyle } : styles.tokenArtImage}
            />
          </div>
          <div style={{
            ...styles.tokenTypeBar,
            color: getTokenFrameTextColor(card.colors),
            fontSize: responsive.isMobile ? 6 : 8,
          }}>
            {card.typeLine}
          </div>
        </div>
      ) : (
        <>
          <img
            src={cardImageUrl}
            alt={faceDown ? 'Card back' : card.name}
            style={imageRotationStyle ? { ...styles.cardImage, ...imageRotationStyle } : styles.cardImage}
            onError={(e) => {
              const img = e.currentTarget
              const fallbackUrl = getScryfallFallbackUrl(card.name, 'normal')
              // Try Scryfall API fallback if not already using it
              if (!faceDown && !img.src.includes('api.scryfall.com')) {
                img.src = fallbackUrl
              } else {
                // Both imageUri and Scryfall failed, show text fallback
                img.style.display = 'none'
                const fallback = img.nextElementSibling as HTMLElement
                if (fallback) fallback.style.display = 'flex'
              }
            }}
          />
          {/* Fallback when image fails */}
          <div style={styles.cardFallback}>
            <div style={{
              ...styles.cardFallbackInner,
              backgroundColor: getCardFallbackColor(card.colors),
            }}>
              <span style={{
                ...styles.cardFallbackName,
                fontSize: responsive.fontSize.small,
              }}>
                {faceDown ? '' : card.name}
              </span>
              {!faceDown && card.typeLine && (
                <span style={{
                  ...styles.cardFallbackType,
                  fontSize: Math.max(responsive.fontSize.small - 2, 8),
                }}>
                  {card.typeLine}
                </span>
              )}
              {!faceDown && card.power !== null && card.toughness !== null && (
                <span style={{
                  ...styles.cardFallbackPT,
                  fontSize: responsive.fontSize.normal,
                  color: getPTColor(card.power, card.toughness, card.basePower, card.baseToughness),
                }}>
                  {card.power}/{card.toughness}
                </span>
              )}
            </div>
          </div>
        </>
      )}

      {/* Tapped indicator */}
      {isTapped && (
        <div style={styles.tappedOverlay} />
      )}

      {/* Summoning sickness indicator */}
      {battlefield && card.hasSummoningSickness && card.cardTypes.includes('CREATURE') && (
        <div style={styles.summoningSicknessOverlay}>
          <div style={{ ...styles.summoningSicknessIcon, fontSize: responsive.badges.sicknessIconSize }}>💤</div>
        </div>
      )}

      {/* "Won't untap" — DOESNT_UNTAP, CANT_BECOME_UNTAPPED, or exerted (CR 701.43a), whichever is
          strongest (see untapRestrictionOf). One padlock covers all three because they read the same
          from across the table; the tooltip says which. The chip counter-rotates so the lock stays
          upright on a tapped (rotated) permanent — which is exactly when it matters most. */}
      {untapRestriction && (
        <div
          aria-label={untapRestriction.label}
          title={untapRestriction.label}
          style={{
            position: 'absolute',
            top: 3,
            right: 3,
            width: responsive.badges.ptFontSize * 1.7,
            height: responsive.badges.ptFontSize * 1.7,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            borderRadius: '50%',
            transform: totalRotateDeg ? `rotate(${-totalRotateDeg}deg)` : undefined,
            transition: counterRotateTransition,
            background: 'radial-gradient(circle at 35% 30%, #123246 0%, #06121c 80%)',
            // A permanent lock gets the full frost ring; the one-shot exert marker is muted so the
            // two are distinguishable at a glance without reading the tooltip.
            border: `1px solid ${untapRestriction.permanent ? UNTAP_FROST_RIM : UNTAP_FROST_FILL}`,
            boxShadow: untapRestriction.permanent
              ? `0 0 6px 1px ${UNTAP_FROST_FILL}, inset 0 1px 1px rgba(0, 0, 0, 0.5)`
              : 'inset 0 1px 1px rgba(0, 0, 0, 0.5)',
            fontSize: responsive.badges.ptFontSize * 0.95,
            lineHeight: 1,
            opacity: untapRestriction.permanent ? 1 : 0.8,
            zIndex: 7,
            pointerEvents: 'none',
          }}
        >
          🔒
        </div>
      )}

      {/* A tapped permanent that won't untap is frozen, not merely tapped — the two look identical
          without this. A cold wash over the whole card separates "will be back next turn" from
          "stays like this", which is the read that changes how you attack into the board. */}
      {untapRestriction && isTapped && (
        <div style={styles.untapLockedOverlay} />
      )}

      {/* Bottom-right stat cluster — P/T (or a planeswalker's loyalty) with the stat-changing counters
          stacked above it. It stays upright when the permanent taps, like every other in-card chip,
          but it can't simply counter-rotate in place: a pill that is wider than tall would poke out
          of the card and onto the +1/+1 chip. So the cluster hangs off a zero-size anchor pinned at
          the card's bottom-right corner; the anchor counter-rotates (net rotation zero on screen),
          and the content slides to whichever side of the anchor faces into the card — on a tapped
          card that corner is the visual bottom-left, where the badge already sat sideways. The
          corner it leaves is the one the won't-untap lock and charge chips turn into when tapped,
          so nothing new collides, and both legs ride the card's own turn curve. */}
      {battlefield && (
        (card.power !== null && card.toughness !== null) ||
        (getLoyaltyCounters(card) > 0 && (card.power === null || card.power === undefined)) ||
        hasStatCounters(card) ||
        getPlagueCounters(card) > 0 ||
        card.saddleRequirement != null || card.crewRequirement != null || card.isCrewed
      ) && (
        <div style={{
          position: 'absolute',
          right: 4,
          bottom: 4,
          width: 0,
          height: 0,
          zIndex: 5,
          pointerEvents: 'none',
          transform: totalRotateDeg ? `rotate(${-totalRotateDeg}deg)` : undefined,
          transition: counterRotateTransition,
        }}>
          <div style={{
            position: 'absolute',
            right: 0,
            bottom: 0,
            display: 'flex',
            flexDirection: 'column',
            alignItems: statClusterOnLeft ? 'flex-start' : 'flex-end',
            gap: 2,
            // The anchor is zero-wide, so shrink-to-fit would squeeze every chip to min-content.
            width: 'max-content',
            transform: statClusterShift,
            transition: counterRotateTransition,
          }}>
            {/* Plague counter badge */}
            {battlefield && getPlagueCounters(card) > 0 && (
              <div style={{
                ...styles.plagueCounterBadge,
                ...STAT_CLUSTER_ITEM,
                fontSize: responsive.badges.counterTextFontSize,
                padding: responsive.badges.badgePadding,
              }}>
                <i className={`ms ms-${counterManaClass.PLAGUE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
                <span style={{ fontWeight: 700 }}>
                  {getPlagueCounters(card)}
                </span>
              </div>
            )}

            {/* Counter badge for creatures with +1/+1 or -1/-1 counters */}
            {battlefield && hasStatCounters(card) && (
              <div style={{
                ...styles.counterBadge,
                ...STAT_CLUSTER_ITEM,
                fontSize: responsive.badges.counterTextFontSize,
                padding: responsive.badges.badgePadding,
              }}>
                <i className={`ms ms-${getCounterStatModifier(card) >= 0 ? counterManaClass.PLUS_ONE_PLUS_ONE : counterManaClass.MINUS_ONE_MINUS_ONE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
                <span style={styles.counterBadgeText}>
                  {getCounterStatModifier(card) >= 0 ? '+' : ''}{getCounterStatModifier(card)}
                </span>
              </div>
            )}

            {/* Combat damage by toughness — Tapestry Warden / Doran have this creature assign
                combat damage equal to its toughness, not its power. Power stays the real number
                (the ruling is explicit that nothing else changes), so rather than rewrite the P/T
                box this chip states the damage it will deal, and the toughness figure below takes
                the same accent so the two read as cause and effect. The hover preview names the
                permanent responsible. */}
            {battlefield && card.toughnessCombatDamage && card.power !== null && (
              <div
                data-testid="toughness-damage-chip"
                style={{
                  ...styles.toughnessDamageChip,
                  ...STAT_CLUSTER_ITEM,
                  fontSize: responsive.badges.counterTextFontSize,
                  padding: responsive.badges.badgePadding,
                }}
              >
                <DamageSwordIcon size={Math.round(responsive.badges.counterTextFontSize * 1.15)} />
                <span style={{ fontWeight: 800 }}>{card.toughnessCombatDamage.amount}</span>
              </div>
            )}

            {/* Saddle (CR 702.171): a Mount reads as saddled or not, and that is the whole difference
                between its payoffs being on and off. The designation is granted by a resolved saddle
                ability and lost at end of turn without any visible event, so the board itself has to
                carry it. Two states, one slot: lit "Saddled" once it's on, muted "Saddle N" while it
                isn't — the second doubles as "this permanent is a Mount, and here's the price".
                Shown on every player's Mounts; saddled status is public and changes how you block.
                On top of the power and toughness, not in the crowded top-left provenance lane: unlike a
                dashed or warped marker this one is on every Mount for that permanent's whole life, so it
                must not sit on the card name — and combat-relevant state is what the eye already goes to
                this corner for. */}
            {battlefield && !faceDown && card.saddleRequirement != null && (
              <div
                data-power-badge="SADDLE"
                style={{ ...(card.isSaddled ? styles.saddledBadge : styles.saddleAvailableBadge), fontSize: responsive.badges.smallLabelFontSize }}
                title={
                  card.isSaddled
                    ? `Saddled (CR 702.171b) until end of turn — its "while saddled" abilities are active`
                    : `Saddle ${card.saddleRequirement} (CR 702.171a) — tap other untapped creatures you control with total power ${card.saddleRequirement} or more, as a sorcery, to saddle it`
                }
              >
                {card.isSaddled ? 'Saddled' : `Saddle ${card.saddleRequirement}`}
              </div>
            )}

            {/* Crew (CR 702.122): the same two states in the same corner. A Vehicle prints its power and
                toughness whether or not it is a creature, so this is what tells the two apart. */}
            {battlefield && !faceDown && card.saddleRequirement == null && (card.crewRequirement != null || card.isCrewed) && (
              <div
                data-power-badge="CREW"
                style={{ ...(card.isCrewed ? styles.crewedBadge : styles.crewAvailableBadge), fontSize: responsive.badges.smallLabelFontSize }}
                title={
                  card.isCrewed
                    ? `Crewed (CR 702.122) — it is a creature until end of turn`
                    : `Crew ${card.crewRequirement} (CR 702.122a) — tap other untapped creatures you control with total power ${card.crewRequirement} or more to make it a creature until end of turn`
                }
              >
                {card.isCrewed ? 'Crewed' : `Crew ${card.crewRequirement}`}
              </div>
            )}

            {/* P/T overlay for creatures on battlefield (server sends 2/2 for face-down creatures) */}
            {battlefield && card.power !== null && card.toughness !== null && (
              <div style={{
                ...styles.ptOverlay,
                ...STAT_CLUSTER_ITEM,
                backgroundColor: faceDown
                  ? 'rgba(0, 0, 0, 0.7)'
                  : getPTColor(card.power, card.toughness, card.basePower, card.baseToughness) !== 'white'
                    ? 'rgba(0, 0, 0, 0.85)'
                    : 'rgba(0, 0, 0, 0.7)',
              }}>
                <span style={{
                  color: faceDown ? 'white' : getPTColor(card.power, card.toughness, card.basePower, card.baseToughness),
                  fontWeight: 700,
                  fontSize: responsive.badges.ptFontSize,
                }}>
                  {card.power}/
                </span>
                <span style={{
                  color: faceDown
                    ? (card.damage != null && card.damage > 0 ? '#ff4444' : 'white')
                    : card.damage != null && card.damage > 0
                      ? '#ff4444'
                      : getPTColor(card.power, card.toughness, card.basePower, card.baseToughness),
                  fontWeight: 700,
                  fontSize: responsive.badges.ptFontSize,
                  // Tie the toughness figure to the damage chip above it.
                  ...(card.toughnessCombatDamage
                    ? { textDecoration: 'underline', textDecorationColor: TOUGHNESS_DAMAGE_ACCENT, textDecorationThickness: 2, textUnderlineOffset: 2 }
                    : {}),
                }}>
                  {card.damage != null && card.damage > 0
                    ? card.toughness - card.damage
                    : card.toughness}
                </span>
              </div>
            )}

            {/* Loyalty counter badge for planeswalkers */}
            {battlefield && getLoyaltyCounters(card) > 0 && (card.power === null || card.power === undefined) && (
              <div style={{
                ...styles.ptOverlay,
                ...STAT_CLUSTER_ITEM,
                backgroundColor: 'rgba(60, 60, 60, 0.9)',
                border: '1px solid rgba(200, 160, 60, 0.6)',
              }}>
                <i className={`ms ms-${counterManaClass.LOYALTY}`} style={{ fontSize: responsive.badges.counterIconFontSize, color: '#e0c060', marginRight: 2 }} />
                <span style={{
                  color: '#e0c060',
                  fontWeight: 700,
                  fontSize: responsive.badges.ptFontSize,
                }}>
                  {getLoyaltyCounters(card)}
                </span>
              </div>
            )}

          </div>
        </div>
      )}

      {/* Loyalty counter badge for animated planeswalkers (has both P/T and loyalty) */}
      {battlefield && getLoyaltyCounters(card) > 0 && card.power !== null && card.power !== undefined && (
        <div style={{
          ...styles.chargeCounterBadge,
          backgroundColor: 'rgba(60, 60, 60, 0.9)',
          border: '1px solid rgba(200, 160, 60, 0.6)',
          color: '#e0c060',
        }}>
          <i className={`ms ms-${counterManaClass.LOYALTY}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getLoyaltyCounters(card)}
          </span>
        </div>
      )}

      {/* Defense badge for battles — the live defense (CR 310.4c: its defense counters), the number
          attackers are whittling down. It sits over the printed defense shield: for a landscape
          print the element is turned +90°, so the printed bottom-right corner is the element's
          top-right. Counter-rotated so the number stays upright. */}
      {battlefield && !faceDown && isBattle(card) && (
        <div
          title={battleTooltip}
          style={{
            ...styles.ptOverlay,
            // Element-space offsets for the turned card: `top` becomes the gap to the printed
            // right edge and `right` the gap to the printed bottom, putting the badge on the shield.
            ...(isLandscapePrint ? { bottom: undefined, top: 3, right: -5 } : {}),
            display: 'flex',
            alignItems: 'center',
            gap: 2,
            backgroundColor: 'rgba(50, 14, 14, 0.92)',
            border: '1px solid rgba(240, 120, 110, 0.7)',
            boxShadow: '0 0 6px rgba(0, 0, 0, 0.6)',
            color: '#ffd0c8',
            zIndex: 6,
            transform: totalRotateDeg ? `rotate(${-totalRotateDeg}deg)` : undefined,
            transition: counterRotateTransition,
          }}
        >
          <i className="ms ms-defense" style={{ fontSize: responsive.badges.counterIconFontSize, color: '#f08878' }} />
          <span style={{ fontWeight: 700, fontSize: responsive.badges.ptFontSize }}>
            {card.counters[CounterType.DEFENSE] ?? 0}
          </span>
        </div>
      )}

      {/* Threshold progress badge (graveyard-gated static abilities) */}
      {card.thresholdInfo && (
        <div
          title={`Graveyard threshold: ${card.thresholdInfo.current}/${card.thresholdInfo.required}${card.thresholdInfo.active ? ' (active)' : ''}`}
          style={{
            position: 'absolute',
            bottom: 2,
            left: 2,
            display: 'flex',
            alignItems: 'center',
            gap: 2,
            padding: responsive.badges.badgePadding,
            borderRadius: 8,
            fontSize: responsive.badges.counterTextFontSize,
            fontWeight: 700,
            background: card.thresholdInfo.active
              ? 'linear-gradient(135deg, #c9a227, #f5d76e)'
              : 'rgba(20, 20, 20, 0.78)',
            color: card.thresholdInfo.active ? '#1a1200' : '#e6e6e6',
            border: card.thresholdInfo.active
              ? '1px solid #fff3b0'
              : '1px solid rgba(255,255,255,0.25)',
            boxShadow: card.thresholdInfo.active
              ? '0 0 6px rgba(245, 215, 110, 0.85)'
              : '0 1px 2px rgba(0,0,0,0.5)',
            pointerEvents: 'none',
            zIndex: 3,
          }}
        >
          <i className="ms ms-counter-graveyard" style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span>
            {Math.min(card.thresholdInfo.current, card.thresholdInfo.required)}/{card.thresholdInfo.required}
          </span>
        </div>
      )}

      {/* Delirium progress badge (cards gated on "4+ card types in your graveyard"). Carries over
          the gold-pip motif from the old graveyard-pile tracker, now shown only on the cards that
          actually care about delirium. The exact count lives in the tooltip. */}
      {card.deliriumInfo && (
        <DeliriumBadge info={card.deliriumInfo} pip={responsive.badges.counterIconFontSize} />
      )}

      {/* What the spell being cast would cost if *this* creature is the one sacrificed (emerge —
          CR 702.119a). Only while it's a live candidate; green once picked, matching the selected
          highlight so the chip and the ring tell the same story. */}
      {costIfSacrificed && (isValidTarget || isSelectedTarget) && (
        <div
          title={`Sacrifice ${card.name}: this spell then costs ${costIfSacrificed}`}
          style={{
            position: 'absolute',
            bottom: 2,
            left: '50%',
            // Badges rotate with the card, so a tapped candidate's chip needs the same
            // counter-rotation the other in-card labels use to stay upright and readable.
            transform: `translateX(-50%)${totalRotateDeg ? ` rotate(${-totalRotateDeg}deg)` : ''}`,
            transition: counterRotateTransition,
            display: 'flex',
            alignItems: 'center',
            gap: 2,
            padding: '1px 5px',
            borderRadius: 8,
            background: isSelectedTarget ? 'rgba(0, 90, 40, 0.92)' : 'rgba(12, 14, 20, 0.9)',
            border: `1px solid ${isSelectedTarget ? 'rgba(0, 255, 100, 0.9)' : 'rgba(255, 200, 0, 0.85)'}`,
            boxShadow: '0 1px 3px rgba(0, 0, 0, 0.55)',
            pointerEvents: 'none',
            zIndex: 4,
          }}
        >
          <ManaCost cost={costIfSacrificed} size={responsive.badges.counterIconFontSize} gap={1} />
        </div>
      )}

      {/* Banding (CR 702.22): band-membership badge, color-coded per band */}
      {isBanded && bandColor && (
        <div style={{ ...styles.bandBadge, backgroundColor: bandColor.base }}>
          Band {bandIndex + 1}
        </div>
      )}

      {/* Warp (CR 702.185, Edge of Eternities): a permanent cast for its warp cost — exiled at the next
          end step, then recastable from exile. Cosmic spinning ring + shimmering badge sell the warp. */}
      {battlefield && card.isWarped && !faceDown && (
        <>
          <div style={styles.warpRing} aria-hidden="true" />
          <div style={styles.warpedBadge} title="Warped (Edge of Eternities) — exiled at the beginning of the next end step, then castable again from exile">
            <span aria-hidden="true">✦</span>
            Warped
          </div>
        </>
      )}

      {/* Dash (CR 702.109, Khans of Tarkir): a permanent cast for its dash cost — hasty, returned to
          its owner's hand at the beginning of the next end step. */}
      {battlefield && card.isDashed && !faceDown && (
        <div style={styles.dashedBadge} title="Dashed (Khans of Tarkir) — has haste; returned to its owner's hand at the beginning of the next end step">
          <span aria-hidden="true">⚡</span>
          Dashed
        </div>
      )}

      {/* Blitz (CR 702.152, Streets of New Capenna): a permanent whose blitz cost was paid — hasty,
          draws a card when it dies, sacrificed at the beginning of the next end step. */}
      {battlefield && card.isBlitzed && !faceDown && (
        <div style={styles.blitzedBadge} title="Blitzed (Streets of New Capenna) — has haste and &quot;when this dies, draw a card&quot;; sacrificed at the beginning of the next end step">
          <span aria-hidden="true">⚡</span>
          Blitzed
        </div>
      )}

      {/* Gold counter badge */}
      {battlefield && getGoldCounters(card) > 0 && (
        <div style={{
          ...styles.goldCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.GOLD}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getGoldCounters(card)}
          </span>
        </div>
      )}

      {/* Charge counter badge */}
      {battlefield && (getChargeCounters(card) > 0 || stationLevel !== null) && (
        <div
          data-power-badge="STATION"
          {...(stationLevel !== null
            ? { title: `${getChargeCounters(card)} of ${stationLevel} charge counters towards its ${stationLevel}+ abilities (CR 721.2a)` }
            : {})}
          style={{
            ...styles.chargeCounterBadge,
            fontSize: responsive.badges.counterTextFontSize,
            padding: responsive.badges.badgePadding,
          }}
        >
          <i className={`ms ms-${counterManaClass.CHARGE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getChargeCounters(card)}
            {stationLevel !== null && <span style={{ opacity: 0.7 }}>/{stationLevel}</span>}
          </span>
        </div>
      )}

      {/* Gem counter badge */}
      {battlefield && getGemCounters(card) > 0 && (
        <div style={{
          ...styles.chargeCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.GEM}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getGemCounters(card)}
          </span>
        </div>
      )}

      {/* Depletion counter badge */}
      {battlefield && getDepletionCounters(card) > 0 && (
        <div style={{
          ...styles.depletionCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.DEPLETION}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getDepletionCounters(card)}
          </span>
        </div>
      )}

      {/* Trap counter badge */}
      {battlefield && getTrapCounters(card) > 0 && (
        <div style={{
          ...styles.trapCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.TRAP}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getTrapCounters(card)}
          </span>
        </div>
      )}

      {/* Finality counter badge */}
      {battlefield && getFinalityCounters(card) > 0 && (
        <div style={{
          ...styles.finalityCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FINALITY}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFinalityCounters(card)}
          </span>
        </div>
      )}

      {/* Supply counter badge */}
      {battlefield && getSupplyCounters(card) > 0 && (
        <div style={{
          ...styles.supplyCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.SUPPLY}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getSupplyCounters(card)}
          </span>
        </div>
      )}

      {/* Stash counter badge. Unlike the other counter badges this one is *not* gated on
          `battlefield`: a stash counter marks a card sitting in exile (Tinybones, Bauble Burglar
          exiles opponents' discards with one), and that card is rendered off-battlefield — as a
          castable ghost card in the hand row and in the exile browser. Hiding the badge there would
          hide the only cue for why the card is playable. */}
      {getStashCounters(card) > 0 && (
        <div style={{
          ...styles.stashCounterBadge,
          // Off the battlefield the top-right corner is the mana-cost badge's (hand and
          // playable-from-exile ghost cards draw it there, at a higher z-index), so the counter
          // moves to the free top-left corner instead of hiding behind the cost.
          ...(battlefield ? {} : { right: 'auto', left: 4 }),
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.STASH}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getStashCounters(card)}
          </span>
        </div>
      )}

      {/* Blight counter badge */}
      {battlefield && getBlightCounters(card) > 0 && (
        <div style={{
          ...styles.blightCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.BLIGHT}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getBlightCounters(card)}
          </span>
        </div>
      )}

      {/* Decayed counter badge */}
      {battlefield && getDecayedCounters(card) > 0 && (
        <div style={{
          ...styles.decayedCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.DECAYED}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getDecayedCounters(card)}
          </span>
        </div>
      )}

      {/* LTR passive-counter badges (hope/verse/influence/burden) */}
      {battlefield && PASSIVE_COUNTER_TYPES.map((type) => {
        const count = getCounterCount(card, type)
        if (count <= 0) return null
        return (
          <div key={type} style={{
            ...passiveCounterBadgeStyle(type),
            fontSize: responsive.badges.counterTextFontSize,
            padding: responsive.badges.badgePadding,
          }}>
            <i className={`ms ms-${counterManaClass[type]}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
            <span style={{ fontWeight: 700 }}>
              {count}
            </span>
          </div>
        )
      })}

      {/* Flood counter badge */}
      {battlefield && getFloodCounters(card) > 0 && (
        <div style={{
          ...styles.floodCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FLOOD}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFloodCounters(card)}
          </span>
        </div>
      )}

      {/* Coin counter badge */}
      {battlefield && getCoinCounters(card) > 0 && (
        <div style={{
          ...styles.coinCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.COIN}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getCoinCounters(card)}
          </span>
        </div>
      )}

      {/* Chorus counter badge */}
      {battlefield && getChorusCounters(card) > 0 && (
        <div style={{
          ...styles.chorusCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.CHORUS}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getChorusCounters(card)}
          </span>
        </div>
      )}

      {/* Growth counter badge (Simic Ascendancy — 20 = win) */}
      {battlefield && getGrowthCounters(card) > 0 && (
        <div style={{
          ...styles.growthCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.GROWTH}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getGrowthCounters(card)}
          </span>
        </div>
      )}

      {/* Time counter badge (Impending — counts down to becoming a creature) */}
      {battlefield && getTimeCounters(card) > 0 && (
        <div style={{
          ...styles.timeCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.TIME}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getTimeCounters(card)}
          </span>
        </div>
      )}

      {/* Fade counter badge: counts down to its sacrifice, CR 702.32a */}
      {battlefield && getFadeCounters(card) > 0 && (
        <div style={{
          ...styles.timeCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FADE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFadeCounters(card)}
          </span>
        </div>
      )}

      {/* Feather counter badge (Soulcatchers' Aerie) */}
      {battlefield && getFeatherCounters(card) > 0 && (
        <div style={{
          ...styles.featherCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FEATHER}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFeatherCounters(card)}
          </span>
        </div>
      )}

      {/* Quest counter badge (Beastmaster Ascension etc.) */}
      {battlefield && getQuestCounters(card) > 0 && (
        <div style={{
          ...styles.questCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <SvgGlyph url={counterSvgIcon.QUEST!} size={responsive.badges.counterIconFontSize} color="#d8e8a0" />
          <span style={{ fontWeight: 700 }}>
            {getQuestCounters(card)}
          </span>
        </div>
      )}

      {/* Hourglass counter badge (Temporal Distortion — keeps the permanent from untapping) */}
      {battlefield && getHourglassCounters(card) > 0 && (
        <div style={{
          ...styles.hourglassCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <SvgGlyph url={counterSvgIcon.HOURGLASS!} size={responsive.badges.counterIconFontSize} color="#f0d89a" />
          <span style={{ fontWeight: 700 }}>
            {getHourglassCounters(card)}
          </span>
        </div>
      )}

      {/* Dream counter badge — visible in exile too, since that's where dream-counter cards live */}
      {getDreamCounters(card) > 0 && (
        <div style={{
          ...styles.dreamCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.DREAM}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getDreamCounters(card)}
          </span>
        </div>
      )}

      {/* Flying counter badge */}
      {battlefield && getFlyingCounters(card) > 0 && (
        <div style={{
          ...styles.flyingCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FLYING}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFlyingCounters(card)}
          </span>
        </div>
      )}

      {/* First strike counter badge */}
      {battlefield && getFirstStrikeCounters(card) > 0 && (
        <div style={{
          ...styles.firstStrikeCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.FIRST_STRIKE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getFirstStrikeCounters(card)}
          </span>
        </div>
      )}

      {/* Double strike counter badge */}
      {battlefield && getDoubleStrikeCounters(card) > 0 && (
        <div style={{
          ...styles.doubleStrikeCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.DOUBLE_STRIKE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getDoubleStrikeCounters(card)}
          </span>
        </div>
      )}

      {/* Lifelink counter badge */}
      {battlefield && getLifelinkCounters(card) > 0 && (
        <div style={{
          ...styles.lifelinkCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.LIFELINK}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getLifelinkCounters(card)}
          </span>
        </div>
      )}

      {/* Vigilance counter badge */}
      {battlefield && getVigilanceCounters(card) > 0 && (
        <div style={{
          ...styles.vigilanceCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.VIGILANCE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getVigilanceCounters(card)}
          </span>
        </div>
      )}

      {/* Deathtouch counter badge */}
      {battlefield && getDeathtouchCounters(card) > 0 && (
        <div style={{
          ...styles.deathtouchCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.DEATHTOUCH}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getDeathtouchCounters(card)}
          </span>
        </div>
      )}

      {/* Reach counter badge */}
      {battlefield && getReachCounters(card) > 0 && (
        <div style={{
          ...styles.reachCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.REACH}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getReachCounters(card)}
          </span>
        </div>
      )}

      {/* Haste counter badge */}
      {battlefield && getHasteCounters(card) > 0 && (
        <div style={{
          ...styles.hasteCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.HASTE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getHasteCounters(card)}
          </span>
        </div>
      )}

      {/* Menace counter badge */}
      {battlefield && getMenaceCounters(card) > 0 && (
        <div style={{
          ...styles.menaceCounterBadge,
          fontSize: responsive.badges.counterTextFontSize,
          padding: responsive.badges.badgePadding,
        }}>
          <i className={`ms ms-${counterManaClass.MENACE}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
          <span style={{ fontWeight: 700 }}>
            {getMenaceCounters(card)}
          </span>
        </div>
      )}

      {/* Saga lore counter badge and chapter progress track */}
      {battlefield && card.subtypes.includes('Saga') && (() => {
        const loreCount = getLoreCounters(card)
        const totalChapters = card.sagaTotalChapters ?? 3
        const toRoman = (n: number) => ['I', 'II', 'III', 'IV', 'V', 'VI', 'VII'][n - 1] ?? String(n)
        return (
          <>
            {/* Chapter progress track along left edge */}
            <div style={{
              ...styles.sagaChapterTrack,
            }}>
              {Array.from({ length: totalChapters }, (_, i) => {
                const chapter = i + 1
                const isActive = loreCount === chapter
                const isCompleted = loreCount > chapter
                return (
                  <div key={chapter} style={{
                    ...styles.sagaChapterMarker,
                    ...(isActive ? styles.sagaChapterActive : {}),
                    ...(isCompleted ? styles.sagaChapterCompleted : {}),
                    width: responsive.badges.keywordIconSize,
                    height: responsive.badges.keywordIconSize,
                    fontSize: responsive.badges.smallLabelFontSize,
                  }}>
                    {toRoman(chapter)}
                  </div>
                )
              })}
            </div>
            {/* Lore counter badge in P/T position — suppressed on Saga creatures
                (e.g. FIN "Summon:" cards, Enchantment Creature — Saga) where the
                real P/T overlay already occupies this corner. The chapter track
                along the left edge conveys the current stage on its own. */}
            {loreCount > 0 && (card.power === null || card.power === undefined) && (
              <div style={{
                ...styles.sagaLoreBadge,
                fontSize: responsive.badges.ptFontSize,
                padding: responsive.badges.badgePadding,
              }}>
                <span style={{ fontWeight: 700 }}>
                  {loreCount} / {totalChapters}
                </span>
              </div>
            )}
          </>
        )
      })()}

      {/* Class enchantment level badge and progress track */}
      {battlefield && card.classLevel != null && card.classMaxLevel != null && (() => {
        const currentLevel = card.classLevel
        const maxLevel = card.classMaxLevel
        return (
          <>
            {/* Level progress track along left edge */}
            <div style={{
              ...styles.classLevelTrack,
            }}>
              {Array.from({ length: maxLevel }, (_, i) => {
                const level = i + 1
                const isActive = currentLevel === level
                const isCompleted = currentLevel > level
                return (
                  <div key={level} style={{
                    ...styles.classLevelMarker,
                    ...(isActive ? styles.classLevelActive : {}),
                    ...(isCompleted ? styles.classLevelCompleted : {}),
                    width: responsive.badges.keywordIconSize,
                    height: responsive.badges.keywordIconSize,
                    fontSize: responsive.badges.smallLabelFontSize,
                  }}>
                    {level}
                  </div>
                )
              })}
            </div>
            {/* Level badge in P/T position */}
            <div style={{
              ...styles.classLevelBadge,
              fontSize: responsive.badges.ptFontSize,
              padding: responsive.badges.badgePadding,
            }}>
              <span style={{ fontWeight: 700 }}>
                Lv.{currentLevel}
              </span>
            </div>
          </>
        )
      })()}

      {/* Top-left corner stack. Every marker that wants this corner — the token chip, the
          ring-bearer, the chosen-color gem, the copy-of label, Plotted/Prepared, and the keyword
          icons — flows through one column instead of being pinned to the same `top/left` and
          painted over each other. Identity markers share the first row; the keyword column
          follows underneath, so any combination stacks cleanly. */}
      {(() => {
        const showToken = !faceDown && card.isToken && !card.imageUri?.includes('/art_crop/')
        const showRingBearer = battlefield && !faceDown && card.isRingBearer
        const showGrantedColors = battlefield && !faceDown && !!card.grantedColors && card.grantedColors.length > 0
        const showCopyOf = !faceDown && !!card.copyOf
        const showKeywords = battlefield && !hideKeywordIcons && (card.keywords.length > 0 || (card.abilityFlags && card.abilityFlags.length > 0) || (card.protections && card.protections.length > 0) || (card.hexproofFromColors && card.hexproofFromColors.length > 0) || card.isSuspected || card.isSolved || card.isRenowned || card.isMonstrous)
        // Not on a landscape print (a battle's Siege front): its frame already prints the transform
        // marker beside the name.
        const showDfc = battlefield && !faceDown && card.isDoubleFaced && !isLandscapePrint
        const showHeaderRow = showToken || showRingBearer || showGrantedColors || showDfc
        // Stun and shield counters live in this stack rather than as their own absolutely
        // positioned badges: they share the top-left corner with the keyword icons, and as
        // separate layers the (higher) keyword stack painted over them.
        const stunCount = battlefield ? getStunCounters(card) : 0
        const shieldCount = battlefield ? getShieldCounters(card) : 0
        const showCornerCounters = stunCount > 0 || shieldCount > 0
        if (!showHeaderRow && !showCornerCounters && !showCopyOf && !card.isPlotted && !card.isPrepared && !card.isPreparedSpell && !showKeywords) return null
        const markerSize = responsive.badges.ptFontSize * 1.7
        return (
          <div style={{ ...styles.cornerStack, top: responsive.badges.badgeInset, left: responsive.badges.badgeInset }}>
            {showHeaderRow && (
              <div style={styles.cornerStackRow}>
                {/* Double-faced card marker: which face is up (sun = front, moon = back). It lives in
                    this corner rather than along the bottom edge, where it sat on top of the P/T. */}
                {showDfc && (
                  <div
                    aria-label={card.currentFace === 'BACK' ? 'Double-faced card, back face up' : 'Double-faced card, front face up'}
                    style={{
                      backgroundColor: 'rgba(20, 20, 40, 0.9)',
                      color: card.currentFace === 'BACK' ? '#b0b8d0' : '#f0d060',
                      fontSize: responsive.badges.manaCostFontSize,
                      padding: responsive.badges.badgePaddingTight,
                      borderRadius: 4,
                      border: `1px solid ${card.currentFace === 'BACK' ? 'rgba(160, 170, 200, 0.5)' : 'rgba(240, 208, 96, 0.5)'}`,
                      lineHeight: 1,
                    }}
                  >
                    <i className={`ms ms-dfc-${card.currentFace === 'BACK' ? 'night' : 'day'}`} />
                  </div>
                )}

                {/* A token's full-card image (a real token print, or a copy of a real card — Dance
                    of Many, Clone-style tokens) doesn't read as a token at battlefield size; the
                    generated frame only kicks in for art-crop tokens. This chip is the marker: it
                    matters at a glance, because a token that leaves the battlefield ceases to exist. */}
                {showToken && (
                  <div
                    aria-label="Token"
                    title="Token — it ceases to exist if it leaves the battlefield"
                    style={{
                      ...styles.tokenChip,
                      fontSize: Math.max(responsive.badges.smallLabelFontSize - 1, 6),
                    }}
                  >
                    Token
                  </div>
                )}

                {/* Ring-bearer badge (CR 701.54) — a golden Ring marker on the creature a player
                    designated as their Ring-bearer, using the mana-font `ms-ability-ring-bearer`
                    (One Ring) glyph. */}
                {showRingBearer && (
                  <div
                    aria-label="Ring-bearer"
                    title="Ring-bearer"
                    style={{ ...styles.ringBearerMarker, width: markerSize, height: markerSize }}
                  >
                    <i
                      className="ms ms-ability-ring-bearer"
                      style={{
                        fontSize: responsive.badges.ptFontSize * 1.1,
                        color: '#f2d472',
                        lineHeight: 1,
                        display: 'block',
                        filter: 'drop-shadow(0 0 2px rgba(212, 175, 55, 0.85))',
                      }}
                    />
                  </div>
                )}

                {/* Chosen-color gem — when an attached "choose a color" aura (e.g. Shimmerwilds
                    Growth's "Enchanted land is the chosen color") has made this permanent a color,
                    the aura sits hidden behind the host, so paint the chosen color(s) as mana pip(s)
                    on the host itself, with a halo in that color. */}
                {showGrantedColors && card.grantedColors && (
                  <div
                    aria-label={`Chosen color: ${card.grantedColors.map((c) => c.toLowerCase()).join(', ')}`}
                    title={`Chosen color: ${card.grantedColors
                      .map((c) => c.charAt(0) + c.slice(1).toLowerCase())
                      .join(', ')}`}
                    style={{
                      ...styles.grantedColorGem,
                      boxShadow: card.grantedColors.map((c) => `0 0 6px 1px ${COLOR_GLOW[c]}`).join(', '),
                    }}
                  >
                    {card.grantedColors.map((c) => (
                      <ManaSymbol key={c} symbol={ColorSymbols[c]} size={responsive.badges.ptFontSize * 1.25} />
                    ))}
                  </div>
                )}
              </div>
            )}

            {/* Stun (can't untap — CR 122.1d) and shield (CR 122.1c) counters, above the keyword
                icons so neither hides the other. */}
            {showCornerCounters && (
              <div style={styles.cornerStackRow}>
                {stunCount > 0 && (
                  <div
                    title={`${stunCount} stun counter${stunCount === 1 ? '' : 's'}`}
                    style={{
                      ...styles.stunCounterBadge,
                      fontSize: responsive.badges.counterTextFontSize,
                      padding: responsive.badges.badgePadding,
                    }}
                  >
                    <i className={`ms ms-${counterManaClass.STUN}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
                    <span style={{ fontWeight: 700 }}>{stunCount}</span>
                  </div>
                )}
                {shieldCount > 0 && (
                  <div
                    title={`${shieldCount} shield counter${shieldCount === 1 ? '' : 's'}`}
                    style={{
                      ...styles.shieldCounterBadge,
                      fontSize: responsive.badges.counterTextFontSize,
                      padding: responsive.badges.badgePadding,
                    }}
                  >
                    <i className={`ms ms-${counterManaClass.SHIELD}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
                    <span style={{ fontWeight: 700 }}>{shieldCount}</span>
                  </div>
                )}
              </div>
            )}

            {/* Copy indicator (e.g., Clever Impersonator copying Wind Drake). Hovering it previews
                the *original* card (the printed identity), not the copy's current characteristics. */}
            {showCopyOf && (
              <div
                onMouseEnter={(e) => {
                  e.stopPropagation()
                  useGameStore.getState().hoverCard(null)
                  setCopyBadgeHoverPos({ x: e.clientX, y: e.clientY })
                }}
                onMouseMove={(e) => {
                  e.stopPropagation()
                  setCopyBadgeHoverPos({ x: e.clientX, y: e.clientY })
                }}
                onMouseLeave={(e) => {
                  e.stopPropagation()
                  setCopyBadgeHoverPos(null)
                  // Restore the regular card preview as the cursor moves back onto the card body.
                  useGameStore.getState().hoverCard(card.id, { x: e.clientX, y: e.clientY })
                }}
                style={{ ...styles.copyOfBadge, fontSize: responsive.badges.smallLabelFontSize }}
              >
                {card.copyOf}
              </div>
            )}

            {/* Plot (CR 718): card sitting face-up in exile, castable for free on a later turn */}
            {card.isPlotted && (
              <div style={styles.plottedBadge} title="Plotted (CR 718) — cast it for free on a later turn">
                Plotted
              </div>
            )}

            {/* Prepared (Secrets of Strixhaven): a copy of this creature's prepare spell waits castable in exile */}
            {card.isPrepared && (
              <div style={styles.preparedBadge} title="Prepared (Secrets of Strixhaven) — cast a copy of its spell from exile; doing so unprepares it">
                Prepared
              </div>
            )}

            {/* Prepared spell copy (Secrets of Strixhaven): the castable exile copy shown as a ghost
                card in hand. Same lavender badge as the creature's "Prepared" cue so the link is obvious. */}
            {card.isPreparedSpell && (
              <div style={styles.preparedBadge} title="Prepared spell (Secrets of Strixhaven) — a copy from your prepared creature; casting it unprepares that creature">
                ✦ Prepared
              </div>
            )}

            {/* Keyword ability icons (face-up cards, and face-down cards with granted keywords) */}
            {showKeywords && (
              <KeywordIcons keywords={card.keywords} abilityFlags={card.abilityFlags ?? []} protections={card.protections ?? []} hexproofFromColors={card.hexproofFromColors ?? []} hexproofFromMonocolored={card.hexproofFromMonocolored ?? false} hexproofFromMulticolored={card.hexproofFromMulticolored ?? false} isSuspected={card.isSuspected ?? false} isSolved={card.isSolved ?? false} isRenowned={card.isRenowned ?? false} isMonstrous={card.isMonstrous ?? false} size={responsive.badges.keywordIconSize} />
            )}
          </div>
        )
      })()}

      {/* Revealed face-down eye icon (e.g., peeked via Spy Network) */}
      {faceDown && card.revealedName && (
        <div style={{
          position: 'absolute',
          top: responsive.badges.badgeInset,
          right: responsive.badges.badgeInset,
          backgroundColor: 'rgba(0, 0, 0, 0.75)',
          color: '#66ccff',
          fontSize: responsive.badges.manaCostFontSize,
          padding: responsive.badges.badgePaddingTight,
          borderRadius: 4,
          border: '1px solid rgba(102, 204, 255, 0.5)',
          pointerEvents: 'none',
          zIndex: 5,
          lineHeight: 1,
        }}>
          👁
        </div>
      )}

      {/* Chosen creature type / color / mode / card name / card type / number badge (e.g., Doom Cannon, Riptide Replicator, Outpost Siege, Petrified Hamlet, Arachne, Haktos).
          A conspiracy's choice is captioned under the card by CommandZone instead. */}
      {!faceDown && card.typeLine !== 'Conspiracy' && (card.chosenCreatureType ?? card.chosenColor ?? card.chosenMode ?? card.chosenCardName ?? card.chosenCardType ?? card.chosenNumber) != null && (
        <div style={{
          position: 'absolute',
          bottom: card.power != null ? 22 : 4,
          left: 4,
          backgroundColor: 'rgba(80, 60, 30, 0.9)',
          color: '#f0d890',
          fontSize: responsive.badges.counterIconFontSize,
          padding: '1px 4px',
          borderRadius: 3,
          border: '1px solid rgba(200, 170, 80, 0.6)',
          whiteSpace: 'nowrap',
          pointerEvents: 'none',
          zIndex: 5,
        }}>
          {[card.chosenColor, card.chosenCreatureType, card.chosenMode, card.chosenCardName, card.chosenCardType,
            card.chosenNumber != null ? `Number ${card.chosenNumber}` : null].filter(Boolean).join(' ')}
        </div>
      )}

      {/* Room (CR 709.5) door indicators — dim the locked half of the source image and
          drop an upright lock chip on top. Source image is portrait with face[1] on top
          and face[0] on bottom (Scryfall's stored orientation for landscape-printed Rooms).
          The chip counter-rotates the parent so the text stays readable when the card lies
          sideways or upside-down. */}
      {!faceDown && battlefield && card.isRoom && card.cardFaces && card.cardFaces.length === 2 && (
        <>
          {card.cardFaces.map((face, faceIdx) => {
            if (face.isUnlocked) return null
            const isTopHalf = faceIdx === 1
            return (
              <div key={face.faceId} style={{
                position: 'absolute',
                left: 0,
                right: 0,
                top: isTopHalf ? 0 : '50%',
                height: '50%',
                backgroundColor: 'rgba(0, 0, 0, 0.45)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                pointerEvents: 'none',
                zIndex: 5,
                borderRadius: isTopHalf ? '6px 6px 0 0' : '0 0 6px 6px',
              }}>
                <div style={{
                  transform: totalRotateDeg ? `rotate(${-totalRotateDeg}deg)` : undefined,
                  transition: counterRotateTransition,
                  backgroundColor: 'rgba(40, 20, 20, 0.92)',
                  color: '#e89b9b',
                  fontSize: responsive.badges.manaCostFontSize,
                  padding: '2px 5px',
                  borderRadius: 4,
                  border: '1px solid rgba(200, 100, 100, 0.6)',
                  lineHeight: 1,
                }}>
                  🔒
                </div>
              </div>
            )
          })}
        </>
      )}

      {/* Original-card preview. HoverCardPreview portals itself to <body>, so it escapes the
          card's overflow:hidden / transform containing block (tapped cards rotate). */}
      {!faceDown && card.copyOf && copyBadgeHoverPos && (
        <HoverCardPreview
          name={card.copyOf}
          imageUri={card.copyOfImageUri ?? null}
          pos={copyBadgeHoverPos}
        />
      )}

      {/* Active effect badges (evasion, type/color change, etc.) — sized off the battlefield
          card width so they shrink with the board and don't bury the art on small screens. */}
      {battlefield && card.activeEffects && card.activeEffects.length > 0 && (() => {
        // These art-obscuring type/color labels run one step smaller than the generic
        // small-label size — they're informational, so they yield to the card image.
        const effFont = Math.max(6, responsive.badges.smallLabelFontSize - 1)
        return (
          <ActiveEffectBadges
            effects={card.activeEffects}
            sizing={{
              fontSize: effFont,
              padding: `1px ${Math.max(2, Math.round(effFont / 2))}px`,
              // Just above the P/T box, whose 16px line keeps it 30px off the card's edge at any font size.
              bottom: 32,
              gap: 1,
              borderRadius: Math.max(2, Math.round(effFont / 2.5)),
            }}
          />
        )
      })()}

      {/* Playable indicator glow effect (only outside combat mode) */}
      {isPlayable && !isSelected && (
        <div style={styles.playableGlow} />
      )}

      {/* Mana cost overlay for cards in hand — always shown, color-coded when modified */}
      {handCostInfo && (
        <div style={{
          position: 'absolute',
          top: responsive.badges.badgeInset,
          right: responsive.badges.badgeInset,
          maxWidth: `calc(100% - ${responsive.badges.badgeInset * 2}px)`,
          backgroundColor: handCostInfo.isReduced || handCostInfo.isIncreased
            ? 'rgba(0, 0, 0, 0.85)'
            : 'rgba(0, 0, 0, 0.7)',
          padding: responsive.badges.badgePaddingTight,
          borderRadius: 4,
          border: `1px solid ${
            handCostInfo.isReduced ? 'rgba(0, 200, 80, 0.5)'
            : handCostInfo.isIncreased ? 'rgba(255, 68, 68, 0.5)'
            : 'rgba(255, 255, 255, 0.3)'
          }`,
          boxShadow: handCostInfo.isReduced ? '0 0 6px rgba(0, 200, 80, 0.3)'
            : handCostInfo.isIncreased ? '0 0 6px rgba(255, 68, 68, 0.3)'
            : 'none',
          pointerEvents: 'none',
          zIndex: 10,
          display: 'flex',
          // A range stacks rather than sitting side by side. The hand fans its cards with the next one
          // overlapping this one's right edge, and the badge lives in that corner — laid out in a row,
          // a {2}–{4}{W}{W} span runs straight under the neighbouring card and loses its dear end.
          // Stacked, the badge is never wider than its widest single cost, so both ends survive.
          flexDirection: 'column',
          alignItems: 'flex-end',
          gap: 0,
        }}>
          {/* Cheapest reachable price on top, then the asking price. The leading dash on the second row
              is what makes the two read as one span rather than two unrelated numbers. */}
          {handCostInfo.floor && (
            <ManaCost cost={handCostInfo.floor} size={responsive.badges.manaCostFontSize} gap={1} />
          )}
          <div style={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            {handCostInfo.floor && (
              <span aria-hidden style={{ color: '#9aa4b8', fontSize: responsive.badges.manaCostFontSize - 2, lineHeight: 1 }}>–</span>
            )}
            {/* A split card's printed cost stacks its halves, for the same reason a range does. */}
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end' }}>
              {handCostInfo.cost.split(' // ').map((half, index) => (
                <ManaCost key={index} cost={half} size={responsive.badges.manaCostFontSize} gap={1} />
              ))}
            </div>
          </div>
        </div>
      )}

      {previouslyChosen && (
        <span style={{
          position: 'absolute', top: '50%', left: '50%',
          transform: `translate(-50%, -50%) rotate(${-totalRotateDeg}deg)`,
          transition: counterRotateTransition,
          background: '#123c2f', color: '#e1fff0', border: `1px solid ${SELECTED_COLOR}`,
          borderRadius: 4, padding: responsive.badges.badgePaddingTight,
          fontSize: responsive.badges.manaCostFontSize, fontWeight: 700, pointerEvents: 'none', zIndex: 15,
        }}>
          Chosen
        </span>
      )}

      {/* Count badge for grouped cards */}
      {count > 1 && !faceDown && (
        <div data-pile-count="" style={{
          position: 'absolute',
          top: responsive.badges.badgeInset,
          right: responsive.badges.badgeInset,
          backgroundColor: 'rgba(0, 0, 0, 0.85)',
          color: '#fff',
          borderRadius: '50%',
          width: responsive.badges.countBadgeSize,
          height: responsive.badges.countBadgeSize,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontSize: responsive.badges.ptFontSize,
          fontWeight: 700,
          border: '1px solid rgba(255, 255, 255, 0.3)',
          boxShadow: '0 2px 4px rgba(0,0,0,0.5)',
          zIndex: 10,
        }}>
          {count}
        </div>
      )}

      {/* Inline damage distribution badge (top-right) */}
      {isDistributeTarget && distributeAllocated > 0 && (
        <div style={{
          position: 'absolute',
          top: responsive.badges.badgeInset,
          right: responsive.badges.badgeInset,
          backgroundColor: distributeColors.badge,
          color: 'white',
          width: responsive.badges.distributeBadgeSize,
          height: responsive.badges.distributeBadgeSize,
          borderRadius: '50%',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontWeight: 'bold',
          fontSize: responsive.badges.distributeBadgeFontSize,
          boxShadow: distributeColors.badgeShadow,
          zIndex: 15,
        }}>
          {distributeAllocated}
        </div>
      )}

      {/* Inline Yes/No buttons for trigger (bottom) */}
      {isTriggerYesNo && (
        <div
          onClick={(e) => e.stopPropagation()}
          style={{
            position: 'absolute',
            bottom: 0,
            left: 0,
            right: 0,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 4,
            padding: responsive.isMobile ? '3px 2px' : '4px 3px',
            backgroundColor: 'rgba(0, 0, 0, 0.9)',
            borderTop: '1px solid rgba(255, 107, 53, 0.5)',
            zIndex: 15,
          }}
        >
          <button
            onClick={(e) => { e.stopPropagation(); submitInlineYesNo(true) }}
            style={{
              flex: 1,
              height: responsive.isMobile ? 22 : 26,
              borderRadius: 4,
              border: 'none',
              backgroundColor: '#16a34a',
              color: 'white',
              fontSize: responsive.badges.ptFontSize,
              fontWeight: 700,
              cursor: 'pointer',
              padding: 0,
            }}
          >
            Yes
          </button>
          <button
            onClick={(e) => { e.stopPropagation(); submitInlineYesNo(false) }}
            style={{
              flex: 1,
              height: responsive.isMobile ? 22 : 26,
              borderRadius: 4,
              border: 'none',
              backgroundColor: '#555',
              color: 'white',
              fontSize: responsive.badges.ptFontSize,
              fontWeight: 700,
              cursor: 'pointer',
              padding: 0,
            }}
          >
            No
          </button>
        </div>
      )}

      {/* Inline +/- control strip (bottom) */}
      {isDistributeTarget && (
        <div
          onClick={(e) => e.stopPropagation()}
          style={{
            position: 'absolute',
            bottom: 0,
            left: 0,
            right: 0,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 2,
            padding: responsive.isMobile ? '2px 1px' : '3px 2px',
            backgroundColor: 'rgba(0, 0, 0, 0.85)',
            borderTop: `1px solid ${distributeColors.idleBorder}80`,
            zIndex: 15,
          }}
        >
          <button
            onClick={(e) => { e.stopPropagation(); useGameStore.getState().decrementDistribute(card.id) }}
            disabled={distributeAllocated <= distributeMinPerTarget}
            style={{
              width: responsive.badges.distributeBadgeSize,
              height: responsive.badges.distributeBadgeSize,
              borderRadius: 4,
              border: 'none',
              backgroundColor: distributeAllocated <= distributeMinPerTarget ? '#333' : '#dc2626',
              color: distributeAllocated <= distributeMinPerTarget ? '#666' : 'white',
              fontSize: responsive.isMobile ? 14 : 16,
              fontWeight: 'bold',
              cursor: distributeAllocated <= distributeMinPerTarget ? 'not-allowed' : 'pointer',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              padding: 0,
            }}
          >
            -
          </button>
          <span style={{
            color: 'white',
            fontSize: responsive.isMobile ? 12 : 14,
            fontWeight: 700,
            minWidth: responsive.isMobile ? 18 : 24,
            textAlign: 'center',
          }}>
            {distributeAllocated}
          </span>
          <button
            onClick={(e) => { e.stopPropagation(); useGameStore.getState().incrementDistribute(card.id) }}
            disabled={distributeRemaining <= 0 || distributeAtMax}
            style={{
              width: responsive.badges.distributeBadgeSize,
              height: responsive.badges.distributeBadgeSize,
              borderRadius: 4,
              border: 'none',
              backgroundColor: (distributeRemaining <= 0 || distributeAtMax) ? '#333' : '#16a34a',
              color: (distributeRemaining <= 0 || distributeAtMax) ? '#666' : 'white',
              fontSize: responsive.isMobile ? 14 : 16,
              fontWeight: 'bold',
              cursor: (distributeRemaining <= 0 || distributeAtMax) ? 'not-allowed' : 'pointer',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              padding: 0,
            }}
          >
            +
          </button>
        </div>
      )}

      {battlefield && !faceDown && !!card.attractionLights?.length && (
        <span style={{
          position: 'absolute', insetInline: 0, bottom: '5%', margin: 'auto', width: 'fit-content',
          background: '#211506ec', color: '#ffdb75', border: '1px solid #d09a47', borderRadius: 8,
          fontSize: responsive.badges.ptFontSize, paddingInline: 4, fontWeight: 700, pointerEvents: 'none',
        }} aria-label={'Lit numbers ' + card.attractionLights.join(', ')}>
          {card.attractionLights.join(' · ')}
        </span>
      )}
      {/* "Casting" / "Cycling" badge for the card being cast or cycled during cost selection */}
      {isBeingCast && (
        <div style={{
          position: 'absolute',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: 'rgba(0, 0, 0, 0.45)',
          borderRadius: 'inherit',
          zIndex: 15,
          pointerEvents: 'none',
        }}>
          <span style={{
            backgroundColor: 'rgba(212, 160, 23, 0.9)',
            color: '#fff',
            fontSize: responsive.badges.manaCostFontSize,
            fontWeight: 700,
            padding: responsive.isMobile ? '2px 6px' : '3px 10px',
            borderRadius: 4,
            textTransform: 'uppercase',
            letterSpacing: 1,
          }}>
            {isBeingCycled ? 'Cycling' : 'Casting'}
          </span>
        </div>
      )}

      {/* Inline +/- control strip for counter removal (top, so counter badges stay visible).
       * One row per counter type: single-type creatures get one row; multi-type
       * creatures (e.g. +1/+1 + stun) get a row per type so the player can pick
       * exactly which to remove. */}
      {isCounterDistTarget && (
        <div
          onClick={(e) => e.stopPropagation()}
          style={{
            position: 'absolute',
            top: 0,
            left: 0,
            right: 0,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'stretch',
            gap: 1,
            padding: responsive.isMobile ? '2px 1px' : '3px 2px',
            backgroundColor: 'rgba(0, 0, 0, 0.85)',
            borderBottom: '1px solid rgba(234, 179, 8, 0.5)',
            zIndex: 15,
          }}
        >
          {counterRows.map((row) => {
            const atMax = row.allocated >= row.available || counterDistFull
            const showLabel = counterRows.length > 1
            return (
              <div
                key={row.counterType}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: 2,
                  // The kind goes on its own line: names like "charge" don't fit beside the buttons.
                  flexWrap: 'wrap',
                }}
              >
                {showLabel && (
                  <span
                    style={{
                      color: '#94a3b8',
                      fontSize: responsive.isMobile ? 9 : 10,
                      fontWeight: 700,
                      textTransform: 'uppercase',
                      letterSpacing: '0.04em',
                      flexBasis: '100%',
                      lineHeight: 1.1,
                      textAlign: 'center',
                      whiteSpace: 'nowrap',
                    }}
                  >
                    {row.counterType}
                  </span>
                )}
                <button
                  onClick={(e) => { e.stopPropagation(); useGameStore.getState().decrementCounterRemoval(card.id, row.counterType) }}
                  disabled={row.allocated <= 0}
                  style={{
                    width: responsive.badges.distributeBadgeSize,
                    height: responsive.badges.distributeBadgeSize,
                    borderRadius: 4,
                    border: 'none',
                    backgroundColor: row.allocated <= 0 ? '#333' : '#dc2626',
                    color: row.allocated <= 0 ? '#666' : 'white',
                    fontSize: responsive.isMobile ? 14 : 16,
                    fontWeight: 'bold',
                    cursor: row.allocated <= 0 ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    padding: 0,
                  }}
                >
                  -
                </button>
                <span style={{
                  color: '#eab308',
                  fontSize: responsive.isMobile ? 12 : 14,
                  fontWeight: 700,
                  minWidth: responsive.isMobile ? 18 : 24,
                  textAlign: 'center',
                }}>
                  {row.allocated}
                </span>
                <button
                  onClick={(e) => { e.stopPropagation(); useGameStore.getState().incrementCounterRemoval(card.id, row.counterType) }}
                  disabled={atMax}
                  style={{
                    width: responsive.badges.distributeBadgeSize,
                    height: responsive.badges.distributeBadgeSize,
                    borderRadius: 4,
                    border: 'none',
                    backgroundColor: atMax ? '#333' : '#16a34a',
                    color: atMax ? '#666' : 'white',
                    fontSize: responsive.isMobile ? 14 : 16,
                    fontWeight: 'bold',
                    cursor: atMax ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    padding: 0,
                  }}
                >
                  +
                </button>
              </div>
            )
          })}
        </div>
      )}

      {/* Behold label — gold ribbon fading in/out while this permanent is pulsing */}
      {isBeheldPulsing && (
        <div style={{
          position: 'absolute',
          top: '50%',
          left: '50%',
          transform: 'translate(-50%, -50%)',
          padding: '4px 10px',
          borderRadius: 4,
          backgroundColor: 'rgba(0, 0, 0, 0.78)',
          color: '#eab308',
          fontWeight: 800,
          fontSize: responsive.isMobile ? 10 : 12,
          letterSpacing: '0.12em',
          textTransform: 'uppercase',
          border: '1px solid rgba(234, 179, 8, 0.7)',
          boxShadow: '0 0 10px rgba(234, 179, 8, 0.6)',
          pointerEvents: 'none',
          zIndex: 5,
          animation: 'beholdLabelFade 300ms ease-out forwards',
          whiteSpace: 'nowrap',
        }}>
          Beheld
        </div>
      )}
    </div>
  )

  const profilerId = battlefield ? 'GameCard(battlefield)' : inHand ? 'GameCard(hand)' : 'GameCard(other)'

  // Minimalist commander crown — three-point silhouette in a thin wrapper that sits *above* the
  // card. Lives outside the cardElement because `styles.card` is `overflow: hidden`, which would
  // clip anything positioned over the top edge. Sized relative to the card so it stays legible
  // from the small command-zone peek up to a full-size battlefield card.
  const showCommanderCrown = card.isCommander && !faceDown
  const commanderCrown = showCommanderCrown ? (() => {
    const crownWidth = Math.max(14, Math.round(width * 0.18))
    const crownHeight = Math.round(crownWidth * 0.55)
    return (
      <div
        aria-label="Commander"
        title="Commander"
        style={{
          position: 'absolute',
          top: bandTop - crownHeight - 3,
          left: '50%',
          transform: 'translateX(-50%)',
          width: crownWidth,
          height: crownHeight,
          pointerEvents: 'none',
          zIndex: 6,
          opacity: 0.9,
          filter: 'drop-shadow(0 1px 1.5px rgba(0, 0, 0, 0.55))',
        }}
      >
        <svg
          viewBox="0 0 24 13"
          width="100%"
          height="100%"
          preserveAspectRatio="none"
          fill="#d4af37"
          stroke="rgba(0, 0, 0, 0.45)"
          strokeWidth="0.5"
          strokeLinejoin="round"
        >
          {/* Three-point coronet on a thin band: outer points at the corners, taller centre point */}
          <path d={CROWN_PATH} />
        </svg>
      </div>
    )
  })() : null

  // "Not Legendary" chip — pinned to a copy whose printed card is legendary but whose
  // projected type line had the supertype stripped ("except it isn't legendary" copy
  // effects, e.g. Impostor Syndrome). The printed card art still shows the legendary
  // frame, so without this chip a player can't tell the token copy isn't subject to
  // the legend rule. The server sets `nonLegendaryCopy` after comparing the printed
  // CardDefinition's supertypes to the live CardComponent's supertypes.
  const nonLegendaryChip = battlefield && !faceDown && card.nonLegendaryCopy === true ? (
    <LegendChip
      width={width}
      bandTop={bandTop}
      label="Not Legendary"
      title={`Not legendary — copy effect stripped the Legendary supertype (${card.typeLine})`}
      gradient="linear-gradient(135deg, #4a4a4a 0%, #6b6b6b 50%, #4a4a4a 100%)"
      textColor="#f0f0f0"
      crownFill="rgba(220, 220, 220, 0.55)"
      struckThrough
    />
  ) : null

  // "Legendary" chip — the mirror of the one above, pinned to a permanent whose printed card is
  // NOT legendary but which a continuous effect has made legendary (Origin of Spider-Man's "it
  // becomes a legendary Spider Hero", the Ring emblem's "your Ring-bearer is legendary"). The
  // printed art still shows a non-legendary frame, so without this chip the player can't see that
  // the legend rule now applies. The server keeps the two flags mutually exclusive (a granted
  // supertype clears `nonLegendaryCopy`), so the identically-positioned chips can't collide.
  const grantedLegendaryChip = battlefield && !faceDown && card.legendaryByEffect === true ? (
    <LegendChip
      width={width}
      bandTop={bandTop}
      label="Legendary"
      title={`Legendary — granted by an effect (${card.typeLine})`}
      gradient="linear-gradient(135deg, #6b5312 0%, #b8912c 50%, #6b5312 100%)"
      textColor="#fff6da"
      crownFill="#f2d071"
    />
  ) : null

  // Every battlefield card gets this container, not just the sideways ones (tapped permanents
  // and Rooms), which are the only ones that need its extra width to avoid overlapping their
  // neighbours. Wrapping unconditionally is what makes tapping *animate*: if the wrapper
  // appeared only once a card turned sideways, React would reconcile the untapped card's own
  // <div> into the new wrapper and mount a fresh node for the card underneath it — a fresh node
  // paints already rotated, so the `transform` transition below has nothing to animate from and
  // the card snaps. With the wrapper always present the card's DOM node survives the tap and
  // eases through the 90deg turn; the wrapper's own width transition slides the neighbours over.
  if (battlefield || (inCommandZone && isLandscapePrint)) {
    return (
      <RenderProfiler id={profilerId}>
      <div style={{
        width: containerWidth,
        height: containerHeight,
        display: 'flex',
        alignItems: 'flex-end',
        justifyContent: 'center',
        ...(prefersReducedMotion() ? {} : { transition: 'width 0.18s ease, height 0.18s ease' }),
        pointerEvents: 'none',
        position: 'relative',
      }}>
        {commanderCrown}
        {nonLegendaryChip}
        {grantedLegendaryChip}
        {cardElement}
        {/* Allocation controls stay outside the clipped, rotating card. Narrow cards get a
            compact count above two full-size buttons, which can extend beyond the art. */}
        <CounterAllocationControls cardId={card.id} cardName={card.name} cardWidth={width} />
      </div>
      </RenderProfiler>
    )
  }

  // Commander, non-legendary-copy OR granted-legendary permanents need a relative-positioned
  // wrapper so the chip can float above the card without being clipped by `overflow: hidden`.
  if (showCommanderCrown || nonLegendaryChip || grantedLegendaryChip) {
    return (
      <RenderProfiler id={profilerId}>
        <div style={{
          position: 'relative',
          width,
          height,
          pointerEvents: 'none',
        }}>
          {commanderCrown}
          {nonLegendaryChip}
          {grantedLegendaryChip}
          {cardElement}
        </div>
      </RenderProfiler>
    )
  }

  return <RenderProfiler id={profilerId}>{cardElement}</RenderProfiler>
}

/**
 * Delirium progress badge: a compact row of pips (one per card type needed) that fill gold as
 * distinct card types accumulate in the controller's graveyard, glowing once delirium is active.
 * Rendered only on cards that gate on delirium. The exact count rides in the tooltip — a card
 * corner is too small for a legible numeral, so the pips carry the at-a-glance signal.
 */
function DeliriumBadge({
  info,
  pip,
}: {
  info: { current: number; required: number; active: boolean }
  pip: number
}) {
  const gold = '#f5d76e'
  const pipSize = Math.max(3, Math.round(pip))
  const filled = Math.min(info.current, info.required)
  return (
    <div
      title={
        info.active
          ? `Delirium active — ${info.current} card types in graveyard (${info.required}+ needed)`
          : `Delirium: ${info.current}/${info.required} card types in graveyard`
      }
      style={{
        position: 'absolute',
        bottom: 2,
        left: 2,
        display: 'flex',
        alignItems: 'center',
        gap: Math.max(2, Math.round(pipSize / 2)),
        padding: '2px 4px',
        borderRadius: 999,
        background: 'rgba(0, 0, 0, 0.72)',
        border: `1px solid ${info.active ? gold : 'rgba(255,255,255,0.25)'}`,
        boxShadow: info.active ? `0 0 6px ${gold}aa` : '0 1px 2px rgba(0,0,0,0.5)',
        pointerEvents: 'none',
        zIndex: 3,
      }}
    >
      {Array.from({ length: info.required }).map((_, i) => (
        <span
          key={i}
          style={{
            width: pipSize,
            height: pipSize,
            borderRadius: '50%',
            background: i < filled ? gold : 'transparent',
            border: `1px solid ${i < filled ? gold : 'rgba(255,255,255,0.4)'}`,
            boxShadow: info.active && i < filled ? `0 0 4px ${gold}` : 'none',
          }}
        />
      ))}
    </div>
  )
}

// Memoized so a parent re-render (e.g. BattlefieldContent reacting to a
// legalActions/targetingState change) only re-renders cards whose props
// actually changed. Props from CardStack are all primitives or content-stable
// `card` objects (see toSinglesStable/groupCards in selectors), so the default
// shallow comparison is correct. Cards still re-render when their own store
// subscriptions change.
export const GameCard = React.memo(GameCardImpl)
