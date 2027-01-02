import { useEffect, useMemo, useRef, useState } from 'react'
import type React from 'react'
import { useGameStore } from '@/store/gameStore'
import { ManaSymbol } from '../ui/ManaSymbols'
import { isFollowingAction } from '@/store/slices/ui/boardViewSlice'
import {
  selectGameState,
  selectTeamMap,
  useOpponents,
  useViewedOpponent,
  useViewingPlayer,
  useIdentityColor,
  useIsTeamGame,
  useIsSharedLifeTeamGame,
  useViewerTeamIndex,
} from '@/store/selectors'
import { teamColor, type SeatColor } from '@/styles/seatColors'
import type { ClientCard, ClientPlayer, EntityId } from '@/types'
import { useResponsiveContext } from './board/shared'
import { SpeedGauge } from './overlay'
import { HelpTip } from '../help/HelpTip'
import { isLoneTargetRequirement } from '@/utils/targeting.ts'
import { defendingPlayerOf } from '@/utils/combatTargets'
import { AttackRelationBadge, useAttackRelation } from './AttackRelationTag'
import { LifeOnceKnown } from '../votes/LifeOnceKnown'
import { EmoteBubble } from '../tableTalk/EmoteBubble'
import { SeatPortrait, useHasSeatPortrait } from './SeatPortrait'

/**
 * Total viewport width claimed by the fixed rail column (chip width + left offset + a
 * small gap). The table overview pads the board strip by this much so the leftmost
 * board never renders under the rail.
 */
type RailResponsive = { isMobile: boolean; isTablet: boolean; isShortDesktop: boolean; viewportHeight: number }

/**
 * Phone-style compact chips (no names): a phone in portrait, and any viewport too short for the
 * full column — a landscape phone has tablet width but only ~390px of height, and the named
 * column ran straight into the center HUD's opponent orb there.
 */
function railCompact(responsive: RailResponsive): boolean {
  return responsive.isMobile || responsive.viewportHeight < 560
}

export function railReservedWidth(responsive: RailResponsive): number {
  return chipSizing(responsive).width + (railCompact(responsive) ? 8 : 12) + 8
}

/**
 * Whether the all-boards table overview can run at this viewport. Splitting the board into
 * per-seat cells needs both width and height: a portrait phone has no width for it, and a
 * landscape phone (844×390) has no height — its cells end up a few pixels tall. Every place
 * that reads the overview (GameBoard's layout, the default-on effect, the rail's toggle) goes
 * through this, so the camera never degrades in one place and not another.
 */
export function overviewSupported(responsive: { isMobile: boolean; viewportHeight: number }): boolean {
  return !responsive.isMobile && responsive.viewportHeight >= 560
}

/**
 * Chip dimensions by screen size. The rail is a fixed-width column, so every chip shares one
 * size; large desktops get noticeably bigger chips (the small default felt cramped there).
 */
function chipSizing(responsive: RailResponsive) {
  const compact = railCompact(responsive)
  const large = !compact && !responsive.isTablet && !responsive.isShortDesktop
  return {
    // Phones hide names, so a compact chip only needs the seat dot, life and hand count — and
    // every pixel of it sits on top of the viewed opponent's board, which has no room to spare.
    width: compact ? 86 : large ? 232 : 196,
    height: compact ? 22 : large ? 32 : 26,
    padX: compact ? 7 : large ? 14 : 11,
    gap: compact ? 4 : large ? 9 : 7,
    dot: large ? 12 : 10,
    name: large ? 14 : 12,
    life: compact ? 11 : large ? 15 : 13,
    heart: compact ? 10 : large ? 14 : 12,
    hand: compact ? 10 : large ? 13 : 12,
    marker: compact ? 9 : large ? 13 : 11,
  }
}

/**
 * The opponent rail — the multiplayer overview guarantee. One chip per opponent,
 * always visible: seat color, name, life (the floating ±delta anchor), hand count,
 * poison, commander-damage warning, active-turn ring, priority dot, deciding
 * spinner, attention pulses. Chips are also the player-level click target:
 * - click → slide that opponent's board into view (pins; re-click unpins)
 * - crosshair badge → target the player (never mixed with the view-switch click)
 * - during attack declaration with attackers selected → assign them this defender
 * - tombstone (grayed, skull) once the player has left the game
 *
 * Renders only in games with more than two players — the 2-player layout is sacred.
 */
export function OpponentRail({
  spectatorMode = false,
  visibleBoardIds = [],
  topOffset = 0,
}: {
  spectatorMode?: boolean
  /**
   * Boards currently visible in the strip (the viewed board, plus every cell of a
   * shared-strip view). A chip whose board is visible drops its player anchors — the
   * center-HUD orb (viewed) or the cell's name plate (shared-strip) carries them instead.
   */
  visibleBoardIds?: readonly EntityId[]
  /**
   * Height of a fixed header sitting above the board (replay/spectator playback bar). The
   * rail is `position: fixed` to the viewport, so it must drop below the header itself —
   * unlike the board strip, which lives inside an already-offset container. 0 in normal play.
   */
  topOffset?: number
}) {
  const responsive = useResponsiveContext()
  const opponents = useOpponents()
  const viewedOpponent = useViewedOpponent()
  const self = useViewingPlayer()
  const viewPinned = useGameStore((state) => state.viewPinned)
  // The *effective* camera behaviour: the persisted setting minus a manual pin.
  const followAction = useGameStore(isFollowingAction)
  const toggleFollowAction = useGameStore((state) => state.toggleFollowAction)
  const overviewMode = useGameStore((state) => state.overviewMode)
  const toggleOverviewMode = useGameStore((state) => state.toggleOverviewMode)

  // Two-Headed Giant (CR 810): when a team game is in progress, the rail splits into two
  // team sections — your team (you + ally) and the opposing team — colored by team with one
  // shared-life header each. Spectators (no "you") keep the flat per-seat rail.
  const isTeamGame = useIsTeamGame()
  // The digit that focuses each living opponent's board — the same `opponents.filter(!hasLost)`
  // order `useMultiplayerView` indexes for keys 1-9, so the badge on a chip is always the key
  // that selects it (a tombstone takes no key, and a team rail's regrouping doesn't renumber).
  const keyIndexById = useMemo(() => {
    const map = new Map<EntityId, number>()
    opponents.filter((o) => !o.hasLost).forEach((o, i) => map.set(o.playerId, i + 1))
    return map
  }, [opponents])
  const teamMap = useGameStore(selectTeamMap)
  const viewerTeam = useViewerTeamIndex()
  const teamMode = isTeamGame && viewerTeam != null && !spectatorMode
  // Only 2HG pools life per team; Team vs. Team groups by team but shows per-player life on chips.
  const sharedLife = useIsSharedLifeTeamGame()
  if (opponents.length <= 1) return null

  const teammates = teamMode ? opponents.filter((o) => teamMap[o.playerId] === viewerTeam) : []
  const enemies = teamMode ? opponents.filter((o) => teamMap[o.playerId] !== viewerTeam) : opponents
  const enemyTeam = viewerTeam === 0 ? 1 : 0
  // Shared life is the same on every living member of a team (the engine pools it), so read it
  // from the first living member — or any member if the whole team is gone (game's already over).
  const yourTeamLife = self?.life ?? 0
  const enemyTeamLife = (enemies.find((e) => !e.hasLost) ?? enemies[0])?.life ?? 0

  // Vertical column in the top-left corner, tucked under the fullscreen button (top: 8/12,
  // ~36px tall). A column reads as a clear turn-order list and leaves the board its full height.
  // In replay/spectator mode a fixed playback header sits above the board, so drop the whole
  // column below it (topOffset) — otherwise the top chips render under the header bar.
  const top = (railCompact(responsive) ? 46 : 54) + topOffset
  const left = railCompact(responsive) ? 8 : 12
  const columnWidth = chipSizing(responsive).width

  return (
    <div
      data-opponent-rail
      style={{
        position: 'fixed',
        top,
        left,
        // Fixed width so every chip is the same size regardless of name length — a ragged
        // column reads as messy. Names truncate with ellipsis inside this width.
        width: columnWidth,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'stretch',
        gap: 5,
        zIndex: 120,
        pointerEvents: 'none',
        maxHeight: `calc(100vh - ${top + 16}px)`,
      }}
    >
      <style>{`
        @keyframes railChipPulse {
          0% { box-shadow: 0 0 0 0 var(--pulse-color), 0 0 10px var(--pulse-color); }
          100% { box-shadow: 0 0 0 10px rgba(0,0,0,0), 0 0 0 rgba(0,0,0,0); }
        }
        @keyframes railSpin { to { transform: rotate(360deg); } }
        @keyframes railHalo {
          0%, 100% { box-shadow: 0 0 4px 1px var(--halo-color); }
          50% { box-shadow: 0 0 10px 3px var(--halo-color); }
        }
        @keyframes seatEdgeFlash {
          0% { opacity: 0.9; }
          100% { opacity: 0; }
        }
        /* Active-turn ring: a steady, clearly-visible pulse around whoever's turn it is. */
        @keyframes railTurnRing {
          0%, 100% { box-shadow: 0 0 0 2px var(--turn-color), 0 0 8px 1px var(--turn-glow); }
          50% { box-shadow: 0 0 0 3px var(--turn-color), 0 0 14px 4px var(--turn-glow); }
        }
        @keyframes railTurnArrow {
          0%, 100% { transform: translateX(0); opacity: 0.85; }
          50% { transform: translateX(2px); opacity: 1; }
        }
      `}</style>
      {teamMode ? (
        <>
          {/* Your team: shared-life header (2HG only), then your "you" chip + your ally chip(s). */}
          <TeamRailSection label="Your Team" color={teamColor(viewerTeam!)} life={sharedLife ? yourTeamLife : null}>
            {self && <BottomSeatRailChip seat={self} isViewerSeat />}
            {teammates.map((opponent) => (
              <RailChip
                key={opponent.playerId}
                opponent={opponent}
                isViewed={viewedOpponent?.playerId === opponent.playerId}
                isBoardVisible={visibleBoardIds.includes(opponent.playerId)}
                viewPinned={viewPinned}
                spectatorMode={spectatorMode}
                isAlly
                keyIndex={keyIndexById.get(opponent.playerId) ?? null}
              />
            ))}
          </TeamRailSection>
          {/* Opposing team: their shared life (2HG) above their seats, or per-player life on each. */}
          <TeamRailSection label="Opponents" color={teamColor(enemyTeam)} life={sharedLife ? enemyTeamLife : null}>
            {enemies.map((opponent) => (
              <RailChip
                key={opponent.playerId}
                opponent={opponent}
                isViewed={viewedOpponent?.playerId === opponent.playerId}
                isBoardVisible={visibleBoardIds.includes(opponent.playerId)}
                viewPinned={viewPinned}
                spectatorMode={spectatorMode}
                keyIndex={keyIndexById.get(opponent.playerId) ?? null}
              />
            ))}
          </TeamRailSection>
        </>
      ) : (
        <>
          {/* The bottom-anchored seat's chip first, so the rail lists every seat at the table in
              turn order — and whose turn it is — reading top to bottom. Informational only: that
              board is always at the bottom of the screen, and its life/targeting anchor stays on
              the center-HUD orb. In normal play the seat is "you"; while spectating it is whichever
              seat the header's view switcher has anchored (it would otherwise be missing from the
              rail entirely, since it is nobody's "opponent"). */}
          {self && <BottomSeatRailChip seat={self} isViewerSeat={!spectatorMode} />}
          {opponents.map((opponent) => (
            <RailChip
              key={opponent.playerId}
              opponent={opponent}
              isViewed={viewedOpponent?.playerId === opponent.playerId}
              isBoardVisible={visibleBoardIds.includes(opponent.playerId)}
              viewPinned={viewPinned}
              spectatorMode={spectatorMode}
              keyIndex={keyIndexById.get(opponent.playerId) ?? null}
            />
          ))}
        </>
      )}
      {/* Camera controls (Overview / Follow) are settings, not players — one quiet row under the
          seat list, shown in normal play and while spectating alike (a spectator steers the same
          multi-board camera). Overview is desktop/tablet-landscape only — three ~33% board cells
          are unusable on a portrait phone (GameBoard ignores the mode on isMobile too). */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 5, marginTop: 6, pointerEvents: 'none' }}>
        {overviewSupported(responsive) && (
          <CameraToggle
            label="Overview"
            on={overviewMode}
            accent="#b8a4ff"
            onClick={toggleOverviewMode}
            title={
              overviewMode
                ? 'Table overview: every opponent board is shown side-by-side. Click (or press 0) to focus one board.'
                : 'Focused camera: one opponent board at a time. Click (or press 0) to see the whole table at once.'
            }
          />
        )}
        <CameraToggle
          label="Follow"
          on={followAction}
          accent="#7cc8ff"
          onClick={toggleFollowAction}
          title={
            followAction
              ? 'Follow the action: the view slides to the active board automatically. Click for a manual camera.'
              : 'Manual camera: the view only moves when you switch boards. Click to follow the action.'
          }
        />
        {!railCompact(responsive) && (
          <span style={{ pointerEvents: 'auto', marginLeft: 'auto', display: 'inline-flex' }}>
            <HelpTip topicId="multiplayer-camera" label="How the multiplayer camera works" size="sm" />
          </span>
        )}
      </div>
    </div>
  )
}

/**
 * A camera setting in the rail's footer row: the label plus a tiny switch, so the on/off state
 * reads at a glance without spelling out "ON"/"OFF". Deliberately unlike a seat chip — small,
 * quiet, and content-width.
 */
function CameraToggle({
  label,
  on,
  accent,
  title,
  onClick,
}: {
  label: string
  on: boolean
  accent: string
  title: string
  onClick: () => void
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={on}
      onClick={onClick}
      title={title}
      style={{
        pointerEvents: 'auto',
        height: 22,
        padding: '0 6px 0 8px',
        display: 'inline-flex',
        alignItems: 'center',
        gap: 6,
        borderRadius: 7,
        border: '1px solid rgba(255, 255, 255, 0.08)',
        background: 'rgba(14, 16, 24, 0.72)',
        color: on ? '#e6e9f2' : '#8a8f9c',
        fontSize: 10.5,
        fontWeight: 600,
        letterSpacing: '0.01em',
        cursor: 'pointer',
        whiteSpace: 'nowrap',
        transition: 'color 150ms',
      }}
    >
      {label}
      <span
        aria-hidden
        style={{
          position: 'relative',
          width: 18,
          height: 10,
          borderRadius: 999,
          background: on ? accent : 'rgba(255, 255, 255, 0.14)',
          transition: 'background 150ms',
          flexShrink: 0,
        }}
      >
        <span
          style={{
            position: 'absolute',
            top: 1.5,
            left: on ? 9.5 : 1.5,
            width: 7,
            height: 7,
            borderRadius: '50%',
            background: on ? '#0d1018' : '#9aa0ad',
            transition: 'left 150ms',
          }}
        />
      </span>
    </button>
  )
}

/**
 * A team grouping in the rail: a team-colored banner with the team label, above that team's member
 * chips. In Two-Headed Giant (CR 810) it also carries the team's single shared [life] total — and
 * the member chips drop their own (identical) life number. In Team vs. Team (CR 808) life is
 * per-player, so [life] is null here and each chip shows its own.
 */
function TeamRailSection({
  label,
  color,
  life,
  children,
}: {
  label: string
  color: SeatColor
  life?: number | null
  children: React.ReactNode
}) {
  const lifeDanger = life != null && life <= 5
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 5, pointerEvents: 'none' }}>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 6,
          padding: '2px 10px',
          borderRadius: 6,
          border: `1px solid ${color.base}`,
          borderLeft: `4px solid ${color.base}`,
          background: `linear-gradient(90deg, ${color.soft}, rgba(10, 12, 20, 0.55))`,
          color: color.bright,
          userSelect: 'none',
        }}
      >
        <span
          style={{
            flex: 1,
            minWidth: 0,
            overflow: 'hidden',
            textOverflow: 'ellipsis',
            whiteSpace: 'nowrap',
            fontSize: 10,
            fontWeight: 800,
            letterSpacing: '0.08em',
            textTransform: 'uppercase',
          }}
        >
          {label}
        </span>
        {life != null && (
          <span
            title="Shared team life"
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              flexShrink: 0,
              fontSize: 14,
              fontWeight: 800,
              fontVariantNumeric: 'tabular-nums',
              color: lifeDanger ? '#ff5555' : '#ffffff',
            }}
          >
            <span aria-hidden style={{ color: '#ff6b6b', fontSize: 12 }}>❤</span>
            {life}
          </span>
        )}
      </div>
      {children}
    </div>
  )
}

/**
 * The chip for the seat whose board owns the bottom half of the screen — the multiplayer
 * overview's guarantee that the whole table (and whose turn it is) is visible in one strip.
 * In normal play that seat is the viewing player ("YOU"); while spectating it is the seat the
 * header's view switcher has anchored ("VIEW"), which is nobody's opponent and so appears
 * nowhere else in the rail.
 *
 * Deliberately a slim, informational subset of [RailChip]: seat color, name, life, hand, poison,
 * plus the active-turn ring and priority/deciding indicators. It is not a view-switch / defender /
 * target anchor — those stay on the bottom board and its center-HUD orb — so it carries no
 * `data-life-id`.
 */
function BottomSeatRailChip({ seat, isViewerSeat }: { seat: ClientPlayer; isViewerSeat: boolean }) {
  const responsive = useResponsiveContext()
  const gameState = useGameStore(selectGameState)
  const opponentDecisionStatus = useGameStore((state) => state.opponentDecisionStatus)

  const playerId = seat.playerId
  const color = useIdentityColor(playerId)
  // Only when life is shared (2HG) does the team header carry it, so the chip drops its own
  // (identical) number; in Team vs. Team each chip keeps its own life. Hand/poison/turn/priority
  // signals are kept either way.
  const teamMode = useIsSharedLifeTeamGame()

  const isActiveTurn = gameState?.activePlayerId === playerId && !seat.hasLost
  const hasPriority = gameState?.priorityPlayerId === playerId && !seat.hasLost
  const isDeciding = opponentDecisionStatus?.playerId === playerId

  const compact = railCompact(responsive)
  const sz = chipSizing(responsive)
  const tomb = seat.hasLost
  const lifeDanger = seat.life <= 5
  const hasPortrait = useHasSeatPortrait(seat.playerId)

  const borderColor = tomb ? '#3a3a44' : color.base
  const background = tomb
    ? 'rgba(18, 18, 24, 0.85)'
    : `linear-gradient(180deg, ${color.soft}, rgba(10, 12, 20, 0.92))`

  return (
    <div style={{ position: 'relative', pointerEvents: 'auto', width: '100%' }}>
      <div
        title={
          `${isViewerSeat ? 'You' : seat.name} — Life ${seat.life} · Hand ${seat.handSize}` +
          `${seat.hasLost ? ' · Eliminated' : ''}` +
          `${isViewerSeat ? '' : "\nShown at the bottom of the board (the header's View button switches seats)"}`
        }
        style={{
          position: 'relative',
          display: 'flex',
          alignItems: 'center',
          width: '100%',
          boxSizing: 'border-box',
          gap: sz.gap,
          height: sz.height,
          padding: `0 ${sz.padX}px`,
          borderRadius: 999,
          border: `2px solid ${borderColor}`,
          background,
          color: tomb ? '#666' : '#dde3f0',
          userSelect: 'none',
          whiteSpace: 'nowrap',
          filter: tomb ? 'grayscale(1)' : 'none',
          opacity: tomb ? 0.6 : 1,
          // Active turn → animated ring (same signal as the opponent chips).
          ...(isActiveTurn && !tomb
            ? {
                animation: 'railTurnRing 1.4s ease-in-out infinite',
                ['--turn-color' as string]: color.bright,
                ['--turn-glow' as string]: color.soft,
              }
            : {}),
        }}
      >
        {/* Turn marker — triangle in front when it's your turn. */}
        {isActiveTurn && !tomb && (
          <span
            aria-hidden
            title={isViewerSeat ? 'Your turn' : 'Active turn'}
            style={{
              color: color.bright,
              fontSize: sz.marker,
              lineHeight: 1,
              flexShrink: 0,
              animation: 'railTurnArrow 1s ease-in-out infinite',
              textShadow: `0 0 5px ${color.soft}`,
            }}
          >
            ▶
          </span>
        )}
        {/* Seat portrait (ringed in the seat colour) / seat dot / skull */}
        {hasPortrait && !tomb ? (
          <SeatPortrait playerId={seat.playerId} size={sz.height - 8} ringColor={color.base} ringWidth={1.5} />
        ) : (
          <span
            aria-hidden
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: sz.dot,
              height: sz.dot,
              borderRadius: '50%',
              background: tomb ? 'transparent' : color.base,
              boxShadow: tomb ? 'none' : `0 0 5px ${color.base}`,
              fontSize: 10,
              flexShrink: 0,
            }}
          >
            {tomb ? '💀' : ''}
          </span>
        )}

        {!compact && (
          <span style={{ flex: 1, minWidth: 0, display: 'flex', alignItems: 'baseline', gap: 5, overflow: 'hidden' }}>
            <span
              style={{
                overflow: 'hidden',
                textOverflow: 'ellipsis',
                whiteSpace: 'nowrap',
                fontSize: sz.name,
                fontWeight: 700,
                letterSpacing: '0.02em',
                color: tomb ? '#666' : color.bright,
              }}
            >
              {seat.name}
            </span>
            {/* "YOU" in normal play; while spectating the seat isn't the viewer, so the tag marks
                it as the one anchored to the bottom of the board instead. */}
            <span
              aria-hidden
              title={isViewerSeat ? undefined : 'Anchored to the bottom of the board'}
              style={{ fontSize: 9, opacity: 0.75, fontWeight: 600, flexShrink: 0 }}
            >
              {isViewerSeat ? 'YOU' : 'VIEW'}
            </span>
          </span>
        )}

        {/* Life — hidden in team mode (the team header carries the shared total). */}
        {!teamMode && (
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              flexShrink: 0,
              marginLeft: compact ? 'auto' : 0,
              fontSize: sz.life,
              fontWeight: 800,
              fontVariantNumeric: 'tabular-nums',
              color: tomb ? '#555' : lifeDanger ? '#ff5555' : '#ffffff',
              textDecoration: tomb ? 'line-through' : 'none',
            }}
          >
            <span aria-hidden style={{ color: tomb ? '#555' : '#ff6b6b', fontSize: sz.heart }}>❤</span>
            <LifeOnceKnown playerId={seat.playerId} life={seat.life} />
          </span>
        )}

        {/* Hand count — only for a seat that isn't yours: your own hand is on screen already,
            and the number cost the chip the room its name needed. A changed maximum hand size
            is the exception, since the suffix is the only place it shows. */}
        {!tomb && (!isViewerSeat || handLimitSuffix(seat.maxHandSize)) && (
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              flexShrink: 0,
              // On phones the life number normally provides the right-push; with it hidden in
              // team mode the hand count takes over the auto margin.
              marginLeft: compact && teamMode ? 'auto' : 0,
              fontSize: sz.hand,
              fontWeight: 700,
              fontVariantNumeric: 'tabular-nums',
              color: handLimitSuffix(seat.maxHandSize) ? '#f0d488' : '#9fb0d0',
            }}
            title={handLimitSuffix(seat.maxHandSize)
              ? `Hand ${seat.handSize} · maximum hand size ${seat.maxHandSize ?? '∞'}`
              : undefined}
          >
            <HandCountIcon color={handLimitSuffix(seat.maxHandSize) ? '#f0d488' : '#8899bb'} />
            {seat.handSize}{handLimitSuffix(seat.maxHandSize)}
          </span>
        )}

        {/* Speed (CR 702.179) — the rail's own compact tachometer */}
        {!tomb && (seat.speed ?? 0) > 0 && (
          <SpeedGauge speed={seat.speed ?? 0} compact />
        )}

        {!tomb && <DesignationGlyphs player={seat} compact={compact} />}

        {/* Poison */}
        {!tomb && seat.poisonCounters > 0 && (
          <span
            title={`${seat.poisonCounters}/10 poison counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#71f5a7' }}
          >
            ☠{seat.poisonCounters}
          </span>
        )}

        {!tomb && (seat.radCounters ?? 0) > 0 && (
          <span title="Radiation: at this player's precombat main phase, they mill this many cards. Each nonland costs 1 life and removes a rad counter."
            style={{ fontSize: 11, fontWeight: 800, color: '#a3e635' }}>☢{seat.radCounters}</span>
        )}
        {!tomb && (seat.ticketCounters ?? 0) > 0 && (
          <span title={`${seat.ticketCounters} ticket counters`} style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#f6abda' }}>
            <ManaSymbol symbol="TK" size={compact ? 12 : 14} />{seat.ticketCounters}
          </span>
        )}
        {/* Energy (CR 107.14) */}
        {!tomb && (seat.energyCounters ?? 0) > 0 && (
          <span
            title={`${seat.energyCounters} energy counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#fde68a' }}
          >
            ⚡{seat.energyCounters}
          </span>
        )}

        {/* Experience (CR 122.1 — a counter on a player) */}
        {!tomb && (seat.experienceCounters ?? 0) > 0 && (
          <span
            title={`${seat.experienceCounters} experience counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#bfdbfe' }}
          >
            XP{seat.experienceCounters}
          </span>
        )}

        {/* Deciding spinner / priority dot (the turn ring is the border glow) */}
        {isDeciding ? (
          <span
            aria-hidden
            title="Deciding"
            style={{
              width: 10,
              height: 10,
              borderRadius: '50%',
              border: '2px solid rgba(255, 193, 7, 0.3)',
              borderTopColor: '#ffc107',
              animation: 'railSpin 0.9s linear infinite',
              flexShrink: 0,
            }}
          />
        ) : hasPriority && !isActiveTurn ? (
          <span
            aria-hidden
            title={isViewerSeat ? 'You hold priority' : 'Holding priority'}
            style={{
              width: 6,
              height: 6,
              borderRadius: '50%',
              background: '#ffc107',
              boxShadow: '0 0 5px rgba(255, 193, 7, 0.8)',
              flexShrink: 0,
            }}
          />
        ) : null}
      </div>
    </div>
  )
}

/** Default maximum hand size (CR 402.2) — no "/max" suffix is shown while the limit is unchanged. */
const DEFAULT_MAX_HAND_SIZE = 7

/**
 * Suffix appended to a rail chip's hand count when this player's maximum hand size has changed from
 * the default 7: "/∞" for no maximum (Reliquary Tower) or "/N" for a finite cap (Cursed Rack). An
 * empty string when the limit is the normal 7 (or absent), so the chip stays uncluttered.
 */
/**
 * The rail's markers for a player's single-holder designations and dungeon: 👑 the monarch
 * (CR 725), 🗝️ the initiative (CR 726), and 🧭 the room their venture marker is on (CR 309). All
 * read straight off the server's player state — the badges are the same `activeEffects` the HUD shows.
 */
function DesignationGlyphs({ player, compact }: { player: ClientPlayer; compact: boolean }) {
  const effects = player.activeEffects ?? []
  const monarch = effects.some((e) => e.effectId === 'monarch')
  const initiative = effects.some((e) => e.effectId === 'initiative')
  const dungeon = player.dungeon
  if (!monarch && !initiative && !dungeon) return null
  const size = compact ? 11 : 13
  return (
    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4, flexShrink: 0 }}>
      {monarch && (
        <span title={`${player.name} is the monarch`} data-testid="rail-monarch" data-player-effect={`${player.playerId}:monarch`} style={{ fontSize: size }}>👑</span>
      )}
      {initiative && (
        <span
          title={`${player.name} has the initiative`}
          data-testid="rail-initiative"
          data-player-effect={`${player.playerId}:initiative`}
          style={{
            fontSize: size,
            padding: '0 3px',
            borderRadius: 6,
            background: 'rgba(212, 175, 55, 0.22)',
            border: '1px solid rgba(212, 175, 55, 0.6)',
          }}
        >
          🗝️
        </span>
      )}
      {dungeon && (
        // Just the marker: the chip's width belongs to the player's name. The room is in the tooltip
        // and on the player's command-zone Dungeon tile.
        <span
          title={`${dungeon.name} — ${dungeon.rooms[dungeon.currentRoom]?.name ?? ''}`}
          data-testid="rail-dungeon"
          style={{ fontSize: size }}
        >
          🧭
        </span>
      )}
    </span>
  )
}

function handLimitSuffix(maxHandSize?: number | null): string {
  if (maxHandSize === undefined || maxHandSize === DEFAULT_MAX_HAND_SIZE) return ''
  return maxHandSize === null ? '/∞' : `/${maxHandSize}`
}

/** Tiny card-back glyph for the hand count (cross-platform safe, unlike 🂠). */
function HandCountIcon({ color = '#8899bb' }: { color?: string }) {
  return (
    <span
      aria-hidden
      style={{
        display: 'inline-block',
        width: 8,
        height: 11,
        borderRadius: 2,
        border: `1px solid ${color}`,
        background: 'linear-gradient(135deg, rgba(120,140,200,0.35), rgba(40,50,90,0.6))',
        flexShrink: 0,
      }}
    />
  )
}

function RailChip({
  opponent,
  isViewed,
  isBoardVisible,
  viewPinned,
  spectatorMode,
  isAlly = false,
  keyIndex = null,
}: {
  opponent: ClientPlayer
  isViewed: boolean
  /** This opponent's board is on screen (viewed, or a cell of a shared-strip view). */
  isBoardVisible: boolean
  viewPinned: boolean
  spectatorMode: boolean
  /** Two-Headed Giant: this seat is the viewing player's teammate (ally treatment, no own life). */
  isAlly?: boolean
  /** The 1-9 key that focuses this board (null for a tombstone). Shown as a badge on desktop. */
  keyIndex?: number | null
}) {
  const responsive = useResponsiveContext()
  const gameState = useGameStore(selectGameState)
  const viewOpponent = useGameStore((state) => state.viewOpponent)
  const unpinView = useGameStore((state) => state.unpinView)

  // Targeting plumbing — mirrors LifeDisplay's player-click handling so a rail
  // chip is a full substitute for the absorbed opponent life orb.
  const targetingState = useGameStore((state) => state.targetingState)
  const pendingDecision = useGameStore((state) => state.pendingDecision)
  const addTarget = useGameStore((state) => state.addTarget)
  const removeTarget = useGameStore((state) => state.removeTarget)
  const submitTargetsDecision = useGameStore((state) => state.submitTargetsDecision)
  const decisionSelectionState = useGameStore((state) => state.decisionSelectionState)
  const toggleDecisionSelection = useGameStore((state) => state.toggleDecisionSelection)
  const distributeState = useGameStore((state) => state.distributeState)
  const incrementDistribute = useGameStore((state) => state.incrementDistribute)
  const decrementDistribute = useGameStore((state) => state.decrementDistribute)

  // Combat (defender assignment + planeswalker flyout)
  const combatState = useGameStore((state) => state.combatState)
  const assignDefender = useGameStore((state) => state.assignDefenderToSelectedAttackers)
  const draggingAttackerId = useGameStore((state) => state.draggingAttackerId)

  const opponentDecisionStatus = useGameStore((state) => state.opponentDecisionStatus)

  const playerId = opponent.playerId
  const seat = useIdentityColor(playerId)
  // Shared-life team game (2HG): the life is in the team header, so the chip drops its own number.
  // Team vs. Team keeps per-player life on the chip.
  const teamMode = useIsSharedLifeTeamGame()

  const isActiveTurn = gameState?.activePlayerId === playerId && !opponent.hasLost
  const hasPriority = gameState?.priorityPlayerId === playerId && !opponent.hasLost
  const isDeciding = opponentDecisionStatus?.playerId === playerId
  const attackRelation = useAttackRelation(playerId)

  /* ── Targeting state (player as target) ──────────────────────────────── */
  const isValidTargetingTarget = targetingState?.validTargets.includes(playerId) ?? false
  const isTargetingSelected = targetingState?.selectedTargets.includes(playerId) ?? false
  const isChooseTargetsDecision = pendingDecision?.type === 'ChooseTargetsDecision'
  // Only a lone single-target requirement uses the immediate click-to-submit path below; a
  // multi-target player slot (e.g. Parker Luck's "two target players") routes to
  // BattlefieldTargetingUI and is picked via the decisionSelectionState toggle path instead.
  const isLoneTargetDecision = isChooseTargetsDecision && isLoneTargetRequirement(pendingDecision)
  const decisionLegalTargets = isLoneTargetDecision ? (pendingDecision.legalTargets[0] ?? []) : []
  const isValidDecisionTarget = decisionLegalTargets.includes(playerId)
  const isValidDecisionSelection = decisionSelectionState?.validOptions.includes(playerId) ?? false
  const isSelectedDecisionOption = decisionSelectionState?.selectedOptions.includes(playerId) ?? false
  const isPlayerTargetable = isValidTargetingTarget || isValidDecisionTarget || isValidDecisionSelection
  const isPlayerTargetSelected = isTargetingSelected || isSelectedDecisionOption

  const isDistributeTarget = distributeState?.targets.includes(playerId) ?? false
  const distributeAllocated = isDistributeTarget ? (distributeState?.distribution[playerId] ?? 0) : 0
  const distributeTotal = distributeState
    ? Object.values(distributeState.distribution).reduce((sum, v) => sum + v, 0)
    : 0
  const distributeRemaining = distributeState ? distributeState.totalAmount - distributeTotal : 0

  /* ── "Contains targets" halo: their board (off-screen or not) holds valid
        targets of the in-progress selection ─────────────────────────────── */
  const boardHasTargets = useMemo(() => {
    if (!gameState || opponent.hasLost) return false
    const ids = targetingState?.validTargets ?? decisionSelectionState?.validOptions
    if (!ids || ids.length === 0) return false
    return ids.some((id) => gameState.cards[id]?.controllerId === playerId)
  }, [gameState, targetingState?.validTargets, decisionSelectionState?.validOptions, playerId, opponent.hasLost])

  /* ── Combat: this chip is a defender drop/click target while declaring ── */
  const declaringAttackers = combatState?.mode === 'declareAttackers'
  const hasSelectedAttackers = declaringAttackers && (combatState?.selectedAttackers.length ?? 0) > 0
  const isDefenderTarget =
    !spectatorMode &&
    !opponent.hasLost &&
    declaringAttackers &&
    (combatState?.validAttackTargets.includes(playerId) ?? false)
  const isDefenderAssignTarget = isDefenderTarget && (hasSelectedAttackers || draggingAttackerId !== null)
  const assignedCount = useMemo(() => {
    if (!declaringAttackers || !combatState || !gameState) return 0
    return Object.entries(combatState.attackerTargets).filter(([, targetId]) => {
      if (targetId === playerId) return true
      return defendingPlayerOf(targetId, gameState.cards) === playerId
    }).length
  }, [declaringAttackers, combatState, gameState, playerId])

  // Planeswalker flyout: the permanents this opponent defends that are legal attack targets —
  // their planeswalkers and the battles they protect (a Siege is usually *controlled* by the
  // attacker, so keying on controller would never list it here).
  const attackablePlaneswalkers = useMemo<readonly ClientCard[]>(() => {
    if (!declaringAttackers || !combatState || !gameState) return []
    return combatState.validAttackTargets
      .map((id) => gameState.cards[id])
      .filter((c): c is ClientCard => !!c && defendingPlayerOf(c.id, gameState.cards) === playerId)
  }, [declaringAttackers, combatState, gameState, playerId])
  // Attack restriction: while declaring attackers, this living seat can't be attacked at
  // all — neither the player (attack left/right, teammate) nor any of their
  // planeswalkers. Dimmed with a 🚫 marker so who's legal reads at a glance.
  const isAttackRestricted =
    !spectatorMode &&
    !opponent.hasLost &&
    declaringAttackers &&
    !isDefenderTarget &&
    attackablePlaneswalkers.length === 0
  const [hovered, setHovered] = useState(false)

  /* ── Attention pulse on life / hand changes ─────────────────────────── */
  const prevLifeRef = useRef(opponent.life)
  const prevHandRef = useRef(opponent.handSize)
  const [pulse, setPulse] = useState<{ color: string; key: number } | null>(null)
  useEffect(() => {
    const lifeDelta = opponent.life - prevLifeRef.current
    const handChanged = opponent.handSize !== prevHandRef.current
    prevLifeRef.current = opponent.life
    prevHandRef.current = opponent.handSize
    if (lifeDelta < 0) {
      setPulse({ color: 'rgba(255, 68, 68, 0.55)', key: Date.now() })
    } else if (lifeDelta > 0 || handChanged) {
      setPulse({ color: seat.soft, key: Date.now() })
    }
  }, [opponent.life, opponent.handSize, seat.soft])

  const worstCommanderDamage = useMemo(() => {
    const entries = opponent.commanderDamage ?? []
    if (entries.length === 0) return null
    return entries.reduce((worst, e) => (e.amount > worst.amount ? e : worst))
  }, [opponent.commanderDamage])

  const handleChipClick = () => {
    if (spectatorMode) {
      if (!opponent.hasLost) viewOpponent(playerId)
      return
    }
    // Defender assignment takes precedence while declaring attackers with a
    // selection — assigning is an input action, not a view change.
    if (isDefenderTarget && hasSelectedAttackers) {
      assignDefender(playerId)
      return
    }
    if (opponent.hasLost) return
    if (isViewed) {
      // Re-click the viewed chip toggles the pin (Esc also unpins).
      if (viewPinned) unpinView()
      else viewOpponent(playerId)
      return
    }
    // A view change never cancels an in-progress selection.
    viewOpponent(playerId)
  }

  // Mirrors LifeDisplay.handleClick — the chip's crosshair badge is the
  // player-level target click in multiplayer.
  const handleTargetClick = (e: React.MouseEvent) => {
    e.stopPropagation()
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
    if (isChooseTargetsDecision && isValidDecisionTarget) {
      submitTargetsDecision(pendingDecision!.id, { 0: [playerId] })
      return
    }
    if (isValidDecisionSelection) {
      toggleDecisionSelection(playerId)
    }
  }

  const compact = railCompact(responsive)
  const sz = chipSizing(responsive)
  const tomb = opponent.hasLost
  const hasPortrait = useHasSeatPortrait(playerId)

  const borderColor = tomb
    ? '#3a3a44'
    : isDefenderAssignTarget
      ? '#ff4444'
      : isViewed
        ? seat.bright
        : seat.base
  const background = tomb
    ? 'rgba(18, 18, 24, 0.85)'
    : isViewed
      ? `linear-gradient(180deg, ${seat.soft}, rgba(10, 12, 20, 0.92))`
      : 'rgba(10, 12, 20, 0.88)'

  // Active turn is shown as an animated ring (see the chip's `animation` below); only the
  // defender-assign highlight uses a static box-shadow here.
  const ringShadow = isDefenderAssignTarget ? '0 0 12px rgba(255, 68, 68, 0.6)' : ''

  const lifeDanger = opponent.life <= 5

  return (
    <div style={{ position: 'relative', pointerEvents: 'auto', width: '100%' }}>
      <div
        data-rail-chip={playerId}
        // Exactly one element per player carries the anchors: the center-HUD life orb
        // for the *viewed* opponent, the cell's name plate for every other board
        // visible in a shared-strip view, and this chip only while the board is
        // off-screen. Duplicate anchors would make querySelector pick whichever
        // comes first in the DOM.
        {...(!isBoardVisible
          ? {
              'data-player-id': playerId,
              'data-life-id': playerId,
              'data-life-display': playerId,
            }
          : {})}
        role="button"
        tabIndex={tomb && !spectatorMode ? -1 : 0}
        title={
          chipTitle(opponent) +
          (attackRelation === 'target' ? '\nThe only opponent you can attack' : '') +
          (attackRelation === 'attacker' ? '\nThe only opponent who can attack you' : '') +
          (isAttackRestricted ? "\nCan't be attacked this combat" : '') +
          (isAlly ? '\nYour teammate' : '')
        }
        onClick={handleChipClick}
        onKeyDown={(e) => {
          // Only the chip itself: the crosshair and distribute buttons inside it are focusable
          // and handle their own Enter, which must not also change the view.
          if (e.target !== e.currentTarget) return
          if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault()
            handleChipClick()
          }
        }}
        onMouseEnter={() => setHovered(true)}
        onMouseLeave={() => setHovered(false)}
        style={{
          position: 'relative',
          display: 'flex',
          alignItems: 'center',
          width: '100%',
          boxSizing: 'border-box',
          gap: sz.gap,
          height: sz.height,
          padding: `0 ${sz.padX}px`,
          borderRadius: 999,
          border: `${isViewed ? 2 : 1}px solid ${borderColor}`,
          background,
          color: tomb ? '#666' : '#dde3f0',
          cursor: tomb && !spectatorMode ? 'default' : 'pointer',
          userSelect: 'none',
          whiteSpace: 'nowrap',
          filter: tomb ? 'grayscale(1)' : isAttackRestricted ? 'saturate(0.5)' : 'none',
          opacity: tomb ? 0.6 : isAttackRestricted ? 0.5 : 1,
          transition: 'border-color 150ms, background 150ms, opacity 200ms',
          ...(ringShadow ? { boxShadow: ringShadow } : {}),
          // Both animations drive box-shadow, so only one can run. While a selection is in
          // progress the "board has targets" halo wins: it is the answer to the question the
          // player is asking right now ("where are my targets?"), and the active player's board
          // is the most common place for them — which is exactly when the turn ring used to
          // drown it out. The ▶ marker still says whose turn it is.
          ...(boardHasTargets && !isViewed
            ? {
                animation: 'railHalo 1.2s ease-in-out infinite',
                ['--halo-color' as string]: 'rgba(0, 187, 255, 0.7)',
              }
            : isActiveTurn && !tomb
              ? {
                  animation: 'railTurnRing 1.4s ease-in-out infinite',
                  ['--turn-color' as string]: seat.bright,
                  ['--turn-glow' as string]: seat.soft,
                }
              : {}),
        }}
      >
        {/* Attack relation (attack left/right) — a badge on the chip's left edge, outside the
            content row: inline words squeezed the name out. The chip's tooltip spells it out. */}
        {attackRelation && !tomb && <AttackRelationBadge relation={attackRelation} />}
        {/* While this chip carries the seat's anchors (its board is off screen) it is also where
            their emotes speak from — out to the right, toward the table. */}
        {!isBoardVisible && <EmoteBubble playerId={playerId} placement="right" />}
        {/* Attention pulse overlay — keyed so each event restarts the animation
            without remounting the chip (which would drop hover state). */}
        {pulse && (
          <span
            key={pulse.key}
            aria-hidden
            style={{
              position: 'absolute',
              inset: 0,
              borderRadius: 999,
              pointerEvents: 'none',
              animation: 'railChipPulse 650ms ease-out',
              ['--pulse-color' as string]: pulse.color,
            }}
          />
        )}
        {/* Turn marker — a small triangle in front of whoever's turn it is. */}
        {isActiveTurn && !tomb && (
          <span
            aria-hidden
            title="Active turn"
            style={{
              color: seat.bright,
              fontSize: sz.marker,
              lineHeight: 1,
              flexShrink: 0,
              animation: 'railTurnArrow 1s ease-in-out infinite',
              textShadow: `0 0 5px ${seat.soft}`,
            }}
          >
            ▶
          </span>
        )}
        {/* Seat portrait (ringed in the seat colour, so it still does the dot's job) / seat dot / skull */}
        {hasPortrait && !tomb ? (
          <SeatPortrait playerId={playerId} size={sz.height - 8} ringColor={seat.base} ringWidth={1.5} />
        ) : (
          <span
            aria-hidden
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: sz.dot,
              height: sz.dot,
              borderRadius: '50%',
              background: tomb ? 'transparent' : seat.base,
              boxShadow: tomb ? 'none' : `0 0 5px ${seat.base}`,
              fontSize: 10,
              flexShrink: 0,
            }}
          >
            {tomb ? '💀' : ''}
          </span>
        )}

        {/* Attack-restriction marker — this seat can't be attacked this combat. */}
        {isAttackRestricted && (
          <span aria-hidden style={{ fontSize: compact ? 9 : 10, lineHeight: 1, flexShrink: 0 }}>
            🚫
          </span>
        )}

        {/* Name (hidden on phones — the seat dot + position carries identity). Flexes to fill
            the fixed chip width and truncates, so every chip is the same size. An ally (your
            2HG teammate) gets an "ALLY" tag so it never reads as an opponent. */}
        {!compact && (
          <span style={{ flex: 1, minWidth: 0, display: 'flex', alignItems: 'baseline', gap: 5, overflow: 'hidden' }}>
            <span
              style={{
                overflow: 'hidden',
                textOverflow: 'ellipsis',
                whiteSpace: 'nowrap',
                fontSize: sz.name,
                fontWeight: 700,
                letterSpacing: '0.02em',
                color: tomb ? '#666' : seat.bright,
              }}
            >
              {opponent.name}
            </span>
            {isViewed && viewPinned && !spectatorMode && (
              <span aria-hidden title="Pinned — follow-the-action paused" style={{ flexShrink: 0 }}>📌</span>
            )}
          </span>
        )}

        {/* Life — hidden in team mode (the team header carries the shared total). The floating
            ±life delta anchor is the chip div itself (data-life-display), not this span. */}
        {!teamMode && (
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              flexShrink: 0,
              marginLeft: compact ? 'auto' : 0,
              fontSize: sz.life,
              fontWeight: 800,
              fontVariantNumeric: 'tabular-nums',
              color: tomb ? '#555' : lifeDanger ? '#ff5555' : '#ffffff',
              textDecoration: tomb ? 'line-through' : 'none',
            }}
          >
            <span aria-hidden style={{ color: tomb ? '#555' : '#ff6b6b', fontSize: sz.heart }}>❤</span>
            <LifeOnceKnown playerId={opponent.playerId} life={opponent.life} />
          </span>
        )}

        {/* Hand count */}
        {!tomb && (
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 3,
              flexShrink: 0,
              // On phones the life number normally provides the right-push; with it hidden in
              // team mode the hand count takes over the auto margin.
              marginLeft: compact && teamMode ? 'auto' : 0,
              fontSize: sz.hand,
              fontWeight: 700,
              fontVariantNumeric: 'tabular-nums',
              color: handLimitSuffix(opponent.maxHandSize) ? '#f0d488' : '#9fb0d0',
            }}
            title={handLimitSuffix(opponent.maxHandSize)
              ? `Hand ${opponent.handSize} · maximum hand size ${opponent.maxHandSize ?? '∞'}`
              : undefined}
          >
            <HandCountIcon color={handLimitSuffix(opponent.maxHandSize) ? '#f0d488' : '#8899bb'} />
            {opponent.handSize}{handLimitSuffix(opponent.maxHandSize)}
          </span>
        )}

        {/* Speed (CR 702.179) — the rail's own compact tachometer */}
        {!tomb && (opponent.speed ?? 0) > 0 && (
          <SpeedGauge speed={opponent.speed ?? 0} compact />
        )}

        {/* Single-holder designations — the monarch (CR 725) and the initiative (CR 726) */}
        {!tomb && <DesignationGlyphs player={opponent} compact={compact} />}

        {/* Poison */}
        {!tomb && opponent.poisonCounters > 0 && (
          <span
            title={`${opponent.poisonCounters}/10 poison counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#71f5a7' }}
          >
            ☠{opponent.poisonCounters}
          </span>
        )}

        {!tomb && (opponent.radCounters ?? 0) > 0 && (
          <span title="Radiation: at this player's precombat main phase, they mill this many cards. Each nonland costs 1 life and removes a rad counter."
            style={{ fontSize: 11, fontWeight: 800, color: '#a3e635' }}>☢{opponent.radCounters}</span>
        )}
        {!tomb && (opponent.ticketCounters ?? 0) > 0 && (
          <span title={`${opponent.ticketCounters} ticket counters`} style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#f6abda' }}>
            <ManaSymbol symbol="TK" size={compact ? 12 : 14} />{opponent.ticketCounters}
          </span>
        )}
        {/* Energy (CR 107.14) */}
        {!tomb && (opponent.energyCounters ?? 0) > 0 && (
          <span
            title={`${opponent.energyCounters} energy counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#fde68a' }}
          >
            ⚡{opponent.energyCounters}
          </span>
        )}

        {/* Experience (CR 122.1 — a counter on a player) */}
        {!tomb && (opponent.experienceCounters ?? 0) > 0 && (
          <span
            title={`${opponent.experienceCounters} experience counters`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#bfdbfe' }}
          >
            XP{opponent.experienceCounters}
          </span>
        )}

        {/* Commander damage (worst pair; full rows in the tooltip) */}
        {!tomb && worstCommanderDamage && worstCommanderDamage.amount > 0 && (
          <span
            title={(opponent.commanderDamage ?? [])
              .map((e) => `${e.commanderName}: ${e.amount}/${e.threshold}`)
              .join('\n')}
            style={{
              fontSize: compact ? 10 : 11,
              fontWeight: 800,
              fontVariantNumeric: 'tabular-nums',
              color:
                worstCommanderDamage.threshold - worstCommanderDamage.amount <= 3
                  ? '#ff5555'
                  : worstCommanderDamage.threshold - worstCommanderDamage.amount <= 7
                    ? '#ffae7a'
                    : '#b9925f',
            }}
          >
            ⚔{worstCommanderDamage.amount}/{worstCommanderDamage.threshold}
          </span>
        )}

        {/* Attack assignment count while declaring attackers */}
        {!tomb && declaringAttackers && assignedCount > 0 && (
          <span
            title={`${assignedCount} attacker${assignedCount === 1 ? '' : 's'} assigned to ${opponent.name}`}
            style={{ fontSize: compact ? 10 : 11, fontWeight: 800, color: '#ff8888' }}
          >
            ⚔︎→{assignedCount}
          </span>
        )}

        {/* Deciding spinner / priority dot / (turn ring is the border glow) */}
        {isDeciding ? (
          <span
            aria-hidden
            title={opponentDecisionStatus?.displayText ?? 'Deciding'}
            style={{
              width: 10,
              height: 10,
              borderRadius: '50%',
              border: '2px solid rgba(255, 193, 7, 0.3)',
              borderTopColor: '#ffc107',
              animation: 'railSpin 0.9s linear infinite',
              flexShrink: 0,
            }}
          />
        ) : hasPriority && !isActiveTurn ? (
          <span
            aria-hidden
            title="Holding priority"
            style={{
              width: 6,
              height: 6,
              borderRadius: '50%',
              background: '#ffc107',
              boxShadow: '0 0 5px rgba(255, 193, 7, 0.8)',
              flexShrink: 0,
            }}
          />
        ) : null}

        {/* Crosshair badge — targets the player; the rest of the chip only switches the view */}
        {!spectatorMode && (isPlayerTargetable || isPlayerTargetSelected) && (
          <button
            onClick={handleTargetClick}
            title={isPlayerTargetSelected ? `Unselect ${opponent.name}` : `Target ${opponent.name}`}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: 18,
              height: 18,
              borderRadius: '50%',
              border: `2px solid ${isPlayerTargetSelected ? '#ffff00' : '#ff4444'}`,
              background: isPlayerTargetSelected ? 'rgba(120, 120, 0, 0.5)' : 'rgba(80, 10, 10, 0.7)',
              color: isPlayerTargetSelected ? '#ffff66' : '#ff7777',
              fontSize: 11,
              lineHeight: 1,
              cursor: 'pointer',
              padding: 0,
              boxShadow: isPlayerTargetSelected
                ? '0 0 10px rgba(255, 255, 0, 0.7)'
                : '0 0 8px rgba(255, 68, 68, 0.7)',
              flexShrink: 0,
            }}
          >
            ⊕
          </button>
        )}

        {/* Inline distribute controls (damage split across players) */}
        {!spectatorMode && isDistributeTarget && (
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: 2 }} onClick={(e) => e.stopPropagation()}>
            <button
              onClick={() => decrementDistribute(playerId)}
              disabled={distributeAllocated <= (distributeState?.minPerTarget ?? 0)}
              style={distributeButtonStyle(distributeAllocated > (distributeState?.minPerTarget ?? 0), '#dc2626')}
            >
              -
            </button>
            <span style={{ color: '#fff', fontSize: 11, fontWeight: 800, minWidth: 12, textAlign: 'center' }}>
              {distributeAllocated}
            </span>
            <button
              onClick={() => incrementDistribute(playerId)}
              disabled={distributeRemaining <= 0}
              style={distributeButtonStyle(distributeRemaining > 0, '#16a34a')}
            >
              +
            </button>
          </span>
        )}
        {/* Key badge — the digit that focuses this board (keys 1-9). The one place the shortcut
            is visible without opening help; stands down while the chip is busy being a target
            or a distribute row. Desktop only: phones have no keyboard and a compact chip. */}
        {!compact && !tomb && keyIndex != null && keyIndex <= 9 && !isPlayerTargetable && !isDistributeTarget && (
          <kbd
            aria-hidden
            title={`Press ${keyIndex} to focus this board`}
            style={{
              flexShrink: 0,
              minWidth: 13,
              height: 13,
              padding: '0 3px',
              boxSizing: 'border-box',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              borderRadius: 3,
              border: `1px solid ${isViewed ? seat.base : 'rgba(255, 255, 255, 0.18)'}`,
              background: 'rgba(0, 0, 0, 0.35)',
              color: isViewed ? seat.bright : '#8a90a0',
              fontFamily: 'inherit',
              fontSize: 9,
              fontWeight: 800,
              lineHeight: 1,
            }}
          >
            {keyIndex}
          </kbd>
        )}
      </div>

      {/* Planeswalker flyout — assign attacks to this player's planeswalkers
          without sliding their board in. */}
      {hovered && isDefenderTarget && hasSelectedAttackers && attackablePlaneswalkers.length > 0 && (
        <div
          style={{
            position: 'absolute',
            top: '100%',
            left: '50%',
            transform: 'translateX(-50%)',
            marginTop: 4,
            display: 'flex',
            gap: 6,
            padding: 6,
            borderRadius: 8,
            background: 'rgba(8, 10, 18, 0.95)',
            border: `1px solid ${seat.base}`,
            boxShadow: '0 4px 14px rgba(0, 0, 0, 0.5)',
            zIndex: 130,
          }}
        >
          {attackablePlaneswalkers.map((pw) => (
            <button
              key={pw.id}
              onClick={(e) => {
                e.stopPropagation()
                assignDefender(pw.id)
                setHovered(false)
              }}
              title={`Attack ${pw.name}`}
              style={{
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                gap: 2,
                padding: '4px 6px',
                borderRadius: 6,
                border: '1px solid rgba(255, 120, 120, 0.5)',
                background: 'rgba(60, 12, 12, 0.7)',
                color: '#ffb3b3',
                fontSize: 10,
                fontWeight: 700,
                cursor: 'pointer',
                maxWidth: 110,
              }}
            >
              <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', maxWidth: 100 }}>
                {pw.name}
              </span>
              {pw.counters.LOYALTY != null && <span style={{ color: '#e0c068' }}>◆ {pw.counters.LOYALTY}</span>}
              {pw.counters.DEFENSE != null && (
                <span style={{ color: '#f0a0a0', display: 'flex', alignItems: 'center', gap: 2 }}>
                  <i className="ms ms-defense" /> {pw.counters.DEFENSE}
                </span>
              )}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}

function distributeButtonStyle(enabled: boolean, activeColor: string): React.CSSProperties {
  return {
    width: 16,
    height: 16,
    borderRadius: 3,
    border: 'none',
    backgroundColor: enabled ? activeColor : '#333',
    color: enabled ? 'white' : '#666',
    fontSize: 11,
    fontWeight: 'bold',
    cursor: enabled ? 'pointer' : 'not-allowed',
    display: 'inline-flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 0,
    lineHeight: 1,
  }
}

function chipTitle(opponent: ClientPlayer): string {
  const lines = [
    opponent.name,
    `Life ${opponent.life} · Hand ${opponent.handSize} · Library ${opponent.librarySize} · Graveyard ${opponent.graveyardSize}`,
  ]
  if (handLimitSuffix(opponent.maxHandSize)) {
    lines.push(`Max hand size ${opponent.maxHandSize ?? '∞ (no maximum)'}`)
  }
  if (opponent.poisonCounters > 0) lines.push(`Poison ${opponent.poisonCounters}/10`)
  if ((opponent.radCounters ?? 0) > 0) lines.push(`Rad ${opponent.radCounters}`)
  if ((opponent.ticketCounters ?? 0) > 0) lines.push(`Tickets ${opponent.ticketCounters}`)
  if ((opponent.energyCounters ?? 0) > 0) lines.push(`Energy ${opponent.energyCounters}`)
  if ((opponent.experienceCounters ?? 0) > 0) lines.push(`Experience ${opponent.experienceCounters}`)
  for (const e of opponent.commanderDamage ?? []) {
    lines.push(`⚔ ${e.commanderName}: ${e.amount}/${e.threshold}`)
  }
  if (opponent.hasLost) lines.push('Eliminated')
  return lines.join('\n')
}
