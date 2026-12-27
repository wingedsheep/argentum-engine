import { useState, useMemo, useCallback, useEffect } from 'react'
import { useGameStore, type DraftState } from '@/store/gameStore.ts'
import type { SealedCardInfo, LobbySettings } from '@/types'
import { draftPress } from './draftPress'
import { useHasHover } from '@/hooks/useHasHover'
import { useResponsive } from '@/hooks/useResponsive.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { ManaCost } from '../ui/ManaSymbols'
import { HoverCardPreview } from '../ui/HoverCardPreview'
import { useDfcHoverFlip } from '../ui/useDfcHoverFlip'
import { SetSynergiesButton } from './SetSynergiesOverlay'
import { RarityBadge } from './RarityBadge'
import { MobileCardPreview, MobileDraftTabBar, MobilePoolView, type MobileDraftTab } from './MobileDraftPool'
import { getCardColors, getCmc, type PoolGrouping } from './draftPool'
import { fetchAdvisors, type AdvisorInfo } from '@/api/aiAssist'
import ls from './limitedScreen.module.css'
import { DraftTableControls } from './DraftTableControls'
import { ChatButton } from '@/components/messages/ChatButton'

/**
 * Draft Pick overlay for draft mode.
 * Displays the current pack for picking and tracks picked cards.
 */
export function DraftPickOverlay() {
  const lobbyState = useGameStore((state) => state.lobbyState)
  const draftState = lobbyState?.draftState

  if (!draftState || lobbyState?.state !== 'DRAFTING') return null

  return <DraftPicker draftState={draftState} settings={lobbyState.settings} />
}

function DraftPicker({ draftState, settings }: { draftState: DraftState; settings: LobbySettings }) {
  const responsive = useResponsive()
  const hasHover = useHasHover()
  const makePick = useGameStore((s) => s.makePick)
  const leaveLobby = useGameStore((s) => s.leaveLobby)
  const stopLobby = useGameStore((s) => s.stopLobby)
  const lobbyState = useGameStore((s) => s.lobbyState)
  const playerId = useGameStore((s) => s.playerId)
  const isHost = lobbyState?.isHost ?? false

  // AI "Suggest Pick" state — score badges + recommended-card highlight for the current pack.
  // Hidden entirely (even if scores were already fetched) when the lobby has AI assistance off.
  const storedPickScores = useGameStore((s) => s.pickScores)
  const storedRecommendedPick = useGameStore((s) => s.recommendedPick)
  const pickScores = settings.aiAssistEnabled ? storedPickScores : null
  const recommendedPick = settings.aiAssistEnabled ? storedRecommendedPick : []

  // Build ordered player list in pack-passing order with pack counts
  const playerOrder = useMemo(() => {
    const players = lobbyState?.players ?? []
    if (players.length < 2 || !playerId) return null

    const myIndex = players.findIndex((p) => p.playerId === playerId)
    if (myIndex === -1) return null

    // Order players in passing direction starting from "you"
    // LEFT passes from i to i+1, RIGHT passes from i to i-1
    const n = players.length
    const step = draftState.passDirection === 'LEFT' ? 1 : -1
    const ordered: Array<{ name: string; isYou: boolean; packCount: number }> = []

    for (let i = 0; i < n; i++) {
      const idx = ((myIndex + i * step) % n + n) % n
      const p = players[idx]!
      ordered.push({
        name: p.playerName,
        isYou: p.playerId === playerId,
        packCount: draftState.playerPackCounts[p.playerName] ?? 0,
      })
    }

    return ordered
  }, [lobbyState?.players, playerId, draftState.passDirection, draftState.playerPackCounts])

  const [hoveredCard, setHoveredCard] = useState<SealedCardInfo | null>(null)
  const [hoverPos, setHoverPos] = useState<{ x: number; y: number } | null>(null)
  const [selected, setSelected] = useState<number[]>([])
  const table = draftState.draftTable
  const revision = table?.revision
  // Another seat is answering a draft ability; the server takes no picks until it has.
  const waitingFor = table?.waitingFor ?? null
  // A returned Librarian can share its name with another card in the pack.
  const selectedCards = selected.flatMap(index => draftState.currentPack[index]?.name ?? [])
  // Phone layout only: the pack and the pool share the screen behind a bottom tab bar (desktop
  // always shows the pool sidebar). The pack selection survives switching tabs.
  const [mobileTab, setMobileTab] = useState<MobileDraftTab>('pack')
  const [poolGrouping, setPoolGrouping] = useState<PoolGrouping>('color')
  const [previewCard, setPreviewCard] = useState<SealedCardInfo | null>(null)

  // How many cards to pick this round
  const picksRequired = draftState.picksPerRound

  const dfc = useDfcHoverFlip(hoveredCard)
  const resetDfcFlip = dfc.resetFlip

  const handleHover = useCallback((card: SealedCardInfo | null, e?: React.MouseEvent) => {
    setHoveredCard((prev) => {
      if (prev?.name !== card?.name) resetDfcFlip()
      return card
    })
    if (card && e) {
      setHoverPos({ x: e.clientX, y: e.clientY })
    } else {
      setHoverPos(null)
    }
  }, [resetDfcFlip])

  useEffect(() => {
    setSelected([])
    setPreviewCard(null)
    setHoveredCard(null)
  }, [revision, draftState.packNumber, draftState.pickNumber])

  const choosing = !!table?.actions.length && draftState.currentPack.length === 0
  useEffect(() => {
    if (choosing) setMobileTab('pack')
  }, [choosing, revision])

  const handleCardClick = useCallback((index: number) => {
    setSelected(prev => prev.includes(index)
      ? prev.filter(i => i !== index)
      : prev.length < picksRequired ? [...prev, index] : prev)
  }, [picksRequired])

  const canConfirm = !waitingFor && draftState.timeRemaining !== 0 && selectedCards.length === picksRequired
  const handleConfirmPick = () => {
    if (!canConfirm) return
    makePick(selectedCards, undefined, revision)
    setSelected([])
  }

  // The server picks as soon as it sends zero. Submitting again here can
  // accidentally select matching cards from the next pack.
  useEffect(() => {
    if (draftState.timeRemaining === 0) setPreviewCard(null)
  }, [draftState.timeRemaining])

  const timerWarning = draftState.timeRemaining !== null && draftState.timeRemaining <= 10

  // Group picked cards by color for sidebar, with counts for duplicates
  const pickedByColor = useMemo(() => {
    const groups: Record<string, Array<{ card: SealedCardInfo; count: number }>> = {
      W: [], U: [], B: [], R: [], G: [], M: [], C: [],
    }
    // Count occurrences of each card by name within each color
    const colorCounts: Record<string, Map<string, { card: SealedCardInfo; count: number }>> = {
      W: new Map(), U: new Map(), B: new Map(), R: new Map(), G: new Map(), M: new Map(), C: new Map(),
    }
    for (const card of draftState.pickedCards) {
      const colors = getCardColors(card)
      let colorKey: string
      if (colors.size === 0) {
        colorKey = 'C'
      } else if (colors.size > 1) {
        colorKey = 'M'
      } else {
        colorKey = [...colors][0]!
      }
      const existing = colorCounts[colorKey]!.get(card.name)
      if (existing) {
        existing.count++
      } else {
        colorCounts[colorKey]!.set(card.name, { card, count: 1 })
      }
    }
    // Convert maps to arrays and sort by CMC, then by name
    for (const color of Object.keys(groups)) {
      groups[color] = Array.from(colorCounts[color]!.values()).sort((a, b) => {
        const cmcDiff = getCmc(a.card) - getCmc(b.card)
        if (cmcDiff !== 0) return cmcDiff
        return a.card.name.localeCompare(b.card.name)
      })
    }
    return groups
  }, [draftState.pickedCards])

  // Analytics for picked cards
  const pickedAnalytics = useMemo(() => {
    let creatures = 0
    let spells = 0
    const curve: Record<number, number> = {}

    for (const card of draftState.pickedCards) {
      const isCreature = card.typeLine.toLowerCase().includes('creature')
      if (isCreature) {
        creatures++
      } else {
        spells++
      }
      const cmc = Math.min(getCmc(card), 7)
      curve[cmc] = (curve[cmc] || 0) + 1
    }

    const creatureTypes = getCreatureSubtypes(draftState.pickedCards)

    return { creatures, spells, curve, creatureTypes }
  }, [draftState.pickedCards])

  // Group current pack by rarity for display
  const packByRarity = useMemo(() => {
    const groups: Record<string, SealedCardInfo[]> = {
      MYTHIC: [], RARE: [], UNCOMMON: [], COMMON: [],
    }
    for (const card of draftState.currentPack) {
      const rarity = card.rarity.toUpperCase()
      const rarityKey = ['MYTHIC', 'RARE', 'UNCOMMON'].includes(rarity) ? rarity : 'COMMON'
      groups[rarityKey]!.push(card)
    }
    return groups
  }, [draftState.currentPack])

  const totalPicked = draftState.pickedCards.length
  const totalPacks = settings.boosterCount
  // Booster sizes vary by set era/strategy; picksPerPack is derived from the received packs.
  const totalPicks = draftState.picksPerPack != null ? totalPacks * draftState.picksPerPack : null
  const packCardWidth = fitPackCardWidth(
    draftState.currentPack.length,
    responsive.viewportWidth,
    responsive.viewportHeight,
    responsive.isMobile,
    draftState.queuedPacks > 0,
  )

  return (
    <div className={ls.screen}>
      {/* Header */}
      {responsive.isMobile ? (
        <MobileDraftHeader
          draftState={draftState}
          settings={settings}
          totalPacks={totalPacks}
          isHost={isHost}
          onStop={stopLobby}
          onLeave={leaveLobby}
          timerWarning={timerWarning}
        />
      ) : (
        <div className={ls.header}>
          <div className={ls.headerGroup}>
            <h2 className={ls.title}>
              Draft - {settings.setNames.join(' + ')}
            </h2>
            <PackPickIndicator
              packNumber={draftState.packNumber}
              pickNumber={draftState.pickNumber}
              totalPacks={totalPacks}
              picksPerPack={draftState.picksPerPack}
            />
            <SetSynergiesButton setCodes={settings.setCodes} cardPool={draftState.pickedCards} />
            {settings.aiAssistEnabled && draftState.currentPack.length > 0 && (
              <SuggestPickControl />
            )}
          </div>

          <div className={ls.headerGroup}>
            {/* Pack flow indicator — dropped on narrower laptops, where it would wrap the bar */}
            {responsive.viewportWidth >= 1360 && (
              <PassDirectionIndicator playerOrder={playerOrder} passDirection={draftState.passDirection} />
            )}

            {/* The player may be choosing a color or trade with no booster in hand. */}
            {draftState.currentPack.length > 0 || draftState.draftTable?.actions.length ? (
              <Timer seconds={draftState.timeRemaining} warning={timerWarning} />
            ) : (
              <span className={ls.pill} data-tone="warn">Waiting...</span>
            )}

            {/* Picked count */}
            <span className={ls.pill} title="Cards picked">
              {totalPicks != null ? `${totalPicked} / ${totalPicks}` : totalPicked}
            </span>

            {/* Leave/Stop button */}
            {isHost ? (
              <button type="button" onClick={stopLobby} className={ls.leave}>
                Stop Draft
              </button>
            ) : (
              <button type="button" onClick={leaveLobby} className={ls.leave}>
                Leave
              </button>
            )}
            <ChatButton className={`${ls.button} ${ls.iconButton}`} />
          </div>
        </div>
      )}

      {/* Main content */}
      <div style={{ flex: 1, display: 'flex', overflow: 'hidden' }}>
        {/* Phone Pool tab */}
        {responsive.isMobile && mobileTab === 'pool' && (
          <div style={{ flex: 1, overflowY: 'auto', overflowX: 'hidden' }}>
            <MobilePoolView
              cards={draftState.pickedCards}
              picksPerRound={picksRequired}
              grouping={poolGrouping}
              onGroupingChange={setPoolGrouping}
              onPreview={setPreviewCard}
            />
          </div>
        )}

        {/* Pack cards area */}
        {(!responsive.isMobile || mobileTab === 'pack') && (
          <div
            style={{
              flex: 1,
              display: 'flex',
              flexDirection: 'column',
              overflow: 'hidden',
            }}
          >
            {table && (
              <DraftTableControls
                table={table}
                hasPack={draftState.currentPack.length > 0}
                onChoose={index => makePick([], index, table.revision)}
              />
            )}
            {waitingFor && draftState.currentPack.length > 0 && (
              <div className={ls.banner} role="status">
                Waiting for {waitingFor} to resolve a draft ability
              </div>
            )}
            {/* Queued packs indicator — on phones the Pack tab's badge carries this instead */}
            {!responsive.isMobile && draftState.queuedPacks > 0 && draftState.currentPack.length > 0 && (
              <div className={ls.banner}>
                {draftState.queuedPacks} more {draftState.queuedPacks === 1 ? 'pack' : 'packs'} queued
              </div>
            )}

            {/* Pack cards grid */}
            <div
              style={{
                flex: 1,
                overflow: 'auto',
                padding: responsive.isMobile ? 12 : 24,
                display: 'flex',
                justifyContent: 'center',
                alignItems: draftState.currentPack.length > 0 ? 'flex-start' : 'center',
              }}
            >
              {draftState.currentPack.length > 0 ? (
                <div
                  style={{
                    display: 'flex',
                    flexWrap: 'wrap',
                    gap: responsive.isMobile ? 8 : 12,
                    justifyContent: 'center',
                    alignItems: 'flex-start',
                    maxWidth: Math.max(1200, packCardWidth * 8 + 12 * 7),
                  }}
                >
                  {(['MYTHIC', 'RARE', 'UNCOMMON', 'COMMON'] as const).flatMap((rarity) => {
                    const cards = packByRarity[rarity]
                    if (!cards || cards.length === 0) return []
                    return cards.map((card) => (
                      <PackCard
                        key={`${revision}-${draftState.packNumber}-${draftState.pickNumber}-${draftState.currentPack.indexOf(card)}`}
                        card={card}
                        rarity={rarity}
                        isSelected={selected.includes(draftState.currentPack.indexOf(card))}
                        onPreview={setPreviewCard}
                        showInspect={responsive.isMobile || !hasHover}
                        onClick={() => handleCardClick(draftState.currentPack.indexOf(card))}
                        onHover={handleHover}
                        responsive={responsive}
                        score={pickScores?.[card.name]?.score ?? null}
                        reason={pickScores?.[card.name]?.reason}
                        isRecommended={recommendedPick.includes(card.name)}
                        cardWidth={packCardWidth}
                      />
                    ))
                  })}
                </div>
              ) : table?.actions.length ? null : (
                <div className={`${ls.panel} ${ls.waiting}`}>
                  <div className={ls.spinner} aria-hidden />
                  <p className={ls.waitingTitle}>{waitingFor ? `Waiting for ${waitingFor}` : 'Waiting for next pack...'}</p>
                  <p className={ls.waitingText}>{waitingFor ? 'Resolving a draft ability' : 'Other players are still making their picks'}</p>
                </div>
              )}
            </div>

            {/* Confirm pick button - only show when there's a pack */}
            {draftState.currentPack.length > 0 && (
              <div className={ls.footer}>
                <button
                  type="button"
                  onClick={handleConfirmPick}
                  disabled={!canConfirm}
                  className={`${ls.primary} ${ls.large}`}
                  style={{ minWidth: responsive.isMobile ? undefined : 280 }}
                >
                  {waitingFor
                    ? `Waiting for ${waitingFor}`
                    : selectedCards.length === picksRequired
                    ? `Pick ${selectedCards.join(' & ')}`
                    : picksRequired > 1
                      ? `Select ${picksRequired} cards (${selectedCards.length}/${picksRequired})`
                      : 'Select a card'}
                </button>
              </div>
            )}
          </div>
        )}

        {/* Picked cards sidebar - desktop only; phones use the Pool tab */}
        {!responsive.isMobile && (
          <PickedCardsSidebar
            pickedByColor={pickedByColor}
            analytics={pickedAnalytics}
            totalPicked={totalPicked}
            onPreview={hasHover ? undefined : setPreviewCard}
            onHover={handleHover}
            responsive={responsive}
          />
        )}
      </div>

      {responsive.isMobile && (
        <MobileDraftTabBar
          tab={mobileTab}
          onChange={setMobileTab}
          packsWaiting={(draftState.currentPack.length > 0 ? 1 : 0) + draftState.queuedPacks}
          pickedLabel={totalPicks != null ? `${totalPicked} / ${totalPicks}` : String(totalPicked)}
        />
      )}

      {previewCard && (
        <MobileCardPreview
          card={previewCard}
          onClose={() => setPreviewCard(null)}
          timer={draftState.timeRemaining !== null && <Timer seconds={draftState.timeRemaining} warning={timerWarning} />}
        />
      )}

      {/* Card preview on hover */}
      {hoveredCard && hasHover && !responsive.isMobile && !previewCard && (
        <HoverCardPreview
          name={dfc.displayName ?? hoveredCard.name}
          imageUri={dfc.displayImageUri ?? hoveredCard.imageUri}
          pos={hoverPos}
          rulings={hoveredCard.rulings}
          hint={dfc.hint}
          imageRotateDeg={dfc.imageRotateDeg(hoveredCard)}
        />
      )}
    </div>
  )
}

/**
 * The largest pack-card width at which the whole pack fits the space between the bars without
 * scrolling — so a 14-card pack fills a large monitor and still shows in full on a 720px laptop.
 * Bounded so cards stay readable on a short screen (it scrolls instead) and don't balloon on a
 * huge one. Phones keep their fixed two-column size.
 */
function fitPackCardWidth(count: number, vw: number, vh: number, isMobile: boolean, hasBanner: boolean): number {
  if (isMobile) return 120
  const gap = 12
  const areaW = vw - 280 - 48 // the picked-cards rail and the grid's padding
  const areaH = vh - 60 - 80 - 48 - (hasBanner ? 34 : 0) // header, confirm bar, padding
  const n = Math.max(1, count)
  const MIN = 110
  const MAX = 230
  for (let w = MAX; w > MIN; w -= 2) {
    const cols = Math.max(1, Math.floor((areaW + gap) / (w + gap)))
    const rows = Math.ceil(n / cols)
    // The selected card scales up 5%; leave it room.
    if (rows * (Math.round(w * 1.4) + gap) <= areaH) return w
  }
  return MIN
}

/**
 * Phone header: two rows that fit a 320–640px screen, so every control is on screen. The
 * pass-order strip is left out (it alone is wider than a phone), and the queued-pack banner and
 * picked count move to the bottom tab bar.
 */
function MobileDraftHeader({
  draftState,
  settings,
  totalPacks,
  isHost,
  onStop,
  onLeave,
  timerWarning,
}: {
  draftState: DraftState
  settings: LobbySettings
  totalPacks: number
  isHost: boolean
  onStop: () => void
  onLeave: () => void
  timerWarning: boolean
}) {
  return (
    <div className={ls.header} style={{ flexDirection: 'column', alignItems: 'stretch', flexWrap: 'nowrap', gap: 8 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
        <h2 className={ls.title} style={{ flex: 1 }}>
          Draft - {settings.setNames.join(' + ')}
        </h2>
        <PackPickIndicator
          packNumber={draftState.packNumber}
          pickNumber={draftState.pickNumber}
          totalPacks={totalPacks}
          picksPerPack={draftState.picksPerPack}
          compact
        />
        {draftState.currentPack.length > 0 || draftState.draftTable?.actions.length ? (
          <Timer seconds={draftState.timeRemaining} warning={timerWarning} />
        ) : (
          <span className={ls.pill} data-tone="warn">Waiting...</span>
        )}
        <ChatButton className={`${ls.button} ${ls.iconButton}`} />
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
        <SetSynergiesButton setCodes={settings.setCodes} cardPool={draftState.pickedCards} />
        {settings.aiAssistEnabled && draftState.currentPack.length > 0 && <SuggestPickControl />}
        <button type="button" onClick={isHost ? onStop : onLeave} className={ls.leave} style={{ marginLeft: 'auto' }}>
          {isHost ? 'Stop Draft' : 'Leave'}
        </button>
      </div>
    </div>
  )
}

function PackPickIndicator({ packNumber, pickNumber, totalPacks, picksPerPack, compact = false }: { packNumber: number; pickNumber: number; totalPacks: number; picksPerPack: number | null; compact?: boolean }) {
  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: compact ? 4 : 8,
        padding: compact ? '4px 10px' : '5px 12px',
        backgroundColor: 'rgba(255, 255, 255, 0.08)',
        border: '1px solid rgba(255, 255, 255, 0.1)',
        borderRadius: 999,
        flexShrink: compact ? 0 : undefined,
        whiteSpace: compact ? 'nowrap' : undefined,
      }}
    >
      <span style={{ color: '#9aa3b8', fontSize: 13 }}>Pack</span>
      <span style={{ color: '#f2c97a', fontWeight: 700, fontSize: 15 }}>{packNumber}</span>
      <span style={{ color: '#8f98ac', fontSize: 12 }}>/ {totalPacks}</span>
      <span style={{ color: 'rgba(255,255,255,0.2)' }}>·</span>
      <span style={{ color: '#9aa3b8', fontSize: 13 }}>Pick</span>
      <span style={{ color: '#f2c97a', fontWeight: 700, fontSize: 15 }}>{pickNumber}</span>
      {picksPerPack != null && <span style={{ color: '#8f98ac', fontSize: 12 }}>/ {picksPerPack}</span>}
    </div>
  )
}

function PassDirectionIndicator({
  playerOrder,
  passDirection,
}: {
  playerOrder: Array<{ name: string; isYou: boolean; packCount: number }> | null
  passDirection: 'LEFT' | 'RIGHT'
}) {
  if (!playerOrder) return null

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 0,
        padding: '4px 10px',
        backgroundColor: 'rgba(255, 255, 255, 0.05)',
        borderRadius: 999,
        border: '1px solid rgba(255, 255, 255, 0.1)',
      }}
    >
      {/* Direction — an arrow, not a word: the strip has to fit a 1366px bar beside everything else. */}
      <span
        title={`Packs pass ${passDirection === 'LEFT' ? 'left' : 'right'}`}
        aria-label={`Packs pass ${passDirection === 'LEFT' ? 'left' : 'right'}`}
        style={{
          color: '#8f98ac',
          fontSize: 13,
          fontWeight: 700,
          marginRight: 6,
          whiteSpace: 'nowrap',
        }}
      >
        {passDirection === 'LEFT' ? '\u2190' : '\u2192'}
      </span>

      {/* Player nodes in passing order */}
      {playerOrder.map((player, i) => {
        // 0 packs = idle/waiting, 1 = choosing, 2+ = packs queuing up
        const isIdle = player.packCount === 0
        const hasQueue = player.packCount > 1

        return (
          <div key={player.name} style={{ display: 'flex', alignItems: 'center' }}>
            {/* Arrow between players */}
            {i > 0 && (
              <span style={{ color: '#555', fontSize: 11, padding: '0 2px', flexShrink: 0 }}>
                {'\u203A'}
              </span>
            )}

            {/* Player node */}
            <div
              style={{
                padding: '2px 8px',
                borderRadius: 4,
                backgroundColor: player.isYou
                  ? 'rgba(79, 195, 247, 0.15)'
                  : isIdle
                    ? 'rgba(255, 255, 255, 0.02)'
                    : 'rgba(255, 255, 255, 0.04)',
                border: player.isYou
                  ? '1px solid rgba(79, 195, 247, 0.3)'
                  : '1px solid transparent',
                display: 'flex',
                alignItems: 'center',
                gap: 4,
                opacity: isIdle && !player.isYou ? 0.5 : 1,
              }}
            >
              {/* Pack stack indicator */}
              <PackStackIcon count={player.packCount} />

              <span
                style={{
                  color: player.isYou
                    ? '#4fc3f7'
                    : isIdle
                      ? '#8f98ac'
                      : hasQueue
                        ? '#ff9800'
                        : '#8bc34a',
                  fontSize: 11,
                  fontWeight: player.isYou ? 700 : 600,
                  maxWidth: 80,
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap',
                }}
                title={player.name}
              >
                {/* The seat's "[AI] " tag costs a third of the strip's room; the full name is the tooltip. */}
                {player.isYou ? 'You' : player.name.replace(/^\[AI\]\s*/, '')}
              </span>
            </div>
          </div>
        )
      })}

      {/* Wrap-around arrow back to first player */}
      <span style={{ color: '#555', fontSize: 11, padding: '0 2px', flexShrink: 0 }}>
        {'\u21BB'}
      </span>
    </div>
  )
}

/** Visual indicator showing pack count as stacked card icons. */
function PackStackIcon({ count }: { count: number }) {
  if (count === 0) {
    // Empty — no pack
    return (
      <div
        style={{
          width: 8,
          height: 10,
          borderRadius: 1,
          border: '1px dashed #555',
          flexShrink: 0,
        }}
      />
    )
  }

  // Show stacked cards for count >= 1
  return (
    <div style={{ position: 'relative', width: 8 + Math.min(count - 1, 3) * 2, height: 12, flexShrink: 0 }}>
      {Array.from({ length: Math.min(count, 4) }, (_, i) => (
        <div
          key={i}
          style={{
            position: 'absolute',
            left: i * 2,
            top: i === 0 ? 0 : 1,
            width: 8,
            height: 10,
            borderRadius: 1,
            backgroundColor: count > 1 ? '#ff9800' : '#4caf50',
            border: '1px solid rgba(0,0,0,0.3)',
          }}
        />
      ))}
      {count > 1 && (
        <span
          style={{
            position: 'absolute',
            right: -2,
            top: -4,
            fontSize: 8,
            fontWeight: 700,
            color: '#ff9800',
            lineHeight: 1,
          }}
        >
          {count}
        </span>
      )}
    </div>
  )
}

/** The pick clock. `seconds === null` is an untimed draft, shown as an infinity badge. */
function Timer({ seconds, warning }: { seconds: number | null; warning: boolean }) {
  const [pulse, setPulse] = useState(false)

  useEffect(() => {
    if (warning) {
      const interval = setInterval(() => {
        setPulse((p) => !p)
      }, 500)
      return () => clearInterval(interval)
    }
    setPulse(false)
  }, [warning])

  const formatTime = (s: number) => {
    const mins = Math.floor(s / 60)
    const secs = s % 60
    return mins > 0 ? `${mins}:${secs.toString().padStart(2, '0')}` : `${secs}s`
  }

  return (
    <div
      style={{
        padding: '5px 12px',
        backgroundColor: warning ? (pulse ? '#c0392b' : '#8e2a21') : 'rgba(255, 255, 255, 0.08)',
        border: '1px solid rgba(255, 255, 255, 0.1)',
        borderRadius: 999,
        color: warning ? 'white' : '#dfe3ec',
        fontWeight: 600,
        fontSize: 14,
        fontVariantNumeric: 'tabular-nums',
        minWidth: 56,
        textAlign: 'center',
        transition: 'background-color 0.2s',
      }}
      title={seconds === null ? 'No time limit — take as long as you like' : undefined}
    >
      {seconds === null ? '\u221e' : formatTime(seconds)}
    </div>
  )
}


function PackCard({
  card,
  rarity,
  isSelected,
  onPreview,
  showInspect,
  onClick,
  onHover,
  responsive,
  score = null,
  reason,
  isRecommended = false,
  cardWidth: cardWidthProp,
}: {
  card: SealedCardInfo
  rarity: 'MYTHIC' | 'RARE' | 'UNCOMMON' | 'COMMON'
  isSelected: boolean
  onPreview: (card: SealedCardInfo) => void
  showInspect: boolean
  onClick: () => void
  onHover: (card: SealedCardInfo | null, e?: React.MouseEvent) => void
  responsive: ReturnType<typeof useResponsive>
  /** AI pick score 0–100, or null when no suggestion is active. */
  score?: number | null
  /** Tooltip justification for the score. */
  reason?: string | undefined
  /** True when the AI recommends taking this card this pick. */
  isRecommended?: boolean
  /** Width fitted to the pack area; falls back to the fixed phone / desktop size. */
  cardWidth?: number
}) {
  const [press] = useState(draftPress)
  // This card is keyed by pick and revision. A new pack must not inherit a timer.
  useEffect(() => press.end, [press])
  const cardWidth = cardWidthProp ?? (responsive.isMobile ? 120 : 160)
  const cardHeight = Math.round(cardWidth * 1.4)
  const imageUrl = getCardImageUrl(card.name, card.imageUri, 'normal')

  const rarityColors: Record<string, string> = {
    MYTHIC: '#ff8b00',
    RARE: '#ffd700',
    UNCOMMON: '#c0c0c0',
    COMMON: '#555',
  }

  // Score badge color: green (great) → amber → grey (weak).
  const scoreColor =
    score == null ? '#555' : score >= 70 ? '#4caf50' : score >= 45 ? '#ff9800' : '#777'

  const border = isSelected
    ? '3px solid #f2b45c'
    : isRecommended
      ? '3px solid #ffd700'
      : '3px solid transparent'
  const boxShadow = isSelected
    ? '0 0 22px rgba(242, 180, 92, 0.55)'
    : isRecommended
      ? '0 0 18px rgba(255, 215, 0, 0.55)'
      : '0 4px 12px rgba(0, 0, 0, 0.4)'

  return (
    <div
      onMouseEnter={(e) => onHover(card, e)}
      onMouseMove={(e) => onHover(card, e)}
      onMouseLeave={() => onHover(null)}
      title={score != null && reason ? `AI score ${score}/100 — ${reason}` : undefined}
      style={{
        position: 'relative',
        width: cardWidth,
        height: cardHeight,
        borderRadius: 8,
        overflow: 'hidden',
        cursor: 'pointer',
        border,
        boxShadow,
        transform: isSelected ? 'scale(1.05)' : 'scale(1)',
        transition: 'all 0.15s',
      }}
      onMouseOver={(e) => {
        if (!isSelected) {
          e.currentTarget.style.transform = 'scale(1.03)'
          e.currentTarget.style.boxShadow = '0 8px 24px rgba(0, 0, 0, 0.6)'
        }
      }}
      onMouseOut={(e) => {
        if (!isSelected) {
          e.currentTarget.style.transform = 'scale(1)'
          e.currentTarget.style.boxShadow = boxShadow
        }
      }}
    >
      <img
        src={imageUrl}
        alt={card.name}
        style={{
          width: '100%',
          height: '100%',
          objectFit: 'cover',
        }}
      />
      {/* Rarity indicator strip at bottom */}
      <div
        style={{
          position: 'absolute',
          bottom: 0,
          left: 0,
          right: 0,
          height: 4,
          backgroundColor: rarityColors[rarity],
        }}
      />
      {/* AI score badge (top-left) */}
      {score != null && (
        <div
          style={{
            position: 'absolute',
            top: 8,
            left: 8,
            backgroundColor: scoreColor,
            color: '#fff',
            borderRadius: 6,
            padding: '2px 7px',
            fontSize: 13,
            fontWeight: 700,
            boxShadow: '0 1px 4px rgba(0,0,0,0.5)',
          }}
        >
          {score}
        </div>
      )}
      {/* Best-pick ribbon */}
      {isRecommended && !isSelected && (
        <div
          style={{
            position: 'absolute',
            bottom: 8,
            left: 8,
            backgroundColor: 'rgba(255, 215, 0, 0.92)',
            color: '#000',
            borderRadius: 6,
            padding: '2px 7px',
            fontSize: 11,
            fontWeight: 700,
          }}
        >
          ⭐ Best
        </div>
      )}
      {isSelected && (
        <div
          style={{
            position: 'absolute',
            top: 8,
            right: 8,
            backgroundColor: '#f2b45c',
            borderRadius: '50%',
            width: 24,
            height: 24,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#1d1405',
            fontWeight: 700,
            fontSize: 14,
          }}
        >
          ✓
        </div>
      )}
      <button
        type="button"
        className={ls.pickCard}
        aria-label={card.name}
        aria-pressed={isSelected}
        onPointerDown={(e) => {
          if (!e.isPrimary) { press.cancel(); return }
          if (e.pointerType === 'touch' || e.pointerType === 'pen') {
            press.begin(e.clientX, e.clientY, () => onPreview(card))
          }
        }}
        onPointerMove={(e) => press.move(e.clientX, e.clientY)}
        onPointerUp={press.end}
        onPointerCancel={press.cancel}
        onContextMenu={(e) => { if (showInspect) e.preventDefault() }}
        onClick={(e) => { if (e.detail === 0 || press.allowClick()) onClick() }}
      />
      {showInspect && (
        <button
          type="button"
          className={ls.inspectCard}
          aria-label={`View ${card.name}`}
          onClick={() => onPreview(card)}
        >
          <svg aria-hidden="true" viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" strokeWidth="2">
            <circle cx="10" cy="10" r="7" />
            <path d="M15 15l7 7M6 10h8M10 6v8" />
          </svg>
        </button>
      )}
    </div>
  )
}

/**
 * Header control for AI "Suggest Pick": an optional engine dropdown (shown when more than one
 * engine is registered) plus a button that scores the current pack. Only rendered when the
 * tournament has AI assistance enabled.
 */
function SuggestPickControl() {
  const suggestPick = useGameStore((s) => s.suggestPick)
  const clearPickSuggestion = useGameStore((s) => s.clearPickSuggestion)
  const aiAssistBusy = useGameStore((s) => s.aiAssistBusy)
  const aiAssistError = useGameStore((s) => s.aiAssistError)
  const hasSuggestion = useGameStore((s) => s.pickScores != null)

  // The selected engine lives in the store so it survives this control remounting on every edit.
  const advisorId = useGameStore((s) => s.draftAdvisorId)
  const setAdvisorId = useGameStore((s) => s.setDraftAdvisorId)
  const [advisors, setAdvisors] = useState<readonly AdvisorInfo[]>([])

  useEffect(() => {
    let cancelled = false
    fetchAdvisors()
      .then((r) => {
        if (cancelled) return
        setAdvisors(r.draft)
        // Keep the player's saved choice; only fall back to the default if it's unset or stale.
        const saved = useGameStore.getState().draftAdvisorId
        if (saved == null || !r.draft.some((a) => a.id === saved)) {
          setAdvisorId(r.draft[0]?.id ?? null)
        }
      })
      .catch(() => {
        // Dropdown stays empty; the button still works using the server's default engine.
      })
    return () => {
      cancelled = true
    }
  }, [setAdvisorId])

  const buttonStyle: React.CSSProperties = {
    padding: '6px 14px',
    fontSize: 14,
    backgroundColor: '#7e57c2',
    color: 'white',
    border: 'none',
    borderRadius: 6,
    cursor: aiAssistBusy ? 'wait' : 'pointer',
    fontWeight: 600,
    opacity: aiAssistBusy ? 0.7 : 1,
  }

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
      {advisors.length > 1 && (
        <select
          value={advisorId ?? ''}
          onChange={(e) => setAdvisorId(e.target.value)}
          title="AI engine"
          style={{
            padding: '6px 8px',
            fontSize: 13,
            backgroundColor: 'rgba(0, 0, 0, 0.35)',
            color: '#ddd',
            border: '1px solid rgba(255, 255, 255, 0.16)',
            borderRadius: 8,
          }}
        >
          {advisors.map((a) => (
            <option key={a.id} value={a.id}>
              {a.name}
            </option>
          ))}
        </select>
      )}
      <button
        onClick={() => void suggestPick(advisorId ?? undefined)}
        disabled={aiAssistBusy}
        title="Score every card in this pack and highlight the best pick"
        style={buttonStyle}
      >
        {aiAssistBusy ? 'Thinking…' : hasSuggestion ? 'Re-suggest' : '✨ Suggest Pick'}
      </button>
      {hasSuggestion && !aiAssistBusy && (
        <button
          onClick={clearPickSuggestion}
          title="Hide AI scores"
          style={{
            padding: '6px 10px',
            fontSize: 13,
            backgroundColor: 'rgba(255, 255, 255, 0.08)',
            color: '#ccc',
            border: '1px solid rgba(255, 255, 255, 0.14)',
            borderRadius: 8,
            cursor: 'pointer',
          }}
        >
          Clear
        </button>
      )}
      {aiAssistError && <span style={{ color: '#ff6b6b', fontSize: 12 }}>{aiAssistError}</span>}
    </div>
  )
}

function PickedCardsSidebar({
  pickedByColor,
  analytics,
  totalPicked,
  onPreview,
  onHover,
  responsive,
}: {
  pickedByColor: Record<string, Array<{ card: SealedCardInfo; count: number }>>
  analytics: { creatures: number; spells: number; curve: Record<number, number>; creatureTypes: Array<{ type: string; count: number; legendaryCount: number }> }
  totalPicked: number
  onPreview: ((card: SealedCardInfo) => void) | undefined
  onHover: (card: SealedCardInfo | null, e?: React.MouseEvent) => void
  responsive: ReturnType<typeof useResponsive>
}) {
  const colorOrder = ['W', 'U', 'B', 'R', 'G', 'M', 'C']
  const colorNames: Record<string, string> = {
    W: 'White', U: 'Blue', B: 'Black', R: 'Red', G: 'Green', M: 'Multicolor', C: 'Colorless',
  }
  const colorStyles: Record<string, string> = {
    W: '#f9faf4', U: '#0e68ab', B: '#6a6a6a', R: '#d32f2f', G: '#388e3c', M: '#ffd700', C: '#888',
  }

  const maxCurveCount = Math.max(1, ...Object.values(analytics.curve))

  return (
    <div
      className={ls.rail}
      style={{
        width: responsive.isMobile ? '100%' : 280,
        display: 'flex',
        flexDirection: 'column',
        overflow: 'hidden',
      }}
    >
      {/* Header with stats */}
      <div
        style={{
          padding: '12px 14px',
          borderBottom: '1px solid rgba(255, 255, 255, 0.08)',
        }}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
          <span style={{ color: '#ccc', fontSize: 14, fontWeight: 600 }}>
            Card Pool
          </span>
          <span style={{ color: '#4fc3f7', fontSize: 13, fontWeight: 600 }}>
            {totalPicked} {totalPicked === 1 ? 'card' : 'cards'}
          </span>
        </div>

        {/* Creature/Spell counts */}
        <div style={{ display: 'flex', gap: 16, marginBottom: 8 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <span style={{ color: '#8bc34a', fontSize: 14, fontWeight: 700 }}>{analytics.creatures}</span>
            <span style={{ color: '#666', fontSize: 10 }}>Creatures</span>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <span style={{ color: '#4fc3f7', fontSize: 14, fontWeight: 700 }}>{analytics.spells}</span>
            <span style={{ color: '#666', fontSize: 10 }}>Spells</span>
          </div>
        </div>

        {/* Mana curve */}
        {totalPicked > 0 && (
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 2, height: 32 }}>
            {[0, 1, 2, 3, 4, 5, 6, 7].map((cmc) => {
              const count = analytics.curve[cmc] || 0
              const height = maxCurveCount > 0 ? (count / maxCurveCount) * 24 : 0
              return (
                <div key={cmc} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', flex: 1, minWidth: 0 }}>
                  {count > 0 && (
                    <span style={{ color: '#888', fontSize: 8, marginBottom: 1 }}>{count}</span>
                  )}
                  <div
                    style={{
                      width: '100%',
                      maxWidth: 16,
                      height: Math.max(height, count > 0 ? 2 : 0),
                      backgroundColor: count > 0 ? '#4fc3f7' : 'transparent',
                      borderRadius: '1px 1px 0 0',
                    }}
                  />
                  <span style={{ color: '#555', fontSize: 8, marginTop: 1 }}>
                    {cmc >= 7 ? '7+' : cmc}
                  </span>
                </div>
              )
            })}
          </div>
        )}

        {/* Creature types */}
        {analytics.creatureTypes.length > 0 && (
          <div style={{ marginTop: 8 }}>
            <div style={{ color: '#666', fontSize: 9, marginBottom: 4, textTransform: 'uppercase', letterSpacing: '0.05em' }}>
              Top Creature Types
            </div>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 3 }}>
              {analytics.creatureTypes.slice(0, 6).map(({ type, count, legendaryCount }) => (
                <span
                  key={type}
                  style={{
                    padding: '1px 6px',
                    backgroundColor: 'rgba(255, 255, 255, 0.06)',
                    borderRadius: 3,
                    fontSize: 9,
                    color: '#bbb',
                    border: '1px solid rgba(255, 255, 255, 0.1)',
                    whiteSpace: 'nowrap',
                  }}
                >
                  {type} <span style={{ color: '#8bc34a', fontWeight: 600 }}>{count}</span>
                  {legendaryCount > 0 && <span style={{ color: '#ffd54f', fontWeight: 600, fontSize: 9 }} title={`${legendaryCount} legendary`}>{'\u2605'}{legendaryCount}</span>}
                </span>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Card list by color */}
      <div style={{ flex: 1, overflow: 'auto', padding: '8px 0' }}>
        {totalPicked === 0 ? (
          <div style={{ padding: '24px 14px', textAlign: 'center', color: '#555', fontSize: 12 }}>
            Pick cards to build your pool
          </div>
        ) : (
          colorOrder.map((color) => {
            const entries = pickedByColor[color] ?? []
            if (entries.length === 0) return null
            const totalInColor = entries.reduce((sum, e) => sum + e.count, 0)
            return (
              <div key={color} style={{ marginBottom: 8 }}>
                <div
                  style={{
                    padding: '4px 14px',
                    display: 'flex',
                    alignItems: 'center',
                    gap: 8,
                  }}
                >
                  <div
                    style={{
                      width: 10,
                      height: 10,
                      borderRadius: '50%',
                      backgroundColor: colorStyles[color],
                    }}
                  />
                  <span style={{ color: '#888', fontSize: 10, fontWeight: 600, textTransform: 'uppercase' }}>
                    {colorNames[color]} ({totalInColor})
                  </span>
                </div>
                {entries.map(({ card, count }) => (
                  <PickedCardRow
                    key={card.name}
                    card={card}
                    count={count}
                    onPreview={onPreview}
                    onHover={onHover}
                  />
                ))}
              </div>
            )
          })
        )}
      </div>
    </div>
  )
}

function PickedCardRow({
  card,
  count,
  onPreview,
  onHover,
}: {
  card: SealedCardInfo
  count: number
  onPreview: ((card: SealedCardInfo) => void) | undefined
  onHover: (card: SealedCardInfo | null, e?: React.MouseEvent) => void
}) {
  return (
    <div
      role={onPreview ? 'button' : undefined}
      tabIndex={onPreview ? 0 : undefined}
      onClick={() => onPreview?.(card)}
      onKeyDown={(e) => {
        if (onPreview && (e.key === 'Enter' || e.key === ' ')) {
          e.preventDefault()
          onPreview(card)
        }
      }}
      onMouseEnter={(e) => onHover(card, e)}
      onMouseMove={(e) => onHover(card, e)}
      onMouseLeave={() => onHover(null)}
      style={{
        display: 'flex',
        alignItems: 'center',
        height: onPreview ? 44 : 26,
        padding: '0 14px',
        borderBottom: '1px solid rgba(255, 255, 255, 0.06)',
      }}
      onMouseOver={(e) => {
        e.currentTarget.style.backgroundColor = 'rgba(79, 195, 247, 0.1)'
      }}
      onMouseOut={(e) => {
        e.currentTarget.style.backgroundColor = 'transparent'
      }}
    >
      {count > 1 && (
        <span
          style={{
            color: '#4fc3f7',
            fontSize: 11,
            fontWeight: 600,
            marginRight: 6,
            minWidth: 16,
          }}
        >
          {count}x
        </span>
      )}
      <span style={{ marginRight: 6 }}>
        <RarityBadge rarity={card.rarity} size={11} />
      </span>
      <span
        style={{
          color: '#ddd',
          fontSize: 12,
          flex: 1,
          whiteSpace: 'nowrap',
          overflow: 'hidden',
          textOverflow: 'ellipsis',
        }}
      >
        {card.name}
      </span>
      {card.manaCost && (
        <span style={{ marginLeft: 4, flexShrink: 0 }}>
          <ManaCost cost={card.manaCost} size={11} />
        </span>
      )}
    </div>
  )
}

// Helper functions

function getCreatureSubtypes(cards: readonly SealedCardInfo[]): Array<{ type: string; count: number; legendaryCount: number }> {
  const counts = new Map<string, number>()
  const legendaryCounts = new Map<string, number>()
  for (const card of cards) {
    if (!card.typeLine.toLowerCase().includes('creature')) continue
    const dashIndex = card.typeLine.indexOf('\u2014')
    const hyphenIndex = card.typeLine.indexOf(' - ')
    const splitIndex = dashIndex !== -1 ? dashIndex : hyphenIndex
    if (splitIndex === -1) continue
    const isLegendary = card.typeLine.toLowerCase().includes('legendary')
    const subtypePart = card.typeLine.slice(splitIndex + (dashIndex !== -1 ? 1 : 3)).trim()
    for (const subtype of subtypePart.split(/\s+/)) {
      const trimmed = subtype.trim()
      if (trimmed) {
        counts.set(trimmed, (counts.get(trimmed) || 0) + 1)
        if (isLegendary) {
          legendaryCounts.set(trimmed, (legendaryCounts.get(trimmed) || 0) + 1)
        }
      }
    }
  }
  return Array.from(counts.entries())
    .map(([type, count]) => ({ type, count, legendaryCount: legendaryCounts.get(type) ?? 0 }))
    .sort((a, b) => b.count - a.count)
}
