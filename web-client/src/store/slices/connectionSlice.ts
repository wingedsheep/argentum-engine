/**
 * Connection slice - handles WebSocket connection state and authentication.
 */
import { adoptScenarioLink, forgetPlayer, forgetScenario, isScenarioLink, playerToken } from '../playerToken'
import type { SliceCreator, EntityId } from './types'
import type { ConnectionStatus } from '@/network/websocket.ts'
import type { AvailableSet } from '@/types'
import { GameWebSocket, getWebSocketUrl } from '@/network/websocket.ts'
import { handleServerMessage, createLoggingHandlers } from '@/network/messageHandlers.ts'
import { createConnectMessage, ErrorCode } from '@/types'
import {
  getWebSocket,
  hasLiveTable,
  setWebSocket,
  setReauthHandler,
  clearLobbyId,
  clearDeckState,
} from './shared'
import { createMessageHandlers } from './handlers'
import { createRandomPickGate } from './handlers/randomPickGate'
import { CLEARED_GAME } from './clearedGame'
import { useTableTalkStore } from '@/store/tableTalkStore'
import type { ActiveGame } from '@/components/table/activeGames'
import { hasOwnGame, tableIdFromPath, type TableStatus } from '@/components/table/tableRoute'
import { useAuthStore } from '@/store/authStore'
import { CLOSE_SERVICE_RESTART } from '@/network/websocket.ts'
import {
  type ServerRestartState,
  beginServerRestart,
  loadServerRestart,
  DEFAULT_RESTART_SECONDS,
  RESTART_RETRY_MS,
} from './serverRestart'

/**
 * Tells this tab from the player's others. Made anew on every page load and kept nowhere: session
 * storage would be copied into a duplicated tab, and the two would then replace each other.
 */
const CONNECTION_ID = `${Date.now().toString(36)}-${Math.random().toString(36).slice(2)}`

export interface ConnectionSliceState {
  connectionStatus: ConnectionStatus
  playerId: EntityId | null
  sessionId: string | null
  pendingTournamentId: string | null
  pendingSpectateGameId: string | null
  aiEnabled: boolean
  availableSets: readonly AvailableSet[]
  onlinePlayers: number | null
  /**
   * True when the server reported this socket's session was taken over by another
   * tab/device. Auto-reconnect is stopped; the user reclaims via the takeover overlay.
   */
  sessionReplaced: boolean
  /** The player's unfinished games, in whichever tab each one is. */
  activeGames: readonly ActiveGame[]
  /** Whether the player's lobby and tournament come to this tab. */
  isHomeTab: boolean
  /** Connected only to watch: a player of its own, who must leave no trace in the real one's storage. */
  isSpectatorTab: boolean
  /** Why this tab's address names a game it isn't showing. */
  tableStatus: TableStatus | null
  /** Set while the server is restarting (see `serverRestart.ts`). */
  serverRestart: ServerRestartState | null
  /** Epoch ms the server came back after a restart; drives the brief "back online" notice. */
  serverBackAt: number | null
  /** Epoch ms an established connection dropped, until it is re-established. */
  connectionLostAt: number | null
}

export interface ConnectionSliceActions {
  /**
   * Connect to the server. `spectator: true` opens an isolated, ephemeral session — it does NOT
   * reuse or overwrite the stored token/name — so a spectate deep-link in a second tab can't
   * collide with (or clobber) the user's real identity, and each spectate gets a fresh session
   * instead of the server restoring a previous (now-finished) spectating game.
   */
  connect: (playerName: string, options?: { spectator?: boolean; home?: boolean }) => void
  disconnect: () => void
  /** Skip the pending reconnect wait and try now. */
  retryConnection: () => void
  /** Show one of the player's own games in this tab, in place of any it was showing. */
  openTable: (gameSessionId: string) => void
  /** The scenario this tab was opened for is over: be the player themselves again. */
  leaveScenario: () => void
  /** The address moved on from the game {@link tableStatus} is about. */
  forgetTableStatus: () => void
  setPendingTournamentId: (lobbyId: string | null) => void
  setPendingSpectateGameId: (gameSessionId: string | null) => void
}

export type ConnectionSlice = ConnectionSliceState & ConnectionSliceActions

export const createConnectionSlice: SliceCreator<ConnectionSlice> = (set, get) => ({
  // Initial state
  connectionStatus: 'disconnected' as ConnectionStatus,
  playerId: null,
  sessionId: null,
  pendingTournamentId: null,
  pendingSpectateGameId: null,
  aiEnabled: false,
  availableSets: [],
  onlinePlayers: null,
  sessionReplaced: false,
  activeGames: [],
  isHomeTab: true,
  isSpectatorTab: false,
  tableStatus: null,
  serverRestart: loadServerRestart(),
  serverBackAt: null,
  connectionLostAt: null,

  // Actions
  connect: (playerName, options) => {
    const spectator = options?.spectator === true
    const { connectionStatus } = get()
    if (connectionStatus === 'connecting' || connectionStatus === 'connected') {
      return
    }

    set({ sessionReplaced: false, isSpectatorTab: spectator, ...(options?.home === false ? { isHomeTab: false } : {}) })

    const existingWs = getWebSocket()
    if (existingWs) {
      existingWs.disconnect()
    }

    // Store player name for reconnection — but never for an ephemeral spectator session, which
    // must not clobber the user's real identity.
    if (!spectator) {
      localStorage.setItem('argentum-player-name', playerName)
    }

    // Build message handlers from the full store
    const handlers = createMessageHandlers(set, get)
    const wrappedHandlers = import.meta.env.DEV
      ? createLoggingHandlers(handlers)
      : handlers

    // Sends the connect (auth) message over the current socket. Used on every (re)open,
    // and registered as the re-auth handler so a server NOT_CONNECTED error (server no
    // longer recognizes this socket, e.g. after a restart) recovers automatically.
    const sendAuth = () => {
      if (!spectator) adoptScenarioLink()
      // Spectator sessions connect tokenless (fresh identity every time) so a new spectate tab
      // never reconnects as an existing identity and gets its old spectating game restored.
      const token = spectator ? undefined : (playerToken() ?? undefined)
      // When signed in, the account's profile display name is the source of truth for the player's
      // name — prefer it over a (possibly stale) locally-stored name so games show the profile name.
      // The server is authoritative and re-applies this too, but sending it keeps the local UI aligned.
      const accountName = useAuthStore.getState().user?.displayName?.trim() || undefined
      const connectName = spectator
        ? playerName
        : (accountName ?? localStorage.getItem('argentum-player-name') ?? playerName)
      // Durable account token (magic-link login) links this session to the account for stats.
      const authToken = spectator ? undefined : (localStorage.getItem('argentum-auth') ?? undefined)
      if (spectator) {
        getWebSocket()?.send(createConnectMessage(connectName))
        return
      }
      // A game's own address says which game this tab is for. A tab playing one while the player looks
      // at another page keeps it too.
      const state = get()
      const gameSessionId = tableIdFromPath(window.location.pathname) ??
        (hasOwnGame(state) && !state.gameOverState ? state.sessionId : null)
      if (gameSessionId && gameSessionId !== state.sessionId) {
        // Any other game here isn't asked for, so it has to be opened again.
        set({ ...CLEARED_GAME, tableStatus: { gameId: gameSessionId, state: 'opening' } })
      }
      // A dev scenario link (`/?token=`) names a player but no game. Without a tab id the server puts
      // the connection straight into that player's game.
      const scenarioLink = isScenarioLink() && !gameSessionId
      getWebSocket()?.send(createConnectMessage(connectName, token, authToken,
        scenarioLink ? undefined : {
          connectionId: CONNECTION_ID,
          ...(gameSessionId ? { gameSessionId } : {}),
          ...(state.isHomeTab ? {} : { home: false }),
        }))
    }

    const ws = new GameWebSocket({
      url: getWebSocketUrl(),
      onMessage: createRandomPickGate((msg) => handleServerMessage(msg, wrappedHandlers), set, get),
      onStatusChange: (status) => {
        const wasConnected = get().connectionStatus === 'connected'
        set({
          connectionStatus: status,
          ...(status === 'connected'
            ? { connectionLostAt: null }
            : wasConnected && { connectionLostAt: Date.now() }),
        })
        if (status === 'connected' && getWebSocket()) {
          sendAuth()
          // The server is reachable again; an account lookup that failed while it was down can
          // now succeed.
          useAuthStore.getState().retryIfUnresolved()
        }
      },
      onClose: (code) => {
        if (code === CLOSE_SERVICE_RESTART) beginServerRestart(set, get, DEFAULT_RESTART_SECONDS)
      },
      onError: () => {
        // Browsers can fire error before close sets connectionLostAt. Let the existing
        // reconnect notice cover the whole interruption, including its grace period.
        const state = get()
        if (state.serverRestart || state.connectionLostAt != null ||
            (state.connectionStatus === 'connected' && hasLiveTable(state))) return
        state.setError({
          source: 'websocket',
          code: ErrorCode.INTERNAL_ERROR,
          message: 'WebSocket connection error',
          timestamp: Date.now(),
        })
      },
      shouldHeartbeat: () => hasLiveTable(get()),
      shouldResyncOnVisible: () => get().gameState != null && get().gameOverState == null,
    })

    setWebSocket(ws)
    setReauthHandler(sendAuth)
    // A reload mid-update restores the restart window; keep its pacing on the fresh socket.
    if (get().serverRestart) ws.setFixedRetryInterval(RESTART_RETRY_MS)
    ws.connect()
  },

  openTable: (gameSessionId) => {
    useTableTalkStore.getState().leavePostGame()
    // A game in progress here stays until the other one opens: the server may say no.
    set({ ...(get().gameOverState ? CLEARED_GAME : {}), tableStatus: { gameId: gameSessionId, state: 'opening' } })
    getWebSocket()?.send({ type: 'viewGame', gameSessionId })
  },

  forgetTableStatus: () => set({ tableStatus: null }),

  leaveScenario: () => {
    forgetScenario()
    getWebSocket()?.disconnect()
    setWebSocket(null)
    setReauthHandler(null)
    set({ connectionStatus: 'disconnected', connectionLostAt: null, playerId: null, activeGames: [], tableStatus: null })
    const name = useAuthStore.getState().user?.displayName?.trim() || localStorage.getItem('argentum-player-name')
    // Another tab may have the player's lobby. This one asks for it when they use its home screen.
    if (name) get().connect(name, { home: false })
  },

  disconnect: () => {
    const ws = getWebSocket()
    ws?.disconnect()
    setWebSocket(null)
    setReauthHandler(null)
    forgetPlayer()
    localStorage.removeItem('argentum-player-name')
    clearLobbyId()
    clearDeckState()
    set({
      sessionReplaced: false,
      activeGames: [],
      isHomeTab: true,
      tableStatus: null,
      connectionStatus: 'disconnected',
      connectionLostAt: null,
      playerId: null,
      sessionId: null,
      pendingTournamentId: null,
      pendingSpectateGameId: null,
      opponentName: null,
      gameState: null,
      legalActions: [],
      pendingDecision: null,
      mulliganState: null,
      waitingForOpponentMulligan: false,
      gameOverState: null,
      deckBuildingState: null,
      lobbyState: null,
      tournamentState: null,
    })
  },

  retryConnection: () => {
    getWebSocket()?.retryNow()
  },

  setPendingTournamentId: (lobbyId) => {
    set({ pendingTournamentId: lobbyId })
  },

  setPendingSpectateGameId: (gameSessionId) => {
    set({ pendingSpectateGameId: gameSessionId })
  },
})
