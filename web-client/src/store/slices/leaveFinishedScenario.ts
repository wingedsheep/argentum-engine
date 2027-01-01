import { scenarioToken } from '../playerToken'
import type { GameStore } from './types'

/**
 * Turn a scenario's tab back into the player's own once it has no game, result or lobby left, and isn't
 * looking for a match. Decided once the message or click being handled is done: one that closes the
 * scenario's result may be putting a new game or lobby in its place.
 */
export function leaveFinishedScenario(get: () => GameStore): void {
  if (!scenarioToken()) return
  queueMicrotask(() => {
    const s = get()
    const busy = s.sessionId != null || s.activeGames.length > 0 || s.lobbyState != null ||
      s.quickGameLobbyState != null || s.tournamentState != null || s.ffaState != null ||
      s.matchOffer != null || s.matchmaking?.searching === true
    if (scenarioToken() && !busy) s.leaveScenario()
  })
}
