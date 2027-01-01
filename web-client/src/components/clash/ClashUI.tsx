import { useEffect, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { clashDecision, type ClashInfo, type ClashSideInfo } from '@/store/slices/handlers/clash'
import { DecisionCardPreview } from '@/components/decisions/DecisionComponents'
import { getScryfallArtCropUrl, getCardImageUrl } from '@/utils/cardImages.ts'
import { useResponsive } from '@/hooks/useResponsive.ts'
import styles from './ClashUI.module.css'

/** How long a finished clash stays up, and the least time any clash is shown in all. */
const ENDED_HOLD_MS = 2500
const MIN_SHOWN_MS = 5000

/**
 * A clash (CR 701.30) as one screen: both revealed cards face to face, who won, and the viewer's
 * own "top or bottom?" choice. It closes by itself once the clash is over.
 */
export function ClashUI() {
  const clash = useGameStore((s) => s.clashInfo)
  const inGame = useGameStore((s) => s.gameState !== null)

  if (!clash || !inGame) return null
  return <ClashScreen key={clash.id} clash={clash} />
}

function ClashScreen({ clash }: { clash: ClashInfo }) {
  const viewerId = useGameStore((s) => s.playerId)
  const players = useGameStore((s) => s.gameState?.players)
  const decision = useGameStore((s) => clashDecision(s.clashInfo, s.pendingDecision))
  const decidingId = useGameStore((s) => s.opponentDecisionStatus?.playerId ?? null)
  const submitDecision = useGameStore((s) => s.submitDecision)
  const dismissClash = useGameStore((s) => s.dismissClash)
  const { isMobile } = useResponsive()
  const [minimized, setMinimized] = useState(false)
  const [preview, setPreview] = useState<{ name: string; imageUri: string | null } | null>(null)
  const [submittedId, setSubmittedId] = useState<string | null>(null)

  // Reading a card holds the screen open.
  const held = preview !== null
  useEffect(() => {
    if (!clash.ended || held) return
    const shownFor = Date.now() - clash.revealedAt
    const timer = setTimeout(dismissClash, Math.max(ENDED_HOLD_MS, MIN_SHOWN_MS - shownFor))
    return () => clearTimeout(timer)
  }, [clash.ended, clash.revealedAt, held, dismissClash])

  if (minimized) {
    return (
      <button type="button" className={styles.restore} onClick={() => setMinimized(false)}>
        {decision ? 'Return to clash: your choice' : 'Return to clash'}
      </button>
    )
  }

  const nameOf = (side: ClashSideInfo): string =>
    side.playerId === viewerId ? 'You' : players?.find((p) => p.playerId === side.playerId)?.name ?? 'Opponent'

  // The viewer is always on the left; someone watching two others clash sees the clasher there.
  const [first, second] = clash.sides
  const sides = second.playerId === viewerId ? [second, first] as const : [first, second] as const
  const winner = clash.sides.find((side) => side.playerId === clash.winnerId)
  const viewerClashes = clash.sides.some((side) => side.playerId === viewerId)
  const tone = !winner || !viewerClashes ? 'neutral' : winner.playerId === viewerId ? 'won' : 'lost'
  const verdict = !winner ? 'It’s a tie' : winner.playerId === viewerId ? 'You win the clash' : `${nameOf(winner)} wins the clash`

  const statusOf = (side: ClashSideInfo): string => {
    if (!side.cardId) return ''
    if (side.placement) return side.placement === 'bottom' ? '↓ Put on the bottom' : '↑ Left on top'
    if (decision?.playerId === side.playerId) return ''
    return decidingId === side.playerId ? 'Choosing top or bottom…' : ''
  }

  const answer = (toBottom: boolean) => {
    if (!decision || submittedId === decision.id) return
    setSubmittedId(decision.id)
    submitDecision(decision.id, toBottom ? decision.options : [])
  }
  const decidingSide = decision && clash.sides.find((side) => side.playerId === decision.playerId)
  const sourceImage = getScryfallArtCropUrl(clash.sourceName)

  return (
    <div className={styles.overlay} role="dialog" aria-label={`Clash: ${verdict}`}>
      <header className={styles.header}>
        <button
          type="button"
          className={styles.source}
          onMouseEnter={() => setPreview({ name: clash.sourceName, imageUri: null })}
          onMouseLeave={() => setPreview(null)}
        >
          <img src={sourceImage} alt="" className={styles.sourceArt} />
          <span>{clash.sourceName}</span>
        </button>
        <h2 className={styles.verdict} data-tone={tone} aria-live="polite">{verdict}</h2>
        <p className={styles.rule}>
          {winner ? 'Highest mana value wins' : 'Nobody wins without the higher mana value'}
        </p>
      </header>

      <div className={styles.arena}>
        {sides.map((side, index) => (
          <ClashSide
            key={side.playerId}
            side={side}
            name={nameOf(side)}
            status={statusOf(side)}
            fromLeft={index === 0}
            outcome={!winner ? 'tie' : side === winner ? 'won' : 'lost'}
            onPreview={setPreview}
          />
        ))}
        <span className={styles.versus} aria-hidden="true">VS</span>
      </div>

      <footer className={styles.footer}>
        {decision && decidingSide ? (
          <>
            <p className={styles.prompt}>
              Where should <strong>{decidingSide.cardName}</strong> go in {decision.playerId === viewerId ? 'your' : `${nameOf(decidingSide)}’s`} library?
            </p>
            <div className={styles.actions}>
              <button type="button" className={styles.choice} disabled={submittedId === decision.id} onClick={() => answer(false)}>
                <span aria-hidden="true">↑</span> {decision.remainderLabel ?? 'Leave on top'}
              </button>
              <button type="button" className={styles.choice} disabled={submittedId === decision.id} onClick={() => answer(true)}>
                <span aria-hidden="true">↓</span> {decision.selectedLabel ?? 'Put on bottom'}
              </button>
            </div>
          </>
        ) : (
          <button type="button" className={styles.continue} onClick={dismissClash}>Continue</button>
        )}
        <button type="button" className={styles.viewBoard} onClick={() => { setPreview(null); setMinimized(true) }}>
          View battlefield
        </button>
      </footer>

      {preview && !isMobile && <DecisionCardPreview cardName={preview.name} imageUri={preview.imageUri} />}
    </div>
  )
}

function ClashSide({ side, name, status, fromLeft, outcome, onPreview }: {
  side: ClashSideInfo
  name: string
  status: string
  fromLeft: boolean
  outcome: 'won' | 'lost' | 'tie'
  onPreview: (card: { name: string; imageUri: string | null } | null) => void
}) {
  const { cardName } = side
  return (
    <section className={styles.side} data-outcome={outcome} data-from={fromLeft ? 'left' : 'right'}>
      <h3 className={styles.player}>{name}</h3>
      {cardName ? (
        <div
          className={styles.card}
          onMouseEnter={() => onPreview({ name: cardName, imageUri: side.imageUri })}
          onMouseLeave={() => onPreview(null)}
        >
          <span className={styles.cardFallback}>{cardName}</span>
          <img
            src={getCardImageUrl(cardName, side.imageUri)}
            alt={cardName}
            className={styles.cardImage}
            onError={(e) => { e.currentTarget.style.display = 'none' }}
          />
        </div>
      ) : (
        <div className={styles.emptyCard}>Library is empty</div>
      )}
      <div className={styles.score}>
        <span className={styles.scoreValue}>{side.manaValue ?? '–'}</span>
        <span className={styles.scoreLabel}>Mana value</span>
      </div>
      <p className={styles.status}>{status}</p>
    </section>
  )
}
