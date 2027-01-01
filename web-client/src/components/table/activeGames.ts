import { useEffect, useState } from 'react'
import { create } from 'zustand'

/** One of the player's unfinished games, as the store keeps it. */
export interface ActiveGame {
  readonly gameSessionId: string
  readonly opponentNames: readonly string[]
  readonly lobbyId: string | null
  /** Epoch ms at which the seat concedes unless a tab opens the game; null while one shows it. */
  readonly deadline: number | null
}

/** "Bob", "Bob and Carol", "Bob, Carol and Dave". */
export function opponentLabel(game: Pick<ActiveGame, 'opponentNames'>): string {
  const names = game.opponentNames
  if (names.length === 0) return 'your opponent'
  if (names.length === 1) return names[0]!
  return `${names.slice(0, -1).join(', ')} and ${names[names.length - 1]}`
}

/** "1:45" until [deadline]. */
export function timeLeft(deadline: number, now: number): string {
  const seconds = Math.max(0, Math.ceil((deadline - now) / 1000))
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
}

/** The current time, re-read every second while [active]. */
export function useNow(active: boolean): number {
  const [now, setNow] = useState(() => Date.now())
  useEffect(() => {
    if (!active) return
    setNow(Date.now())
    const id = window.setInterval(() => setNow(Date.now()), 1000)
    return () => window.clearInterval(id)
  }, [active])
  return now
}

/** The lobby whose game is on screen in an `ActiveGameList`, so that no notice repeats it. */
export const useListedLobby = create<{ lobbyId: string | null }>(() => ({ lobbyId: null }))

/** The player's unfinished game in the tournament or pod [lobbyId], wherever it is open. */
export const gameOfLobby = (games: readonly ActiveGame[], lobbyId: string): ActiveGame | undefined =>
  games.find((game) => game.lobbyId === lobbyId)
