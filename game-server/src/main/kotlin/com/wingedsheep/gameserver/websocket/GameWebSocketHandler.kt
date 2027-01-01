package com.wingedsheep.gameserver.websocket

import com.wingedsheep.gameserver.handler.ConnectionHandler
import com.wingedsheep.gameserver.handler.GamePlayHandler
import com.wingedsheep.gameserver.handler.LobbyHandler
import com.wingedsheep.gameserver.handler.MessageSender
import com.wingedsheep.gameserver.handler.QuickGameLobbyHandler
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.ServerMessage
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler

@Component
class GameWebSocketHandler(
    private val connectionHandler: ConnectionHandler,
    private val gamePlayHandler: GamePlayHandler,
    private val lobbyHandler: LobbyHandler,
    private val quickGameLobbyHandler: QuickGameLobbyHandler,
    private val matchmakingService: com.wingedsheep.gameserver.matchmaking.MatchmakingService,
    private val postGameService: com.wingedsheep.gameserver.social.PostGameService,
    private val emoteService: com.wingedsheep.gameserver.social.EmoteService,
    private val sender: MessageSender,
    private val llmTournamentService: com.wingedsheep.gameserver.tournament.llm.LlmTournamentService,
    private val sessionRegistry: com.wingedsheep.gameserver.session.SessionRegistry,
    private val seats: com.wingedsheep.gameserver.handler.SeatConnections,
    private val activityTracker: com.wingedsheep.gameserver.activity.PlayerActivityTracker,
    private val restartNotice: com.wingedsheep.gameserver.session.ServerRestartNotice,
) : TextWebSocketHandler() {

    private val logger = LoggerFactory.getLogger(GameWebSocketHandler::class.java)

    @PostConstruct
    fun wireCallbacks() {
        // Wire cross-handler callbacks to avoid circular dependencies
        gamePlayHandler.broadcastActiveMatchesCallback = { lobbyId -> lobbyHandler.broadcastActiveMatchesToWaitingPlayers(lobbyId) }
        gamePlayHandler.handleMatchResultCallback = { lobbyId, gameSessionId, winnerId, winnerLife ->
            lobbyHandler.handleMatchResult(lobbyId, gameSessionId, winnerId, winnerLife)
        }
        gamePlayHandler.llmTournamentGameOverCallback = { gameSessionId, winnerId, winnerLife ->
            llmTournamentService.onGameComplete(gameSessionId, winnerId, winnerLife)
        }
        gamePlayHandler.postGameCallback = { gameSession -> postGameService.onGameOver(gameSession) }
        gamePlayHandler.joinSealedGameCallback = { session, msg -> lobbyHandler.handleJoinSealedGame(session, msg) }
        gamePlayHandler.joinLobbyCallback = { session, msg -> lobbyHandler.handleJoinLobby(session, msg) }
        seats.forfeitCallback = { gameSession, playerId -> gamePlayHandler.forfeitAwaySeat(gameSession, playerId) }
        seats.broadcastStateUpdateCallback = { gameSession -> gamePlayHandler.broadcastStateUpdate(gameSession, emptyList()) }
        connectionHandler.handleAbandonCallback = { lobbyId, playerId -> lobbyHandler.handleAbandon(lobbyId, playerId) }
        connectionHandler.vacateDraftSeatCallback = { lobby, playerId -> lobbyHandler.vacateDraftSeat(lobby, playerId) }
        connectionHandler.sendActiveMatchesToPlayerCallback = { identity, wsSession -> lobbyHandler.sendActiveMatchesToPlayer(identity, wsSession) }
        connectionHandler.stopSpectatingCallback = lobbyHandler::stopSpectating
        connectionHandler.restoreSpectatingCallback = { identity, playerSession, wsSession, gameSessionId ->
            lobbyHandler.restoreSpectating(identity, playerSession, wsSession, gameSessionId)
        }
        quickGameLobbyHandler.joinTournamentLobbyCallback = { wsSession, msg ->
            lobbyHandler.handleJoinLobby(wsSession, msg)
        }
        connectionHandler.quickGameLobbyReconnectCallback = { wsSession, playerId, lobbyId ->
            quickGameLobbyHandler.handleReconnect(wsSession, playerId, lobbyId)
        }
        connectionHandler.lobbyReconnectCallback = { wsSession, identity, playerSession, lobbyId ->
            val lobby = lobbyHandler.findLobbyForReconnect(lobbyId)
            if (lobby != null) {
                lobbyHandler.sendLobbyReconnectionState(wsSession, identity, playerSession, lobby)
            }
        }
    }

    override fun afterConnectionEstablished(session: WebSocketSession) {
        logger.info("WebSocket connection established: ${session.id}")
        // A client that reconnects into the shutdown window would be restored on a server about
        // to die. Turn it away with the same restart signal so it waits for the new one.
        if (restartNotice.isShuttingDown) {
            session.close(CloseStatus.SERVICE_RESTARTED)
        }
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        try {
            val clientMessage = sender.json.decodeFromString<ClientMessage>(message.payload)
            logger.debug("Received message from ${session.id}: $clientMessage")

            when (clientMessage) {
                // Liveness probe — answered unconditionally, even before authentication,
                // so the client can distinguish a half-open socket from a healthy one.
                is ClientMessage.Ping -> sender.send(session, ServerMessage.Pong)

                is ClientMessage.Connect -> connectionHandler.handleConnect(session, clientMessage)
                is ClientMessage.ViewGame -> connectionHandler.handleViewGame(session, clientMessage)
                is ClientMessage.ViewHome -> connectionHandler.handleViewHome(session)

                is ClientMessage.CreateGame,
                is ClientMessage.JoinGame,
                is ClientMessage.SubmitAction,
                is ClientMessage.Concede,
                is ClientMessage.CancelGame,
                is ClientMessage.KeepHand,
                is ClientMessage.Mulligan,
                is ClientMessage.ExileAndRedraw,
                is ClientMessage.ChooseBottomCards,
                is ClientMessage.UpdateAttackerTargets,
                is ClientMessage.UpdateBlockerAssignments,
                is ClientMessage.SetFullControl,
                is ClientMessage.SetNextResponse,
                is ClientMessage.SetPriorityMode,
                is ClientMessage.SetStopOverrides,
                is ClientMessage.SetAbilityYield,
                is ClientMessage.ClearAbilityYield,
                is ClientMessage.ClearAllYields,
                is ClientMessage.SetTriggerOrdering,
                is ClientMessage.RequestUndo,
                is ClientMessage.RequestResync -> gamePlayHandler.handle(session, clientMessage)

                is ClientMessage.CreateSealedGame,
                is ClientMessage.JoinSealedGame,
                is ClientMessage.PickJumpstartPacks,
                is ClientMessage.SubmitSealedDeck,
                is ClientMessage.UnsubmitDeck,
                is ClientMessage.CreateTournamentLobby,
                is ClientMessage.JoinLobby,
                is ClientMessage.StartTournamentLobby,
                is ClientMessage.MakePick,
                is ClientMessage.WinstonTakePile,
                is ClientMessage.WinstonSkipPile,
                is ClientMessage.GridDraftPick,
                is ClientMessage.LeaveLobby,
                is ClientMessage.StopLobby,
                is ClientMessage.UpdateLobbySettings,
                is ClientMessage.AddAiToLobby,
                is ClientMessage.RemoveAiFromLobby,
                is ClientMessage.SetLobbyAiDeck -> lobbyHandler.handle(session, clientMessage)

                is ClientMessage.ReadyForNextRound -> {
                    lobbyHandler.handleReadyForNextRound(session)
                }

                is ClientMessage.SubmitMatchDeck -> {
                    lobbyHandler.handleSubmitMatchDeck(session, clientMessage)
                }

                is ClientMessage.EditMatchDeck -> {
                    lobbyHandler.handleEditMatchDeck(session)
                }

                is ClientMessage.AddExtraRound -> {
                    lobbyHandler.handleAddExtraRound(session)
                }

                is ClientMessage.AddDisconnectTime -> {
                    connectionHandler.handleAddDisconnectTime(session, clientMessage)
                }
                is ClientMessage.KickPlayer -> {
                    connectionHandler.handleKickPlayer(session, clientMessage)
                }

                is ClientMessage.SpectateGame,
                is ClientMessage.StopSpectating -> lobbyHandler.handle(session, clientMessage)

                is ClientMessage.CreateQuickGameLobby,
                is ClientMessage.JoinQuickGameLobby,
                is ClientMessage.LeaveQuickGameLobby,
                is ClientMessage.SubmitQuickGameLobbyDeck,
                is ClientMessage.SetQuickGameLobbyReady,
                is ClientMessage.SetQuickGameLobbySetCode,
                is ClientMessage.SetQuickGameLobbyPublic,
                is ClientMessage.SetQuickGameLobbyRanked,
                is ClientMessage.SetQuickGameLobbyAnte,
                is ClientMessage.SetQuickGameCommanderVariant,
                is ClientMessage.SetQuickGameFreeMulligans,
                is ClientMessage.SetQuickGameAiDeck,
                is ClientMessage.AddQuickGameAi,
                is ClientMessage.RemoveQuickGameAi,
                is ClientMessage.SetQuickGameLobbyFormat -> quickGameLobbyHandler.handle(session, clientMessage)

                is ClientMessage.JoinMatchmaking,
                is ClientMessage.LeaveMatchmaking,
                is ClientMessage.RespondToMatch -> matchmakingService.handle(session, clientMessage)

                is ClientMessage.SendEmote -> emoteService.handle(session, clientMessage)

                is ClientMessage.PostGameRematch,
                is ClientMessage.PostGameAddFriend,
                is ClientMessage.PostGameBlock,
                is ClientMessage.PostGameLeave,
                is ClientMessage.PlayAgainVsAi -> postGameService.handle(session, clientMessage)

                // Admin telemetry only — recorded below with every other message.
                is ClientMessage.ReportActivity -> {}
            }
            // After dispatch, so a Connect has registered the identity it names. A liveness ping
            // is the client's own heartbeat, not something the player did.
            if (clientMessage !is ClientMessage.Ping) {
                sessionRegistry.getIdentityByWsId(session.id)?.let { activityTracker.onMessage(it, clientMessage) }
            }
        } catch (e: Exception) {
            logger.error("Error handling message from ${session.id}", e)
            sender.sendError(session, ErrorCode.INTERNAL_ERROR, "Failed to process message: ${e.message}")
        }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        logger.info("WebSocket connection closed: ${session.id}, status: $status")
        connectionHandler.handleDisconnect(session)
    }

    override fun handleTransportError(session: WebSocketSession, exception: Throwable) {
        logger.error("Transport error for ${session.id}", exception)
        connectionHandler.handleDisconnect(session)
    }
}
