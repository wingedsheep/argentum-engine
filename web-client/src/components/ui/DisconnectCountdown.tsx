import { timeLeft, useNow } from '@/components/table/activeGames'
import { useGameStore } from '@/store/gameStore.ts'

/** Counts down while the opponent has the game open in no tab: gone, or not there yet. */
export function DisconnectCountdown() {
  const until = useGameStore((s) => s.opponentAwayUntil)
  const opponentName = useGameStore((s) => s.opponentName)
  const now = useNow(until != null)
  if (until == null) return null

  const timeStr = timeLeft(until, now)
  const isUrgent = until - now <= 30_000

  return (
    <div style={styles.container}>
      <div style={{
        ...styles.icon,
        color: isUrgent ? '#ff4444' : '#ffc107',
      }}>
        !
      </div>
      <div>
        <div style={{
          ...styles.text,
          color: isUrgent ? '#ff4444' : '#ffc107',
        }}>
          {opponentName ?? 'Opponent'} isn’t at the table
        </div>
        <div style={{
          ...styles.countdown,
          color: isUrgent ? '#ff6666' : '#ccc',
        }}>
          Auto-concedes in {timeStr}
        </div>
      </div>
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
    // Above the opening hand, where the first player to arrive waits.
    zIndex: 'var(--z-modal-content)',
    whiteSpace: 'nowrap',
    pointerEvents: 'none',
  },
  icon: {
    width: 24,
    height: 24,
    borderRadius: '50%',
    border: '2px solid currentColor',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontWeight: 'bold',
    fontSize: 14,
  },
  text: {
    fontWeight: 500,
  },
  countdown: {
    fontSize: '0.85em',
  },
}
