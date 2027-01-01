package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.ai.AiGameManager
import com.wingedsheep.gameserver.auth.AuthSupport
import com.wingedsheep.gameserver.auth.MagicLinkService
import com.wingedsheep.gameserver.friends.FriendPresenceBroadcaster
import org.springframework.beans.factory.ObjectProvider
import com.wingedsheep.gameserver.lobby.LobbyState
import com.wingedsheep.gameserver.lobby.mayExile
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.GameOverReason
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.gameserver.repository.LobbyRepository
import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.session.SessionRegistry
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.EntityId
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.WebSocketSession
import java.util.UUID
import java.util.concurrent.TimeUnit

@Component
class ConnectionHandler(
    private val sessionRegistry: SessionRegistry,
    private val gameRepository: GameRepository,
    private val lobbyRepository: LobbyRepository,
    private val sender: MessageSender,
    private val aiGameManager: AiGameManager,
    private val boosterGenerator: BoosterGenerator,
    private val tournamentResultSink: com.wingedsheep.gameserver.stats.TournamentResultSink,
    // Present only when accounts are enabled; resolved lazily so this handler stays usable without it.
    private val authSupport: ObjectProvider<AuthSupport>,
    private val magicLinkService: ObjectProvider<MagicLinkService>,
    private val friendPresenceBroadcaster: ObjectProvider<FriendPresenceBroadcaster>,
    private val restartNotice: com.wingedsheep.gameserver.session.ServerRestartNotice,
    private val seats: SeatConnections,
) {
    private val logger = LoggerFactory.getLogger(ConnectionHandler::class.java)

    /** Resolve the durable account id from a connect message's auth token, or null if absent/invalid. */
    private fun resolveAccountUserId(authToken: String?): UUID? =
        authToken?.let { authSupport.ifAvailable?.userOrNull(it)?.userId }

    /**
     * Link the signed-in account (if any) behind [authToken] to [identity]: stamp its [userId] and
     * adopt the account's current profile display name as the identity's player name. The server is
     * authoritative over the display name for signed-in players — the client-sent name is only a
     * fallback for guests — so games use the name the player set on their profile, not a stale name
     * carried over from a guest session. No-op when accounts are disabled or the token is
     * absent/invalid (guest play keeps its connect name).
     */
    private fun linkAccount(identity: PlayerIdentity, authToken: String?) {
        val userId = resolveAccountUserId(authToken) ?: return
        identity.userId = userId
        val user = magicLinkService.ifAvailable?.findUser(userId) ?: return
        user.displayName.takeIf { it.isNotBlank() }?.let { identity.playerName = it }
        identity.avatar = user.avatar
    }

    /** Tell a signed-in identity's friends that its visible-online state changed (no-op for guests). */
    private fun broadcastFriendPresence(identity: PlayerIdentity) {
        identity.userId?.let { friendPresenceBroadcaster.ifAvailable?.broadcastOwnPresence(it) }
    }

    /** Client IP captured by [RemoteIpHandshakeInterceptor] into the handshake session attributes. */
    private fun clientIpOf(session: WebSocketSession): String? =
        session.attributes[com.wingedsheep.gameserver.websocket.RemoteIpHandshakeInterceptor.CLIENT_IP_ATTR] as? String

    private fun buildAvailableSetsList() = boosterGenerator.availableSets.values.map { config ->
        ServerMessage.AvailableSet(
            code = config.setCode,
            name = config.setName,
            partial = !config.fullyImplemented,
            extensionSet = config.extensionSet,
            block = config.block,
            implementedCount = config.distinctCardCount,
            releaseDate = config.releaseDate,
            products = config.extraCardsByProduct.map { (id, cards) ->
                ServerMessage.SetProduct(id, cards.size)
            },
        )
    }

    fun handleConnect(session: WebSocketSession, message: ClientMessage.Connect) {
        if (sessionRegistry.getPlayerSession(session.id) != null) {
            sender.sendError(session, ErrorCode.ALREADY_CONNECTED, "Already connected")
            return
        }

        val token = message.token
        logger.info("Connect request from ${message.playerName}, token: ${token?.take(8) ?: "none"}...")
        if (token != null) {
            val existingIdentity = sessionRegistry.getIdentityByToken(token)
            logger.info("Token lookup result: ${if (existingIdentity != null) "found identity for ${existingIdentity.playerName}" else "no identity found"}")
            if (existingIdentity != null) {
                // Re-link the account in case the player signed in (or changed their display name)
                // since their last connect — this also refreshes the identity's name from the profile.
                linkAccount(existingIdentity, message.authToken)
                // Refresh the IP — the player may be reconnecting from a different network.
                clientIpOf(session)?.let { existingIdentity.clientIp = it }
                handleReconnect(session, existingIdentity, message)
                return
            }
        }

        val playerId = EntityId.generate()
        val identity = PlayerIdentity(
            playerId = playerId,
            playerName = message.playerName
        ).apply {
            // Adopt the signed-in account's profile name (if any) before the identity is used for a
            // game; falls back to the client-sent name for guests.
            linkAccount(this, message.authToken)
            clientIp = clientIpOf(session)
        }

        val playerSession = PlayerSession(
            webSocketSession = session,
            playerId = playerId,
            playerName = identity.playerName,
            avatar = identity.avatar,
        )

        sessionRegistry.register(identity, session, playerSession, message.connectionId)

        logger.info("Player connected: ${identity.playerName} (${playerId.value}), token: ${identity.token.take(8)}...")
        sender.send(session, ServerMessage.Connected(
            playerId.value,
            identity.token,
            aiEnabled = aiGameManager.isEnabled,
            availableSets = buildAvailableSetsList()
        ))
        message.gameSessionId?.let { sender.send(session, ServerMessage.GameUnavailable(it)) }
        broadcastOnlinePlayersCount()
        broadcastFriendPresence(identity)
    }

    private fun broadcastOnlinePlayersCount() {
        val identities = sessionRegistry.getAllIdentities()
        val count = identities.count { !it.isAi && it.isConnected }
        val msg = ServerMessage.OnlinePlayersCount(count)
        identities.forEach { identity ->
            if (!identity.isAi) identity.openSockets().forEach { sender.send(it, msg) }
        }
    }

    /**
     * A known player connects: a new tab, or one they already had that refreshed or lost its network.
     *
     * A tab opened for one of their games (its URL names it) just shows that game, and one that says it
     * isn't home shows none. Any other is the home tab, of which there is one: it takes over from the previous home tab, unless that one is
     * showing an unfinished game, which stays open as a game tab.
     */
    private fun handleReconnect(session: WebSocketSession, identity: PlayerIdentity, message: ClientMessage.Connect) {
        logger.info("Player reconnecting: ${identity.playerName} (${identity.playerId.value})")

        val requestedGame = message.gameSessionId?.let { seats.liveGame(identity, it) }
        val replaced: List<WebSocketSession>
        synchronized(identity.seatLock) {
            val sameTab = identity.tabs().filter { message.connectionId != null && it.connectionId == message.connectionId }
            sameTab.forEach { if (identity.webSocketSession?.id == it.socket.id) identity.webSocketSession = null }
            // With no home tab open, the tab of a tournament match doubles as one, as it does for a
            // player who never opens a second tab.
            val takesHome = message.gameSessionId == null && message.home || requestedGame != null &&
                identity.webSocketSession?.isOpen != true && isGameOfCurrentLobby(identity, requestedGame)
            val previousHome = if (takesHome) takeHome(session, identity, keepGameTab = message.connectionId != null) else null
            replaced = sameTab.map { it.socket } + listOfNotNull(previousHome)
            replaced.forEach {
                identity.removeTab(it.id)
                sessionRegistry.removeByWsId(it.id)
            }
            identity.addTab(session, message.connectionId)
            sessionRegistry.mapWsToToken(session.id, identity.token)
            sessionRegistry.setPlayerSession(session.id, identity.toPlayerSession(session))
        }
        replaced.forEach(::closeReplaced)

        identity.disconnectTimer?.cancel(false)
        identity.disconnectTimer = null
        val wasDisconnectedFromTournament = identity.disconnectExpiresAt != null
        identity.disconnectExpiresAt = null

        // Broadcast reconnection to tournament lobby
        if (wasDisconnectedFromTournament) {
            val lobbyId = identity.currentLobbyId
            if (lobbyId != null) {
                val lobby = lobbyRepository.findLobbyById(lobbyId)
                if (lobby != null) {
                    val msg = ServerMessage.TournamentPlayerReconnected(
                        playerId = identity.playerId.value,
                        playerName = identity.playerName
                    )
                    lobby.players.forEach { (_, playerState) ->
                        val ws = playerState.identity.webSocketSession
                        if (ws != null && ws.isOpen) sender.send(ws, msg)
                    }
                    for ((_, spectatorIdentity) in lobby.spectators) {
                        val ws = spectatorIdentity.webSocketSession
                        if (ws != null && ws.isOpen) sender.send(ws, msg)
                    }
                }
            }
        }

        val playerSession = sessionRegistry.getPlayerSession(session.id) ?: return
        val isHome = identity.webSocketSession?.id == session.id
        when {
            isHome -> sendHome(session, identity, playerSession, requestedGame, resumeGame = message.connectionId == null)
            requestedGame != null -> {
                sendReconnected(session, identity, "game", requestedGame.sessionId, requestedGame)
                seats.open(session, identity, playerSession, requestedGame)
                seats.resume(session, identity, requestedGame)
            }
            else -> {
                sendReconnected(session, identity, null, null)
                message.gameSessionId?.let { sender.send(session, ServerMessage.GameUnavailable(it)) }
            }
        }
        seats.startMissingAwayTimers(identity)
        broadcastOnlinePlayersCount()
        broadcastFriendPresence(identity)
    }

    /**
     * Make [session] the home tab. Returns the previous one's socket when it has to close, or null when
     * there was none or [keepGameTab] lets it stay open on the unfinished game it is showing. A client
     * that doesn't tell its tabs apart can't have two, so it passes false.
     */
    private fun takeHome(session: WebSocketSession, identity: PlayerIdentity, keepGameTab: Boolean): WebSocketSession? {
        val previous = identity.webSocketSession?.takeIf { it.id != session.id }
        identity.webSocketSession = session
        if (previous == null || (keepGameTab && previous.isOpen && seats.gameShownOn(previous, identity) != null)) return null
        return previous
    }

    /** Tell a tab another one took over from it, and close it, so it doesn't fight for the session. */
    private fun closeReplaced(socket: WebSocketSession) {
        if (!socket.isOpen) return
        sender.send(socket, ServerMessage.SessionReplaced)
        runCatching { socket.close(CloseStatus.NORMAL) }
    }

    private fun isGameOfCurrentLobby(identity: PlayerIdentity, game: GameSession): Boolean {
        val lobbyId = identity.currentLobbyId ?: return true
        return gameRepository.getLobbyForGame(game.sessionId) == lobbyId
    }

    private fun sendReconnected(
        session: WebSocketSession,
        identity: PlayerIdentity,
        context: String?,
        contextId: String?,
        game: GameSession? = null,
    ) {
        logger.info("Sending Reconnected message: context=$context, contextId=$contextId, games=${identity.gameSessionIds}")
        // The account may have been linked on this very connect, so note its avatar first.
        game?.rememberAvatar(identity.toPlayerSession(session))
        sender.send(session, ServerMessage.Reconnected(
            playerId = identity.playerId.value,
            token = identity.token,
            context = context,
            contextId = contextId,
            aiEnabled = aiGameManager.isEnabled,
            availableSets = buildAvailableSetsList(),
            players = game?.seatInfos(identity.playerId).orEmpty(),
        ))
    }

    /**
     * Send the home tab the lobby or tournament the player is in. Outside one it shows [game], or with
     * [resumeGame] the player's current game; otherwise their games wait for a tab to open them.
     */
    private fun sendHome(
        session: WebSocketSession,
        identity: PlayerIdentity,
        playerSession: PlayerSession,
        game: GameSession?,
        resumeGame: Boolean,
    ) {
        val lobbyId = identity.currentLobbyId
        val lobbyContext = when (lobbyId?.let { lobbyRepository.findLobbyById(it) }?.state) {
            null -> null
            LobbyState.WAITING_FOR_PLAYERS -> "lobby"
            LobbyState.DRAFTING -> "drafting"
            LobbyState.DECK_BUILDING -> "deckBuilding"
            LobbyState.TOURNAMENT_ACTIVE, LobbyState.TOURNAMENT_COMPLETE -> "tournament"
        }
        if (lobbyContext != null) {
            sendReconnected(session, identity, lobbyContext, lobbyId)
            // A tab about to show a game isn't watching another table, whatever the last home tab did.
            if (game != null) stopSpectatingCallback?.invoke(identity)
            lobbyReconnectCallback?.invoke(session, identity, playerSession, lobbyId!!)
            if (game != null && seats.gameShownOn(session, identity) == null) openHere(session, identity, playerSession, game)
            return
        }

        val gameToShow = game ?: if (resumeGame && lobbyId == null) seats.liveGames(identity).lastOrNull() else null
        sendReconnected(session, identity, gameToShow?.let { "game" }, gameToShow?.sessionId, gameToShow)
        if (gameToShow != null) {
            seats.open(session, identity, playerSession, gameToShow)
            seats.resume(session, identity, gameToShow)
            return
        }
        // If the lobby is gone the callback answers QuickGameLobbyClosed.
        identity.currentQuickGameLobbyId?.let { quickGameLobbyReconnectCallback?.invoke(session, identity.playerId, it) }
    }

    private fun openHere(session: WebSocketSession, identity: PlayerIdentity, playerSession: PlayerSession, game: GameSession) {
        // Open first: once the tab is told, nothing of a game it was showing before may still arrive.
        seats.open(session, identity, playerSession, game)
        sender.send(session, ServerMessage.GameOpened(game.sessionId, game.seatInfos(identity.playerId)))
        seats.resume(session, identity, game)
    }

    /** Switch this tab to one of the player's games. */
    fun handleViewGame(session: WebSocketSession, message: ClientMessage.ViewGame) {
        val identity = sessionRegistry.getIdentityByWsId(session.id)
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (identity == null || playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val game = seats.liveGame(identity, message.gameSessionId)
        if (game == null) {
            sender.send(session, ServerMessage.GameUnavailable(message.gameSessionId))
            return
        }
        openHere(session, identity, playerSession, game)
    }

    /** Switch this tab to the player's lobby. A game it is showing stays with it until it opens another. */
    fun handleViewHome(session: WebSocketSession) {
        val identity = sessionRegistry.getIdentityByWsId(session.id)
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (identity == null || playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val replaced = synchronized(identity.seatLock) {
            takeHome(session, identity, keepGameTab = true)?.also {
                identity.removeTab(it.id)
                sessionRegistry.removeByWsId(it.id)
            }
        }
        replaced?.let(::closeReplaced)
        sendHome(session, identity, playerSession, game = null, resumeGame = false)
        seats.startMissingAwayTimers(identity)
    }

    fun handleDisconnect(session: WebSocketSession) {
        // A restart closes every socket at once. Those players are coming back to the same games
        // once the server is up, so don't start abandonment timers or tell opponents they left.
        if (restartNotice.isShuttingDown) return

        val (token, playerSession) = sessionRegistry.removeByWsId(session.id)

        if (token != null) {
            val identity = sessionRegistry.getIdentityByToken(token)
            if (identity != null) {
                // If the identity was replaced by preRegisterIdentity (e.g., new E2E scenario
                // with the same token), the playerId will differ. Skip disconnect logic to avoid
                // setting timers on the new identity.
                if (playerSession != null && identity.playerId != playerSession.playerId) {
                    logger.info("Identity for token ${token.take(8)} was replaced (different player), ignoring stale disconnect")
                    return
                }

                val stillOnline = synchronized(identity.seatLock) {
                    identity.removeTab(session.id)
                    if (identity.webSocketSession?.id == session.id) identity.webSocketSession = null
                    identity.isConnected
                }
                // The seats this socket was playing go away whatever else is open. A tab that already
                // reconnected took its seat with it, so a late close of its old socket changes nothing.
                seats.leaveSeats(session, identity)
                if (stillOnline) {
                    logger.info("${identity.playerName} closed a tab; still online in another")
                    return
                }

                // Use longer grace period for tournament players
                val lobbyId = identity.currentLobbyId
                val lobby = if (lobbyId != null) lobbyRepository.findLobbyById(lobbyId) else null
                val isInTournament = lobby?.state == LobbyState.TOURNAMENT_ACTIVE
                val gracePeriodMinutes = if (isInTournament) {
                    sessionRegistry.tournamentDisconnectGracePeriodMinutes
                } else {
                    sessionRegistry.disconnectGracePeriodMinutes
                }

                logger.info("Player disconnected: ${identity.playerName} (starting ${gracePeriodMinutes}m grace period, tournament=$isInTournament)")
                broadcastOnlinePlayersCount()
                broadcastFriendPresence(identity)

                val gracePeriodSeconds = gracePeriodMinutes * 60
                synchronized(identity.seatLock) {
                    // Back already: the reconnect found no timer to cancel, so don't start one now.
                    if (identity.isConnected) return
                    identity.disconnectExpiresAt = System.currentTimeMillis() + gracePeriodSeconds * 1000
                    identity.disconnectTimer = sessionRegistry.disconnectScheduler.schedule({
                        handleDisconnectTimeout(token)
                    }, gracePeriodMinutes, TimeUnit.MINUTES)
                }

                // Broadcast to tournament lobby so other players can see disconnect + add time
                if (isInTournament) {
                    val msg = ServerMessage.TournamentPlayerDisconnected(
                        playerId = identity.playerId.value,
                        playerName = identity.playerName,
                        secondsRemaining = gracePeriodSeconds.toInt()
                    )
                    lobby.players.forEach { (_, playerState) ->
                        val ws = playerState.identity.webSocketSession
                        if (ws != null && ws.isOpen) sender.send(ws, msg)
                    }
                    for ((_, spectatorIdentity) in lobby.spectators) {
                        val ws = spectatorIdentity.webSocketSession
                        if (ws != null && ws.isOpen) sender.send(ws, msg)
                    }
                }

                if (lobby != null) broadcastLobbyUpdate(lobby)
                return
            }
        }

        if (playerSession != null) {
            logger.info("Player disconnected (no identity): ${playerSession.playerName}")
            legacyHandleDisconnect(playerSession)
        }
    }

    private fun handleDisconnectTimeout(token: String) {
        // Re-check connectivity before removing — handles race where player reconnected
        // after the disconnect timer was scheduled but before handleReconnect cancelled it.
        val preCheckIdentity = sessionRegistry.getIdentityByToken(token)
        if (preCheckIdentity?.isConnected == true) {
            logger.info("Disconnect timeout for ${preCheckIdentity.playerName} — player is connected, skipping abandonment")
            return
        }
        // If the identity's disconnect timer was cleared (e.g. by preRegisterIdentity replacing
        // the old identity), this timer is stale — skip to avoid removing a newer identity.
        if (preCheckIdentity != null && preCheckIdentity.disconnectExpiresAt == null) {
            logger.info("Disconnect timeout for token ${token.take(8)}... — identity was replaced (no disconnectExpiresAt), skipping")
            return
        }

        val identity = sessionRegistry.removeIdentity(token) ?: return

        logger.info("Disconnect timeout for ${identity.playerName} — treating as abandonment")

        val lobbyId = identity.currentLobbyId
        if (lobbyId != null) {
            val lobby = lobbyRepository.findLobbyById(lobbyId)
            if (lobby != null) {
                when (lobby.state) {
                    LobbyState.WAITING_FOR_PLAYERS, LobbyState.DRAFTING, LobbyState.DECK_BUILDING -> {
                        if (vacateDraftSeatCallback?.invoke(lobby, identity.playerId) != true) {
                            lobby.removePlayer(identity.playerId)
                        }
                        // `removePlayer` only really removes while WAITING_FOR_PLAYERS; during a draft
                        // or deck building it keeps the seat so the player can rejoin. A bracket can
                        // already exist by then (it is created early, for matchups), so when the seat
                        // *is* gone its scheduled matches have to be forfeited — otherwise nothing can
                        // ever start them and they block every opponent behind them.
                        if (!lobby.players.containsKey(identity.playerId)) {
                            handleAbandonCallback?.invoke(lobbyId, identity.playerId)
                        }
                        // Only AI seats left while still gathering players: nobody can start it.
                        if (lobby.playerCount == 0 || lobby.isAbandonedByHumans) {
                            lobby.vacateSeats().forEach { sessionRegistry.removeIdentity(it.token) }
                            tournamentResultSink.recordAbandoned(lobbyId)
                            lobbyRepository.removeLobby(lobbyId)
                            lobbyRepository.removeTournament(lobbyId)
                        } else {
                            broadcastLobbyUpdate(lobby)
                        }
                    }
                    LobbyState.TOURNAMENT_ACTIVE -> {
                        // Handle abandon under the per-lobby lock to avoid racing
                        // with handleReadyForNextRound and handleRoundComplete
                        handleAbandonCallback?.invoke(lobbyId, identity.playerId)
                    }
                    LobbyState.TOURNAMENT_COMPLETE -> {}
                }
            }
        }

        seats.liveGames(identity).forEach { seats.forfeit(it, identity.playerId) }
        identity.cancelAwayTimers()
    }

    /**
     * Handle a request from a tournament player to add 5 minutes to a disconnected
     * player's timer, giving them more time to reconnect.
     */
    fun handleAddDisconnectTime(session: WebSocketSession, message: ClientMessage.AddDisconnectTime) {
        val targetPlayerId = EntityId(message.playerId)

        // Find the disconnected player's identity by scanning tokens
        var targetIdentity: PlayerIdentity? = null
        var targetToken: String? = null
        sessionRegistry.forEachIdentity { token, identity ->
            if (identity.playerId == targetPlayerId && identity.disconnectExpiresAt != null) {
                targetIdentity = identity
                targetToken = token
            }
        }

        val identity = targetIdentity ?: return
        val token = targetToken ?: return

        // Cancel old timer
        identity.disconnectTimer?.cancel(false)

        // Extend by 5 minutes
        val addedMs = ADD_DISCONNECT_TIME_SECONDS * 1000L
        val newExpiresAt = (identity.disconnectExpiresAt ?: System.currentTimeMillis()) + addedMs
        identity.disconnectExpiresAt = newExpiresAt
        val remainingMs = newExpiresAt - System.currentTimeMillis()
        val remainingSeconds = (remainingMs / 1000).coerceAtLeast(0).toInt()

        // Schedule new timer
        identity.disconnectTimer = sessionRegistry.disconnectScheduler.schedule({
            handleDisconnectTimeout(token)
        }, remainingMs, TimeUnit.MILLISECONDS)

        logger.info("Added ${ADD_DISCONNECT_TIME_SECONDS}s to disconnect timer for ${identity.playerName} (${remainingSeconds}s remaining)")

        // Broadcast updated timer to lobby
        val lobbyId = identity.currentLobbyId ?: return
        val lobby = lobbyRepository.findLobbyById(lobbyId) ?: return

        val msg = ServerMessage.TournamentPlayerDisconnected(
            playerId = identity.playerId.value,
            playerName = identity.playerName,
            secondsRemaining = remainingSeconds
        )
        lobby.players.forEach { (_, playerState) ->
            val ws = playerState.identity.webSocketSession
            if (ws != null && ws.isOpen) sender.send(ws, msg)
        }
        for ((_, spectatorIdentity) in lobby.spectators) {
            val ws = spectatorIdentity.webSocketSession
            if (ws != null && ws.isOpen) sender.send(ws, msg)
        }
    }

    /**
     * Handle a request to kick a disconnected tournament player.
     * Only allowed after the player has been disconnected for 2+ minutes.
     */
    fun handleKickPlayer(session: WebSocketSession, message: ClientMessage.KickPlayer) {
        val targetPlayerId = EntityId(message.playerId)

        var targetIdentity: PlayerIdentity? = null
        var targetToken: String? = null
        sessionRegistry.forEachIdentity { token, identity ->
            if (identity.playerId == targetPlayerId && identity.disconnectExpiresAt != null) {
                targetIdentity = identity
                targetToken = token
            }
        }

        val identity = targetIdentity ?: return
        val token = targetToken ?: return

        // Check minimum disconnect time (2 minutes)
        val disconnectedAt = identity.disconnectExpiresAt?.let { expiresAt ->
            // Original disconnect time = expiresAt - original grace period
            // But we can't know the original grace. Instead, track elapsed time differently.
            // Since we store disconnectExpiresAt, just check: has enough time passed?
            val lobbyId = identity.currentLobbyId
            val lobby = if (lobbyId != null) lobbyRepository.findLobbyById(lobbyId) else null
            val isInTournament = lobby?.state == LobbyState.TOURNAMENT_ACTIVE
            val originalGracePeriodMs = (if (isInTournament) sessionRegistry.tournamentDisconnectGracePeriodMinutes else sessionRegistry.disconnectGracePeriodMinutes) * 60 * 1000
            val remainingMs = expiresAt - System.currentTimeMillis()
            val elapsedMs = originalGracePeriodMs - remainingMs
            elapsedMs
        } ?: return

        if (disconnectedAt < KICK_MINIMUM_DISCONNECT_SECONDS * 1000L) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Player must be disconnected for at least 2 minutes before kicking")
            return
        }

        logger.info("Player ${identity.playerName} kicked from tournament by vote")

        // Cancel existing timers and immediately trigger timeout
        identity.disconnectTimer?.cancel(false)
        identity.disconnectTimer = null
        identity.cancelAwayTimers()

        handleDisconnectTimeout(token)
    }

    private fun legacyHandleDisconnect(playerSession: PlayerSession) {
        val gameSessionId = playerSession.currentGameSessionId ?: return

        val gameSession = gameRepository.findById(gameSessionId)
        if (gameSession != null) {
            // Anonymous (no-identity) disconnect path — these games are always 2-player.
            val opponentId = gameSession.getOpponentIds(playerSession.playerId).firstOrNull()
            if (opponentId != null) {
                val opponentSession = gameSession.getPlayerSession(opponentId)
                if (opponentSession?.isConnected == true) {
                    sender.send(
                        opponentSession.webSocketSession,
                        ServerMessage.GameOver(opponentId, GameOverReason.DISCONNECTION, winnerIds = listOf(opponentId))
                    )
                }
            }
            gameRepository.remove(gameSessionId)
        }

        val sealedSession = lobbyRepository.findSealedSessionById(gameSessionId)
        if (sealedSession != null) {
            val opponentId = sealedSession.getOpponentId(playerSession.playerId)
            if (opponentId != null) {
                val opponentPlayerSession = sealedSession.getPlayerSession(opponentId)
                if (opponentPlayerSession?.isConnected == true) {
                    sender.send(
                        opponentPlayerSession.webSocketSession,
                        ServerMessage.Error(ErrorCode.GAME_NOT_FOUND, "Opponent disconnected")
                    )
                }
            }
            lobbyRepository.removeSealedSession(gameSessionId)
        }
    }

    private fun broadcastLobbyUpdate(lobby: com.wingedsheep.gameserver.lobby.TournamentLobby) {
        lobby.players.forEach { (playerId, playerState) ->
            if (lobby.isSeatVacant(playerId)) return@forEach
            val ws = playerState.identity.webSocketSession
            if (ws != null && ws.isOpen) {
                sender.sendLatest(ws) { lobby.buildLobbyUpdate(playerId) }
            }
        }
    }

    // Callbacks set by GameWebSocketHandler to avoid circular dependencies
    var sendActiveMatchesToPlayerCallback: ((PlayerIdentity, WebSocketSession) -> Unit)? = null
    var handleAbandonCallback: ((String, EntityId) -> Unit)? = null
    /** Returns false when the lobby has no draft seat to keep, so the player is removed the usual way. */
    var vacateDraftSeatCallback: ((com.wingedsheep.gameserver.lobby.TournamentLobby, EntityId) -> Boolean)? = null
    var stopSpectatingCallback: ((PlayerIdentity) -> Unit)? = null
    var restoreSpectatingCallback: ((PlayerIdentity, PlayerSession, WebSocketSession, String) -> Unit)? = null
    var lobbyReconnectCallback: ((WebSocketSession, PlayerIdentity, PlayerSession, String) -> Unit)? = null
    var quickGameLobbyReconnectCallback: ((WebSocketSession, EntityId, String) -> Unit)? = null

    companion object {
        /** Time in seconds added per "Add Time" click */
        const val ADD_DISCONNECT_TIME_SECONDS = 60

        /** Minimum seconds a player must be disconnected before they can be kicked */
        const val KICK_MINIMUM_DISCONNECT_SECONDS = 120

        fun cardToSealedCardInfo(card: com.wingedsheep.sdk.model.CardDefinition): ServerMessage.SealedCardInfo {
            val backFace = card.backFace
            return ServerMessage.SealedCardInfo(
                name = card.name,
                // A split card's halves side by side, as printed; the client renders the slash. Null
                // when the card has no cost.
                manaCost = card.printedManaCost.ifBlank { null },
                typeLine = card.typeLine.toString(),
                rarity = card.metadata.rarity.name,
                imageUri = card.metadata.imageUri,
                power = card.creatureStats?.basePower,
                toughness = card.creatureStats?.baseToughness,
                oracleText = if (card.oracleText.isBlank()) null else card.oracleText,
                rulings = card.metadata.rulings.map { ServerMessage.SealedRuling(it.date, it.text) },
                isDoubleFaced = backFace != null,
                backFaceName = backFace?.name,
                backFaceTypeLine = backFace?.typeLine?.toString(),
                backFaceOracleText = backFace?.oracleText?.takeIf { it.isNotBlank() },
                backFaceImageUri = backFace?.metadata?.imageUri,
                colorIdentity = card.colorIdentity.map { it.name },
                setCode = card.setCode,
                collectorNumber = card.metadata.collectorNumber,
                layout = card.layout.name,
                isLandscape = card.isLandscapePrint,
                cmc = card.cmc,
                keywords = card.keywords.map { it.name }.sorted(),
                canBeCommander = com.wingedsheep.sdk.model.CommanderEligibility.isLegalCommander(card),
                partnerAbilities = com.wingedsheep.sdk.model.CommanderEligibility.partnerKinds(card).map { it.description },
                commanderIdentityException = com.wingedsheep.sdk.model.CommanderEligibility.identityException(card),
                conspiracy = card.script.conspiracy,
                draftAbility = card.script.draftAbility,
                pregameExile = DraftAbility.entries.filter { it.mayExile(card) }.map { it.name },
            )
        }
    }
}
