/**
 * "Play Again" on the game-over screen of a vs-AI quick game.
 *
 * The server decides whether there is one (`GameOverMessage.canPlayAgain`) and does all of it: it
 * wrote down both decks *as dealt* when the game started, so `playAgainVsAi` starts the same game
 * with the same two decks — a Random pool and a deck the AI rolled for itself are replayed, not
 * rolled again. The new game arrives as an ordinary `gameCreated`, whose handler drops this result
 * screen.
 *
 * It used to be client-side: the saved lobby recipe replayed through a fresh lobby. That gave the
 * same *settings* but not the same decks, because a recipe only says "Random" or "Auto", and both
 * re-roll — the server is the only side that knows what was actually played.
 *
 * ## What this deliberately does not offer
 *
 * - **A human 1v1 rematch.** The opponent has to be asked; that is `PostGameService` and the result
 *   screen's `PostGamePanel`.
 * - **A tournament rematch.** Pods and brackets already have one — `readyForNextRound` keeps the
 *   same seats and the same decks.
 */
import { useState } from 'react'
import { useGameStore } from '@/store/gameStore'
import { getWebSocket } from '@/store/slices/shared'

export function useRematch(): { play: () => void; starting: boolean } | null {
  const gameId = useGameStore((s) => (s.gameOverState?.canPlayAgain ? s.gameOverState.gameId ?? null : null))
  const lastErrorAt = useGameStore((s) => s.lastError?.timestamp ?? null)
  const [asked, setAsked] = useState<{ gameId: string; at: number } | null>(null)

  if (!gameId) return null
  // Waiting for the new game — until the server answers a replay it can't start with an error,
  // which offers the button again.
  const starting = asked?.gameId === gameId && (lastErrorAt === null || lastErrorAt < asked.at)
  return {
    starting,
    play: () => {
      if (starting) return
      setAsked({ gameId, at: Date.now() })
      getWebSocket()?.send({ type: 'playAgainVsAi', gameId })
    },
  }
}
