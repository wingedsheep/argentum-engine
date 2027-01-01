/**
 * The player's own games, on every route (mounted beside the router, like the matchmaking layer):
 *
 * - keeps this tab's address and the game it shows in step ({@link nextTableStep});
 * - wherever the home screen's list isn't showing, points at a game that needs them: one that no tab
 *   has open, with the time left before it is conceded, or the one this tab is playing while they
 *   look at another page;
 * - says in the browser tab's title who the game is against, and when it is waiting for them.
 */
import { useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { isAppRoute, useHomeVisible } from '@/hooks/useHomeVisible'
import { useGameStore } from '@/store/gameStore.ts'
import { getWebSocket } from '@/store/slices/shared'
import type { GameStore } from '@/store/slices/types'
import { hasOwnGame, nextTableStep, tableIdFromPath, tablePath } from './tableRoute'
import { opponentLabel, timeLeft, useListedLobby, useNow } from './activeGames'
import styles from './ActiveGames.module.css'

export default function ActiveGamesLayer() {
  useTableAddress()
  useHomeTab()
  useReconnectForGames()
  useTableTitle()
  return <GameNotices />
}

function useTableAddress() {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const sessionId = useGameStore((s) => s.sessionId)
  const live = useGameStore(hasOwnGame)
  const status = useGameStore((s) => s.tableStatus)
  const ready = useGameStore((s) => s.connectionStatus === 'connected' && s.playerId != null)
  const openTable = useGameStore((s) => s.openTable)
  const forgetTableStatus = useGameStore((s) => s.forgetTableStatus)
  const shownId = useRef<string | null>(null)
  const previousSessionId = useRef<string | null>(null)

  useEffect(() => {
    const step = nextTableStep({
      pathname, sessionId, live, status, ready,
      previousSessionId: previousSessionId.current,
      shownId: shownId.current,
    })
    previousSessionId.current = sessionId
    if (sessionId == null) shownId.current = null
    // The router lags the address bar: a button that closed the game may already be on its way elsewhere.
    const addressed = tableIdFromPath(window.location.pathname)
    if (step?.kind === 'leave' && addressed === tableIdFromPath(pathname)) void navigate(tablePath(null), { replace: true })
    if (status && status.gameId !== addressed) forgetTableStatus()
    if (step?.kind === 'open') openTable(step.gameId)
    if (step?.kind === 'show') {
      shownId.current = step.gameId
      if (step.navigate) void navigate(tablePath(step.gameId), { replace: step.replace })
    }
  }, [pathname, sessionId, live, status, ready, navigate, openTable, forgetTableStatus])
}

/**
 * The lobby and matchmaking live in the player's home tab. A tab opened for a game becomes that one
 * when they use its home screen — only while they're looking at it, so a tab left behind on the home
 * screen doesn't pull the lobby out from under the one in use.
 */
function useHomeTab() {
  const { pathname } = useLocation()
  const demoted = useGameStore((s) => s.connectionStatus === 'connected' && s.playerId != null && !s.isHomeTab)
  const wanted = demoted && pathname === '/'
  useEffect(() => {
    if (!wanted) return
    const claim = () => {
      if (document.hasFocus()) getWebSocket()?.send({ type: 'viewHome' })
    }
    claim()
    window.addEventListener('focus', claim)
    return () => window.removeEventListener('focus', claim)
  }, [wanted])
}

const GAMES_KEY = 'argentum-games-running'

/**
 * Pages other than the table and the home screen don't connect by themselves. One reloaded with a game
 * in its background would leave that game to its countdown unannounced, so a tab that knew of running
 * games connects again, and the notice follows. It leaves the lobby to the tab that has it.
 */
function useReconnectForGames() {
  const { pathname } = useLocation()
  const status = useGameStore((s) => s.connectionStatus)
  const connect = useGameStore((s) => s.connect)
  const known = useGameStore((s) => s.connectionStatus === 'connected' && s.playerId != null)
  const running = useGameStore((s) => s.activeGames.length > 0)

  useEffect(() => {
    if (!known) return
    if (running) sessionStorage.setItem(GAMES_KEY, '1')
    else sessionStorage.removeItem(GAMES_KEY)
  }, [known, running])

  const connectsItself = isAppRoute(pathname) || /^\/(play|join|tournament|login)\//.test(pathname)
  const attempted = useRef(false)
  useEffect(() => {
    if (attempted.current) return
    attempted.current = true
    const name = localStorage.getItem('argentum-player-name')
    if (!connectsItself && status === 'disconnected' && name && sessionStorage.getItem(GAMES_KEY)) connect(name, { home: false })
  }, [connectsItself, status, connect])
}

const isYourMove = (s: GameStore) =>
  s.legalActions.length > 0 || s.pendingDecision != null || s.mulliganState != null

function useTableTitle() {
  const tableId = tableIdFromPath(useLocation().pathname)
  // A game that no tab has open is conceded soon: say so in the tabs that aren't playing another.
  const waiting = useGameStore((s) => {
    const game = s.activeGames.find((g) => g.deadline != null && g.gameSessionId !== tableId)
    return game ? `● Open your game · vs ${opponentLabel(game)}` : null
  })
  const title = useGameStore((s) => {
    if (!tableId || tableId !== s.sessionId || !hasOwnGame(s)) return null
    const against = s.opponentName ? `vs ${s.opponentName}` : 'Game'
    if (s.gameOverState) return `Game over · ${against}`
    return isYourMove(s) ? `● Your move · ${against}` : against
  }) ?? waiting
  useEffect(() => {
    if (!title) return
    const previous = document.title
    document.title = `${title} — Argentum`
    return () => { document.title = previous }
  }, [title])
}

function GameNotices() {
  const { pathname } = useLocation()
  const tableId = tableIdFromPath(pathname)
  const homeVisible = useHomeVisible()
  const games = useGameStore((s) => s.activeGames)
  const ownGameId = useGameStore((s) => (hasOwnGame(s) && !s.gameOverState ? s.sessionId : null))
  const yourMove = useGameStore(isYourMove)
  const sessionReplaced = useGameStore((s) => s.sessionReplaced)
  // Opening a game here would take the place of what this tab is in the middle of.
  const busy = useGameStore((s) =>
    (hasOwnGame(s) && !s.gameOverState) || s.lobbyState != null || s.quickGameLobbyState != null ||
    s.tournamentState != null || s.ffaState != null || s.deckBuildingState != null || s.spectatingState != null)

  const listedLobby = useListedLobby((s) => s.lobbyId)
  const notices = games.filter((game) =>
    game.gameSessionId !== tableId && (listedLobby == null || game.lobbyId !== listedLobby) && (game.deadline != null || game.gameSessionId === ownGameId))
  const now = useNow(notices.some((game) => game.deadline != null))
  const [dismissed, setDismissed] = useState<readonly string[]>([])

  const shown = notices.filter((game) => !dismissed.includes(noticeKey(game)))
  if (homeVisible || sessionReplaced || shown.length === 0) return null

  return (
    <div className={styles.notices} role="status" aria-live="polite">
      {shown.map((game) => {
        const mine = game.gameSessionId === ownGameId
        const newTab = busy && !mine
        return (
          <div key={game.gameSessionId} className={styles.notice} data-testid="game-notice">
            <span className={styles.noticeText}>
              <span className={styles.noticeTitle}>Your game against {opponentLabel(game)}</span>
              <span className={styles.noticeMeta}>
                {game.deadline != null
                  ? <>Open it within <strong>{timeLeft(game.deadline, now)}</strong> or you concede</>
                  : yourMove ? 'Waiting for your move' : 'Still going in this tab'}
              </span>
            </span>
            <Link
              to={tablePath(game.gameSessionId)}
              className={styles.noticeOpen}
              {...(newTab ? { target: '_blank', rel: 'noopener' } : {})}
            >
              {mine ? 'Return' : newTab ? 'Open in new tab' : 'Open'}
            </Link>
            <button
              type="button"
              className={styles.noticeClose}
              aria-label="Dismiss"
              onClick={() => setDismissed((keys) => [...keys, noticeKey(game)])}
            >
              ×
            </button>
          </div>
        )
      })}
    </div>
  )
}

/** A dismissed notice stays away until the game needs opening again. */
const noticeKey = (game: { gameSessionId: string; deadline: number | null }) => `${game.gameSessionId}:${game.deadline != null}`
