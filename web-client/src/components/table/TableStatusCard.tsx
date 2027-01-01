import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { useGameStore } from '@/store/gameStore.ts'
import overlay from '@/components/game/overlay/GameOverlays.module.css'
import { timeLeft, useNow } from './activeGames'
import { tablePath, type TableStatus } from './tableRoute'

/** What a tab at a game's address shows when the game itself isn't here. */
export function TableStatusCard({ status }: { status: TableStatus }) {
  const openTable = useGameStore((s) => s.openTable)
  const spectateGame = useGameStore((s) => s.spectateGame)
  const navigate = useNavigate()
  const watchable = useIsLive(status.state === 'unavailable' ? status.gameId : null)
  // Closed in the tab that had it, and not opened since.
  const deadline = useGameStore((s) => s.activeGames.find((g) => g.gameSessionId === status.gameId)?.deadline ?? null)
  const now = useNow(deadline != null)
  const goHome = () => void navigate(tablePath(null))

  if (status.state === 'opening') {
    return (
      <Card title="Opening your game…">
        <div className={overlay.spinner} aria-hidden />
      </Card>
    )
  }
  if (status.state === 'elsewhere') {
    return (
      <Card eyebrow="Game moved" title={deadline != null ? 'Your game is waiting' : 'Open in another tab'}>
        <p className={overlay.reason}>
          {deadline != null
            ? <>The tab you were playing in is closed. Open the game within <strong>{timeLeft(deadline, now)}</strong> or you concede.</>
            : 'You opened this game in a second tab, and it shows in one at a time. You can bring it back here.'}
        </p>
        <div className={overlay.actions}>
          <button type="button" className={overlay.primary} onClick={() => openTable(status.gameId)}>Play here</button>
          <button type="button" className={overlay.secondary} onClick={goHome}>Go to the home screen</button>
        </div>
      </Card>
    )
  }
  return (
    <Card title={watchable ? 'You’re not playing in this game' : 'This game isn’t open to you'}>
      <p className={overlay.reason}>
        {watchable
          ? 'It’s still going, so you can watch it.'
          : 'It has finished, or the link belongs to someone else’s game.'}
      </p>
      <div className={overlay.actions}>
        {watchable && (
          <button type="button" className={overlay.primary} onClick={() => spectateGame(status.gameId)}>Watch the game</button>
        )}
        <button type="button" className={watchable ? overlay.secondary : overlay.primary} onClick={goHome}>
          Go to the home screen
        </button>
      </div>
    </Card>
  )
}

function Card({ eyebrow, title, children }: { eyebrow?: string; title: string; children: React.ReactNode }) {
  return (
    <div className={`${overlay.scrim} ${overlay.scrimFixed}`} data-testid="table-status">
      <div className={overlay.card}>
        {eyebrow && <p className={overlay.eyebrow}>{eyebrow}</p>}
        <h2 className={overlay.waitTitle}>{title}</h2>
        {children}
      </div>
    </div>
  )
}

/** Whether [gameId] is on the public list of live games, and so can be watched. */
function useIsLive(gameId: string | null): boolean {
  const [live, setLive] = useState(false)
  useEffect(() => {
    setLive(false)
    if (!gameId) return
    let cancelled = false
    void Promise.all(['/api/quick-games/live', '/api/tournaments/live'].map(async (url) => {
      const res = await fetch(url)
      return res.ok ? await res.json() as { gameSessionId: string }[] : []
    }))
      .then((lists) => { if (!cancelled) setLive(lists.flat().some((g) => g.gameSessionId === gameId)) })
      .catch(() => { /* No list, no offer. */ })
    return () => { cancelled = true }
  }, [gameId])
  return live
}
