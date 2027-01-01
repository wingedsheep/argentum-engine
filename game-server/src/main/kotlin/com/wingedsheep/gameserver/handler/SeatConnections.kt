package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.config.GameProperties
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.gameserver.session.DetachedSocket
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.session.SessionRegistry
import com.wingedsheep.sdk.model.EntityId
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketSession
import java.util.concurrent.TimeUnit

/**
 * Which browser tab is showing which of a player's games.
 *
 * A player can be in several games at once, each in its own tab. Two facts record that, and this is
 * the only place that changes them together: the game's seat holds the socket its updates go to
 * ([GameSession.getPlayerSession]), and the socket's own [PlayerSession.currentGameSessionId] says
 * which game its actions are for. A tab shows at most one game, and a game is shown by at most one
 * tab: opening it in a second tab moves it there.
 *
 * A seat no tab is showing is *away*. It has [AWAY_SECONDS] to be opened before it concedes, and the
 * rest of the table is told so — the same whether the player closed the tab, lost their connection,
 * or opened something else in it. The timer belongs to the seat, so a player who closes one game's
 * tab keeps playing in the others.
 */
@Component
class SeatConnections(
    private val sessionRegistry: SessionRegistry,
    private val gameRepository: GameRepository,
    private val sender: MessageSender,
    private val gameProperties: GameProperties,
) {
    private val logger = LoggerFactory.getLogger(SeatConnections::class.java)

    /** Concede an away seat whose time ran out. Wired by GameWebSocketHandler. */
    var forfeitCallback: ((GameSession, EntityId) -> Unit)? = null

    /** Push the current state to the whole table, running any auto-passes. Wired by GameWebSocketHandler. */
    var broadcastStateUpdateCallback: ((GameSession) -> Unit)? = null

    /** The unfinished games [identity] still has a seat in. */
    fun liveGames(identity: PlayerIdentity): List<GameSession> =
        identity.gameSessionIds.mapNotNull { gameRepository.findById(it) }
            .filterNot { it.isGameOver() || it.isOut(identity.playerId) }

    fun liveGame(identity: PlayerIdentity, gameSessionId: String): GameSession? =
        liveGames(identity).firstOrNull { it.sessionId == gameSessionId }

    /** Whether [identity] has as many unfinished games as one player may. */
    fun isAtGameLimit(identity: PlayerIdentity): Boolean =
        !identity.isAi && liveGames(identity).size >= gameProperties.maxGamesPerPlayer

    val gameLimitMessage: String
        get() = "You already have ${gameProperties.maxGamesPerPlayer} unfinished " +
            (if (gameProperties.maxGamesPerPlayer == 1) "game" else "games") + ". Finish one before starting another."

    /** Tell [socket] when its player can't start another game. Returns whether they were refused. */
    fun refuseAtGameLimit(socket: WebSocketSession): Boolean {
        val identity = sessionRegistry.getIdentityByWsId(socket.id) ?: return false
        if (!isAtGameLimit(identity)) return false
        sender.sendError(socket, ErrorCode.INVALID_ACTION, gameLimitMessage)
        return true
    }

    /** The unfinished game [socket] is showing for [identity], or null. */
    fun gameShownOn(socket: WebSocketSession, identity: PlayerIdentity): GameSession? =
        liveGames(identity).firstOrNull { it.getPlayerSession(identity.playerId)?.webSocketSession?.id == socket.id }

    /** Whether one of the player's tabs other than [socket] has [game] open. */
    fun isOpenInAnotherTab(game: GameSession, identity: PlayerIdentity, socket: WebSocketSession): Boolean =
        isShown(game, identity) && game.getPlayerSession(identity.playerId)?.webSocketSession?.id != socket.id

    private fun isShown(game: GameSession, identity: PlayerIdentity): Boolean {
        val seat = game.getPlayerSession(identity.playerId) ?: return false
        // A socket being replaced is unregistered before it finishes closing.
        return seat.isConnected && sessionRegistry.getPlayerSession(seat.webSocketSession.id) != null
    }

    /**
     * Show [game] in [socket]'s tab. The tab leaves any other game it was showing, and any other tab
     * showing this game gives it up. Does nothing for a tab that was itself replaced meanwhile: its
     * connection is gone, and would take the game away from the tab that has it.
     */
    fun open(socket: WebSocketSession, identity: PlayerIdentity, playerSession: PlayerSession, game: GameSession) {
        val left: List<GameSession>
        val previous: WebSocketSession?
        val wasAway: Boolean
        synchronized(identity.seatLock) {
            if (sessionRegistry.getPlayerSession(socket.id) !== playerSession) return
            left = vacate(socket, identity, except = game.sessionId)
            previous = game.getPlayerSession(identity.playerId)?.webSocketSession
                ?.takeIf { it.id != socket.id && it.isOpen }
            game.associatePlayer(playerSession)
            // A player who is out of a game that plays on can keep watching from their seat.
            if (game.isOut(identity.playerId)) identity.watchedGameIds += game.sessionId else identity.joinGame(game.sessionId)
            wasAway = cancelAwayTimer(identity, game.sessionId)
            previous?.let { clearTab(it, game.sessionId) }
        }
        previous?.let { sender.send(it, ServerMessage.GameOpenedElsewhere(game.sessionId)) }
        left.forEach { announceAway(it, identity.playerId) }
        if (wasAway) sendToOtherSeats(game, identity.playerId, ServerMessage.OpponentReconnected)
        sendActiveGames(identity)
    }

    /** Send [socket] everything it needs to pick [game] up where it stands. Call after [open]. */
    fun resume(socket: WebSocketSession, identity: PlayerIdentity, game: GameSession) {
        val playerId = identity.playerId
        // A seat that started away misses the start of its game. Its client sets the game up on this
        // message (stops, priority mode), so it gets it the first time it is here, and only then.
        val choosingHand = game.isStarted && game.isMulliganPhase && !game.hasMulliganComplete(playerId)
        if (choosingHand && game.welcomedSeats.add(playerId)) {
            sender.send(socket, ServerMessage.GameStarted(game.seatInfos(playerId)))
        }
        // Spectator joins/leaves only push to currently-connected players, so a mid-game reconnect
        // would otherwise see count = 0 until the next change.
        sender.send(socket, game.spectatorCountMessage())
        awaySecondsOfOtherSeat(game, playerId)?.let { sender.send(socket, ServerMessage.OpponentDisconnected(it)) }
        if (!game.isStarted) return
        when {
            game.isAwaitingBottomCards(playerId) ->
                game.getChooseBottomCardsMessage(playerId)?.let { sender.send(socket, it) }
            game.isMulliganPhase && !game.hasMulliganComplete(playerId) ->
                sender.send(socket, game.getMulliganDecision(playerId))
            game.isMulliganPhase -> sender.send(socket, ServerMessage.WaitingForOpponentMulligan)
            else -> {
                // Clear the delta cache so this tab gets a full state, then broadcast rather than
                // send, which also runs the auto-pass loop for both players.
                game.clearLastSentState(playerId)
                broadcastStateUpdateCallback?.invoke(game)
            }
        }
    }

    /** [socket] closed, or is about to play something else: every game it was showing is away. */
    fun leaveSeats(socket: WebSocketSession, identity: PlayerIdentity) {
        val left = synchronized(identity.seatLock) { vacate(socket, identity, except = null) }
        left.forEach { announceAway(it, identity.playerId) }
        if (left.isNotEmpty()) sendActiveGames(identity)
    }

    /**
     * Start the away timer on every game no tab is showing that doesn't have one yet: a game restored
     * after a server restart, or one whose tab was replaced by a tab that opened something else. The
     * last step of every connect, so it also gives the new tab its list of games.
     */
    fun startMissingAwayTimers(identity: PlayerIdentity) {
        val away = synchronized(identity.seatLock) {
            liveGames(identity)
                .filter { it.isStarted && !identity.awayTimers.containsKey(it.sessionId) && !isShown(it, identity) }
                .onEach { startAwayTimer(identity, it) }
        }
        away.forEach { announceAway(it, identity.playerId) }
        sendActiveGames(identity)
    }

    /** Send every tab of [identity] the games they still have going. */
    private fun sendActiveGames(identity: PlayerIdentity) {
        if (identity.isAi) return
        // Held across the sends, so two changes at once can't arrive in the wrong order.
        synchronized(identity.activeGamesLock) {
            val now = System.currentTimeMillis()
            val games = liveGames(identity).filter { it.isStarted }.map { game ->
                ServerMessage.ActiveGame(
                    gameSessionId = game.sessionId,
                    opponentNames = game.getOpponentIds(identity.playerId).mapNotNull { playerName(game, it) },
                    lobbyId = gameRepository.getLobbyForGame(game.sessionId),
                    secondsToOpen = identity.awayTimers[game.sessionId]
                        ?.let { ((it.expiresAt - now) / 1000).coerceAtLeast(0).toInt() },
                )
            }
            val home = identity.webSocketSession?.id
            identity.openSockets().forEach { sender.send(it, ServerMessage.ActiveGames(games, isHome = it.id == home)) }
        }
    }

    /** A game restored after a restart holds only the seats that came back, but knows every name. */
    private fun playerName(game: GameSession, playerId: EntityId): String? =
        game.getPlayerSession(playerId)?.playerName ?: game.getPlayerPersistenceInfo()[playerId]?.playerName

    /**
     * The session to seat [identity] with in a game that is about to start: [preferred]'s tab when
     * given, else the home tab. A tab already showing an unfinished game is never taken over — the
     * seat starts away, and [onGameStarted] tells the player's tabs about it. With [waitToBeOpened] it
     * starts away in any case, unless the client can't open a game by itself.
     */
    fun sessionForNewGame(
        identity: PlayerIdentity,
        preferred: WebSocketSession? = null,
        waitToBeOpened: Boolean = false,
    ): PlayerSession {
        if (identity.isAi) return identity.toPlayerSession()
        val socket = listOfNotNull(preferred, identity.webSocketSession)
            .firstOrNull { it.isOpen && gameShownOn(it, identity) == null }
            ?.takeUnless { waitToBeOpened && opensGamesItself(it, identity) }
            ?: return identity.toPlayerSession(DetachedSocket)
        synchronized(identity.seatLock) { stopWatching(socket, identity, except = null) }
        return sessionRegistry.getPlayerSession(socket.id) ?: identity.toPlayerSession(socket)
    }

    /** Whether the client on [socket] tells its tabs apart, and so asks for the game it wants to show. */
    fun opensGamesItself(socket: WebSocketSession, identity: PlayerIdentity): Boolean =
        identity.tabOf(socket.id)?.connectionId != null

    /** List [game] in its players' tabs, and start the clock for a seat that opened in none of them. */
    fun onGameStarted(game: GameSession) {
        for (seat in game.getPlayers()) {
            val identity = sessionRegistry.getIdentityByPlayerId(seat.playerId)?.takeUnless { it.isAi } ?: continue
            val away = synchronized(identity.seatLock) {
                identity.joinGame(game.sessionId)
                (game.getPlayerSession(seat.playerId)?.isConnected != true).also { if (it) startAwayTimer(identity, game) }
            }
            if (away) announceAway(game, seat.playerId)
            sendActiveGames(identity)
        }
    }

    /**
     * [playerId] is out of [game] for good: it ended, or they were eliminated from it. The tab of an
     * eliminated player keeps receiving the rest of the game until it shows something else.
     */
    fun release(game: GameSession, playerId: EntityId) {
        val seat = game.getPlayerSession(playerId)
        // The seat may share its session with the tab, which can be playing another game by now.
        seat?.takeIf { it.currentGameSessionId == game.sessionId }?.currentGameSessionId = null
        seat?.webSocketSession?.let { clearTab(it, game.sessionId) }
        val identity = sessionRegistry.getIdentityByPlayerId(playerId) ?: return
        synchronized(identity.seatLock) {
            identity.leaveGame(game.sessionId)
            if (game.isGameOver()) identity.watchedGameIds -= game.sessionId else identity.watchedGameIds += game.sessionId
            cancelAwayTimer(identity, game.sessionId)
        }
        sendActiveGames(identity)
    }

    private fun vacate(socket: WebSocketSession, identity: PlayerIdentity, except: String?): List<GameSession> {
        stopWatching(socket, identity, except)
        return liveGames(identity)
            .filter {
                it.sessionId != except &&
                    it.getPlayerSession(identity.playerId)?.webSocketSession?.id == socket.id
            }
            .onEach { game ->
                clearTab(socket, game.sessionId)
                game.associatePlayer(identity.toPlayerSession(DetachedSocket))
                startAwayTimer(identity, game)
            }
    }

    /** Take [socket] off the seats of games its player is already out of. Nobody waits for those. */
    private fun stopWatching(socket: WebSocketSession, identity: PlayerIdentity, except: String?) {
        for (gameSessionId in identity.watchedGameIds.filter { it != except }) {
            val game = gameRepository.findById(gameSessionId)
            if (game != null && game.getPlayerSession(identity.playerId)?.webSocketSession?.id != socket.id) continue
            identity.watchedGameIds -= gameSessionId
            clearTab(socket, gameSessionId)
            game?.associatePlayer(identity.toPlayerSession(DetachedSocket))
        }
    }

    private fun clearTab(socket: WebSocketSession, gameSessionId: String) {
        sessionRegistry.getPlayerSession(socket.id)
            ?.takeIf { it.currentGameSessionId == gameSessionId }
            ?.currentGameSessionId = null
    }

    private fun startAwayTimer(identity: PlayerIdentity, game: GameSession) {
        val task = sessionRegistry.disconnectScheduler.schedule({
            try {
                onAwayTimeout(identity, game.sessionId)
            } catch (e: Exception) {
                logger.error("Forfeiting away seat in game ${game.sessionId} failed", e)
            }
        }, AWAY_SECONDS.toLong(), TimeUnit.SECONDS)
        val timer = PlayerIdentity.AwayTimer(task, System.currentTimeMillis() + AWAY_SECONDS * 1000L)
        identity.awayTimers.put(game.sessionId, timer)?.task?.cancel(false)
    }

    private fun cancelAwayTimer(identity: PlayerIdentity, gameSessionId: String): Boolean {
        val timer = identity.awayTimers.remove(gameSessionId) ?: return false
        timer.task.cancel(false)
        return true
    }

    internal fun onAwayTimeout(identity: PlayerIdentity, gameSessionId: String) {
        val game = synchronized(identity.seatLock) {
            // Gone means a tab opened the game as this fired, or the game is over.
            identity.awayTimers.remove(gameSessionId) ?: return
            liveGame(identity, gameSessionId)?.takeUnless { isShown(it, identity) } ?: return
        }
        logger.info("${identity.playerName} did not open game $gameSessionId in time — conceding")
        forfeit(game, identity.playerId)
    }

    /** Concede [playerId]'s seat, or drop a game nobody ever joined. */
    fun forfeit(game: GameSession, playerId: EntityId) {
        // A game restored after a restart only holds the seats that came back. The others still won
        // or lost it, so the result has to name them.
        for ((id, info) in game.getPlayerPersistenceInfo()) {
            if (game.getPlayerSession(id) == null) game.associatePlayer(PlayerSession(DetachedSocket, id, info.playerName))
        }
        if (game.getOpponentIds(playerId).isEmpty()) {
            release(game, playerId)
            gameRepository.remove(game.sessionId)
        } else {
            forfeitCallback?.invoke(game, playerId)
        }
    }

    private fun announceAway(game: GameSession, playerId: EntityId) =
        sendToOtherSeats(game, playerId, ServerMessage.OpponentDisconnected(secondsRemaining = AWAY_SECONDS))

    /**
     * Opponents and, in a team game, the partner — whose team forfeits with this seat — are all told.
     */
    private fun sendToOtherSeats(game: GameSession, playerId: EntityId, message: ServerMessage) {
        game.getOtherPlayerIds(playerId).mapNotNull { game.getPlayerSession(it) }
            .filter { it.isConnected }
            .forEach { sender.send(it.webSocketSession, message) }
    }

    /** Seconds until the next of the other seats forfeits for being away, or null when they're all here. */
    private fun awaySecondsOfOtherSeat(game: GameSession, playerId: EntityId): Int? =
        game.getOtherPlayerIds(playerId)
            .mapNotNull { sessionRegistry.getIdentityByPlayerId(it)?.awayTimers?.get(game.sessionId)?.expiresAt }
            .minOrNull()
            ?.let { ((it - System.currentTimeMillis()) / 1000).coerceAtLeast(0).toInt() }

    companion object {
        /** Seconds an away seat has before it concedes. */
        const val AWAY_SECONDS = 120
    }
}
