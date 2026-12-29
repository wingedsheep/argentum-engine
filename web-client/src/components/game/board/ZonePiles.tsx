import React, { lazy, Suspense, useState, useEffect, useLayoutEffect, useRef } from 'react'
import { createPortal } from 'react-dom'
import { useGameStore } from '@/store/gameStore.ts'
import { useZoneCards, useStackCards, useZone, useCard, selectGameState, librarySlots, useOutsidePlayableKey, splitOutsidePlayable } from '@/store/selectors.ts'
import { graveyard, exile, library, sideboard, CounterType, CounterTypeDisplayNames } from '@/types'
import type { ClientCard, ClientDeckCard, ClientPlayer } from '@/types'
import { CARD_BACK_IMAGE_URL } from '@/utils/cardImages.ts'
import { getCardImageUrl, viewableFace } from '@/utils/cardImages.ts'
import { useResponsiveContext, handleImageError, getStashCounters, getTimeCounters, getCounterCount } from './shared'
import { counterManaClass } from '@/assets/icons/keywords'
import { styles, passiveCounterBadgeStyle } from './styles'
import { collectGraveyardTargets, type GraveyardTarget } from './graveyardTargets'
import { GraveyardTargetCallout } from './GraveyardTargetCallout'

// Opened only by clicking a Deck pile, and it brings the deck-view components with it, so it loads
// on demand rather than riding in the game board chunk.
const DeckBrowser = lazy(() => import('./DeckBrowser').then(({ DeckBrowser }) => ({ default: DeckBrowser })))

/** Stable empty array so the `ownDeck` selector doesn't hand Zustand a new reference each render. */
const EMPTY_DECK: readonly ClientDeckCard[] = []

const CARD_RATIO = 1.4
/** Counters that only mark a card in exile for some effect, badged in the exile browser. */
const EXILE_MARKER_COUNTERS = [CounterType.BRAIN, CounterType.HATCHING, CounterType.STUDY, CounterType.HIT, CounterType.REFINE, CounterType.VOYAGE] as const
const LABEL_HEIGHT = 14
// Deck + Graveyard + Exile are always present; extra "Plotted", "Paradigm", and "Suspended"
// piles appear only when the player has those cards in exile (see `pileCount` below).
const BASE_PILE_COUNT = 3
// Reserve room above the opponent's pile column for the absolutely-positioned
// Concede button so the top pile doesn't render under it.
const OPPONENT_TOP_RESERVED = 52
const MIN_PILE_WIDTH = 24
// When not even the smallest piles leave that room (a phone on its side), the column moves down to
// just under the button instead, and its piles may get this small to still fit.
const CONCEDE_BOTTOM = 44
const MIN_PILE_WIDTH_UNDER_CONCEDE = 20

/**
 * Native tooltip for the Deck pile. When the top card is face up, lead with its name — that's
 * the reason the pile looks different, and it doubles as the accessible label for the image.
 */
function deckPileTitle(
  canBrowseDeck: boolean,
  isOwnDeck: boolean,
  topCard: ClientCard | null,
  outsideCount: number,
): string | undefined {
  if (!canBrowseDeck) return topCard ? `Top card: ${topCard.name}` : undefined
  const outside = outsideCount > 0 ? `, ${outsideCount} outside the game` : ''
  const browse = isOwnDeck ? `Your deck list, library${outside} (D)` : 'Library'
  return topCard ? `Top card: ${topCard.name} · ${browse}` : browse
}

/**
 * Deck, graveyard, exile — and, when present, a dedicated Plotted pile — display.
 *
 * `reserveConcedeRoom` keeps the top pile clear of the absolutely-positioned Concede button.
 * Multiplayer overview cells pass false: their strip already clears the button row with its own
 * paddingTop, and reserving it again here pushed the Exile pile past the cell's overflow clip.
 */
export function ZonePile({
  player,
  isOpponent = false,
  reserveConcedeRoom = isOpponent,
}: { player: ClientPlayer; isOpponent?: boolean; reserveConcedeRoom?: boolean }) {
  const graveyardCards = useZoneCards(graveyard(player.playerId))
  const topGraveyardCard = graveyardCards[graveyardCards.length - 1]
  const exileCards = useZoneCards(exile(player.playerId))
  const topExileCard = exileCards[exileCards.length - 1]
  // Plotted cards (CR 718) are a public subset of exile: face-up, castable for free on a
  // later turn. Surface them in their own pile so both players — crucially the opponent —
  // can see at a glance which spells are waiting, instead of digging through the exile pile.
  const plottedCards = exileCards.filter((c) => c.isPlotted)
  const topPlottedCard = plottedCards[plottedCards.length - 1]
  // Active paradigm cards (Secrets of Strixhaven) are another public subset of exile: they stay
  // exiled and recast a free copy of themselves each precombat main. Surface them in their own pile
  // so both players can see the recurring threat without digging through the exile pile.
  const paradigmCards = exileCards.filter((c) => c.isParadigm)
  const topParadigmCard = paradigmCards[paradigmCards.length - 1]
  // Suspended cards (CR 702.62) are another public subset of exile: face-up, counting down at their
  // owner's upkeep toward a free cast. Surface them in their own pile so both players can see the
  // countdown without digging through the exile pile.
  const suspendedCards = exileCards.filter((c) => c.isSuspended)
  const topSuspendedCard = suspendedCards[suspendedCards.length - 1]
  const libraryZone = useZone(library(player.playerId))
  const librarySlotIds = librarySlots(libraryZone)
  // A library card only carries details when the server decided its identity is legitimately
  // known to this viewer: a public "play with the top card revealed" (Future Sight, Goblin Spy),
  // a private "you may look at the top card of your library any time" (Glarb, Lens of Clarity),
  // or a scry/surveil the viewer just performed. Whenever that holds for the *top* card, show it
  // face up on the pile rather than making the player open the browser to read it. Index 0 is the
  // top of the library — the same ordering the Library-order tab renders.
  const topLibraryCard = useCard(librarySlotIds[0] ?? null)
  // The server sends `deck` only for the viewing player, so this is empty on every other seat's
  // pile — which is exactly what suppresses the deck-list tab there.
  const ownDeck = useGameStore((state) => {
    const gameState = selectGameState(state)
    if (!gameState || gameState.viewingPlayerId !== player.playerId) return EMPTY_DECK
    return gameState.deck ?? EMPTY_DECK
  })
  // The cards this player owns outside the game (CR 400.11a) — what Learn and the wishes reach
  // for. The server only sends a sideboard's contents to its owner, so this is empty on every
  // other seat's pile.
  const outsideCards = useZoneCards(sideboard(player.playerId))
  // Sideboard cards the server lets this viewer play right now (Wish). Always empty on an
  // opponent's pile: their sideboard isn't sent, and its cards are never in our legal actions.
  const outsidePlayableKey = useOutsidePlayableKey()
  const outsidePlayable = React.useMemo(() => splitOutsidePlayable(outsidePlayableKey), [outsidePlayableKey])
  const outsidePlayableCount = outsideCards.filter((c) => outsidePlayable.has(c.id)).length
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [browsingGraveyard, setBrowsingGraveyard] = useState(false)
  const [browsingExile, setBrowsingExile] = useState(false)
  const [browsingPlotted, setBrowsingPlotted] = useState(false)
  const [browsingParadigm, setBrowsingParadigm] = useState(false)
  const [browsingSuspended, setBrowsingSuspended] = useState(false)
  const [browsingLibrary, setBrowsingLibrary] = useState(false)
  const stackCards = useStackCards()

  const hasPlotted = plottedCards.length > 0
  const hasParadigm = paradigmCards.length > 0
  const hasSuspended = suspendedCards.length > 0
  const pileCount = BASE_PILE_COUNT + (hasPlotted ? 1 : 0) + (hasParadigm ? 1 : 0) + (hasSuspended ? 1 : 0)

  // Browser titles carry the owner's name — "Opponent's Graveyard" is ambiguous at a
  // multiplayer table.
  const ownerLabel = (zone: string) => (isOpponent ? `${player.name}'s ${zone}` : `Your ${zone}`)

  // Shrink piles to fit the column's actual height. The viewport-derived
  // pileWidth doesn't know about (a) the opponent's Concede button, which
  // overlays the top of grid row 2, or (b) tighter row heights from short
  // viewports. Without this, the third pile (Exile) overflows and is clipped
  // by the opponentArea/playerArea overflow:hidden.
  const containerRef = useRef<HTMLDivElement | null>(null)
  const [fit, setFit] = useState({ pileWidth: responsive.pileWidth, showLabels: true, marginTop: 0 })

  useLayoutEffect(() => {
    const el = containerRef.current
    const parent = el?.parentElement
    if (!parent) return

    const reservedBottom = isOpponent ? 0 : responsive.sectionGap * 2
    const totalGap = responsive.cardGap * (pileCount - 1)

    const compute = (availableHeight: number) => {
      const widthFor = (withLabels: boolean, reservedTop = reserveConcedeRoom ? OPPONENT_TOP_RESERVED : 0) => {
        const labelOverhead = withLabels ? LABEL_HEIGHT * pileCount : 0
        const heightForPiles = Math.max(0, availableHeight - reservedTop - reservedBottom - totalGap - labelOverhead)
        return Math.floor(heightForPiles / pileCount / CARD_RATIO)
      }
      // Labels are the first thing to give: in a short multiplayer cell, a labelled column
      // can't fit even minimum-width piles, and the Exile pile (bottom of the column) gets
      // clipped by the cell's overflow:hidden. Trading the labels for pile height keeps every
      // pile visible — counts, artwork, and tooltips still identify the zones.
      const showLabels = widthFor(true) >= MIN_PILE_WIDTH
      const crowded = reserveConcedeRoom && widthFor(showLabels) < MIN_PILE_WIDTH
      const marginTop = crowded ? Math.max(0, CONCEDE_BOTTOM - Math.round(parent.getBoundingClientRect().top)) : 0
      const minWidth = marginTop > 0 ? MIN_PILE_WIDTH_UNDER_CONCEDE : MIN_PILE_WIDTH
      const widthFromHeight = crowded ? widthFor(showLabels, marginTop) : widthFor(showLabels)
      const next = Math.max(minWidth, Math.min(responsive.pileWidth, widthFromHeight))
      setFit({ pileWidth: next, showLabels, marginTop })
    }

    compute(parent.clientHeight)
    const obs = new ResizeObserver((entries) => {
      const entry = entries[0]
      if (entry) compute(entry.contentRect.height)
    })
    obs.observe(parent)
    return () => obs.disconnect()
  }, [isOpponent, reserveConcedeRoom, pileCount, responsive.pileWidth, responsive.cardGap, responsive.sectionGap])

  const effectivePileWidth = fit.pileWidth
  const showLabels = fit.showLabels
  const effectivePileHeight = Math.round(effectivePileWidth * CARD_RATIO)

  // Graveyard cards that objects on the stack target — pulled out beside the pile by the callout.
  const graveyardTargets = React.useMemo(
    () => collectGraveyardTargets(stackCards, graveyardCards),
    [stackCards, graveyardCards],
  )
  const graveyardPileRef = useRef<HTMLDivElement>(null)

  const pileStyle = {
    width: effectivePileWidth,
    height: effectivePileHeight,
    borderRadius: responsive.isMobile ? 4 : 6,
  }

  // Clamp labels to the column so a wide label ("Graveyard") can't spill past the cell's
  // overflow clip — at the table's rightmost column that clip edge is the viewport edge,
  // and the spill rendered as sheared half-letters.
  // Both seats' columns share one width — the nominal pile width, not the fitted one — so a
  // column whose piles shrank to clear the Concede button still lines up with the other seat's
  // and still has room for its "Graveyard" label instead of ellipsizing it.
  const labelWidth = showLabels ? (responsive.isMobile ? 58 : 72) : 0
  const columnWidth = Math.max(effectivePileWidth + 10, showLabels ? responsive.pileWidth + 10 : 0, labelWidth)
  const zoneLabelStyle: React.CSSProperties = {
    ...styles.zoneLabel,
    fontSize: responsive.isMobile ? 8 : 10,
    letterSpacing: responsive.isMobile ? 0.6 : 1,
    maxWidth: columnWidth,
    whiteSpace: 'nowrap',
    overflow: 'hidden',
    textOverflow: 'ellipsis',
  }

  // Position piles at the far end of each player's battlefield row (opponent:
  // top of row 2, below the Concede button; player: bottom of row 4, above
  // row 5's hand reservation and the Pass button). This keeps them clear of
  // the center HUD in row 3 — previously a margin offset pulled them toward
  // the center "to clear the buttons", but that intruded into row 3 and the
  // HUD visibly overlapped the deck/graveyard/exile.
  const verticalOffset = isOpponent
    ? { alignSelf: 'flex-start' as const, marginTop: fit.marginTop }
    : { alignSelf: 'flex-end' as const, marginBottom: responsive.sectionGap * 2 }

  // The deck list is worth opening even on an empty library (you can still read what you played).
  // A sideboard is only ever sent to its owner, so one also marks this pile as the viewer's — and
  // keeps it openable when a Wish has a card to offer from it even with no library or deck list.
  const isOwnDeck = ownDeck.length > 0 || outsideCards.length > 0
  const canBrowseDeck = player.librarySize > 0 || isOwnDeck
  const showsTopLibraryCard = player.librarySize > 0 && topLibraryCard !== null

  // `D` opens your own deck — the shortcut lives here rather than in a global handler because
  // exactly one ZonePile on the table is the viewer's, and `ownDeck` is how we know which.
  useEffect(() => {
    if (!isOwnDeck) return
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key !== 'd' && e.key !== 'D') return
      if (e.metaKey || e.ctrlKey || e.altKey) return
      const active = document.activeElement
      if (active instanceof HTMLInputElement || active instanceof HTMLTextAreaElement) return
      if (active instanceof HTMLElement && active.isContentEditable) return
      setBrowsingLibrary((open) => !open)
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [isOwnDeck])

  return (
    <div ref={containerRef} style={{ ...styles.zonePile, gap: responsive.cardGap, minWidth: columnWidth, ...verticalOffset }}>
      {/* Library/Deck */}
      <div style={styles.zoneStack}>
        <div
          data-zone={isOpponent ? 'opponent-library' : 'player-library'}
          data-zone-owner={player.playerId}
          title={outsidePlayableCount > 0
            ? `You may play cards from outside the game — open to choose (D)`
            : deckPileTitle(canBrowseDeck, isOwnDeck, showsTopLibraryCard ? topLibraryCard : null, outsideCards.length)}
          style={{
            ...styles.deckPile,
            ...pileStyle,
            cursor: canBrowseDeck ? 'pointer' : 'default',
            ...(showsTopLibraryCard ? styles.deckPileTopRevealed : null),
            ...(outsidePlayableCount > 0 ? styles.deckPileOutsidePlayable : null),
          }}
          onClick={() => { if (canBrowseDeck) setBrowsingLibrary(true) }}
          onMouseEnter={(e) => { if (showsTopLibraryCard) hoverCard(topLibraryCard.id, { x: e.clientX, y: e.clientY }) }}
          onMouseLeave={() => hoverCard(null)}
        >
          {player.librarySize > 0 ? (
            showsTopLibraryCard ? (
              <img
                src={getCardImageUrl(topLibraryCard.name, topLibraryCard.imageUri, 'normal')}
                alt={topLibraryCard.name}
                style={styles.pileImage}
                onError={(e) => handleImageError(e, topLibraryCard.name, 'normal')}
              />
            ) : (
              <img
                src={CARD_BACK_IMAGE_URL}
                alt="Library"
                style={styles.pileImage}
              />
            )
          ) : (
            <div style={styles.emptyPile} />
          )}
          {/* Badge the face-up top card so it doesn't read as "the whole deck is public" — the
              rest of the library is still a card back's worth of unknown. */}
          {showsTopLibraryCard && <div style={styles.deckTopRevealedBadge}>👁</div>}
          {outsidePlayableCount > 0 && <div style={styles.deckOutsidePlayableBadge}>Play</div>}
          <div style={{ ...styles.pileCount, fontSize: responsive.fontSize.small }}>{player.librarySize}</div>
        </div>
        {showLabels && <span style={zoneLabelStyle}>Deck</span>}
      </div>

      {/* Graveyard */}
      <div style={styles.zoneStack}>
        <div
          ref={graveyardPileRef}
          data-graveyard-id={player.playerId}
          style={{
            ...styles.graveyardPile,
            ...pileStyle,
            cursor: graveyardCards.length > 0 ? 'pointer' : 'default',
            ...(graveyardTargets.length > 0 ? styles.graveyardPileTargeted : null),
          }}
          onClick={() => { if (graveyardCards.length > 0) setBrowsingGraveyard(true) }}
          onMouseEnter={(e) => { if (topGraveyardCard) hoverCard(topGraveyardCard.id, { x: e.clientX, y: e.clientY }) }}
          onMouseLeave={() => hoverCard(null)}
        >
          {topGraveyardCard ? (
            <img
              src={getCardImageUrl(topGraveyardCard.name, topGraveyardCard.imageUri, 'normal')}
              alt={topGraveyardCard.name}
              style={{ ...styles.pileImage, opacity: 0.8 }}
              onError={(e) => handleImageError(e, topGraveyardCard.name, 'normal')}
            />
          ) : (
            <div style={styles.emptyPile} />
          )}
          {player.graveyardSize > 0 && (
            <div style={{ ...styles.pileCount, fontSize: responsive.fontSize.small }}>{player.graveyardSize}</div>
          )}
        </div>
        {showLabels && <span style={zoneLabelStyle}>Graveyard</span>}
        {graveyardTargets.length > 0 && (
          <GraveyardTargetCallout
            targets={graveyardTargets}
            pileRef={graveyardPileRef}
            onOpen={() => setBrowsingGraveyard(true)}
          />
        )}
      </div>

      {/* Exile */}
      <div style={styles.zoneStack}>
        <div
          data-exile-id={player.playerId}
          style={{ ...styles.exilePile, ...pileStyle, cursor: exileCards.length > 0 ? 'pointer' : 'default' }}
          onClick={() => { if (exileCards.length > 0) setBrowsingExile(true) }}
          onMouseEnter={(e) => { if (topExileCard) hoverCard(topExileCard.id, { x: e.clientX, y: e.clientY }) }}
          onMouseLeave={() => hoverCard(null)}
        >
          {topExileCard ? (
            <img
              src={getCardImageUrl(topExileCard.name, topExileCard.imageUri, 'normal')}
              alt={topExileCard.name}
              style={{ ...styles.pileImage, opacity: 0.7 }}
              onError={(e) => handleImageError(e, topExileCard.name, 'normal')}
            />
          ) : (
            <div style={styles.emptyPile} />
          )}
          {player.exileSize > 0 && (
            <div style={{ ...styles.pileCount, fontSize: responsive.fontSize.small }}>{player.exileSize}</div>
          )}
        </div>
        {showLabels && <span style={zoneLabelStyle}>Exile</span>}
      </div>

      {/* Plotted (CR 718) — only present when this player has plotted spells waiting. A
          first-class, always-visible zone (for both players) so the opponent can read the
          threat without opening the exile pile. */}
      {hasPlotted && (
        <div style={styles.zoneStack}>
          <div
            data-plotted-id={player.playerId}
            style={{ ...styles.plottedPile, ...pileStyle, cursor: 'pointer' }}
            onClick={() => setBrowsingPlotted(true)}
            onMouseEnter={(e) => { if (topPlottedCard) hoverCard(topPlottedCard.id, { x: e.clientX, y: e.clientY }) }}
            onMouseLeave={() => hoverCard(null)}
          >
            {topPlottedCard && (
              <img
                src={getCardImageUrl(topPlottedCard.name, topPlottedCard.imageUri, 'normal')}
                alt={topPlottedCard.name}
                style={styles.pileImage}
                onError={(e) => handleImageError(e, topPlottedCard.name, 'normal')}
              />
            )}
            <div style={{ ...styles.pileCount, ...styles.plottedPileCount, fontSize: responsive.fontSize.small }}>
              {plottedCards.length}
            </div>
          </div>
          {showLabels && (
            <span style={{ ...zoneLabelStyle, ...styles.plottedZoneLabel }}>
              ⚐ Plotted
            </span>
          )}
        </div>
      )}

      {/* Paradigm (Secrets of Strixhaven) — only present when this player has active paradigm cards
          in exile. A first-class, always-visible zone (for both players) so the recurring free-cast
          threat can be read without opening the exile pile. */}
      {hasParadigm && (
        <div style={styles.zoneStack}>
          <div
            data-paradigm-id={player.playerId}
            style={{ ...styles.paradigmPile, ...pileStyle, cursor: 'pointer' }}
            onClick={() => setBrowsingParadigm(true)}
            onMouseEnter={(e) => { if (topParadigmCard) hoverCard(topParadigmCard.id, { x: e.clientX, y: e.clientY }) }}
            onMouseLeave={() => hoverCard(null)}
          >
            {topParadigmCard && (
              <img
                src={getCardImageUrl(topParadigmCard.name, topParadigmCard.imageUri, 'normal')}
                alt={topParadigmCard.name}
                style={styles.pileImage}
                onError={(e) => handleImageError(e, topParadigmCard.name, 'normal')}
              />
            )}
            <div style={{ ...styles.pileCount, ...styles.paradigmPileCount, fontSize: responsive.fontSize.small }}>
              {paradigmCards.length}
            </div>
          </div>
          {showLabels && (
            <span style={{ ...zoneLabelStyle, ...styles.paradigmZoneLabel }}>
              ◈ Paradigm
            </span>
          )}
        </div>
      )}

      {/* Suspended (CR 702.62) — only present when this player has actively-suspended cards in
          exile (>=1 time counter). A first-class, always-visible zone (for both players) so the
          countdown toward a free cast can be read without opening the exile pile. */}
      {hasSuspended && (
        <div style={styles.zoneStack}>
          <div
            data-suspended-id={player.playerId}
            style={{ ...styles.suspendedPile, ...pileStyle, cursor: 'pointer' }}
            onClick={() => setBrowsingSuspended(true)}
            onMouseEnter={(e) => { if (topSuspendedCard) hoverCard(topSuspendedCard.id, { x: e.clientX, y: e.clientY }) }}
            onMouseLeave={() => hoverCard(null)}
          >
            {topSuspendedCard && (
              <img
                src={getCardImageUrl(topSuspendedCard.name, topSuspendedCard.imageUri, 'normal')}
                alt={topSuspendedCard.name}
                style={styles.pileImage}
                onError={(e) => handleImageError(e, topSuspendedCard.name, 'normal')}
              />
            )}
            {/* Live time-counter countdown for the top card — same info Impending shows
                continuously on the battlefield, kept visible here without opening the pile. */}
            {topSuspendedCard && getTimeCounters(topSuspendedCard) > 0 && (
              <div style={{
                position: 'absolute',
                top: 2,
                left: 2,
                display: 'flex',
                alignItems: 'center',
                gap: 1,
                backgroundColor: 'rgba(40, 30, 70, 0.95)',
                border: '1px solid rgba(170, 140, 230, 0.7)',
                borderRadius: 4,
                padding: '1px 3px',
                color: '#cbb6f0',
                fontWeight: 700,
                fontSize: 10,
                lineHeight: 1,
                textShadow: '0 0 4px rgba(170, 140, 230, 0.8)',
              }}>
                <i className={`ms ms-${counterManaClass.TIME}`} style={{ fontSize: 9 }} />
                {getTimeCounters(topSuspendedCard)}
              </div>
            )}
            <div style={{ ...styles.pileCount, ...styles.suspendedPileCount, fontSize: responsive.fontSize.small }}>
              {suspendedCards.length}
            </div>
          </div>
          {showLabels && (
            <span style={{ ...zoneLabelStyle, ...styles.suspendedZoneLabel }}>
              ⏳ Suspended
            </span>
          )}
        </div>
      )}

      {/* The browsers are position:fixed full-screen overlays, but an opponent's
          ZonePile sits inside the multiplayer board strip whose translateX transform
          makes `fixed` resolve against the (overflow-hidden, possibly off-screen)
          strip cell instead of the viewport. Portal them to <body> so browsing an
          opponent's graveyard/exile/library works identically in every layout. */}
      {browsingGraveyard && createPortal(
        <GraveyardBrowser
          cards={graveyardCards}
          targets={graveyardTargets}
          ownerLabel={ownerLabel('Graveyard')}
          onClose={() => setBrowsingGraveyard(false)}
        />,
        document.body,
      )}
      {browsingExile && createPortal(
        <ExileBrowser
          cards={exileCards}
          ownerLabel={ownerLabel('Exile')}
          onClose={() => setBrowsingExile(false)}
        />,
        document.body,
      )}
      {browsingPlotted && createPortal(
        <PlottedBrowser
          cards={plottedCards}
          ownerLabel={ownerLabel('Plotted Spells')}
          onClose={() => setBrowsingPlotted(false)}
        />,
        document.body,
      )}
      {browsingParadigm && createPortal(
        <ParadigmBrowser
          cards={paradigmCards}
          ownerLabel={ownerLabel('Paradigm Cards')}
          onClose={() => setBrowsingParadigm(false)}
        />,
        document.body,
      )}
      {browsingSuspended && createPortal(
        <SuspendedBrowser
          cards={suspendedCards}
          ownerLabel={ownerLabel('Suspended Cards')}
          onClose={() => setBrowsingSuspended(false)}
        />,
        document.body,
      )}
      {browsingLibrary && createPortal(
        <Suspense fallback={null}>
          <DeckBrowser
            ownerLabel={isOpponent ? `${player.name}'s` : 'Your'}
            slots={librarySlotIds}
            deck={ownDeck}
            outsideCards={outsideCards}
            outsidePlayable={outsidePlayable}
            onClose={() => setBrowsingLibrary(false)}
          />
        </Suspense>,
        document.body,
      )}
    </div>
  )
}

/**
 * Full-screen overlay for browsing graveyard cards.
 */
function GraveyardBrowser({ cards, targets, ownerLabel, onClose }: {
  cards: readonly ClientCard[]
  targets: readonly GraveyardTarget[]
  ownerLabel: string
  onClose: () => void
}) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [minimized, setMinimized] = useState(false)

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (minimized) {
          setMinimized(false)
        } else {
          onClose()
        }
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, minimized])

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
        ↑ Return to Graveyard
      </button>
    )
  }

  return (
    <div style={styles.graveyardOverlay} onClick={onClose}>
      <div style={styles.graveyardBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.graveyardBrowserHeader}>
          <h2 style={styles.graveyardBrowserTitle}>{ownerLabel} ({cards.length})</h2>
          <button style={styles.graveyardCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={styles.graveyardCardGrid}>
          {cards.map((card) => {
            const sourceNames = targets.find((t) => t.card.id === card.id)?.sourceNames
            return (
              <div key={card.id} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 6, flexShrink: 0 }}>
                <div
                  style={{
                    width: cardWidth,
                    height: cardHeight,
                    borderRadius: 6,
                    overflow: 'hidden',
                    ...(sourceNames ? { animation: 'graveyardTargetPulse 1.4s ease-in-out infinite alternate' } : null),
                  }}
                  onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
                  onMouseLeave={() => hoverCard(null)}
                >
                  <img
                    src={getCardImageUrl(card.name, card.imageUri, 'normal')}
                    alt={card.name}
                    style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                    onError={(e) => handleImageError(e, card.name, 'normal')}
                  />
                </div>
                {sourceNames && (
                  <div style={{ ...styles.graveyardTargetTag, maxWidth: cardWidth }}>
                    Targeted by {sourceNames.join(', ')}
                  </div>
                )}
              </div>
            )
          })}
        </div>
        {/* Action buttons */}
        <div style={{ display: 'flex', gap: 16, marginTop: 16 }}>
          <button
            onClick={() => setMinimized(true)}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#1e40af',
              color: 'white',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            View Battlefield
          </button>
          <button
            onClick={onClose}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

/**
 * Full-screen overlay for browsing exile cards.
 */
function ExileBrowser({ cards, ownerLabel, onClose }: { cards: readonly ClientCard[], ownerLabel: string, onClose: () => void }) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [minimized, setMinimized] = useState(false)

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  // Plotted cards (CR 718) are still part of exile, but they carry future value — float
  // them to the front and badge them so they stand out among morphs, impulse-draws, etc.
  const plottedCount = cards.filter((c) => c.isPlotted).length
  const orderedCards = plottedCount > 0
    ? [...cards].sort((a, b) => Number(b.isPlotted ?? false) - Number(a.isPlotted ?? false))
    : cards

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (minimized) {
          setMinimized(false)
        } else {
          onClose()
        }
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, minimized])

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
          backgroundColor: '#7c3aed',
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
        ↑ Return to Exile
      </button>
    )
  }

  return (
    <div style={styles.exileOverlay} onClick={onClose}>
      <div style={styles.exileBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.exileBrowserHeader}>
          <h2 style={styles.exileBrowserTitle}>
            {ownerLabel} ({cards.length})
            {plottedCount > 0 && (
              <span style={styles.exilePlottedCount}> · {plottedCount} plotted</span>
            )}
          </h2>
          <button style={styles.exileCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={styles.exileCardGrid}>
          {orderedCards.map((card) => (
            <div
              key={card.id}
              style={{
                width: cardWidth,
                height: cardHeight,
                borderRadius: 6,
                overflow: 'hidden',
                flexShrink: 0,
                position: 'relative',
                boxShadow: card.isPlotted ? '0 0 0 2px #f5d76e, 0 0 14px rgba(245, 215, 110, 0.6)' : 'none',
              }}
              onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
              onMouseLeave={() => hoverCard(null)}
            >
              <img
                src={getCardImageUrl(viewableFace(card).name, viewableFace(card).imageUri, 'normal')}
                alt={viewableFace(card).name}
                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                onError={(e) => handleImageError(e, viewableFace(card).name, 'normal')}
              />
              {card.isPlotted && <div style={styles.plottedGridBadge}>Plotted</div>}
              {getStashCounters(card) > 0 && (
                <div style={styles.stashGridBadge}>
                  <i className={`ms ms-${counterManaClass.STASH}`} /> {getStashCounters(card)}
                </div>
              )}
              {/* Exile-marker counters (brain: Rex, Cyber-Hound's ability donors; hatching: the
                  cards Dragon-Kami's Egg can cast; study: the cards Kianne // Imbraham read; hit: Etrata's marks) say which exiled cards count, so the exile browser
                  is where a player checks them. Bottom-left, clear of the plotted and stash badges. */}
              {EXILE_MARKER_COUNTERS.filter((type) => getCounterCount(card, type) > 0).map((type) => (
                <div
                  key={type}
                  title={`${CounterTypeDisplayNames[type]} counter`}
                  style={{ ...passiveCounterBadgeStyle(type), top: 'auto', right: 'auto', bottom: 4, left: 4, padding: '2px 6px', fontSize: 11, pointerEvents: 'none' }}
                >
                  <i className={`ms ms-${counterManaClass[type]}`} /> {getCounterCount(card, type)}
                </div>
              ))}
            </div>
          ))}
        </div>
        {/* Action buttons */}
        <div style={{ display: 'flex', gap: 16, marginTop: 16 }}>
          <button
            onClick={() => setMinimized(true)}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#7c3aed',
              color: 'white',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            View Battlefield
          </button>
          <button
            onClick={onClose}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

/**
 * Full-screen overlay for browsing plotted spells (CR 718) — the public, face-up subset of
 * exile that can be cast for free on a later turn. Used for both the viewer's and the
 * opponent's Plotted pile, so the threat of an incoming free spell is always inspectable.
 */
function PlottedBrowser({
  cards,
  ownerLabel,
  onClose,
}: {
  cards: readonly ClientCard[]
  ownerLabel: string
  onClose: () => void
}) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [minimized, setMinimized] = useState(false)

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (minimized) {
          setMinimized(false)
        } else {
          onClose()
        }
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, minimized])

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
          backgroundColor: '#a07b16',
          color: '#fff8e1',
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
        ↑ Return to Plotted
      </button>
    )
  }

  return (
    <div style={styles.plottedOverlay} onClick={onClose}>
      <div style={styles.plottedBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.exileBrowserHeader}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <h2 style={styles.plottedBrowserTitle}>⚐ {ownerLabel} ({cards.length})</h2>
            <span style={{ color: '#bfa14a', fontSize: 11, letterSpacing: 0.5 }}>
              Castable for free on a later turn (CR 718)
            </span>
          </div>
          <button style={styles.plottedCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={styles.exileCardGrid}>
          {cards.map((card) => (
            <div
              key={card.id}
              style={{
                width: cardWidth,
                height: cardHeight,
                borderRadius: 6,
                overflow: 'hidden',
                flexShrink: 0,
                position: 'relative',
                boxShadow: '0 0 0 2px #f5d76e, 0 0 14px rgba(245, 215, 110, 0.6)',
              }}
              onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
              onMouseLeave={() => hoverCard(null)}
            >
              <img
                src={getCardImageUrl(card.name, card.imageUri, 'normal')}
                alt={card.name}
                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                onError={(e) => handleImageError(e, card.name, 'normal')}
              />
              <div style={styles.plottedGridBadge}>Plotted</div>
            </div>
          ))}
        </div>
        <div style={{ display: 'flex', gap: 16, marginTop: 16 }}>
          <button
            onClick={() => setMinimized(true)}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#a07b16',
              color: '#fff8e1',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            View Battlefield
          </button>
          <button
            onClick={onClose}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

/**
 * Full-screen overlay for browsing active paradigm cards (Secrets of Strixhaven).
 *
 * Paradigm cards stay face-up in exile and recast a free copy of themselves at the start of each of
 * their owner's precombat main phases. They're public knowledge, so both players can open this view.
 */
function ParadigmBrowser({
  cards,
  ownerLabel,
  onClose,
}: {
  cards: readonly ClientCard[]
  ownerLabel: string
  onClose: () => void
}) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [minimized, setMinimized] = useState(false)

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (minimized) {
          setMinimized(false)
        } else {
          onClose()
        }
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, minimized])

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
          backgroundColor: '#15756d',
          color: '#e6fffb',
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
        ↑ Return to Paradigm
      </button>
    )
  }

  return (
    <div style={styles.paradigmOverlay} onClick={onClose}>
      <div style={styles.paradigmBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.exileBrowserHeader}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <h2 style={styles.paradigmBrowserTitle}>◈ {ownerLabel} ({cards.length})</h2>
            <span style={{ color: '#4ec4b8', fontSize: 11, letterSpacing: 0.5 }}>
              Casts a free copy of itself each precombat main phase (Paradigm)
            </span>
          </div>
          <button style={styles.paradigmCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={styles.exileCardGrid}>
          {cards.map((card) => (
            <div
              key={card.id}
              style={{
                width: cardWidth,
                height: cardHeight,
                borderRadius: 6,
                overflow: 'hidden',
                flexShrink: 0,
                position: 'relative',
                boxShadow: '0 0 0 2px #5fded0, 0 0 14px rgba(95, 222, 208, 0.6)',
              }}
              onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
              onMouseLeave={() => hoverCard(null)}
            >
              <img
                src={getCardImageUrl(card.name, card.imageUri, 'normal')}
                alt={card.name}
                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                onError={(e) => handleImageError(e, card.name, 'normal')}
              />
              <div style={styles.paradigmGridBadge}>Paradigm</div>
            </div>
          ))}
        </div>
        <div style={{ display: 'flex', gap: 16, marginTop: 16 }}>
          <button
            onClick={() => setMinimized(true)}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#15756d',
              color: '#e6fffb',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            View Battlefield
          </button>
          <button
            onClick={onClose}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

/**
 * Full-screen overlay for browsing actively-suspended cards (CR 702.62).
 *
 * Suspended cards sit face-up in exile, counting down a time counter at their owner's upkeep
 * until the last is removed and they may be cast for free. They're public knowledge, so both
 * players can open this view.
 */
function SuspendedBrowser({
  cards,
  ownerLabel,
  onClose,
}: {
  cards: readonly ClientCard[]
  ownerLabel: string
  onClose: () => void
}) {
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  const [minimized, setMinimized] = useState(false)

  const cardWidth = responsive.isMobile ? 120 : 160
  const cardHeight = Math.round(cardWidth * 1.4)

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (minimized) {
          setMinimized(false)
        } else {
          onClose()
        }
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose, minimized])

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
          backgroundColor: '#5a4fb3',
          color: '#e9e6ff',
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
        ↑ Return to Suspended
      </button>
    )
  }

  return (
    <div style={styles.suspendedOverlay} onClick={onClose}>
      <div style={styles.suspendedBrowserContent} onClick={(e) => e.stopPropagation()}>
        <div style={styles.exileBrowserHeader}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <h2 style={styles.suspendedBrowserTitle}>⏳ {ownerLabel} ({cards.length})</h2>
            <span style={{ color: '#a89aef', fontSize: 11, letterSpacing: 0.5 }}>
              Removes a time counter each upkeep; cast for free when the last one is gone (Suspend)
            </span>
          </div>
          <button style={styles.suspendedCloseButton} onClick={onClose}>✕</button>
        </div>
        <div style={styles.exileCardGrid}>
          {cards.map((card) => (
            <div
              key={card.id}
              style={{
                width: cardWidth,
                height: cardHeight,
                borderRadius: 6,
                overflow: 'hidden',
                flexShrink: 0,
                position: 'relative',
                boxShadow: '0 0 0 2px #9a8cef, 0 0 14px rgba(154, 140, 239, 0.6)',
              }}
              onMouseEnter={(e) => hoverCard(card.id, { x: e.clientX, y: e.clientY })}
              onMouseLeave={() => hoverCard(null)}
            >
              <img
                src={getCardImageUrl(card.name, card.imageUri, 'normal')}
                alt={card.name}
                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                onError={(e) => handleImageError(e, card.name, 'normal')}
              />
              <div style={styles.suspendedGridBadge}>Suspended</div>
              {/* Same time-counter badge Impending permanents show on the battlefield —
                  icon + remaining count, so the countdown reads identically everywhere. */}
              {getTimeCounters(card) > 0 && (
                <div style={{
                  ...styles.timeCounterBadge,
                  fontSize: responsive.badges.counterTextFontSize,
                  padding: responsive.badges.badgePadding,
                }}>
                  <i className={`ms ms-${counterManaClass.TIME}`} style={{ fontSize: responsive.badges.counterIconFontSize }} />
                  <span style={{ fontWeight: 700 }}>{getTimeCounters(card)}</span>
                </div>
              )}
            </div>
          ))}
        </div>
        <div style={{ display: 'flex', gap: 16, marginTop: 16 }}>
          <button
            onClick={() => setMinimized(true)}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#5a4fb3',
              color: '#e9e6ff',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            View Battlefield
          </button>
          <button
            onClick={onClose}
            style={{
              padding: responsive.isMobile ? '10px 20px' : '12px 28px',
              fontSize: responsive.fontSize.normal,
              backgroundColor: '#333',
              color: '#aaa',
              border: '1px solid #555',
              borderRadius: 8,
              cursor: 'pointer',
            }}
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}
