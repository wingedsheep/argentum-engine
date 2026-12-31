/**
 * Handlers for connection and reconnection messages.
 */
import type { MessageHandlers } from '@/network/messageHandlers.ts'
import { entityId, createJoinLobbyMessage, createSpectateGameMessage, createSetTriggerOrderingMessage } from '@/types'
import { getPreferences } from '@/store/preferencesStore'
import { useTableTalkStore } from '@/store/tableTalkStore'
import { useFriendsStore } from '@/store/friendsStore'
import { useMessagesStore } from '@/store/messagesStore'
import { getWebSocket, clearLobbyId, loadLobbyId } from '../shared'
import { beginServerRestart, endServerRestart } from '../serverRestart'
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
  | 'onServerRestarting'

export function createConnectionHandlers(set: SetState, get: GetState): Pick<MessageHandlers, ConnectionHandlerKeys> {
  function confirmConnection(token: string) {
    localStorage.setItem('argentum-token', token)
    endServerRestart(set, get)
    if (get().lastError?.source === 'websocket') get().clearError()
  }

  return {
    onConnected: (msg) => {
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
      } else {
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
      }
      set(updates)
      if (msg.context === 'game' && msg.players?.length) get().setSeatAvatars(msg.players)
      // Back in a game: the preference may have changed while away (another device, the
      // preferences page), so bring the server's copy in line. Setting the same value is a no-op.
      if (msg.context === 'game' && msg.contextId) {
        getWebSocket()?.send(createSetTriggerOrderingMessage(!getPreferences().gameplay.autoOrderTriggers))
      }

      if (!msg.context && !msg.contextId) {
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
      useTableTalkStore.getState().setPostGame(msg)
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

    onServerRestarting: (msg) => {
      // The socket closes right after this; the restart notice covers the wait.
      beginServerRestart(set, get, msg.expectedDowntimeSeconds)
    },
  }
}
