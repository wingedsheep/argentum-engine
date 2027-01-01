/**
 * Handlers for connection and reconnection messages.
 */
import { rememberPlayerToken, scenarioToken } from '../../playerToken'
import { leaveFinishedScenario } from '../leaveFinishedScenario'
import type { MessageHandlers } from '@/network/messageHandlers.ts'
import { entityId, createJoinLobbyMessage, createSpectateGameMessage, createSetTriggerOrderingMessage } from '@/types'
import { getPreferences } from '@/store/preferencesStore'
import { useTableTalkStore } from '@/store/tableTalkStore'
import { useFriendsStore } from '@/store/friendsStore'
import { useMessagesStore } from '@/store/messagesStore'
import { getWebSocket, clearLobbyId, loadLobbyId } from '../shared'
import { beginServerRestart, endServerRestart } from '../serverRestart'
import { CLEARED_GAME } from '../clearedGame'
import { setInGame } from '@/utils/analytics.ts'
import { tableIdFromPath, type TableStatus } from '@/components/table/tableRoute'
import type { PlayerSeatInfo } from '@/types/messages'
import type { SetState, GetState } from './types'

type ConnectionHandlerKeys =
  | 'onConnected'
  | 'onReconnected'
  | 'onOnlinePlayersCount'
  | 'onFriendPresence'
  | 'onFriendRequestReceived'
  | 'onDirectMessage'
  | 'onDirectMessagesChanged'
  | 'onEmote'
  | 'onPostGame'
  | 'onPong'
  | 'onSessionReplaced'
  | 'onActiveGames'
  | 'onGameOpened'
  | 'onGameOpenedElsewhere'
  | 'onGameUnavailable'
  | 'onServerRestarting'

export function createConnectionHandlers(set: SetState, get: GetState): Pick<MessageHandlers, ConnectionHandlerKeys> {
  function confirmConnection(token: string) {
    if (!get().isSpectatorTab) rememberPlayerToken(token)
    endServerRestart(set, get)
    if (get().lastError?.source === 'websocket') get().clearError()
  }

  /** The game [gameId] isn't in this tab any more: drop it, and say why if the address still names it. */
  function dropTable(gameId: string, state: TableStatus['state']) {
    if (get().sessionId === gameId) {
      setInGame(false)
      set(CLEARED_GAME)
    }
    if (tableIdFromPath(window.location.pathname) === gameId) set({ tableStatus: { gameId, state } })
  }

  const opponentOf = (players: readonly PlayerSeatInfo[]) => players.find((p) => !p.isYou)?.name ?? null

  return {
    onConnected: (msg) => {
      // A player the server doesn't know: the scenario behind this tab's link is long gone.
      if (scenarioToken() && !get().isSpectatorTab) {
        set(CLEARED_GAME)
        get().leaveScenario()
        return
      }
      confirmConnection(msg.token)
      // A plain Connected (not Reconnected) after an auto-reconnect means the server has
      // no memory of this identity (e.g. it restarted while the tab was backgrounded) —
      // any session state from before is stale. Drop it so the user lands in the lobby
      // instead of a dead game board.
      const stale = get().sessionId !== null || get().gameState !== null
      set({
        connectionStatus: 'connected',
        // The server drops a disconnected player from matchmaking, so a search from before is gone.
        matchmaking: null,
        matchOffer: null,
        playerId: entityId(msg.playerId),
        aiEnabled: msg.aiEnabled ?? false,
        availableSets: msg.availableSets ?? [],
        activeGames: [],
        isHomeTab: true,
        ...(stale && {
          sessionId: null,
          opponentName: null,
          gameState: null,
          legalActions: [],
          pendingDecision: null,
          mulliganState: null,
          waitingForOpponentMulligan: false,
          deckBuildingState: null,
          lobbyState: null,
          tournamentState: null,
        }),
      })

      // Auto-join tournament if we have a pending tournament ID (from /tournament/:lobbyId route)
      const { pendingTournamentId, pendingSpectateGameId } = get()
      if (pendingTournamentId) {
        set({ pendingTournamentId: null })
        getWebSocket()?.send(createJoinLobbyMessage(pendingTournamentId))
      } else if (pendingSpectateGameId) {
        // Set when the user clicked Spectate on the landing page before being connected.
        set({ pendingSpectateGameId: null })
        getWebSocket()?.send(createSpectateGameMessage(pendingSpectateGameId))
      } else if (!get().isSpectatorTab) {
        clearLobbyId()
      }
    },

    onReconnected: (msg) => {
      confirmConnection(msg.token)
      const updates: Partial<import('../types').GameStore> = {
        connectionStatus: 'connected',
        // The server drops a disconnected player from matchmaking, so a search from before is gone.
        matchmaking: null,
        matchOffer: null,
        playerId: entityId(msg.playerId),
        aiEnabled: msg.aiEnabled ?? false,
        availableSets: msg.availableSets ?? [],
      }
      if (msg.context === 'game' && msg.contextId) {
        updates.sessionId = msg.contextId
        updates.tableStatus = null
        if (msg.players?.length) updates.opponentName = opponentOf(msg.players)
      }
      set(updates)
      if (msg.context === 'game' && msg.players?.length) get().setSeatAvatars(msg.players)
      // Back in a game: the preference may have changed while away (another device, the
      // preferences page), so bring the server's copy in line. Setting the same value is a no-op.
      if (msg.context === 'game' && msg.contextId) {
        getWebSocket()?.send(createSetTriggerOrderingMessage(!getPreferences().gameplay.autoOrderTriggers))
      }

      // Only the home tab goes back to a lobby; a game's tab stays with its game, and the saved lobby
      // isn't a scenario player's.
      if (!msg.context && !msg.contextId && get().isHomeTab && !scenarioToken() && !tableIdFromPath(window.location.pathname)) {
        const savedLobbyId = loadLobbyId()
        if (savedLobbyId) {
          getWebSocket()?.send(createJoinLobbyMessage(savedLobbyId))
        }
      }
    },

    onOnlinePlayersCount: (msg) => {
      set({ onlinePlayers: msg.count })
    },

    // Friends presence/requests live in the standalone friends store (orthogonal to the game store).
    onFriendPresence: (msg) => {
      useFriendsStore.getState().applyPresence(msg.accountId, msg.online)
    },
    onFriendRequestReceived: () => {
      useFriendsStore.getState().noteIncomingRequest()
    },
    // Direct messages likewise live in their own store.
    onDirectMessage: (msg) => {
      useMessagesStore.getState().receive(msg)
    },
    onDirectMessagesChanged: (msg) => {
      useMessagesStore.getState().noteChanged(msg.withAccountId)
    },

    // Emotes and the result screen's social actions live in the table-talk store, for the same reason.
    onEmote: (msg) => {
      useTableTalkStore.getState().receiveEmote(msg.playerId, msg.emote)
    },
    onPostGame: (msg) => {
      // Every tab is told; this one only offers a rematch of the game it just played.
      if (msg.gameId === get().sessionId) useTableTalkStore.getState().setPostGame(msg)
    },

    // GameWebSocket already counted this reply as proof of life.
    onPong: () => {},

    onSessionReplaced: () => {
      // Another tab/device took over this identity. Stop all auto-reconnect machinery —
      // reconnecting would just steal the session back and the two tabs would fight.
      // The takeover overlay offers an explicit "Use here" to reclaim.
      // Set the flag BEFORE the status flips to 'disconnected', so auto-connect effects
      // keyed on connectionStatus see it and stand down.
      set({ sessionReplaced: true })
      getWebSocket()?.disconnect()
      set({ connectionStatus: 'disconnected' })
    },

    onActiveGames: (msg) => {
      const now = Date.now()
      set({
        isHomeTab: msg.isHome,
        activeGames: msg.games.map((game) => ({
          gameSessionId: game.gameSessionId,
          opponentNames: game.opponentNames,
          lobbyId: game.lobbyId ?? null,
          deadline: game.secondsToOpen != null ? now + game.secondsToOpen * 1000 : null,
        })),
      })
      leaveFinishedScenario(get)
    },

    onGameOpened: (msg) => {
      setInGame(true)
      useTableTalkStore.getState().resetForNewGame()
      get().resetBoardView()
      set({
        ...CLEARED_GAME,
        sessionId: msg.gameSessionId,
        opponentName: opponentOf(msg.players),
        spectatingState: null,
        tableStatus: null,
      })
      get().setSeatAvatars(msg.players)
      getWebSocket()?.send(createSetTriggerOrderingMessage(!getPreferences().gameplay.autoOrderTriggers))
    },

    onGameOpenedElsewhere: (msg) => dropTable(msg.gameSessionId, 'elsewhere'),

    onGameUnavailable: (msg) => {
      // Its result is still on screen: the player closes that themselves.
      if (get().sessionId === msg.gameSessionId && get().gameOverState) return
      dropTable(msg.gameSessionId, 'unavailable')
    },

    onServerRestarting: (msg) => {
      // The socket closes right after this; the restart notice covers the wait.
      beginServerRestart(set, get, msg.expectedDowntimeSeconds)
    },
  }
}
