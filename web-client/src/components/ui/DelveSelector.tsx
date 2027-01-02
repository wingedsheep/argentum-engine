import { useMemo, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { parseManaCost, getRemainingCostSymbols } from '@/utils/manaCost.ts'
import { ManaSymbol } from './ManaSymbols'
import { XManaNote } from './XManaNote'
import type { EntityId } from '@/types'
import prompt from './Prompt.module.css'

/**
 * Delve selector overlay.
 * Shows graveyard cards to exile for delve with a castability indicator
 * showing remaining mana cost and how many more cards to exile to cast.
 * The minimum delve needed is computed server-side by the mana solver.
 */
export function DelveSelector() {
  const delveSelectionState = useGameStore((state) => state.delveSelectionState)
  const toggleDelveCard = useGameStore((state) => state.toggleDelveCard)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancelDelveSelection = useGameStore((state) => state.cancelDelveSelection)
  const confirmDelveSelection = useGameStore((state) => state.confirmDelveSelection)
  const [viewingBattlefield, setViewingBattlefield] = useState(false)

  const originalSymbols = useMemo(() => {
    if (!delveSelectionState) return []
    return parseManaCost(delveSelectionState.manaCost)
  }, [delveSelectionState?.manaCost])

  const castInfo = useMemo(() => {
    if (!delveSelectionState) return null
    const { selectedCards: selected, minDelveNeeded } = delveSelectionState
    const delveCount = selected.length
    const remainingSymbols = getRemainingCostSymbols(originalSymbols, delveCount)
    const isCastable = delveCount >= minDelveNeeded
    const moreNeeded = Math.max(0, minDelveNeeded - delveCount)
    return { remainingSymbols, isCastable, moreNeeded, minDelveNeeded }
  }, [originalSymbols, delveSelectionState?.selectedCards, delveSelectionState?.minDelveNeeded])

  if (!delveSelectionState) return null

  const { cardName, validCards, selectedCards, maxDelve } = delveSelectionState
  const isCardSelected = (eid: EntityId) => selectedCards.includes(eid)

  // When viewing battlefield, show just a floating return button
  if (viewingBattlefield) {
    return (
      <div style={styles.floatingReturn}>
        <button
          onClick={() => setViewingBattlefield(false)}
          className={prompt.primary}
        >
          Back to Delve
        </button>
      </div>
    )
  }

  return (
    <div className={prompt.dialogBackdrop}>
      <div className={prompt.panel} style={styles.container}>
        <h2 style={styles.title}>Delve</h2>
        <p style={styles.cardName}>{cardName}</p>

        <XManaNote colors={delveSelectionState.actionInfo.xManaColors} style={{ marginBottom: 10 }} />

        {/* Castability status */}
        {castInfo && (
          <div style={{
            ...styles.castStatus,
            borderColor: castInfo.isCastable ? 'rgba(74, 222, 128, 0.5)' : 'rgba(255, 255, 255, 0.15)',
          }}>
            <div style={styles.castStatusRow}>
              <span style={styles.castStatusLabel}>Remaining cost:</span>
              <div style={styles.manaSymbols}>
                {castInfo.remainingSymbols.length > 0 ? (
                  castInfo.remainingSymbols.map((symbol, i) => (
                    <ManaSymbol key={i} symbol={symbol} size={20} />
                  ))
                ) : (
                  <span style={{ color: '#4ade80', fontWeight: 600, fontSize: 14 }}>Free!</span>
                )}
              </div>
            </div>
            <div style={{
              color: castInfo.isCastable ? '#4ade80' : '#fbbf24',
              fontSize: 13,
              fontWeight: 600,
              textAlign: 'center',
              marginTop: 6,
            }}>
              {castInfo.isCastable
                ? `Castable (minimum ${castInfo.minDelveNeeded} card${castInfo.minDelveNeeded !== 1 ? 's' : ''})`
                : `Exile ${castInfo.moreNeeded} more card${castInfo.moreNeeded !== 1 ? 's' : ''} to cast (minimum ${castInfo.minDelveNeeded})`
              }
            </div>
          </div>
        )}

        <div style={styles.cardsSection}>
          <p style={styles.cardsLabel}>
            Exile cards from your graveyard to reduce the cost (up to {maxDelve}):
          </p>
          <div style={styles.cardGrid}>
            {validCards.map((card) => {
              const selected = isCardSelected(card.entityId)
              return (
                <DelveCard
                  key={card.entityId}
                  name={card.name}
                  imageUri={card.imageUri}
                  selected={selected}
                  onClick={() => toggleDelveCard(card.entityId)}
                />
              )
            })}
          </div>
        </div>

        <p style={styles.hint}>
          {selectedCards.length} card{selectedCards.length !== 1 ? 's' : ''} selected to exile
          {selectedCards.length < maxDelve && (
            <span style={styles.delveRemaining}>
              {' '}&middot; exile {maxDelve - selectedCards.length} more to pay only colored mana
            </span>
          )}
          {selectedCards.length === maxDelve && (
            <span style={styles.delveComplete}>
              {' '}&middot; generic cost fully covered
            </span>
          )}
        </p>

        <div style={styles.buttonRow}>
          <button
            onClick={() => setViewingBattlefield(true)}
            className={prompt.secondary}
          >
            View Battlefield
          </button>
          <button onClick={() => cancelDelveSelection(interactionEpoch)} className={prompt.secondary}>
            Cancel
          </button>
          <button
            onClick={() => confirmDelveSelection(interactionEpoch)}
            disabled={!castInfo?.isCastable}
            className={prompt.primary}
          >
            Cast
          </button>
        </div>
      </div>
    </div>
  )
}

/**
 * A single card in the Delve selection grid, showing the card image with a selection overlay.
 */
function DelveCard({
  name,
  imageUri,
  selected,
  onClick,
}: {
  name: string
  imageUri?: string | null | undefined
  selected: boolean
  onClick: () => void
}) {
  const [imgError, setImgError] = useState(false)
  const imageUrl = getCardImageUrl(name, imageUri, 'normal')

  return (
    <button
      onClick={onClick}
      style={{
        ...styles.cardButton,
        ...(selected ? styles.cardButtonSelected : {}),
      }}
      aria-label={name}
    >
      {!imgError ? (
        <img
          src={imageUrl}
          alt={name}
          style={styles.cardImage}
          onError={() => setImgError(true)}
        />
      ) : (
        <div style={styles.cardFallback}>
          <span style={styles.cardFallbackName}>{name}</span>
        </div>
      )}
      {selected && (
        <div style={styles.selectedOverlay}>
          <span style={styles.exileLabel}>EXILE</span>
        </div>
      )}
    </button>
  )
}

const styles: Record<string, React.CSSProperties> = {
  container: {
    padding: 'clamp(14px, 4vw, 24px)',
    width: 'min(720px, 100%)',
    boxSizing: 'border-box',
    maxWidth: '90vw',
    maxHeight: '90vh',
    overflowY: 'auto',
  },
  title: {
    margin: '0 0 8px 0',
    color: '#fff',
    fontSize: 20,
    textAlign: 'center',
  },
  cardName: {
    margin: '0 0 16px 0',
    color: '#aaa',
    fontSize: 16,
    textAlign: 'center',
  },
  castStatus: {
    marginBottom: 16,
    padding: '12px 16px',
    backgroundColor: 'rgba(255, 255, 255, 0.05)',
    borderRadius: 8,
    border: '1px solid rgba(255, 255, 255, 0.15)',
  },
  castStatusRow: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  castStatusLabel: {
    color: '#aab2c3',
    fontSize: 14,
  },
  manaSymbols: {
    display: 'flex',
    gap: 3,
    alignItems: 'center',
  },
  cardsSection: {
    marginBottom: 16,
  },
  cardsLabel: {
    color: '#aab2c3',
    fontSize: 14,
    margin: '0 0 12px 0',
  },
  cardGrid: {
    display: 'flex',
    flexWrap: 'wrap',
    gap: 10,
    justifyContent: 'center',
    maxHeight: '50vh',
    overflowY: 'auto',
    padding: '4px 0',
  },
  cardButton: {
    position: 'relative',
    width: 130,
    height: 182,
    padding: 0,
    backgroundColor: 'transparent',
    border: '3px solid transparent',
    borderRadius: 8,
    cursor: 'pointer',
    overflow: 'hidden',
    transition: 'border-color 0.2s, transform 0.15s',
    flexShrink: 0,
  },
  cardButtonSelected: {
    borderColor: '#6a8aff',
    transform: 'translateY(-4px)',
  },
  cardImage: {
    width: '100%',
    height: '100%',
    objectFit: 'cover',
    borderRadius: 5,
  },
  cardFallback: {
    width: '100%',
    height: '100%',
    backgroundColor: '#333',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 8,
    borderRadius: 5,
  },
  cardFallbackName: {
    color: '#fff',
    fontSize: 12,
    textAlign: 'center',
    wordBreak: 'break-word',
  },
  selectedOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(106, 138, 255, 0.35)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: 5,
  },
  exileLabel: {
    color: '#fff',
    fontSize: 14,
    fontWeight: 'bold',
    textShadow: '0 1px 4px rgba(0,0,0,0.8)',
    letterSpacing: 2,
  },
  hint: {
    color: '#aab2c3',
    fontSize: 13,
    textAlign: 'center',
    margin: '0 0 20px 0',
  },
  delveRemaining: {
    color: '#e0a030',
  },
  delveComplete: {
    color: '#4caf50',
  },
  buttonRow: {
    display: 'flex',
    gap: 10,
    justifyContent: 'center',
  },
  // Floating return button (visible when viewing battlefield)
  floatingReturn: {
    position: 'fixed',
    bottom: 70,
    left: '50%',
    transform: 'translateX(-50%)',
    zIndex: 1500,
  },
}
