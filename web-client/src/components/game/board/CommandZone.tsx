import { useRef } from 'react'
import { CARD_BACK_IMAGE_URL } from '@/utils/cardImages.ts'
import { useGameStore } from '@/store/gameStore.ts'
import { useCard, useZoneCards } from '@/store/selectors.ts'
import { command } from '@/types'
import type { ClientCard, ClientPlayer } from '@/types'
import { useResponsiveContext } from './shared'
import { GameCard } from '../card'
import { DungeonPanel } from '../dungeon/DungeonPanel'

/**
 * Command zone widget for Commander-format games.
 *
 * Renders the player's commander(s) face-up alongside the player's main row, mirroring how
 * deck/graveyard/exile sit on the opposite side. Click and drag routing is handled by
 * `GameCard`'s existing flows — the server emits `CastSpell` legal actions with
 * `sourceZone == "COMMAND"` and a post-tax `manaCostString`, so the same hand-cast cost overlay
 * (red/green badge) shows the commander tax automatically. `enableDragToCast` opts the card
 * into hand-style drag-to-play without inheriting hand-only behaviours.
 *
 * A revealed companion (CR 702.139) waits beside it, labelled "Companion": it is outside the game,
 * not in the command zone, but it is public and its owner can pay {3} to put it into hand — the
 * server offers that as a `PutCompanionIntoHand` legal action, which a click on the card takes.
 * It shows in every format, not just Commander. When a commander is there too, the two sit side by
 * side as one pair — stacking them doubled the zone's height, which clipped the commander off the
 * top of your own row and the companion's label off the bottom of an opponent's cell.
 *
 * Renders nothing when the command zone is empty and there is no companion waiting.
 */
export function CommandZone({
  player,
  isOpponent = false,
  compact = false,
}: {
  player: ClientPlayer
  isOpponent?: boolean
  /**
   * A multiplayer board cell (table overview, team rows). The cell's battlefield sizes its cards
   * from the cell, but this zone sat outside that slot and kept the full-board card width — so a
   * commander rendered two or three times the size of everything around it and spilled into the
   * neighbouring cell. Compact matches the zone-pile column on the cell's other side instead.
   */
  compact?: boolean
}) {
  const notes = useRef<HTMLDialogElement>(null)
  const actions = useGameStore((s) => s.legalActions)
  const submitAction = useGameStore((s) => s.submitAction)
  const epoch = useGameStore((s) => s.interactionEpoch)
  const cards = useZoneCards(command(player.playerId))
  const supplements = cards.filter((card) =>
    card.cardTypes.some((type) => type === 'PLANE' || type === 'PHENOMENON' || type === 'SCHEME'))
  const leaders = supplements.length ? cards.filter((card) => !supplements.includes(card)) : cards
  const companion = useCard(player.companionId ?? null)
  const responsive = useResponsiveContext()
  // A dungeon lives in the command zone too (CR 309.2b), so the zone shows whenever either is there.
  const hasDungeon = !!player.dungeon || (player.completedDungeons?.length ?? 0) > 0

  if (cards.length === 0 && !hasDungeon && !companion && !player.draftNotes?.length) return null

  // Conspiracies get a column of their own: a drafter can bring several, and at commander size a
  // stack of them would not fit the row. An opponent's face-down one arrives without an image.
  const isConspiracy = (card: ClientCard) => card.typeLine === 'Conspiracy' || (card.isFaceDown && !card.imageUri)
  const conspiracies = leaders.filter(isConspiracy)
  const others = leaders.filter((card) => !isConspiracy(card))

  // Render at battlefield-card size — bigger than the deck/graveyard pile column on the right
  // so the commander reads as a real, interactive card rather than a shrunken pile thumbnail.
  // (`smallCardWidth` is *smaller* than `pileWidth` on desktop, despite the name; battlefield
  // is the correct "regular card" reference size.)
  const cardWidth = compact ? responsive.pileWidth : responsive.battlefieldCardWidth

  const narrow = responsive.isMobile || cardWidth < 72
  const labelStyle = {
    color: '#d4af37',
    fontSize: narrow ? 7 : compact ? 8 : 10,
    textTransform: 'uppercase' as const,
    // On a small card the label is wider than the card at full tracking, pushing the pair apart.
    letterSpacing: narrow ? 0.3 : 1,
    fontWeight: 600,
  }

  const buttonStyle = {
    background: 'rgba(212, 175, 55, 0.12)',
    border: '1px solid rgba(212, 175, 55, 0.6)',
    borderRadius: 4,
    cursor: 'pointer',
    maxWidth: '100%',
    padding: narrow ? '2px 3px' : '3px 6px',
  }

  // Mirror ZonePile's vertical alignment so the command zone hugs the same edge of the row.
  const verticalOffset = isOpponent
    ? { alignSelf: 'flex-start' as const }
    : { alignSelf: 'flex-end' as const, marginBottom: responsive.sectionGap * 2 }

  const columnStyle = { display: 'flex', flexDirection: 'column' as const, alignItems: 'center', gap: compact ? 3 : 6 }

  return (
    <div
      data-zone={isOpponent ? 'opponent-command' : 'player-command'}
      style={{
        display: 'flex',
        flexDirection: 'row',
        // A row shortened by a fuller board opposite clips what overflows it, so your own zone hangs
        // from the bottom and its conspiracies scroll in what is left.
        alignItems: isOpponent ? 'flex-start' : 'flex-end',
        maxHeight: isOpponent ? '100%' : `calc(100% - ${responsive.sectionGap * 2}px)`,
        gap: compact ? 4 : 8,
        padding: compact ? '0 4px' : '0 8px',
        minWidth: cardWidth + (compact ? 8 : 16),
        ...verticalOffset,
      }}
    >
      {!!player.draftNotes?.length && (
        <div style={columnStyle}>
          <button type="button" onClick={() => notes.current?.showModal()} style={{ ...labelStyle, ...buttonStyle, maxWidth: cardWidth }}>
            Draft notes
          </button>
          <dialog ref={notes} style={{
            background: '#161d28', color: '#eef2f8', border: '1px solid #485468', borderRadius: 12,
            maxWidth: 'min(400px, 85vw)', padding: 20, margin: 'auto',
          }}>
            <strong>{player.name} · Draft notes</strong>
            {player.draftNotes.map((note, i) => <p key={i} style={{ marginBlock: 12 }}>{note}</p>)}
            <form method="dialog"><button type="submit">Close</button></form>
          </dialog>
        </div>
      )}
      {supplements.length > 0 && (
        <div style={{ ...columnStyle, maxHeight: '30vh', overflowY: 'auto' }} data-zone="variant-deck">
          {supplements.map((card) => (
            <div key={card.id} style={columnStyle}>
              <GameCard card={card} inCommandZone interactive={!isOpponent} overrideWidth={cardWidth} isOpponentCard={isOpponent} />
              <span style={labelStyle}>{card.typeLine.split(' — ')[0]}</span>
            </div>
          ))}
        </div>
      )}
      {(others.length > 0 || hasDungeon) && (
        <div style={columnStyle}>
          {others.map((card) => (
            <GameCard
              key={card.id}
              card={card}
              interactive={!isOpponent}
              overrideWidth={cardWidth}
              isOpponentCard={isOpponent}
              enableDragToCast={!isOpponent}
            />
          ))}
          <DungeonPanel player={player} compact={compact || responsive.isMobile} />
          <span style={labelStyle}>Command</span>
        </div>
      )}
      {conspiracies.length > 0 && (
        <div style={{ ...columnStyle, maxHeight: '100%' }}>
          {/* The padding leaves the cards' glow room inside the scroller, which clips it. */}
          <div style={{ ...columnStyle, maxHeight: responsive.pileWidth * 3.2, minHeight: 0, overflowY: 'auto', padding: compact ? 4 : 8 }}>
            {conspiracies.map((card) => {
              const reveal = !isOpponent && card.isFaceDown && actions.find(
                ({ action }) => action.type === 'TurnFaceUp' && action.sourceId === card.id
              )
              const choice = card.chosenCardName ?? (card.chosenNumber != null ? `Number ${card.chosenNumber}` : null)
              return (
                <div key={card.id} style={{ width: responsive.pileWidth, flexShrink: 0, textAlign: 'center' }}>
                  {card.isFaceDown && !card.imageUri ? (
                    <img src={CARD_BACK_IMAGE_URL} alt="Face-down conspiracy" width={responsive.pileWidth} />
                  ) : (
                    <GameCard
                      card={card}
                      interactive={!isOpponent}
                      overrideWidth={responsive.pileWidth}
                      isOpponentCard={isOpponent}
                    />
                  )}
                  {card.isFaceDown && <div style={{ ...labelStyle, whiteSpace: 'nowrap', letterSpacing: 0.3 }}>Face down</div>}
                  {choice && <div style={{ ...labelStyle, textTransform: 'none' }}>{choice}</div>}
                  {reveal && (
                    <button style={{ ...labelStyle, ...buttonStyle, fontSize: narrow ? 9 : 11, letterSpacing: 0, textTransform: 'none' }} onClick={() => submitAction(reveal.action, epoch)}>
                      Reveal {card.name}
                    </button>
                  )}
                </div>
              )
            })}
          </div>
          <span style={{ ...labelStyle, flexShrink: 0 }}>
            {conspiracies.length === 1 ? 'Conspiracy' : `Conspiracies (${conspiracies.length})`}
          </span>
        </div>
      )}
      {companion && (
        <div
          data-zone={isOpponent ? 'opponent-companion' : 'player-companion'}
          title="Companion — outside the game. Its owner may pay {3} to put it into their hand once, any time they could cast a sorcery."
          style={columnStyle}
        >
          <GameCard
            card={companion}
            interactive={!isOpponent}
            overrideWidth={cardWidth}
            isOpponentCard={isOpponent}
          />
          <span style={{ ...labelStyle, color: '#9ec9e8' }}>Companion</span>
        </div>
      )}
    </div>
  )
}
