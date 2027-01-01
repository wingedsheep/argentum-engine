import { scenarioToken } from '../playerToken'
import type { GameStore } from './types'

/** Turn a scenario's tab back into the player's own once it has no game, result or lobby left. */
export function leaveFinishedScenario(s: GameStore): void {
  const busy = s.sessionId != null || s.activeGames.length > 0 || s.lobbyState != null ||
    s.quickGameLobbyState != null || s.tournamentState != null || s.ffaState != null
  if (scenarioToken() && !busy) s.leaveScenario()
}
