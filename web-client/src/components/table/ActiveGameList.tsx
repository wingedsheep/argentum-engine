import { useEffect } from 'react'
import { Link } from 'react-router'
import { useGameStore } from '@/store/gameStore.ts'
import { hasOwnGame, tablePath } from './tableRoute'
import { opponentLabel, timeLeft, useListedLobby, useNow } from './activeGames'
import styles from './ActiveGames.module.css'

/**
 * The player's unfinished games: where each one is open, and a way into it. All of them on the home
 * screen; on the standings of a tournament or pod, only the one of that lobby.
 */
export function ActiveGameList({ lobbyId }: { lobbyId?: string }) {
  const all = useGameStore((s) => s.activeGames)
  const games = lobbyId == null ? all : all.filter((game) => game.lobbyId === lobbyId)
  const ownGameId = useGameStore((s) => (hasOwnGame(s) ? s.sessionId : null))
  const now = useNow(games.some((game) => game.deadline != null))
  // The standings stay mounted under a table being watched, where only a notice is seen.
  const covered = useGameStore((s) => s.spectatingState != null)
  useEffect(() => {
    if (lobbyId == null || covered) return
    useListedLobby.setState({ lobbyId })
    return () => useListedLobby.setState({ lobbyId: null })
  }, [lobbyId, covered])
  if (games.length === 0 || covered) return null

  const open = lobbyId == null ? 'Return' : 'Open'
  const title = lobbyId != null
    ? games.some((game) => game.deadline != null) ? 'Your match is ready' : 'Your match'
    : games.length === 1 ? 'Your game in progress' : `Your ${games.length} games in progress`

  return (
    <section className={styles.list} aria-labelledby="active-games-title" data-testid="active-games">
      <h2 id="active-games-title" className={styles.listTitle}>{title}</h2>
      <ul className={styles.rows}>
        {games.map((game) => {
          const here = game.gameSessionId === ownGameId
          // This tab can hold on to one game: with one behind it, another opens beside it.
          const newTab = ownGameId != null && !here
          return (
            <li key={game.gameSessionId} className={styles.row} data-away={game.deadline != null}>
              <span className={styles.rowText}>
                <span className={styles.rowName}>vs {opponentLabel(game)}</span>
                <span className={styles.rowMeta}>
                  {game.deadline != null
                    ? <>{open} {lobbyId == null ? '' : 'it '}within <strong>{timeLeft(game.deadline, now)}</strong> or you concede</>
                    : here ? 'Open in this tab' : 'Open in another tab'}
                </span>
              </span>
              <Link
                to={tablePath(game.gameSessionId)}
                className={game.deadline != null || here ? styles.rowOpen : styles.rowMove}
                {...(newTab ? { target: '_blank', rel: 'noopener' } : {})}
              >
                {here ? 'Return' : game.deadline != null ? open : 'Move here'}
              </Link>
            </li>
          )
        })}
      </ul>
    </section>
  )
}
