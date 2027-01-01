import { Link } from 'react-router'
import { useGameStore } from '@/store/gameStore.ts'
import { hasOwnGame, tablePath } from './tableRoute'
import { opponentLabel, timeLeft, useNow } from './activeGames'
import styles from './ActiveGames.module.css'

/** The player's unfinished games on the home screen: where each one is open, and a way back in. */
export function ActiveGameList() {
  const games = useGameStore((s) => s.activeGames)
  const ownGameId = useGameStore((s) => (hasOwnGame(s) ? s.sessionId : null))
  const now = useNow(games.some((game) => game.deadline != null))
  if (games.length === 0) return null

  return (
    <section className={styles.list} aria-labelledby="active-games-title" data-testid="active-games">
      <h2 id="active-games-title" className={styles.listTitle}>
        {games.length === 1 ? 'Your game in progress' : `Your ${games.length} games in progress`}
      </h2>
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
                    ? <>Return within <strong>{timeLeft(game.deadline, now)}</strong> or you concede</>
                    : here ? 'Open in this tab' : 'Open in another tab'}
                </span>
              </span>
              <Link
                to={tablePath(game.gameSessionId)}
                className={game.deadline != null || here ? styles.rowOpen : styles.rowMove}
                {...(newTab ? { target: '_blank', rel: 'noopener' } : {})}
              >
                {game.deadline != null || here ? 'Return' : 'Move here'}
              </Link>
            </li>
          )
        })}
      </ul>
    </section>
  )
}
