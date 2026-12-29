import { distributeAccent } from '@/utils/divisionUnit.ts'
import React from 'react'
import { createPortal } from 'react-dom'
import { useGameStore } from '@/store/gameStore.ts'
import type { EntityId, ClientPlayerEffect, ClientCommanderDamage } from '@/types'
import { useResponsiveContext, getEffectIcon } from '../board/shared'
import { styles } from '../board/styles'
import { compactLifeLayout } from '../board/controlLayout'
import { HoverCardPreview } from '../../ui/HoverCardPreview'
import { AbilityText, ManaSymbol } from '../../ui/ManaSymbols'
import { TheRingBadge } from './TheRingBadge'
import { isLoneTargetRequirement } from '@/utils/targeting.ts'
import { EmoteBubble } from '../../tableTalk/EmoteBubble'
import { EmotePicker } from '../../tableTalk/EmotePicker'
import { AvatarArt, hasAvatarArt } from '../../profile/AvatarArt'
import { useInteraction } from '@/hooks/useInteraction.ts'
import type { LegalActionInfo } from '@/types'

/**
 * Life total display - interactive when in targeting mode or when a pending decision requires player targeting.
 */
export function LifeDisplay({
  life,
  isPlayer = false,
  playerId,
  playerName,
  spectatorMode = false,
  poisonCounters = 0,
  ticketCounters = 0,
  energyCounters = 0,
  radCounters = 0,
  experienceCounters = 0,
  commanderDamage,
  seatColor,
  isAlly = false,
  teamName,
  teamMembers,
  handSize,
  maxHandSize,
}: {
  life: number
  isPlayer?: boolean
  playerId: EntityId
  playerName?: string
  spectatorMode?: boolean
  poisonCounters?: number
  /** Current energy counter total (Kaladesh block onward, CR 107.14). No badge when 0. */
  energyCounters?: number
  ticketCounters?: number
  radCounters?: number
  /** Current experience counter total (CR 122.1 — a counter on a player). No badge when 0. */
  experienceCounters?: number
  commanderDamage?: readonly ClientCommanderDamage[]
  /** Current hand size — paired with [maxHandSize] to show the hand-limit badge when it changed. */
  handSize?: number | undefined
  /**
   * Effective maximum hand size (CR 402.2). A badge appears only when this differs from the default
   * 7 — a finite cap (Cursed Rack) or `null` for no maximum (Reliquary Tower).
   */
  maxHandSize?: number | null | undefined
  /**
   * Multiplayer: the player's seat-identity color — tints the orb border and
   * name so the viewed opponent's orb visibly matches their rail chip.
   */
  seatColor?: string
  /**
   * Two-Headed Giant: this orb is the viewing player's teammate (shown in the opponent slot when
   * their board is viewed). The role tag reads "Ally" so it never reads as an opponent.
   */
  isAlly?: boolean
  /**
   * Two-Headed Giant (CR 810): print the *team's* name here instead of the player's. Both
   * teammates share one life total, so the center HUD reads team-vs-team — one orb per team,
   * one life total per team — and the individual seats keep their identity on the rail chips
   * and board name plates. Undefined outside a shared-life team game.
   */
  teamName?: string
  /** Team members behind [teamName], for the orb's tooltip ("Bob & Carol"). */
  teamMembers?: string
}) {
  const responsive = useResponsiveContext()
  const targetingState = useGameStore((state) => state.targetingState)
  const pendingDecision = useGameStore((state) => state.pendingDecision)
  const avatarId = useGameStore((state) => state.avatarByPlayerId[playerId])
  const addTarget = useGameStore((state) => state.addTarget)
  const removeTarget = useGameStore((state) => state.removeTarget)
  const submitTargetsDecision = useGameStore((state) => state.submitTargetsDecision)
  const distributeState = useGameStore((state) => state.distributeState)
  const incrementDistribute = useGameStore((state) => state.incrementDistribute)
  const decrementDistribute = useGameStore((state) => state.decrementDistribute)
  const decisionSelectionState = useGameStore((state) => state.decisionSelectionState)
  const toggleDecisionSelection = useGameStore((state) => state.toggleDecisionSelection)
  const draggingAttackerId = useGameStore((state) => state.draggingAttackerId)
  const combatState = useGameStore((state) => state.combatState)
  const assignDefenderToSelectedAttackers = useGameStore((state) => state.assignDefenderToSelectedAttackers)
  const isMultiplayer = useGameStore(
    (state) => ((state.spectatingState?.gameState ?? state.gameState)?.players.length ?? 0) > 2,
  )

  // Check if an attacker is being dragged and this is the opponent's life display.
  // In multiplayer the orb is also a click target while attackers are selected
  // (assign-defender), so it highlights for both gestures.
  const isDraggingAttacker = draggingAttackerId !== null
  const isDefenderClickTarget =
    isMultiplayer &&
    !isPlayer &&
    combatState?.mode === 'declareAttackers' &&
    combatState.selectedAttackers.length > 0 &&
    combatState.validAttackTargets.includes(playerId)
  const isAttackDropTarget = (isDraggingAttacker && !isPlayer) || isDefenderClickTarget

  // Check if this player is a valid target in current targeting mode
  const isValidTargetingTarget = targetingState?.validTargets.includes(playerId) ?? false
  const isTargetingSelected = targetingState?.selectedTargets.includes(playerId) ?? false

  // Check if this player can be click-to-submitted for a pending ChooseTargetsDecision. Only a lone
  // single-target requirement uses this immediate-submit path; a multi-target player slot (e.g.
  // Parker Luck's "two target players") routes to BattlefieldTargetingUI and is picked via the
  // decisionSelectionState toggle path below, so it must NOT match here.
  const isChooseTargetsDecision = pendingDecision?.type === 'ChooseTargetsDecision'
  const isLoneTargetDecision = isChooseTargetsDecision && isLoneTargetRequirement(pendingDecision)
  const decisionLegalTargets = isLoneTargetDecision
    ? (pendingDecision.legalTargets[0] ?? [])
    : []
  const isValidDecisionTarget = decisionLegalTargets.includes(playerId)

  // Check if this player is a valid option in decision selection mode (SelectCardsDecision with useTargetingUI)
  const isValidDecisionSelection = decisionSelectionState?.validOptions.includes(playerId) ?? false
  const isSelectedDecisionOption = decisionSelectionState?.selectedOptions.includes(playerId) ?? false

  // Inline damage distribution checks
  const isDistributeTarget = distributeState?.targets.includes(playerId) ?? false
  const distributeAllocated = isDistributeTarget ? (distributeState?.distribution[playerId] ?? 0) : 0
  const distributeTotalAllocated = distributeState
    ? Object.values(distributeState.distribution).reduce((sum, v) => sum + v, 0)
    : 0
  const distributeRemaining = distributeState ? distributeState.totalAmount - distributeTotalAllocated : 0

  // Combine all targeting modes
  const isValidTarget = isValidTargetingTarget || isValidDecisionTarget || isValidDecisionSelection
  const isSelected = isTargetingSelected || isSelectedDecisionOption

  const handleClick = () => {
    // Multiplayer attack declaration: clicking a defender's orb assigns the
    // selected attackers to them (same gesture as the rail chips, biggest
    // target). 2-player keeps its implicit sole-defender default untouched.
    if (
      isMultiplayer &&
      !isPlayer &&
      combatState?.mode === 'declareAttackers' &&
      combatState.selectedAttackers.length > 0 &&
      combatState.validAttackTargets.includes(playerId)
    ) {
      assignDefenderToSelectedAttackers(playerId)
      return
    }

    // Handle inline distribute mode - click to add damage
    if (isDistributeTarget && distributeRemaining > 0) {
      incrementDistribute(playerId)
      return
    }

    // Handle regular targeting state - click to select, click again to unselect
    if (targetingState) {
      if (isTargetingSelected) {
        removeTarget(playerId)
        return
      }
      if (isValidTargetingTarget) {
        addTarget(playerId)
        return
      }
    }

    // Handle pending decision targeting
    if (isChooseTargetsDecision && isValidDecisionTarget) {
      // Submit the decision with this player as the target
      submitTargetsDecision(pendingDecision!.id, { 0: [playerId] })
      return
    }

    // Handle decision selection mode (SelectCardsDecision with useTargetingUI)
    if (isValidDecisionSelection) {
      toggleDecisionSelection(playerId)
      return
    }
  }

  const size = responsive.isMobile || responsive.viewportHeight < 560 ? 36 : responsive.isTablet ? 42 : responsive.isShortDesktop ? 40 : 48

  // Dynamic styling based on targeting state. In multiplayer a seatColor is supplied for *both*
  // roles (it's the player's seat identity, the same color others see), so it takes precedence
  // over the fixed 2-player blue (player) / orange (opponent) default.
  const identityColor = seatColor ?? (isPlayer ? '#3a7aba' : '#e08038')
  // The orb fill is a dark tint of the identity color. In multiplayer that's the seat color
  // (so the circle visibly matches the player); 2-player keeps the fixed blue (you) / brown (foe).
  const bgColor = seatColor
    ? `color-mix(in srgb, ${seatColor} 32%, #0b0e16)`
    : isPlayer ? '#1a3a5a' : '#4a2812'
  const distributeColors = distributeAccent(distributeState?.preventsDamage === true)
  const borderColor = isDistributeTarget && distributeAllocated > 0
    ? distributeColors.border
    : isDistributeTarget
      ? distributeColors.idleBorder
      : isSelected
        ? '#ffff00' // Yellow if selected as target
        : isValidTarget
          ? '#ff4444' // Red glow if valid target
          : isAttackDropTarget
            ? '#ff4444' // Red highlight when attacker being dragged
            : identityColor

  const cursor = isValidTarget || isDistributeTarget || isDefenderClickTarget ? 'pointer' : 'default'
  const boxShadow = isDistributeTarget && distributeAllocated > 0
    ? distributeColors.glow
    : isDistributeTarget
      ? distributeColors.idleGlow
      : isSelected
        ? '0 0 20px rgba(255, 255, 0, 0.8)'
        : isValidTarget
          ? '0 0 15px rgba(255, 68, 68, 0.6)'
          : isAttackDropTarget
            ? '0 0 16px rgba(255, 68, 68, 0.7), 0 0 32px rgba(255, 68, 68, 0.4)'
            : 'none'

  // A team orb stands for the whole team, so it may only carry team-scoped facts. Life and
  // poison are pooled in Two-Headed Giant (CR 810.4, CR 810.10) and stay; the hand-limit badge
  // is one player's (CR 402.2) and would read as the team's, so it stands down — the seat's own
  // rail chip still carries it.
  const effectiveMaxHandSize = teamName ? undefined : maxHandSize

  const nameText = teamName
    ? teamName.toUpperCase()
    : playerName ? playerName.toUpperCase() : (isPlayer ? 'YOU' : 'OPPONENT')
  // Only show the "YOU" / "OPPONENT" role tag when a custom name is rendered
  // (otherwise the name itself already carries the same information) and when
  // not spectating (there's no "you" in spectator mode). A team name already says
  // "yours" or "theirs", so it replaces the tag rather than doubling it.
  const roleText = isPlayer ? 'You' : isAlly ? 'Ally' : 'Opponent'
  // …nor when the custom name *is* the role ("Opponent" over an OPPONENT tag says it twice).
  const showRoleTag = !spectatorMode && !!playerName && !teamName
    && playerName.trim().toLowerCase() !== roleText.toLowerCase()
  // Seat-tinted in multiplayer (SEAT_COLORS are 6-digit hex, so appending an alpha byte gives the
  // translucent variants the tag uses). A supplied seatColor wins for both roles; otherwise fall
  // back to the fixed 2-player blue (player) / orange (opponent).
  const roleColor = seatColor
    ? `${seatColor}CC`
    : isPlayer ? 'rgba(74, 154, 234, 0.7)' : 'rgba(255, 158, 70, 0.8)'
  const roleBorder = seatColor
    ? `${seatColor}66`
    : isPlayer ? 'rgba(74, 154, 234, 0.35)' : 'rgba(255, 158, 70, 0.4)'

  // On phones the side-by-side name labels push past the screen edges (the
  // step strip leaves them no room) — show a small name *under* the orb
  // instead, and drop the role tag (left/right position already says who's
  // who).
  const compactName = compactLifeLayout(responsive.viewportWidth)
  // A seat with an account portrait shows it as a hero medallion: a little larger than the plain orb,
  // the face left uncovered, and the life total on a plate across its lower rim. A team orb speaks
  // for two seats (2HG shared life), so it shows none.
  const portrait = !teamName && hasAvatarArt(avatarId)
  const compactHud = responsive.isMobile || responsive.viewportHeight < 560
  const orbSize = portrait ? size + (compactHud ? 6 : 14) : size

  const nameLabel = (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: isPlayer ? 'flex-start' : 'flex-end',
        gap: 2,
        minWidth: 0,
      }}
    >
      <span
        style={{
          // A tablet has room for the orbs and the step strip but not two 220px names beside them —
          // a long opponent name ran off the left edge at 768px.
          maxWidth: responsive.isTablet ? 120 : 220,
          fontSize: 12,
          fontWeight: 700,
          letterSpacing: '0.5px',
          color: seatColor ?? (isPlayer ? '#4a9aea' : '#ff9e46'),
          whiteSpace: 'nowrap',
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          textShadow: '0 1px 2px rgba(0, 0, 0, 0.6)',
        }}
        title={teamName ? `${teamName}${teamMembers ? ` — ${teamMembers}` : ''}` : playerName}
      >
        {nameText}
      </span>
      {showRoleTag && (
        <span
          style={{
            fontSize: 8,
            fontWeight: 600,
            letterSpacing: '1.2px',
            color: roleColor,
            border: `1px solid ${roleBorder}`,
            padding: '0 4px',
            borderRadius: 3,
            textTransform: 'uppercase',
            lineHeight: '12px',
          }}
        >
          {roleText}
        </span>
      )}
    </div>
  )

  return (
    // The compact name under the orb can be wider than the orb; on a phone the HUD column beside the
    // step strip is barely wider than the orb, so let the name run toward the screen edge's side of
    // the orb — the opponent's to the left, ours to the right — instead of centring it off-screen.
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: compactName ? (isPlayer ? 'flex-start' : 'flex-end') : 'center', gap: isDistributeTarget ? 4 : 0 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
        {/* Name on outer side: left of opponent's orb, right of player's orb */}
        {!isPlayer && !compactName && nameLabel}
        <div
          data-player-id={playerId}
          data-life-id={playerId}
          data-life-display={playerId}
          onClick={handleClick}
          style={{
            ...styles.lifeDisplay,
            width: orbSize,
            height: orbSize,
            fontSize: responsive.fontSize.large,
            // Room under the medallion for the life plate that hangs off its rim.
            marginBottom: portrait ? (compactHud ? 7 : 10) : 0,
            backgroundColor: bgColor,
            borderColor: borderColor,
            cursor,
            boxShadow,
            transition: 'all 0.2s ease-in-out',
            position: 'relative',
          }}
        >
          {portrait ? (
            <>
              <AvatarArt avatar={avatarId} />
              <span
                data-life-plate
                style={{
                  position: 'absolute',
                  left: '50%',
                  bottom: compactHud ? -8 : -11,
                  transform: 'translateX(-50%)',
                  minWidth: compactHud ? 24 : 30,
                  height: compactHud ? 16 : 21,
                  padding: compactHud ? '0 5px' : '0 7px',
                  boxSizing: 'border-box',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: 999,
                  // The plate wears the orb's ring colour, so targeting and seat identity read on it too.
                  border: `1.5px solid ${borderColor}`,
                  background: 'linear-gradient(180deg, rgba(22, 26, 38, 0.97), rgba(8, 10, 16, 0.97))',
                  boxShadow: '0 2px 6px rgba(0, 0, 0, 0.6)',
                  fontSize: compactHud ? 11 : 15,
                  lineHeight: 1,
                  fontVariantNumeric: 'tabular-nums',
                  letterSpacing: '0.2px',
                  color: life <= 5 ? '#ff5a5a' : '#ffffff',
                  textShadow: '0 1px 1px rgba(0, 0, 0, 0.8)',
                }}
              >
                {life}
              </span>
            </>
          ) : (
            <span
              style={
                life <= 5
                  ? { position: 'relative', color: '#ff4444', textShadow: '0 1px 3px rgba(0, 0, 0, 0.9)' }
                  : {
                      position: 'relative',
                      color: '#ffffff',
                      // Glow tinted by seat identity in multiplayer; falls back to the fixed
                      // blue (player) / orange (opponent) 2-player glow.
                      textShadow: `0 0 6px ${seatColor ? `${seatColor}8C` : isPlayer ? 'rgba(80, 170, 240, 0.55)' : 'rgba(255, 130, 40, 0.55)'}, 0 1px 2px rgba(0, 0, 0, 0.75), 0 0 1px rgba(0, 0, 0, 0.9)`,
                    }
              }
            >
              {life}
            </span>
          )}

          {/* The seat's last emote, over the orb: above yours (bottom of the screen), below theirs. */}
          <EmoteBubble playerId={playerId} placement={isPlayer ? 'above' : 'below'} />

          {/* Damage (or prevention) allocation badge */}
          {isDistributeTarget && distributeAllocated > 0 && (
            <div style={{
              position: 'absolute',
              top: -4,
              right: -4,
              backgroundColor: distributeColors.badge,
              color: 'white',
              width: 18,
              height: 18,
              borderRadius: '50%',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontWeight: 'bold',
              fontSize: 11,
              boxShadow: distributeColors.badgeShadow,
              zIndex: 5,
            }}>
              {distributeAllocated}
            </div>
          )}
        </div>
        {isPlayer && !compactName && nameLabel}
        {/* Emotes are sent from beside your own orb; spectators have nothing to say. */}
        {isPlayer && !spectatorMode && !compactName && <EmotePicker />}
      </div>

      {compactName && (
        <span
          title={playerName}
          style={{
            marginTop: 2,
            maxWidth: responsive.viewportWidth < 360 ? 48 : 64,
            fontSize: 9,
            fontWeight: 700,
            letterSpacing: 0,
            color: seatColor ?? (isPlayer ? '#4a9aea' : '#ff9e46'),
            whiteSpace: 'nowrap',
            overflow: 'hidden',
            textOverflow: 'ellipsis',
            textShadow: '0 1px 2px rgba(0, 0, 0, 0.6)',
          }}
        >
          {nameText}
        </span>
      )}

      {/* Inline +/- controls for distribute mode */}
      {isDistributeTarget && (
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: 2,
        }}>
          <button
            onClick={(e) => { e.stopPropagation(); decrementDistribute(playerId) }}
            disabled={distributeAllocated <= (distributeState?.minPerTarget ?? 0)}
            style={{
              width: 20,
              height: 20,
              borderRadius: 4,
              border: 'none',
              backgroundColor: distributeAllocated <= (distributeState?.minPerTarget ?? 0) ? '#333' : '#dc2626',
              color: distributeAllocated <= (distributeState?.minPerTarget ?? 0) ? '#666' : 'white',
              fontSize: 13,
              fontWeight: 'bold',
              cursor: distributeAllocated <= (distributeState?.minPerTarget ?? 0) ? 'not-allowed' : 'pointer',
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
            fontSize: 12,
            fontWeight: 700,
            minWidth: 18,
            textAlign: 'center',
          }}>
            {distributeAllocated}
          </span>
          <button
            onClick={(e) => { e.stopPropagation(); incrementDistribute(playerId) }}
            disabled={distributeRemaining <= 0}
            style={{
              width: 20,
              height: 20,
              borderRadius: 4,
              border: 'none',
              backgroundColor: distributeRemaining <= 0 ? '#333' : '#16a34a',
              color: distributeRemaining <= 0 ? '#666' : 'white',
              fontSize: 13,
              fontWeight: 'bold',
              cursor: distributeRemaining <= 0 ? 'not-allowed' : 'pointer',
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

      {poisonCounters > 0 && (
        <div
          title={`${poisonCounters} poison counter${poisonCounters === 1 ? '' : 's'}`}
          style={{
            marginTop: 4,
            minHeight: 18,
            padding: '2px 7px',
            borderRadius: 4,
            border: '1px solid rgba(55, 220, 125, 0.55)',
            backgroundColor: 'rgba(8, 35, 22, 0.92)',
            color: '#71f5a7',
            fontSize: 11,
            fontWeight: 800,
            lineHeight: '14px',
            fontVariantNumeric: 'tabular-nums',
            boxShadow: '0 0 10px rgba(40, 210, 110, 0.25)',
          }}
        >
          POISON {poisonCounters}/10
        </div>
      )}
      {radCounters > 0 && (
        <div title="Radiation: at this player's precombat main phase, they mill this many cards. Each nonland costs 1 life and removes a rad counter."
          style={{ marginTop: 4, color: '#a3e635', fontSize: 11, fontWeight: 800 }}>
          ☢ {radCounters} RAD
        </div>
      )}
      {ticketCounters > 0 && (
        <div
          title={`${ticketCounters} ticket counter${ticketCounters === 1 ? '' : 's'}`}
          style={{ display: 'flex', alignItems: 'center', gap: 3, marginTop: 4, fontSize: 12, fontWeight: 800, color: '#f6abda' }}
        >
          <ManaSymbol symbol="TK" size={16} /> {ticketCounters}
        </div>
      )}
      {energyCounters > 0 && (
        <div
          title={`${energyCounters} energy counter${energyCounters === 1 ? '' : 's'}`}
          style={{
            marginTop: 4,
            minHeight: 18,
            padding: '2px 7px',
            borderRadius: 4,
            border: '1px solid rgba(250, 204, 21, 0.55)',
            backgroundColor: 'rgba(43, 33, 4, 0.92)',
            color: '#fde68a',
            fontSize: 11,
            fontWeight: 800,
            lineHeight: '14px',
            fontVariantNumeric: 'tabular-nums',
            boxShadow: '0 0 10px rgba(250, 204, 21, 0.25)',
          }}
        >
          ⚡ {energyCounters}
        </div>
      )}
      {experienceCounters > 0 && (
        <div
          title={`${experienceCounters} experience counter${experienceCounters === 1 ? '' : 's'}`}
          style={{
            marginTop: 4,
            minHeight: 18,
            padding: '2px 7px',
            borderRadius: 4,
            border: '1px solid rgba(147, 197, 253, 0.55)',
            backgroundColor: 'rgba(10, 25, 48, 0.92)',
            color: '#bfdbfe',
            fontSize: 11,
            fontWeight: 800,
            lineHeight: '14px',
            fontVariantNumeric: 'tabular-nums',
            boxShadow: '0 0 10px rgba(147, 197, 253, 0.25)',
          }}
        >
          XP {experienceCounters}
        </div>
      )}
      <MaxHandSizeBadge handSize={handSize} maxHandSize={effectiveMaxHandSize} />
      <CommanderDamageBadges entries={commanderDamage ?? []} />
    </div>
  )
}

/** Default maximum hand size (CR 402.2). No badge is shown while the limit is unchanged. */
const DEFAULT_MAX_HAND_SIZE = 7

/**
 * Hand-limit badge under the life orb — visible only when this player's maximum hand size has been
 * changed from the default 7: a finite cap (Cursed Rack → "HAND 5/4", amber when over the limit and
 * a discard looms) or no maximum at all (Reliquary Tower → "HAND ∞"). When the limit is the normal
 * 7, nothing renders, so the badge stays a signal that something is affecting the hand.
 */
export function MaxHandSizeBadge({
  handSize,
  maxHandSize,
}: {
  handSize?: number | undefined
  maxHandSize?: number | null | undefined
}) {
  // `undefined` = field absent (older payload); only the explicit default 7 is "unchanged".
  if (maxHandSize === undefined || maxHandSize === DEFAULT_MAX_HAND_SIZE) return null

  const unlimited = maxHandSize === null
  const over = !unlimited && handSize !== undefined && handSize > maxHandSize
  const color = unlimited ? '#7ad0ff' : over ? '#ffb86b' : '#cdb4f0'
  const borderColor = unlimited
    ? 'rgba(122, 208, 255, 0.55)'
    : over
      ? 'rgba(255, 184, 107, 0.6)'
      : 'rgba(205, 180, 240, 0.5)'
  const bgColor = unlimited
    ? 'rgba(10, 28, 40, 0.92)'
    : over
      ? 'rgba(46, 30, 10, 0.92)'
      : 'rgba(26, 18, 40, 0.92)'
  const label = unlimited
    ? 'HAND ∞'
    : handSize !== undefined
      ? `HAND ${handSize}/${maxHandSize}`
      : `HAND MAX ${maxHandSize}`
  const title = unlimited
    ? 'No maximum hand size — this player never discards to hand size'
    : `Maximum hand size ${maxHandSize}${over ? ` — must discard down to ${maxHandSize} in cleanup` : ''}`

  return (
    <div
      title={title}
      style={{
        marginTop: 4,
        minHeight: 18,
        padding: '2px 7px',
        borderRadius: 4,
        border: `1px solid ${borderColor}`,
        backgroundColor: bgColor,
        color,
        fontSize: 11,
        fontWeight: 800,
        lineHeight: '14px',
        letterSpacing: '0.3px',
        fontVariantNumeric: 'tabular-nums',
        whiteSpace: 'nowrap',
      }}
    >
      {label}
    </div>
  )
}

/**
 * Per-commander damage progress badges shown under the life orb in Commander games.
 * Visually mirrors the poison badge but tinted red (combat damage) and turns danger-red within
 * 5 of the loss threshold — same threshold treatment as the life orb at ≤ 5.
 */
export function CommanderDamageBadges({ entries }: { entries: readonly ClientCommanderDamage[] }) {
  if (entries.length === 0) return null
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2, marginTop: 4 }}>
      {entries.map((entry) => {
        const remaining = entry.threshold - entry.amount
        const danger = remaining <= 5
        const borderColor = danger ? 'rgba(255, 68, 68, 0.7)' : 'rgba(230, 110, 60, 0.55)'
        const bgColor = danger ? 'rgba(58, 14, 14, 0.92)' : 'rgba(40, 18, 10, 0.92)'
        const textColor = danger ? '#ff6b6b' : '#ffae7a'
        const glow = danger
          ? '0 0 10px rgba(255, 68, 68, 0.35)'
          : '0 0 8px rgba(230, 110, 60, 0.2)'
        const displayName = entry.commanderName.length > 18
          ? entry.commanderName.slice(0, 17) + '…'
          : entry.commanderName
        return (
          <div
            key={entry.commanderId}
            data-commander-damage-badge={entry.commanderId}
            title={`${entry.commanderName}: ${entry.amount} of ${entry.threshold} commander damage`}
            style={{
              minHeight: 18,
              padding: '2px 7px',
              borderRadius: 4,
              border: `1px solid ${borderColor}`,
              backgroundColor: bgColor,
              color: textColor,
              fontSize: 11,
              fontWeight: 800,
              lineHeight: '14px',
              fontVariantNumeric: 'tabular-nums',
              boxShadow: glow,
              display: 'flex',
              alignItems: 'center',
              gap: 5,
              whiteSpace: 'nowrap',
            }}
          >
            <span aria-hidden style={{ fontSize: 10, opacity: 0.95 }}>⚔</span>
            <span style={{ letterSpacing: '0.3px' }}>{displayName.toUpperCase()}</span>
            <span style={{ opacity: 0.95 }}>
              {entry.amount}/{entry.threshold}
            </span>
          </div>
        )
      })}
    </div>
  )
}

const EFFECT_TOOLTIP_MAX_WIDTH = 320

/** Under the badge, centred on it, but never past either edge of the viewport. */
function effectTooltipPosition(anchor: DOMRect): React.CSSProperties {
  const half = EFFECT_TOOLTIP_MAX_WIDTH / 2 + 8
  const centre = anchor.left + anchor.width / 2
  const left = Math.min(Math.max(centre, half), window.innerWidth - half)
  return { left, top: anchor.bottom + 4, maxWidth: EFFECT_TOOLTIP_MAX_WIDTH }
}

/**
 * Active effects badges - shows status effects on a player.
 */
export function ActiveEffectsBadges({ effects }: { effects: readonly ClientPlayerEffect[] | undefined }) {
  const responsive = useResponsiveContext()
  const [hoveredEffect, setHoveredEffect] = React.useState<string | null>(null)
  const [hoverPos, setHoverPos] = React.useState<{ x: number; y: number } | null>(null)
  // The hovered badge's box: its tooltip is portalled to the body (the center HUD row clips its
  // overflow) and placed under the badge, kept on screen.
  const [hoverAnchor, setHoverAnchor] = React.useState<DOMRect | null>(null)
  // An emblem with abilities of its own (Karn, Living Legacy's) is activated from its badge: the
  // server's legal actions name the emblem as their source.
  const legalActions = useGameStore((state) => state.legalActions)
  const { executeAction } = useInteraction()
  const [menuFor, setMenuFor] = React.useState<string | null>(null)
  const actionsFor = (effect: ClientPlayerEffect): LegalActionInfo[] =>
    effect.sourceId
      ? legalActions.filter((a) => a.action.type === 'ActivateAbility' && a.action.sourceId === effect.sourceId)
      : []

  if (!effects || effects.length === 0) return null

  const hovered = effects.find(e => e.effectId === hoveredEffect)
  // Image-backed effects (e.g. City's Blessing marker) get a full card preview on hover;
  // plain-text effects keep the small tooltip below.
  const showCardPreview = hovered?.imageUri && hoverPos

  return (
    <div style={styles.effectBadgesContainer}>
      {effects.map((effect) => (
        // The Ring (CR 701.54) gets a dedicated gilded badge instead of the generic chip.
        effect.effectId === 'the_ring' ? (
          <TheRingBadge key={effect.effectId} effect={effect} />
        ) : (() => {
        const actions = actionsFor(effect)
        const activatable = actions.length > 0
        // A lone ability the player can't pay for opens the menu, which shows it disabled.
        const soleAction = actions.length === 1 && actions[0]!.isAffordable !== false ? actions[0]! : null
        return (
        <div
          key={effect.effectId}
          style={{
            ...styles.effectBadge,
            padding: responsive.isMobile ? '2px 6px' : '4px 8px',
            fontSize: responsive.fontSize.small,
            ...(activatable ? { cursor: 'pointer' } : {}),
            ...(actions.some((a) => a.isAffordable !== false) ? styles.effectBadgeActivatable : {}),
          }}
          {...(activatable ? {
            role: 'button',
            title: soleAction ? soleAction.description : 'Activate an ability',
            onClick: () => {
              if (soleAction) executeAction(soleAction)
              else setMenuFor(menuFor === effect.effectId ? null : effect.effectId)
            },
          } : {})}
          onMouseEnter={(e) => {
            setHoveredEffect(effect.effectId)
            setHoverPos({ x: e.clientX, y: e.clientY })
            setHoverAnchor(e.currentTarget.getBoundingClientRect())
          }}
          onMouseMove={(e) => {
            if (effect.imageUri) setHoverPos({ x: e.clientX, y: e.clientY })
          }}
          onMouseLeave={() => {
            setHoveredEffect(null)
            setHoverPos(null)
            setHoverAnchor(null)
          }}
        >
          {effect.icon && <span style={styles.effectBadgeIcon}>{getEffectIcon(effect.icon)}</span>}
          <span style={styles.effectBadgeName}>{effect.name}</span>
          {hoveredEffect === effect.effectId && effect.description && !effect.imageUri && menuFor !== effect.effectId &&
            hoverAnchor && createPortal(
            <div style={{ ...styles.effectTooltip, ...effectTooltipPosition(hoverAnchor) }}>
              <AbilityText text={effect.description} size={13} />
            </div>,
            document.body,
          )}
          {menuFor === effect.effectId && activatable && (
            <div style={styles.effectAbilityMenu}>
              {actions.map((actionInfo, i) => (
                <button
                  key={i}
                  disabled={actionInfo.isAffordable === false}
                  style={{
                    ...styles.effectAbilityMenuButton,
                    ...(actionInfo.isAffordable === false ? styles.effectAbilityMenuButtonDisabled : {}),
                  }}
                  onClick={(e) => {
                    e.stopPropagation()
                    setMenuFor(null)
                    executeAction(actionInfo)
                  }}
                >
                  <AbilityText text={actionInfo.description} size={13} />
                </button>
              ))}
            </div>
          )}
        </div>
        )
        })()
      ))}
      {showCardPreview && (
        <HoverCardPreview
          name={hovered!.name}
          imageUri={hovered!.imageUri!}
          pos={hoverPos}
        />
      )}
    </div>
  )
}
