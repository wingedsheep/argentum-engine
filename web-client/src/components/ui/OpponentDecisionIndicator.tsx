import { useGameStore } from '@/store/gameStore.ts'
import { DecisionSourceThumbnail } from './DecisionSourceThumbnail'

/**
 * Displays an indicator when the opponent is making a decision.
 * Shows the type of decision and the source card (name and art) if available.
 */
export function OpponentDecisionIndicator() {
  const opponentDecisionStatus = useGameStore((s) => s.opponentDecisionStatus)
  const opponentName = useGameStore((s) => s.opponentName)
  // The status carries the deciding seat's id — name it directly (with N players
  // "the opponent" is ambiguous; in 2-player this resolves to the same name).
  const decidingName = useGameStore((s) => {
    const id = s.opponentDecisionStatus?.playerId
    if (!id) return null
    return s.gameState?.players.find((p) => p.playerId === id)?.name ?? null
  })

  // A vote has its own board, which shows whose turn it is.
  const voting = useGameStore((s) => s.voteBoard !== null)

  if (!opponentDecisionStatus || voting) return null

  return (
    <div style={styles.container} data-opponent-deciding>
      <div style={styles.spinner} />
      <DecisionSourceThumbnail
        sourceId={opponentDecisionStatus.sourceId}
        fallbackName={opponentDecisionStatus.sourceName}
        fallbackImageUri={opponentDecisionStatus.sourceImageUri}
      />
      <div>
        <div style={styles.text}>
          {decidingName ?? opponentName ?? 'Opponent'} is {opponentDecisionStatus.displayText.toLowerCase()}
        </div>
        {opponentDecisionStatus.sourceName && (
          <div style={styles.sourceText}>
            ({opponentDecisionStatus.sourceName})
          </div>
        )}
      </div>
      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  container: {
    position: 'absolute',
    top: 80,
    left: '50%',
    transform: 'translateX(-50%)',
    backgroundColor: 'rgba(0, 0, 0, 0.9)',
    border: '1px solid #ffc107',
    borderRadius: 8,
    padding: '10px 20px',
    display: 'flex',
    alignItems: 'center',
    gap: 12,
    // Above battlefield card-stack ungroup toggles (zIndex 1000) so the
    // indicator banner isn't obscured by them; still below modal selectors (1500+).
    zIndex: 1100,
    pointerEvents: 'none',
  },
  spinner: {
    width: 16,
    height: 16,
    border: '2px solid #333',
    borderTopColor: '#ffc107',
    borderRadius: '50%',
    animation: 'spin 1s linear infinite',
  },
  text: {
    color: '#ffc107',
    fontWeight: 500,
  },
  sourceText: {
    color: '#888',
    fontSize: '0.85em',
  },
}
