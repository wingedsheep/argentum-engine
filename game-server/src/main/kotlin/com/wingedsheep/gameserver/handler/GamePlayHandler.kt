package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.protocol.DeckRequestConverter
import com.wingedsheep.gameserver.deck.SupplementaryDecks
import com.wingedsheep.gameserver.ai.bestOpeningHand
import com.wingedsheep.gameserver.ai.AiGameManager
import com.wingedsheep.gameserver.ai.AiWebSocketSession
import com.wingedsheep.gameserver.deck.DeckPrintings
import com.wingedsheep.gameserver.deck.SideboardSanitizer
import com.wingedsheep.ai.engine.SealedDeckGenerator
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.GameOverReason
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.replay.CompactReplay
import com.wingedsheep.gameserver.replay.ReplayPlayerInfo
import com.wingedsheep.gameserver.replay.ReplayService
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.gameserver.repository.LobbyRepository
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.session.SessionRegistry
import com.wingedsheep.gameserver.config.GameProperties
import com.wingedsheep.gameserver.deck.EasterEggDeckInjector
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameRestartedEvent
import com.wingedsheep.engine.core.SubgameStartedEvent
import com.wingedsheep.engine.core.PlayerLostEvent
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.sdk.model.EntityId
import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketSession
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

@Component
class GamePlayHandler(
    private val sessionRegistry: SessionRegistry,
    private val gameRepository: GameRepository,
    private val lobbyRepository: LobbyRepository,
    private val sender: MessageSender,
    private val cardRegistry: CardRegistry,
    private val printingRegistry: com.wingedsheep.engine.registry.PrintingRegistry,
    private val tokenArtRegistry: com.wingedsheep.engine.registry.TokenArtRegistry,
    private val deckGenerator: SealedDeckGenerator,
    private val gameProperties: GameProperties,
    private val replayService: ReplayService,
    private val replayCheckpointFlusher: com.wingedsheep.gameserver.replay.ReplayCheckpointFlusher,
    private val engineVersion: com.wingedsheep.gameserver.replay.EngineVersion,
    private val aiGameManager: AiGameManager,
    private val matchResultSink: com.wingedsheep.gameserver.stats.MatchResultSink,
    private val rankedResultSink: com.wingedsheep.gameserver.ranking.RankedResultSink,
    private val deckProfiler: com.wingedsheep.gameserver.stats.DeckProfiler,
    private val anteSpoilsSink: com.wingedsheep.gameserver.stats.AnteSpoilsSink,
    /** Which tab shows which game; the lobby handlers that start games seat players through it. */
    val seats: SeatConnections,
) {
    private val logger = LoggerFactory.getLogger(GamePlayHandler::class.java)

    /**
     * Drop sideboard cards this engine hasn't implemented before they reach the engine, which
     * would throw on the first one and fail the whole game start. See [SideboardSanitizer] for
     * why unknown names are dropped rather than the submission rejected.
     */
    /**
     * These quick games aren't deck-validated, so a named companion is kept only when the engine
     * can actually reveal it — a known card with a companion ability (CR 702.139) — rather than
     * failing the game at setup.
     */
    private fun sanitizeCompanion(companion: String?): String? =
        companion?.let { cardRegistry.getCard(it) }
            ?.takeIf { com.wingedsheep.sdk.model.CompanionEligibility.hasCompanion(it) }?.name

    private fun sanitizeSideboard(sideboard: Map<String, Int>?, playerName: String): Map<String, Int> =
        SideboardSanitizer.sanitize(sideboard.orEmpty(), cardRegistry).also { result ->
            if (result.hasDrops) {
                logger.info(
                    "Dropped ${result.dropped.size} unknown sideboard card(s) from $playerName's " +
                        "submission: ${result.dropped}",
                )
            }
        }.kept

    @Volatile
    var waitingGameSession: GameSession? = null

    private val mulliganBroadcastSent = ConcurrentHashMap<String, AtomicBoolean>()

    // Throttle active-match broadcasts to at most once per second per lobby
    private val lastActiveMatchBroadcast = ConcurrentHashMap<String, Long>()
    private val activeMatchBroadcastIntervalMs = 1000L

    /**
     * Remove tracking entries for game sessions that no longer exist.
     * Called by [ZombieSessionSweeper] to prevent unbounded map growth.
     */
    fun sweepStaleEntries(activeGameSessionIds: Set<String>, activeLobbyIds: Set<String>) {
        mulliganBroadcastSent.keys.removeAll { it !in activeGameSessionIds }
        lastActiveMatchBroadcast.keys.removeAll { it !in activeLobbyIds }
    }

    // Callback to broadcast active matches during ongoing games (throttled)
    var broadcastActiveMatchesCallback: ((String) -> Unit)? = null

    // Callback for full match result handling (report result + notify + check round complete, all under lock)
    var handleMatchResultCallback: ((String, String, EntityId?, Int) -> Unit)? = null

    // Callback fired when ANY game ends, used by the dev-only LLM tournament orchestrator to
    // advance its bracket. Args: (gameSessionId, winnerId, winnerLifeRemaining). The orchestrator
    // ignores game ids it doesn't own, so this is safe to fire unconditionally.
    var llmTournamentGameOverCallback: ((String, EntityId?, Int) -> Unit)? = null

    // Callback fired when a game outside any tournament lobby ends, before the session is removed,
    // so the post-game service can offer a rematch / add friend / block to two human opponents.
    var postGameCallback: ((GameSession) -> Unit)? = null

    fun handle(session: WebSocketSession, message: ClientMessage) {
        when (message) {
            is ClientMessage.CreateGame -> handleCreateGame(session, message)
            is ClientMessage.JoinGame -> handleJoinGame(session, message)
            is ClientMessage.SubmitAction -> handleSubmitAction(session, message)
            is ClientMessage.Concede -> handleConcede(session, message.subgameOnly)
            is ClientMessage.CancelGame -> handleCancelGame(session)
            is ClientMessage.KeepHand -> handleKeepHand(session, message.handIndex)
            is ClientMessage.Mulligan -> handleMulligan(session)
            is ClientMessage.ExileAndRedraw -> handleMulligan(session, exileAndRedraw = true, handIndex = message.handIndex)
            is ClientMessage.ChooseBottomCards -> handleChooseBottomCards(session, message)
            is ClientMessage.UpdateAttackerTargets -> handleUpdateAttackerTargets(session, message)
            is ClientMessage.UpdateBlockerAssignments -> handleUpdateBlockerAssignments(session, message)
            is ClientMessage.SetFullControl -> handleSetFullControl(session, message)
            is ClientMessage.SetNextResponse -> handleSetNextResponse(session, message)
            is ClientMessage.SetPriorityMode -> handleSetPriorityMode(session, message)
            is ClientMessage.SetStopOverrides -> handleSetStopOverrides(session, message)
            is ClientMessage.SetAbilityYield -> handleSetAbilityYield(session, message)
            is ClientMessage.ClearAbilityYield -> handleClearAbilityYield(session, message)
            is ClientMessage.ClearAllYields -> handleClearAllYields(session)
            is ClientMessage.SetTriggerOrdering -> handleSetTriggerOrdering(session, message)
            is ClientMessage.RequestUndo -> handleRequestUndo(session)

            is ClientMessage.RequestResync -> handleRequestResync(session)
            else -> {}
        }
    }

    private fun handleCreateGame(session: WebSocketSession, message: ClientMessage.CreateGame) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        if (seats.refuseAtGameLimit(session)) return

        // Pick a shared set for quick games so both players draft from the same pool
        val quickGameSetCode = if (message.deckList.isEmpty()) {
            message.setCode ?: deckGenerator.randomSetCode()
        } else null

        val randomDeck = quickGameSetCode?.let { deckGenerator.generateDeck(it) }
        val baseDeck = if (randomDeck != null) {
            logger.info("Generated random deck for ${playerSession.playerName} from set $quickGameSetCode: ${randomDeck.deckList.entries.take(5)}... (${randomDeck.deckList.values.sum()} cards)")
            randomDeck.deckList
        } else {
            message.deckList
        }
        val deckList = EasterEggDeckInjector.maybeInjectEasterEggs(
            playerSession.playerName, baseDeck, gameProperties.easterEggs.enabled
        )

        val gameSession = GameSession(
            cardRegistry = cardRegistry,
            useHandSmoother = gameProperties.handSmoother.enabled,
            debugMode = gameProperties.debugMode,
            printingRegistry = printingRegistry,
            tokenArtRegistry = tokenArtRegistry,
        )
        gameSession.quickGameSetCode = quickGameSetCode
        // A generated random/quick deck's sideboard is the rest of its sealed pool (CR 100.4b).
        // Sanitize whatever a submitted deck sent: an unimplemented name would throw out of
        // GameInitializer and fail the game creation outright (see SideboardSanitizer).
        val sideboard = randomDeck?.sideboard
            ?: sanitizeSideboard(message.sideboard, playerSession.playerName)
        val companion = if (randomDeck != null) null else sanitizeCompanion(message.companion)
        val supplementary = if (randomDeck == null) SupplementaryDecks.from(message.attractions, message.stickerSheets)
            else SupplementaryDecks()
        DeckRequestConverter.countError(deckList, sideboard)?.let {
            sender.sendError(session, ErrorCode.INVALID_DECK, it.errors.first().message)
            return
        }
        supplementary.issues(cardRegistry, deckList.keys + sideboard.keys).firstOrNull()?.let {
            sender.sendError(session, ErrorCode.INVALID_DECK, it.message)
            return
        }
        val printings = if (randomDeck != null) emptyMap() else DeckPrintings.resolve(printingRegistry, message.cardEntries)
        sessionRegistry.getIdentityByWsId(session.id)?.let { seats.leaveSeats(session, it) }
        gameSession.addPlayer(
            playerSession, DeckPrintings.apply(deckList, printings),
            sideboard = DeckPrintings.apply(sideboard, printings), companion = companion,
            supplementary = supplementary,
        )

        // Store player info for persistence
        val token = sessionRegistry.getTokenByWsId(session.id)
        if (token != null) {
            gameSession.setPlayerPersistenceInfo(playerSession.playerId, playerSession.playerName, token)
            sessionRegistry.getIdentityByToken(token)?.joinGame(gameSession.sessionId)
        }

        gameRepository.save(gameSession)

        if (message.vsAi) {
            if (!aiGameManager.isEnabled) {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "AI opponent is not enabled on this server")
                return
            }

            logger.info("Game created vs AI: ${gameSession.sessionId} by ${playerSession.playerName}")
            sender.send(session, ServerMessage.GameCreated(gameSession.sessionId))

            // Create AI opponent with async callbacks, using same set as human player
            aiGameManager.createAiOpponent(
                gameSession = gameSession,
                setCode = quickGameSetCode,
                onActionReady = { aiPlayerId, action, interactionEpoch ->
                    handleAiAction(gameSession, aiPlayerId, action, interactionEpoch)
                },
                onMulliganKeep = { aiPlayerId ->
                    handleAiMulliganKeep(gameSession, aiPlayerId)
                },
                onMulliganTake = { aiPlayerId ->
                    handleAiMulliganTake(gameSession, aiPlayerId)
                },
                onBottomCards = { aiPlayerId, cardIds ->
                    handleAiBottomCards(gameSession, aiPlayerId, cardIds)
                }
            )

            // Start the game immediately
            startGame(gameSession)
        } else {
            waitingGameSession = gameSession
            logger.info("Game created: ${gameSession.sessionId} by ${playerSession.playerName}")
            sender.send(session, ServerMessage.GameCreated(gameSession.sessionId))
        }
    }

    private fun handleCancelGame(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSessionId = playerSession.currentGameSessionId
        if (gameSessionId == null) {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a game")
            return
        }

        val gameSession = gameRepository.findById(gameSessionId)
        if (gameSession == null) {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Game not found")
            return
        }

        // If the game has already started, treat cancel as a concede
        if (gameSession.isStarted) {
            logger.info("Player ${playerSession.playerName} cancelled started game ${gameSession.sessionId} - treating as concede")
            concedeSeat(gameSession, playerSession.playerId)
            return
        }

        logger.info("Player ${playerSession.playerName} cancelled game ${gameSession.sessionId}")

        // Clear the waiting game session if this is it
        if (waitingGameSession?.sessionId == gameSession.sessionId) {
            waitingGameSession = null
        }

        // Clear player's current game session
        seats.release(gameSession, playerSession.playerId)

        // Remove the game
        gameRepository.remove(gameSessionId)

        // Notify the player
        sender.send(session, ServerMessage.GameCancelled)
    }

    fun handleJoinGame(session: WebSocketSession, message: ClientMessage.JoinGame) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        // Check if this is a sealed session (auto-detect)
        val sealedSession = lobbyRepository.findSealedSessionById(message.sessionId)
        if (sealedSession != null) {
            // Delegate to lobby handler via callback
            joinSealedGameCallback?.invoke(session, ClientMessage.JoinSealedGame(message.sessionId))
            return
        }

        // Check if this is a lobby (auto-detect)
        val lobby = lobbyRepository.findLobbyById(message.sessionId)
        if (lobby != null) {
            joinLobbyCallback?.invoke(session, ClientMessage.JoinLobby(message.sessionId))
            return
        }

        val gameSession = gameRepository.findById(message.sessionId)
        if (gameSession == null) {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Game not found: ${message.sessionId}")
            return
        }

        if (gameSession.isFull) {
            sender.sendError(session, ErrorCode.GAME_FULL, "Game is full")
            return
        }
        if (seats.refuseAtGameLimit(session)) return

        val randomDeck = if (message.deckList.isEmpty()) {
            val setCode = gameSession.quickGameSetCode ?: deckGenerator.randomSetCode()
            deckGenerator.generateDeck(setCode).also {
                logger.info("Generated random deck for ${playerSession.playerName} from set $setCode: ${it.deckList.entries.take(5)}... (${it.deckList.values.sum()} cards)")
            }
        } else {
            null
        }
        val baseDeck = randomDeck?.deckList ?: message.deckList
        val deckList = EasterEggDeckInjector.maybeInjectEasterEggs(
            playerSession.playerName, baseDeck, gameProperties.easterEggs.enabled
        )

        // A generated random deck (empty submission) brings the rest of its sealed pool.
        val sideboard = randomDeck?.sideboard
            ?: sanitizeSideboard(message.sideboard, playerSession.playerName)
        val companion = if (randomDeck != null) null else sanitizeCompanion(message.companion)
        val supplementary = if (randomDeck == null) SupplementaryDecks.from(message.attractions, message.stickerSheets)
            else SupplementaryDecks()
        DeckRequestConverter.countError(deckList, sideboard)?.let {
            sender.sendError(session, ErrorCode.INVALID_DECK, it.errors.first().message)
            return
        }
        supplementary.issues(cardRegistry, deckList.keys + sideboard.keys).firstOrNull()?.let {
            sender.sendError(session, ErrorCode.INVALID_DECK, it.message)
            return
        }
        val printings = if (randomDeck != null) emptyMap() else DeckPrintings.resolve(printingRegistry, message.cardEntries)
        sessionRegistry.getIdentityByWsId(session.id)?.let { seats.leaveSeats(session, it) }
        gameSession.addPlayer(
            playerSession, DeckPrintings.apply(deckList, printings),
            sideboard = DeckPrintings.apply(sideboard, printings), companion = companion,
            supplementary = supplementary,
        )

        // Store player info for persistence
        val token = sessionRegistry.getTokenByWsId(session.id)
        if (token != null) {
            gameSession.setPlayerPersistenceInfo(playerSession.playerId, playerSession.playerName, token)
            sessionRegistry.getIdentityByToken(token)?.joinGame(gameSession.sessionId)
        }

        if (waitingGameSession?.sessionId == gameSession.sessionId) {
            waitingGameSession = null
        }

        logger.info("Player ${playerSession.playerName} joined game ${gameSession.sessionId}")

        if (gameSession.isReady) {
            startGame(gameSession)
        }
    }

    fun startGame(gameSession: GameSession) {
        logger.info("Starting game: ${gameSession.sessionId}")
        gameSession.startGame()

        // Save game state after starting (so gameState is persisted)
        gameRepository.save(gameSession)

        // Send each seat the full roster from its own perspective, then its mulligan decision.
        // 2-player is the degenerate case (one opponent in the roster).
        for (player in gameSession.getPlayers()) {
            if (!player.isConnected) continue
            gameSession.welcomedSeats += player.playerId
            sender.send(player.webSocketSession, ServerMessage.GameStarted(gameSession.seatInfos(player.playerId)))
            sendMulliganDecision(gameSession, player)
        }
        seats.onGameStarted(gameSession)
    }

    private fun sendMulliganDecision(gameSession: GameSession, playerSession: PlayerSession) {
        val decision = gameSession.getChooseBottomCardsMessage(playerSession.playerId)
            ?: gameSession.getMulliganDecision(playerSession.playerId)
        sender.send(playerSession.webSocketSession, decision)
    }

    /**
     * Create and start a fresh AI-vs-AI [GameSession] with no human seats, for the dev-only
     * LLM tournament orchestrator. Both players must already be registered AI identities (minted
     * via [AiGameManager.createAiIdentity]); each gets its own pre-built deck and model. Mirrors
     * the AI-wiring half of [TournamentMatchHandler.startSingleMatch] without any lobby plumbing.
     *
     * @return the new game session id (use it to spectate / locate the replay).
     */
    fun createAndStartAiVsAiGame(
        player1Id: EntityId,
        player1Deck: Map<String, Int>,
        player2Id: EntityId,
        player2Deck: Map<String, Int>,
        setCode: String?,
        thinkingDelayMs: Long
    ): String {
        val gameSession = GameSession(
            cardRegistry = cardRegistry,
            useHandSmoother = gameProperties.handSmoother.enabled,
            debugMode = gameProperties.debugMode,
            printingRegistry = printingRegistry,
            tokenArtRegistry = tokenArtRegistry,
        )
        gameSession.quickGameSetCode = setCode

        wireAiSeat(gameSession, player1Id, player1Deck, thinkingDelayMs)
        wireAiSeat(gameSession, player2Id, player2Deck, thinkingDelayMs)

        gameRepository.save(gameSession)
        startGame(gameSession)
        logger.info("Started AI-vs-AI game {} ({} vs {})",
            gameSession.sessionId, player1Id.value, player2Id.value)
        return gameSession.sessionId
    }

    private fun wireAiSeat(
        gameSession: GameSession,
        aiPlayerId: EntityId,
        deck: Map<String, Int>,
        thinkingDelayMs: Long
    ) {
        val identity = sessionRegistry.getAllIdentities().firstOrNull { it.playerId == aiPlayerId }
            ?: error("AI identity not found for ${aiPlayerId.value} — create it via AiGameManager.createAiIdentity first")

        gameSession.addPlayer(identity.toPlayerSession(), deck)
        gameSession.setPlayerPersistenceInfo(
            aiPlayerId, identity.playerName, identity.token,
            isAi = true, aiModelOverride = identity.aiModelOverride
        )

        aiGameManager.wireAiForGame(
            gameSession = gameSession,
            aiPlayerId = aiPlayerId,
            deckList = deck,
            onActionReady = { id, action, interactionEpoch ->
                handleAiAction(gameSession, id, action, interactionEpoch)
            },
            onMulliganKeep = { id -> handleAiMulliganKeep(gameSession, id) },
            onMulliganTake = { id -> handleAiMulliganTake(gameSession, id) },
            onBottomCards = { id, cardIds -> handleAiBottomCards(gameSession, id, cardIds) }
        )

        // wireAiForGame swapped in a fresh AiWebSocketSession; point the game session's player
        // slot at it so broadcasts reach the wired session, then apply the pacing speed.
        identity.webSocketSession?.let { newWs ->
            gameSession.replacePlayerSession(aiPlayerId, PlayerSession(
                webSocketSession = newWs,
                playerId = aiPlayerId,
                playerName = identity.playerName,
                currentGameSessionId = gameSession.sessionId
            ))
        }
        aiGameManager.setThinkingDelay(aiPlayerId, thinkingDelayMs)
    }

    private fun handleKeepHand(session: WebSocketSession, handIndex: Int) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        if (!gameSession.isMulliganPhase) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Not in mulligan phase")
            return
        }

        val result = gameSession.keepHand(playerSession.playerId, handIndex)
        when (result) {
            is GameSession.MulliganActionResult.Success -> {
                logger.info("Player ${playerSession.playerName} kept hand")
                val finalHandSize = gameSession.getHand(playerSession.playerId).size
                sender.send(session, ServerMessage.MulliganComplete(finalHandSize))
                checkMulliganPhaseComplete(gameSession)
            }
            is GameSession.MulliganActionResult.NeedsBottomCards -> {
                logger.info("Player ${playerSession.playerName} kept hand, needs to choose ${result.count} cards for bottom")
                val msg = gameSession.getChooseBottomCardsMessage(playerSession.playerId)
                if (msg != null) sender.send(session, msg)
            }
            is GameSession.MulliganActionResult.Failure -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, result.reason)
            }
        }
    }

    private fun handleMulligan(session: WebSocketSession, exileAndRedraw: Boolean = false, handIndex: Int = 0) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        if (!gameSession.isMulliganPhase) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Not in mulligan phase")
            return
        }

        val result = gameSession.takeMulligan(playerSession.playerId, exileAndRedraw, handIndex)
        when (result) {
            is GameSession.MulliganActionResult.Success -> {
                val count = gameSession.getMulliganCount(playerSession.playerId)
                val action = if (exileAndRedraw) "exiled their hand and redrew" else "mulliganed"
                logger.info("Player ${playerSession.playerName} $action (mulligans: $count)")
                sendMulliganDecision(gameSession, playerSession)
            }
            is GameSession.MulliganActionResult.NeedsBottomCards -> {
                val msg = gameSession.getChooseBottomCardsMessage(playerSession.playerId)
                if (msg != null) sender.send(session, msg)
            }
            is GameSession.MulliganActionResult.Failure -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, result.reason)
            }
        }
    }

    private fun handleChooseBottomCards(session: WebSocketSession, message: ClientMessage.ChooseBottomCards) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        if (!gameSession.isAwaitingBottomCards(playerSession.playerId)) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Not awaiting bottom card selection")
            return
        }

        val result = gameSession.chooseBottomCards(playerSession.playerId, message.cardIds)
        when (result) {
            is GameSession.MulliganActionResult.Success -> {
                if (!gameSession.hasMulliganComplete(playerSession.playerId)) {
                    sendMulliganDecision(gameSession, playerSession)
                    return
                }
                logger.info("Player ${playerSession.playerName} completed mulligan")
                val finalHandSize = gameSession.getHand(playerSession.playerId).size
                sender.send(session, ServerMessage.MulliganComplete(finalHandSize))
                checkMulliganPhaseComplete(gameSession)
            }
            is GameSession.MulliganActionResult.NeedsBottomCards -> {
                sender.sendError(session, ErrorCode.INTERNAL_ERROR, "Unexpected state")
            }
            is GameSession.MulliganActionResult.Failure -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, result.reason)
            }
        }
    }

    private fun checkMulliganPhaseComplete(gameSession: GameSession) {
        if (gameSession.allMulligansComplete) {
            val broadcastFlag = mulliganBroadcastSent.computeIfAbsent(gameSession.sessionId) { AtomicBoolean(false) }
            if (broadcastFlag.compareAndSet(false, true)) {
                logger.info("Mulligan phase complete for game ${gameSession.sessionId}")
                broadcastStateUpdate(gameSession, emptyList())
            }
        } else {
            // Notify players who have completed their mulligan that they're waiting
            gameSession.getPlayers().forEach { player ->
                if (gameSession.hasMulliganComplete(player.playerId)) {
                    sender.send(player.webSocketSession, ServerMessage.WaitingForOpponentMulligan)
                }
            }
        }
    }

    private fun handleSubmitAction(session: WebSocketSession, message: ClientMessage.SubmitAction) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        if (gameSession.isMulliganPhase) {
            sender.sendError(session, ErrorCode.INVALID_ACTION, "Mulligan phase not complete")
            return
        }

        val result = gameSession.executeClientAction(
            playerSession.playerId, message.action, message.messageId, message.interactionEpoch
        )
        when (result) {
            is GameSession.ActionResult.Success -> {
                logger.debug("Action executed successfully")
                broadcastStateUpdate(gameSession, result.events)
                if (gameSession.isGameOver()) handleGameOver(gameSession, events = result.events)
            }
            is GameSession.ActionResult.PausedForDecision -> {
                logger.debug("Action paused for decision: ${result.decision}")
                broadcastStateUpdate(gameSession, result.events)
                // Safety net: if the engine paused for a decision but the game is already
                // over, no one can answer that decision (ActionProcessor rejects actions
                // when gameOver is true). Finalize the match instead of leaving the
                // session hung. The engine should never reach this state, but if it does,
                // this prevents a tournament-blocking deadlock.
                if (gameSession.isGameOver()) {
                    logger.warn("Action paused for decision despite gameOver=true; finalizing match")
                    handleGameOver(gameSession, events = result.events)
                }
            }
            is GameSession.ActionResult.Failure -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, result.reason)
            }
        }
    }

    private fun handleConcede(session: WebSocketSession, subgameOnly: Boolean = false) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        logger.info("Player ${playerSession.playerName} conceded ${if (subgameOnly) "the subgame of" else "game"} ${gameSession.sessionId}")
        concedeSeat(gameSession, playerSession.playerId, subgameOnly)
    }

    /**
     * Concede [playerId]'s seat. If that ends the game (≤1 player remains, CR 104.2a) the match
     * is finalized; otherwise the game continues for the remaining seats (CR 800.4a) and the
     * rebroadcast below tells the conceder they're out (see [notifyEliminatedSeats]) while
     * everyone else just sees the seat drop out of the state. In a 2-player game conceding always
     * ends it — the degenerate case.
     */
    internal fun concedeSeat(gameSession: GameSession, playerId: EntityId, subgameOnly: Boolean = false) {
        val events = gameSession.concede(playerId, subgameOnly)
        if (gameSession.isGameOver()) {
            handleGameOver(gameSession, GameOverReason.CONCESSION)
            return
        }

        // A lobby game exists for its human participants. Once the last living human concedes,
        // do not leave an AI-only multiplayer table running in the background. Eliminate all but
        // one remaining AI seat so the normal game-over path records standings, reports the lobby
        // result, removes the session, and shuts down every AI controller.
        if (gameRepository.getLobbyForGame(gameSession.sessionId) != null) {
            val activePlayers = gameSession.getActivePlayerIds()
            if (activePlayers.isNotEmpty() && activePlayers.all(aiGameManager::isAiPlayer)) {
                logger.info(
                    "Finalizing lobby game ${gameSession.sessionId} because only AI seats remain"
                )
                activePlayers.drop(1).forEach(gameSession::playerConcedes)
                if (gameSession.isGameOver()) {
                    handleGameOver(gameSession, GameOverReason.CONCESSION)
                    return
                }
            }
        }
        broadcastStateUpdate(gameSession, events)
    }

    /**
     * Tell each newly dead seat that it is out while the table plays on (CR 800.4a): a personal
     * [ServerMessage.PlayerEliminated] so their client can show the defeat overlay and offer to
     * keep watching or leave. Every way of losing goes through here — conceding, damage, decking
     * out, poison — because the engine marks the seat identically; before this, only a concession
     * produced a notice, so a player who was simply killed sat on a dead board with no feedback.
     *
     * Skipped when the game itself has ended (everyone gets [ServerMessage.GameOver] instead) and
     * for a hotseat / Mindslaver identity that still drives a living seat, which would otherwise be
     * thrown out of a game it is still playing.
     */
    private fun notifyEliminatedSeats(gameSession: GameSession) {
        if (gameSession.isGameOver()) return
        val pending = gameSession.unnotifiedEliminations()
        if (pending.isEmpty()) return
        val state = gameSession.getStateSnapshot()
        for (playerId in pending) {
            val stillControlsLiveSeat = state != null && state.turnOrder.any { seat ->
                seat != playerId && seat in state.activePlayers && state.actorFor(seat) == playerId
            }
            if (stillControlsLiveSeat) continue
            gameSession.markEliminationNotified(playerId)
            val eliminated = gameSession.getPlayerSession(playerId) ?: continue
            if (eliminated.webSocketSession.isOpen) {
                sender.send(eliminated.webSocketSession, ServerMessage.PlayerEliminated(
                    gameId = gameSession.sessionId,
                    reason = gameSession.getEliminationReason(playerId),
                ))
            }
            // They're out of the game (the table plays on without them). Clear their game-session
            // routing — exactly as handleGameOver does for everyone — so that returning to the
            // lobby sticks: a reconnect/refresh treats them as "waiting" instead of dropping them
            // back into a game they've left. They stay seated in the engine state (CR 800.4a) and
            // keep receiving the rebroadcast until they choose to leave.
            seats.release(gameSession, playerId)
        }
    }

    fun handleGameOver(gameSession: GameSession, reason: GameOverReason? = null, events: List<GameEvent> = emptyList()) {
        if (!gameSession.markFinalized()) return
        val winnerId = gameSession.getWinnerId()
        val winnerIds = gameSession.getWinnerIds()
        val gameOverReason = reason ?: gameSession.getGameOverReason() ?: GameOverReason.LIFE_ZERO
        // Extract custom message from PlayerLostEvent if present. A game the server abandoned for
        // lack of progress explains itself first — its stock reason is a bare "Draw", which reads
        // like a rules outcome the players brought about rather than a loop nobody could break.
        val customMessage = gameSession.stallMessage()
            ?: events.filterIsInstance<PlayerLostEvent>().firstOrNull()?.message
        val ante = settleAnte(gameSession)
        val message = ServerMessage.GameOver(
            winnerId, gameOverReason, customMessage, gameSession.sessionId, winnerIds, ante,
            canPlayAgain = gameSession.playAgainVsAi,
        )

        gameSession.getPlayers()
            .filterNot { it.playerId in gameSession.departedForMatch }
            .forEach { sender.send(it.webSocketSession, message) }

        // Spectators get the same result the players do — winner, reason and the public end-of-game
        // message carry nothing hidden — so they see the game end on the final board instead of
        // being dropped back to the overview mid-combat. They leave with StopSpectating (the
        // client's "Back to Overview" button, or its auto-return), which answers SpectatingStopped
        // and the active matches as it always has.
        for (spectator in gameSession.getSpectators()) {
            if (spectator.webSocketSession.isOpen) {
                sender.send(spectator.webSocketSession, message)
            }
            // The game is over: a reconnect/refresh goes to the overview, not back into this game.
            sessionRegistry.getIdentityByWsId(spectator.webSocketSession.id)?.let { identity ->
                identity.currentSpectatingGameId = null
            }
        }

        val gameSessionId = gameSession.sessionId

        // Nobody is in this game any more, so its players count as "waiting" for the active matches
        // broadcast and their tabs are free for the next game. Their other games are untouched.
        gameSession.getPlayers().forEach { seats.release(gameSession, it.playerId) }

        val lobbyId = gameRepository.getLobbyForGame(gameSessionId)
        if (lobbyId != null) {
            // Every lobby-linked game reports back to its lobby: bracket tournaments via
            // TournamentManager, Free-for-All pods via FreeForAllHandler (which never creates
            // a TournamentManager). The callback routes by the lobby's game mode.
            // Capture winner's remaining life for tiebreaker calculations
            // Through the resolver: a team's life is one shared total (CR 810.9a), and only the
            // canonical member's raw component carries it.
            val winnerLifeRemaining = if (winnerId != null) {
                gameSession.getStateForTesting()?.lifeTotal(winnerId) ?: 0
            } else {
                0
            }
            gameRepository.removeLobbyLink(gameSessionId)

            // Report result, notify players, check round complete — all under the per-lobby lock
            handleMatchResultCallback?.invoke(lobbyId, gameSessionId, winnerId, winnerLifeRemaining)
        }

        // Save the compact replay if the game had meaningful activity (>= 5 frames) and was started
        // through the normal path (so its inputs were recorded and it can be re-simulated). Dev
        // scenario / hotseat games inject state directly and have no setup, so they aren't saved.
        val replaySetup = gameSession.getReplaySetup()
        val frameCount = gameSession.getReplayFrameCount()
        // A scenario is practice: never a stored replay, whatever its recording holds.
        if (replaySetup != null && frameCount >= 5 && !gameSession.isScenario) {
            val winnerName = winnerId?.let { wId ->
                gameSession.getPlayers().find { it.playerId == wId }?.playerName
            }

            // Look up tournament context for grouping replays
            val replayLobbyId = lobbyId ?: gameRepository.getLobbyForGame(gameSessionId)
            val replayLobby = replayLobbyId?.let { lobbyRepository.findLobbyById(it) }
            val replayTournament = replayLobbyId?.let { lobbyRepository.findTournamentById(it) }
            val tournamentName = replayLobby?.let {
                it.setNames.joinToString(" / ") + " " + it.format.name.lowercase()
                    .replaceFirstChar { c -> c.uppercase() }
            }
            val tournamentRound = replayTournament?.getRoundForMatch(gameSessionId)?.roundNumber

            val replay = CompactReplay(
                gameId = gameSessionId,
                players = gameSession.getPlayers().map {
                    ReplayPlayerInfo(it.playerId.value, it.playerName)
                },
                startedAt = (gameSession.replayStartedAt ?: Instant.now()).toString(),
                endedAt = Instant.now().toString(),
                winnerName = winnerName,
                tournamentName = tournamentName,
                tournamentRound = tournamentRound,
                setup = replaySetup,
                actions = gameSession.getRecordedActions(),
                yields = gameSession.getReplayYields(),
                engineVersion = engineVersion.value,
                pinnedCards = gameSession.getPinnedCards(),
                checkpoints = gameSession.getReplayCheckpoints(),
                truncated = gameSession.isReplayTruncated(),
            )
            // AI-only games (e.g. the LLM tournament) are stored — that page links straight at their
            // replays — but skip the archived frame stream, which is orders of magnitude larger than
            // the input log and only earns its keep for games someone may still watch years later.
            val persistenceInfo = gameSession.getPlayerPersistenceInfo()
            val hasHumanSeat = gameSession.getPlayers().any { persistenceInfo[it.playerId]?.isAi != true }
            // Isolated: everything below still has to run. A replay is nice to have, but losing one
            // to a database hiccup must not skip the match/ELO rows, the tournament callback or the
            // session cleanup at the end of this method — that would leak the session and silently
            // drop a player's stats over a failure in the least important write here.
            runCatching {
                replayService.save(replay, archive = hasHumanSeat)
                replayCheckpointFlusher.forget(gameSessionId)
            }.onFailure {
                logger.error("Failed to save replay for game $gameSessionId: ${it.message}", it)
            }.onSuccess {
                logger.info("Saved compact replay for game $gameSessionId ($frameCount frames, ${replay.actions.size} actions, archived=$hasHumanSeat)")
            }
        }

        // Record a durable match-history row for account stats. The sink is a no-op unless accounts
        // are enabled, and only persists games with at least one human seat. We resolve each seat's
        // account/IP via its live identity (null for guests/AI). Only meaningful games count: ones
        // that reached a winner, or had more than a trivial number of actions (>= 10 frames).
        // A warm-up the queue interrupted is nobody's result: the conceding seat left for a real match.
        // A Scenario Builder game (hand-built, or forked from a replay frame) is practice, not a
        // result, so it never reaches anyone's match history or stats.
        val meaningful = (winnerId != null || frameCount >= 10) && gameSession.departedForMatch.isEmpty() &&
            !gameSession.isScenario
        if (meaningful) {
            val statsLobby = lobbyId?.let { lobbyRepository.findLobbyById(it) }
            val persistenceInfo = gameSession.getPlayerPersistenceInfo()
            val gameMode = statsLobby?.gameMode?.name
                ?: if (gameSession.quickGameSetCode != null) "QUICK_GAME" else "CASUAL"
            // Who actually played: a seat that never made a play of its own past the mulligan (a
            // no-show the disconnect timer conceded, an instant concession) doesn't count. Only a log
            // recorded from the first action can show an *absence* of plays — without a setup (a dev
            // scenario, or a recovered game whose recording couldn't resume) we know only who did act.
            val actedIds = com.wingedsheep.gameserver.stats.StatsEligibility.playersWhoActed(gameSession.getRecordedActions())
            val completeLog = replaySetup != null
            matchResultSink.record(
                com.wingedsheep.gameserver.stats.RecordedMatch(
                    gameId = gameSessionId,
                    format = statsLobby?.format?.name ?: gameSession.engineFormat::class.simpleName,
                    tournamentName = statsLobby?.let {
                        it.setNames.joinToString(" / ") + " " + it.format.name.lowercase()
                            .replaceFirstChar { c -> c.uppercase() }
                    },
                    lobbyId = lobbyId,
                    gameMode = gameMode,
                    ranked = gameSession.ranked,
                    frameCount = frameCount,
                    turnCount = gameSession.getStateForTesting()?.turnNumber ?: 0,
                    startedAt = gameSession.replayStartedAt,
                    endedAt = Instant.now(),
                    participants = gameSession.getPlayers().map { player ->
                        val identity = sessionRegistry.getIdentityByPlayerId(player.playerId)
                        val isAi = persistenceInfo[player.playerId]?.isAi == true
                        // Every seat's starting deck — read through the replay-setup fallback so a
                        // seat whose live entry went missing still lands in history with its deck.
                        val deckList = gameSession.getStartingDeckList(player.playerId)
                        val profile = deckList?.let { deckProfiler.profile(it, gameSession.quickGameSetCode) }
                        // Copies by canonical card name, plus the printing each was pinned to.
                        val recordedDeck = deckList?.let(com.wingedsheep.gameserver.stats.RecordedDeck::of)
                        com.wingedsheep.gameserver.stats.RecordedParticipant(
                            userId = identity?.userId,
                            playerName = player.playerName,
                            won = player.playerId in winnerIds,
                            colors = profile?.colors,
                            setCodes = profile?.setCodes,
                            isAi = isAi,
                            clientIp = if (isAi) null else identity?.clientIp,
                            deckCards = recordedDeck?.cards.orEmpty(),
                            deckPrintings = recordedDeck?.printings.orEmpty(),
                            // The AI never sits out a game, even one it only had to pass through.
                            tookAction = when {
                                isAi || player.playerId.value in actedIds -> true
                                completeLog -> false
                                else -> null
                            },
                        )
                    },
                )
            )

            // Ranked games adjust both players' ELO for the game's mode. Only fire for a game flagged
            // ranked at creation that ended with exactly two signed-in human seats (defensive: AI or
            // guest seats can never have been flagged ranked, but re-check rather than trust it). The
            // winner earns rating from the loser; a winner-less game (mutual loss / no contest) is a
            // draw. Per-game, so each game of a best-of-N tournament match counts.
            val rankedMode = gameSession.rankedMode
            if (gameSession.ranked && rankedMode != null) {
                val accounts = gameSession.getPlayers().mapNotNull { player ->
                    val identity = sessionRegistry.getIdentityByPlayerId(player.playerId)
                    val isAi = persistenceInfo[player.playerId]?.isAi == true
                    val userId = identity?.userId
                    if (isAi || userId == null) null else player.playerId to userId
                }
                if (accounts.size == 2) {
                    val (p1, u1) = accounts[0]
                    val (p2, u2) = accounts[1]
                    rankedResultSink.record(
                        com.wingedsheep.gameserver.ranking.RankedGameResult(
                            gameId = gameSessionId,
                            mode = rankedMode,
                            playerOneUserId = u1,
                            playerTwoUserId = u2,
                            winnerUserId = when (winnerId) {
                                p1 -> u1
                                p2 -> u2
                                else -> null
                            },
                        )
                    )
                }
            }
        }

        // Notify the dev LLM-tournament orchestrator (no-op for games it doesn't own).
        // Fired before cleanup so it can launch the next bracket game off its own coroutine.
        llmTournamentGameOverCallback?.let { callback ->
            val winnerLife = if (winnerId != null) {
                gameSession.getStateForTesting()?.lifeTotal(winnerId) ?: 0
            } else 0
            callback(gameSessionId, winnerId, winnerLife)
        }

        if (lobbyId == null) {
            runCatching { postGameCallback?.invoke(gameSession) }
                .onFailure { logger.error("Post-game setup failed for game $gameSessionId", it) }
        }

        gameRepository.remove(gameSessionId)
        mulliganBroadcastSent.remove(gameSessionId)
        aiGameManager.cleanupGame(gameSessionId)
    }

    /**
     * Settle a game played for ante (CR 407) — see [com.wingedsheep.engine.mechanics.ante.AnteSettlement]
     * for which cards changed hands. In a Limited tournament the cards move between the players'
     * pools for the rest of the event ([TournamentLobby.anteSettlesIntoPools]); everywhere else they
     * are spoils, recorded on the signed-in players' profiles. Null when the game wasn't for ante.
     */
    private fun settleAnte(gameSession: GameSession): com.wingedsheep.gameserver.protocol.AnteOutcome? {
        val state = gameSession.getStateForTesting() ?: return null
        if (!state.playingForAnte) return null
        val transfers = com.wingedsheep.engine.mechanics.ante.AnteSettlement.settle(state)
        val names = gameSession.getPlayers().associate { it.playerId to it.playerName }
        val lobby = gameRepository.getLobbyForGame(gameSession.sessionId)?.let { lobbyRepository.findLobbyById(it) }
        val intoPools = lobby?.anteSettlesIntoPools == true

        val refills = mutableMapOf<com.wingedsheep.sdk.model.EntityId, String?>()
        if (intoPools && transfers.isNotEmpty()) {
            for (transfer in transfers) {
                val change = lobby!!.transferAnteCard(transfer.fromPlayerId, transfer.toPlayerId, transfer.cardName)
                refills[transfer.cardId] = change?.refilledWith
            }
            lobbyRepository.saveLobby(lobby!!)
        } else if (transfers.isNotEmpty()) {
            val persistenceInfo = gameSession.getPlayerPersistenceInfo()
            val userIds = gameSession.getPlayers().associate { player ->
                val isAi = persistenceInfo[player.playerId]?.isAi == true
                player.playerId to if (isAi) null else sessionRegistry.getIdentityByPlayerId(player.playerId)?.userId
            }
            runCatching {
                anteSpoilsSink.record(transfers.map { t ->
                    com.wingedsheep.gameserver.stats.RecordedSpoil(
                        gameId = gameSession.sessionId,
                        cardName = t.cardName,
                        imageUri = t.imageUri,
                        winnerUserId = userIds[t.toPlayerId],
                        winnerName = names[t.toPlayerId] ?: "Opponent",
                        loserUserId = userIds[t.fromPlayerId],
                        loserName = names[t.fromPlayerId] ?: "Opponent",
                    )
                })
            }.onFailure { logger.error("Failed to record ante spoils for game ${gameSession.sessionId}", it) }
        }

        return com.wingedsheep.gameserver.protocol.AnteOutcome(
            scope = if (intoPools) com.wingedsheep.gameserver.protocol.AnteScope.EVENT
            else com.wingedsheep.gameserver.protocol.AnteScope.SPOILS,
            transfers = transfers.map { t ->
                com.wingedsheep.gameserver.protocol.AnteTransferInfo(
                    cardName = t.cardName,
                    imageUri = t.imageUri,
                    fromPlayerId = t.fromPlayerId,
                    fromPlayerName = names[t.fromPlayerId] ?: "Opponent",
                    toPlayerId = t.toPlayerId,
                    toPlayerName = names[t.toPlayerId] ?: "Opponent",
                    cause = t.cause.name,
                    refilledWith = refills[t.cardId],
                )
            },
        )
    }

    /**
     * End a game nobody is playing — the sweeper's [com.wingedsheep.gameserver.session.AbandonedGamePolicy]
     * or an admin from the Live overview. A started game ends as a draw through the normal game-over
     * path, so seats, spectators, the lobby, the replay and the AI controllers are all finalized as for
     * any other ending. A game still in its pregame has nothing to record and is simply dropped,
     * unless a tournament lobby is waiting on it (that lobby's own sweep owns it). Returns whether
     * anything was ended.
     */
    fun abandonGame(gameSession: GameSession, message: String): Boolean {
        if (gameSession.abandon(message)) {
            logger.info("Abandoning game ${gameSession.sessionId}: $message")
            handleGameOver(gameSession, GameOverReason.DRAW)
            return true
        }
        if (gameSession.isGameOver() || gameSession.adminSnapshot().started) return false
        if (gameRepository.getLobbyForGame(gameSession.sessionId) != null) return false
        logger.info("Dropping unstarted game ${gameSession.sessionId}: $message")
        gameSession.getPlayers().forEach { seats.release(gameSession, it.playerId) }
        gameRepository.remove(gameSession.sessionId)
        mulliganBroadcastSent.remove(gameSession.sessionId)
        aiGameManager.cleanupGame(gameSession.sessionId)
        return true
    }

    /**
     * [playerId] had [gameSession] open in no tab for too long, or disconnected for good. Concedes the
     * seat; if that ends the game (≤1 player remains, CR 104.2a) it is finalized, otherwise it
     * continues for the remaining seats (CR 800.4a) and the rebroadcast shows them the seat leave.
     */
    fun forfeitAwaySeat(gameSession: GameSession, playerId: EntityId) {
        gameSession.playerConcedes(playerId)
        if (gameSession.isGameOver()) {
            handleGameOver(gameSession, GameOverReason.DISCONNECTION)
        } else {
            broadcastStateUpdate(gameSession, emptyList())
        }
    }

    /**
     * [playerId] leaves a game against the AI because matchmaking found them a human opponent. The
     * seat concedes so the game ends cleanly and the AI shuts down, but quietly — see
     * [GameSession.departedForMatch].
     */
    fun leavePracticeGame(gameSession: GameSession, playerId: EntityId) {
        if (gameSession.isGameOver()) return
        logger.info("Player ${playerId.value} left practice game ${gameSession.sessionId} for a matchmade game")
        gameSession.departedForMatch += playerId
        val tab = gameSession.getPlayerSession(playerId)?.webSocketSession
        concedeSeat(gameSession, playerId)
        // The match takes over the home tab. A practice game in a tab of its own just closes there.
        if (tab != null && tab.isOpen && sessionRegistry.getIdentityByWsId(tab.id)?.webSocketSession?.id != tab.id) {
            sender.send(tab, ServerMessage.GameUnavailable(gameSession.sessionId))
        }
    }

    fun broadcastStateUpdate(gameSession: GameSession, events: List<GameEvent>) {
        val allEvents = processAutoPassLoop(gameSession, events)

        val sessionPlayers = gameSession.getPlayers()

        // AI players must always receive full StateUpdate (never deltas) because
        // they don't reconstruct state from diffs — they need the complete picture.
        if (aiGameManager.hasAiPlayer(gameSession.sessionId)) {
            sessionPlayers.forEach { session ->
                if (session.webSocketSession is AiWebSocketSession) {
                    gameSession.clearLastSentState(session.playerId)
                }
            }
        }

        // Log what the AI will receive at combat steps
        if (aiGameManager.hasAiPlayer(gameSession.sessionId)) {
            val state = gameSession.getStateForTesting()
            if (state != null && (state.step == com.wingedsheep.sdk.core.Step.DECLARE_ATTACKERS || state.step == com.wingedsheep.sdk.core.Step.DECLARE_BLOCKERS)) {
                val aiPlayer = sessionPlayers.find { it.webSocketSession is AiWebSocketSession }
                if (aiPlayer != null) {
                    val aiLegalActions = gameSession.getLegalActions(aiPlayer.playerId)
                    logger.info("AI combat state: step={}, priorityPlayer={}, aiPlayer={}, legalActions={}",
                        state.step, state.priorityPlayerId?.value, aiPlayer.playerId.value,
                        aiLegalActions.map { "${it.actionType}(${it.description})" })
                }
            }
        }

        try {
            sessionPlayers.forEach { session ->
                val update = gameSession.createStateUpdate(
                    session.playerId, allEvents,
                    useEngineDecisionIds = usesEngineDecisionIds(session),
                )
                if (update != null) sender.send(session.webSocketSession, update)
                else logger.warn("createStateUpdate returned null for player ${session.playerId.value}")
            }

            // After the state (so a client's roster already shows the seat as lost, and its board
            // has re-seated behind the overlay) but before the spectator feed.
            notifyEliminatedSeats(gameSession)

            // A restarted game (CR 728) and a subgame (CR 729) both begin with mulligans.
            if (allEvents.any { it is GameRestartedEvent || it is SubgameStartedEvent }) beginRestartedGameMulligans(gameSession)

            // Update spectators. (Replay recording no longer happens here — the compact replay
            // records the input stream as actions are applied, and reconstructs snapshots on demand.)
            val spectatorState = gameSession.buildSpectatorState(allEvents)
            if (spectatorState != null) {
                for (spectator in gameSession.getSpectators()) {
                    if (spectator.webSocketSession.isOpen) {
                        sender.send(spectator.webSocketSession, spectatorState)
                    }
                }
            }

            // Persist state after every update
            gameRepository.save(gameSession)

            // Update tournament overview life totals for waiting players (throttled)
            val lobbyId = gameRepository.getLobbyForGame(gameSession.sessionId)
            if (lobbyId != null) {
                val now = System.currentTimeMillis()
                val lastBroadcast = lastActiveMatchBroadcast[lobbyId] ?: 0L
                if (now - lastBroadcast >= activeMatchBroadcastIntervalMs) {
                    lastActiveMatchBroadcast[lobbyId] = now
                    broadcastActiveMatchesCallback?.invoke(lobbyId)
                }
            }
        } catch (e: Exception) {
            logger.error("Error broadcasting state update", e)
        }
    }

    /**
     * A card restarted the game (CR 728): the new game starts with mulligans like any other, so
     * every seat gets its opening-hand decision again — AI seats answer it through the same
     * message — and the "everyone has kept" broadcast is re-armed for this round.
     */
    private fun beginRestartedGameMulligans(gameSession: GameSession) {
        mulliganBroadcastSent.remove(gameSession.sessionId)
        val players = gameSession.getPlayers()
        for (player in players) {
            if (!gameSession.hasMulliganComplete(player.playerId)) sendMulliganDecision(gameSession, player)
        }
        // A hotseat seat has no connection of its own to answer the decision, so it keeps its seven.
        val connected = players.map { it.playerId }.toSet()
        val seats = gameSession.getStateSnapshot()?.turnOrder.orEmpty()
        for (seat in seats) {
            if (seat !in connected && !gameSession.hasMulliganComplete(seat)) gameSession.keepHand(seat)
        }
        checkMulliganPhaseComplete(gameSession)
    }

    private fun processAutoPassLoop(gameSession: GameSession, initialEvents: List<GameEvent>): List<GameEvent> {
        val allEvents = initialEvents.toMutableList()
        var loopCount = 0
        val maxLoops = 100

        while (loopCount < maxLoops) {
            val result = gameSession.advanceAutomaticPriority { player, state ->
                // AI seats choose their own declarations and can request other skipped windows.
                aiGameManager.isAiPlayer(player) && (
                    state.step == com.wingedsheep.sdk.core.Step.DECLARE_ATTACKERS ||
                        state.step == com.wingedsheep.sdk.core.Step.DECLARE_BLOCKERS ||
                        aiGameManager.aiWantsPriority(gameSession.sessionId, player, state)
                    )
            } ?: break
            when (result) {
                is GameSession.ActionResult.Success -> allEvents.addAll(result.events)
                is GameSession.ActionResult.PausedForDecision -> {
                    allEvents.addAll(result.events)
                    break
                }
                is GameSession.ActionResult.Failure -> {
                    logger.warn("Auto-pass failed: ${result.reason}")
                    break
                }
            }
            loopCount++
        }

        if (loopCount >= maxLoops) logger.warn("Auto-pass loop hit safety limit!")
        return allEvents
    }

    private fun getGameSession(session: WebSocketSession, playerSession: PlayerSession): GameSession? {
        val gameSessionId = playerSession.currentGameSessionId
        if (gameSessionId == null) {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Not in a game")
            return null
        }
        val gameSession = gameRepository.findById(gameSessionId)
        if (gameSession == null) {
            sender.sendError(session, ErrorCode.GAME_NOT_FOUND, "Game not found")
            return null
        }
        return gameSession
    }

    private fun handleUpdateAttackerTargets(session: WebSocketSession, message: ClientMessage.UpdateAttackerTargets) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        // Forward the attacker targets to every opponent (2-player = the one opponent), each in
        // their own card names
        val engineMessage = gameSession.fromSeat(
            playerSession.playerId, message, ClientMessage.UpdateAttackerTargets.serializer()
        ) ?: return
        val serverMessage = ServerMessage.OpponentAttackerTargets(engineMessage.selectedAttackers, engineMessage.attackerTargets)

        gameSession.getOpponentIds(playerSession.playerId).forEach { opponentId ->
            gameSession.getPlayerSession(opponentId)?.let {
                sender.send(
                    it.webSocketSession,
                    gameSession.toSeat(opponentId, serverMessage, ServerMessage.OpponentAttackerTargets.serializer())
                )
            }
        }

        // Also forward to all spectators so they can see attacker arrows in real-time
        for (spectator in gameSession.getSpectators()) {
            sender.send(spectator.webSocketSession, serverMessage)
        }
    }

    private fun handleUpdateBlockerAssignments(session: WebSocketSession, message: ClientMessage.UpdateBlockerAssignments) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        // Forward the blocker assignments to every opponent (2-player = the one opponent), each in
        // their own card names
        val engineMessage = gameSession.fromSeat(
            playerSession.playerId, message, ClientMessage.UpdateBlockerAssignments.serializer()
        ) ?: return
        val serverMessage = ServerMessage.OpponentBlockerAssignments(engineMessage.assignments)
        gameSession.getOpponentIds(playerSession.playerId).forEach { opponentId ->
            gameSession.getPlayerSession(opponentId)?.let {
                sender.send(
                    it.webSocketSession,
                    gameSession.toSeat(opponentId, serverMessage, ServerMessage.OpponentBlockerAssignments.serializer())
                )
            }
        }

        // Also forward to all spectators so they can see blocker arrows in real-time
        for (spectator in gameSession.getSpectators()) {
            sender.send(spectator.webSocketSession, serverMessage)
        }
    }

    private fun handleSetFullControl(session: WebSocketSession, message: ClientMessage.SetFullControl) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        gameSession.setFullControl(playerSession.playerId, message.enabled)
        logger.info("Player ${playerSession.playerName} set full control to ${message.enabled}")

        // Broadcast state update so the UI reflects the change
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleSetPriorityMode(session: WebSocketSession, message: ClientMessage.SetPriorityMode) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        val mode = when (message.mode) {
            "fast" -> GameSession.PriorityMode.FAST
            "auto" -> GameSession.PriorityMode.AUTO
            "stops" -> GameSession.PriorityMode.STOPS
            "fullControl" -> GameSession.PriorityMode.FULL_CONTROL
            else -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, "Invalid priority mode: ${message.mode}")
                return
            }
        }

        val stops = message.stops?.let {
            GameSession.StopOverrideSettings(it.myTurnStops, it.opponentTurnStops, it.ownStackStops)
        }
        gameSession.setPriorityMode(playerSession.playerId, mode, stops)
        logger.info("Player ${playerSession.playerName} set priority mode to ${message.mode}")

        // Broadcast state update so the UI reflects the change
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleSetNextResponse(session: WebSocketSession, message: ClientMessage.SetNextResponse) {
        val player = sessionRegistry.getPlayerSession(session.id) ?: return
        val game = getGameSession(session, player) ?: return
        game.setNextResponse(player.playerId, message.enabled, message.turnNumber)
        broadcastStateUpdate(game, emptyList())
    }

    private fun handleSetStopOverrides(session: WebSocketSession, message: ClientMessage.SetStopOverrides) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        gameSession.setStopOverrides(playerSession.playerId, message.myTurnStops, message.opponentTurnStops, message.ownStackStops)
        logger.info("Player ${playerSession.playerName} set stop overrides: myTurn=${message.myTurnStops}, opponentTurn=${message.opponentTurnStops}, ownStack=${message.ownStackStops}")

        // Broadcast state update so the UI reflects the change (and next stop point updates)
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleSetAbilityYield(session: WebSocketSession, message: ClientMessage.SetAbilityYield) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val gameSession = getGameSession(session, playerSession) ?: return

        val identity = com.wingedsheep.sdk.scripting.AbilityIdentity(
            message.cardDefinitionId,
            com.wingedsheep.sdk.scripting.AbilityId(message.abilityId)
        )
        gameSession.setAbilityYield(playerSession.playerId, identity, message.kind)
        logger.info("Player ${playerSession.playerName} set yield ${message.kind} on $identity")

        // Re-broadcast (drives the auto-pass loop in case the yield now lets the game advance).
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleClearAbilityYield(session: WebSocketSession, message: ClientMessage.ClearAbilityYield) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val gameSession = getGameSession(session, playerSession) ?: return

        val identity = com.wingedsheep.sdk.scripting.AbilityIdentity(
            message.cardDefinitionId,
            com.wingedsheep.sdk.scripting.AbilityId(message.abilityId)
        )
        gameSession.clearAbilityYield(playerSession.playerId, identity)
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleClearAllYields(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val gameSession = getGameSession(session, playerSession) ?: return

        gameSession.clearAllYields(playerSession.playerId)
        broadcastStateUpdate(gameSession, emptyList())
    }

    private fun handleSetTriggerOrdering(session: WebSocketSession, message: ClientMessage.SetTriggerOrdering) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }
        val gameSession = getGameSession(session, playerSession) ?: return

        gameSession.setManualTriggerOrdering(playerSession.playerId, message.manual)
    }

    private fun handleRequestUndo(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        val gameSession = getGameSession(session, playerSession) ?: return

        val result = gameSession.executeUndo(playerSession.playerId)
        when (result) {
            is GameSession.ActionResult.Success -> {
                logger.info("Player ${playerSession.playerName} undid their last action")
                broadcastStateUpdate(gameSession, emptyList())
            }
            is GameSession.ActionResult.Failure -> {
                sender.sendError(session, ErrorCode.INVALID_ACTION, result.reason)
            }
            is GameSession.ActionResult.PausedForDecision -> {
                // Should not happen for undo
                broadcastStateUpdate(gameSession, result.events)
            }
        }
    }

    private fun handleRequestResync(session: WebSocketSession) {
        val playerSession = sessionRegistry.getPlayerSession(session.id)
        if (playerSession == null) {
            sender.sendError(session, ErrorCode.NOT_CONNECTED, "Not connected")
            return
        }

        // Resync is a best-effort recovery probe the client fires on every tab return, including
        // from the game-over screen after the game has been torn down. With no live game there is
        // nothing to resync, so this is a silent no-op rather than a "Game not found" error.
        val gameSessionId = playerSession.currentGameSessionId ?: return
        val gameSession = gameRepository.findById(gameSessionId) ?: return

        logger.info("Player ${playerSession.playerName} requested state resync")
        // Clear cached state so the next update sends a full StateUpdate instead of a delta
        gameSession.clearLastSentState(playerSession.playerId)
        val update = gameSession.createStateUpdate(
            playerSession.playerId, emptyList(),
            useEngineDecisionIds = usesEngineDecisionIds(playerSession),
        )
        if (update != null) {
            sender.send(session, update)
        }
    }

    /**
     * In-process AI simulates responses against the raw engine snapshot, so it gets engine decision
     * IDs; a browser gets the epoch-prefixed token it must echo back. Every path that delivers a
     * state update derives this from the recipient — encoding for the wrong transport hands the AI
     * a token [GameSession.executeAiAction] then rejects, and the seat stops acting in silence.
     */
    private fun usesEngineDecisionIds(playerSession: PlayerSession): Boolean =
        playerSession.webSocketSession is AiWebSocketSession

    // =========================================================================
    // AI recovery (rewire AI into GameSessions restored from Redis on startup)
    // =========================================================================

    /**
     * Re-attach AI players to a [GameSession] that was restored from Redis.
     *
     * The restored session has its [GameState] but no live [PlayerSession]s and
     * no live [AiWebSocketSession]. For each AI player recorded in the session's
     * persistence info, this creates a fresh wired-up [AiWebSocketSession] (via
     * [AiGameManager.wireAiForGame]) and associates a [PlayerSession] back into
     * the session so that messages addressed to the AI flow through and so that
     * the engine's broadcast logic finds the AI in `players`.
     *
     * If no human player has reconnected yet, the AI sits idle until they do —
     * because `broadcastStateUpdate` only sends state to players present in the
     * session. Once the human reconnects via [associatePlayer] / `handleReconnect`,
     * the next broadcast lands at the AI's virtual session and play resumes.
     */
    fun rewireAiForRecoveredGame(gameSession: GameSession) {
        if (!aiGameManager.isEnabled) return
        val info = gameSession.getPlayerPersistenceInfo()
        val aiPlayers = info.filter { (_, pi) -> pi.isAi }
        if (aiPlayers.isEmpty()) return

        for ((aiPlayerId, pi) in aiPlayers) {
            val deckList = gameSession.getStartingDeckCardCounts(aiPlayerId)
            aiGameManager.wireAiForGame(
                gameSession = gameSession,
                aiPlayerId = aiPlayerId,
                deckList = deckList,
                onActionReady = { id, action, interactionEpoch ->
                    handleAiAction(gameSession, id, action, interactionEpoch)
                },
                onMulliganKeep = { id -> handleAiMulliganKeep(gameSession, id) },
                onMulliganTake = { id -> handleAiMulliganTake(gameSession, id) },
                onBottomCards = { id, cardIds -> handleAiBottomCards(gameSession, id, cardIds) }
            )

            val aiIdentity = sessionRegistry.getAllIdentities().firstOrNull { it.playerId == aiPlayerId }
            val newWs = aiIdentity?.webSocketSession
            if (newWs != null) {
                gameSession.associatePlayer(PlayerSession(
                    webSocketSession = newWs,
                    playerId = aiPlayerId,
                    playerName = pi.playerName,
                    currentGameSessionId = gameSession.sessionId
                ))

                // Nudge the AI with the message it would have received before the crash,
                // so it doesn't sit idle waiting for its next prompt.
                if (gameSession.isStarted) {
                    when {
                        gameSession.isAwaitingBottomCards(aiPlayerId) -> {
                            gameSession.getChooseBottomCardsMessage(aiPlayerId)?.let {
                                sender.send(newWs, it)
                            }
                        }
                        gameSession.isMulliganPhase && !gameSession.hasMulliganComplete(aiPlayerId) -> {
                            sender.send(newWs, gameSession.getMulliganDecision(aiPlayerId))
                        }
                    }
                }
            }
            logger.info("Re-attached AI {} to recovered game {}", aiPlayerId.value, gameSession.sessionId)
        }

        // After wiring all AI players, if the game is past mulligan, broadcast current
        // state so an AI with priority can act without waiting for a human to reconnect.
        if (gameSession.isStarted && !gameSession.isMulliganPhase) {
            broadcastStateUpdate(gameSession, emptyList())
        }
    }

    /**
     * On startup, after [SessionRecoveryService] has rehydrated AI identities and
     * loaded all GameSessions from Redis, walk every restored game and re-wire any
     * AI players. Without this, an AI mid-match before the crash would never act
     * again because its virtual WebSocket and game callbacks weren't persisted.
     */
    @EventListener(ApplicationReadyEvent::class)
    fun resumeAiGamesOnStartup() {
        val games = gameRepository.findAll()
        if (games.isEmpty()) return

        var rewired = 0
        for (game in games) {
            try {
                val before = game.getPlayerPersistenceInfo().count { (_, pi) -> pi.isAi }
                if (before == 0) continue
                rewireAiForRecoveredGame(game)
                rewired++
            } catch (e: Exception) {
                logger.error("Failed to re-wire AI for recovered game ${game.sessionId}", e)
            }
        }
        if (rewired > 0) logger.info("Re-wired AI for {} recovered game session(s)", rewired)
    }

    // =========================================================================
    // AI opponent callbacks (invoked async from AiWebSocketSession coroutine)
    // =========================================================================

    fun handleAiAction(
        gameSession: GameSession,
        aiPlayerId: EntityId,
        action: com.wingedsheep.engine.core.GameAction,
        interactionEpoch: String?
    ) {
        try {
            val result = gameSession.executeAiAction(aiPlayerId, action, interactionEpoch) ?: return
            when (result) {
                is GameSession.ActionResult.Success -> {
                    logger.debug("AI action executed successfully")
                    broadcastStateUpdate(gameSession, result.events)
                    if (gameSession.isGameOver()) handleGameOver(gameSession, events = result.events)
                }
                is GameSession.ActionResult.PausedForDecision -> {
                    logger.debug("AI action paused for decision: ${result.decision}")
                    broadcastStateUpdate(gameSession, result.events)
                }
                is GameSession.ActionResult.Failure -> {
                    val aiSession = gameSession.getPlayerSession(aiPlayerId)?.webSocketSession as? AiWebSocketSession
                    if (aiSession?.allowActionsOnlyFallback == false) {
                        logger.error(
                            "External AI action failed for seat {} in game {}: {} — refusing server-side strategic fallback",
                            aiPlayerId.value,
                            gameSession.sessionId,
                            result.reason,
                        )
                        return
                    }

                    // The chosen action was rejected (e.g. an illegal block the AI's combat model
                    // didn't foresee, like Ring-bearer "can't be blocked by greater power"). Try a
                    // sequence of step-appropriate, always-legal fallbacks so the game can't get
                    // stuck. During DECLARE_BLOCKERS/DECLARE_ATTACKERS, PassPriority is itself
                    // illegal ("you must declare blockers before passing priority"), so a do-nothing
                    // declaration must come first — otherwise the AI re-receives the same state and
                    // loops forever.
                    logger.warn("AI action failed: {} — trying safe fallbacks", result.reason)
                    var recovered = false
                    for (fallback in safeFallbackActions(gameSession, aiPlayerId)) {
                        // Undo can occur after the original rejection or between fallback attempts.
                        val fb = gameSession.executeAiAction(aiPlayerId, fallback, interactionEpoch) ?: return
                        when (fb) {
                            is GameSession.ActionResult.Success -> {
                                broadcastStateUpdate(gameSession, fb.events)
                                if (gameSession.isGameOver()) handleGameOver(gameSession, events = fb.events)
                                recovered = true
                            }
                            is GameSession.ActionResult.PausedForDecision -> {
                                broadcastStateUpdate(gameSession, fb.events)
                                recovered = true
                            }
                            is GameSession.ActionResult.Failure -> {
                                logger.warn("AI fallback {} also failed: {}", fallback::class.simpleName, fb.reason)
                            }
                        }
                        if (recovered) break
                    }
                    if (!recovered) {
                        // Last resort: broadcast current state so the AI gets another chance. That
                        // is a loop with nothing bounding it — the AI is handed the same state, so
                        // it re-chooses the same rejected action, and nothing was applied for the
                        // stall guard to notice — so the seat gets a bounded number of chances and
                        // is then conceded. See [GameStallGuard.onActionRejected].
                        val conceded = gameSession.noteAiActionRejected(aiPlayerId, interactionEpoch) ?: return
                        if (conceded) {
                            logger.error(
                                "AI seat {} has had {} actions in a row rejected with no legal " +
                                    "fallback in game {} — conceding the seat rather than " +
                                    "re-broadcasting forever",
                                aiPlayerId.value,
                                com.wingedsheep.gameserver.session.GameStallGuard.MAX_CONSECUTIVE_REJECTIONS,
                                gameSession.sessionId,
                            )
                            broadcastStateUpdate(gameSession, emptyList())
                            if (gameSession.isGameOver()) {
                                handleGameOver(gameSession, GameOverReason.CONCESSION)
                            }
                        } else {
                            broadcastStateUpdate(gameSession, emptyList())
                        }
                    }
                }
            }
        } catch (e: Exception) {
            logger.error("Error handling AI action", e)
        }
    }

    /**
     * Step-appropriate, always-legal recovery actions to try (in order) when an AI's chosen action
     * is rejected. During the declare steps a "do nothing" declaration (no blockers / no attackers)
     * is always legal and advances combat; `PassPriority` is NOT legal there, so it can only be the
     * last resort. Outside combat declaration, passing priority is the safe no-op.
     */
    private fun safeFallbackActions(
        gameSession: GameSession,
        aiPlayerId: EntityId
    ): List<com.wingedsheep.engine.core.GameAction> {
        // A pending decision blocks every priority action (pass included), and a decision
        // response that was just rejected is deterministic — re-submitting it can't succeed.
        // Cancelling the decision is the only fallback that can unwedge the game: cancellable
        // decisions (cast-time mode/target pauses) abort cleanly with no side effects, and
        // non-cancellable ones reject the cancel without state change, falling through to the
        // remaining fallbacks. Without this, an AI whose decision answer keeps failing (e.g. a
        // mid-cast pause whose eventual payment is impossible) loops forever.
        val pendingDecision = gameSession.getStateForTesting()?.pendingDecision
        val cancelPending = if (pendingDecision?.playerId == aiPlayerId) {
            listOf<com.wingedsheep.engine.core.GameAction>(
                com.wingedsheep.engine.core.SubmitDecision(
                    aiPlayerId,
                    com.wingedsheep.engine.core.CancelDecisionResponse(pendingDecision.id)
                )
            )
        } else {
            emptyList()
        }
        val pass = com.wingedsheep.engine.core.PassPriority(aiPlayerId)
        // If PassPriority is currently a legal action, we're in a priority window (e.g. after
        // blockers/attackers were already declared), not the actual declare-step decision. In that
        // case a do-nothing DeclareBlockers/DeclareAttackers can succeed as a no-op and hand
        // priority straight back to the AI → infinite loop. Pass FIRST so the loop breaks; keep the
        // do-nothing declaration only as a fallback for the genuine declare-step decision (where
        // PassPriority is NOT yet legal).
        val passIsLegal = gameSession.getLegalActions(aiPlayerId).any {
            it.action is com.wingedsheep.engine.core.PassPriority
        }
        // A declaration routed to the AI from another seat (Master Warcraft, Brutal Hordechief) is
        // still that seat's, so its do-nothing fallback must name that seat.
        val state = gameSession.getStateForTesting()
        val declaringSeat = state?.turnOrder?.firstOrNull {
            it != aiPlayerId && com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl.declarerFor(state, it) == aiPlayerId
        } ?: aiPlayerId
        return cancelPending + when (state?.step) {
            com.wingedsheep.sdk.core.Step.DECLARE_BLOCKERS -> {
                val declare = com.wingedsheep.engine.core.DeclareBlockers(declaringSeat, emptyMap())
                if (passIsLegal) listOf(pass, declare) else listOf(declare, pass)
            }
            com.wingedsheep.sdk.core.Step.DECLARE_ATTACKERS -> {
                val declare = com.wingedsheep.engine.core.DeclareAttackers(declaringSeat, emptyMap())
                if (passIsLegal) listOf(pass, declare) else listOf(declare, pass)
            }
            else -> listOf(pass)
        }
    }

    fun handleAiMulliganKeep(gameSession: GameSession, aiPlayerId: EntityId) {
        try {
            val selected = gameSession.getMulliganDecision(aiPlayerId).bestOpeningHand().first
            val result = gameSession.keepHand(aiPlayerId, selected)
            when (result) {
                is GameSession.MulliganActionResult.Success -> {
                    logger.info("AI kept hand")
                    checkMulliganPhaseComplete(gameSession)
                }
                is GameSession.MulliganActionResult.NeedsBottomCards -> {
                    logger.info("AI kept hand, needs to choose bottom cards")
                    // The AI will receive the ChooseBottomCards message via its virtual session
                    val msg = gameSession.getChooseBottomCardsMessage(aiPlayerId)
                    if (msg != null) {
                        val aiPlayer = gameSession.getPlayerSession(aiPlayerId)
                        if (aiPlayer != null) sender.send(aiPlayer.webSocketSession, msg)
                    }
                }
                is GameSession.MulliganActionResult.Failure -> {
                    logger.warn("AI mulligan keep failed: ${result.reason}")
                }
            }
        } catch (e: Exception) {
            logger.error("Error handling AI mulligan keep", e)
        }
    }

    fun handleAiMulliganTake(gameSession: GameSession, aiPlayerId: EntityId) {
        try {
            val result = gameSession.takeMulligan(aiPlayerId)
            when (result) {
                is GameSession.MulliganActionResult.Success -> {
                    logger.info("AI took mulligan")
                    // Send new mulligan decision to AI
                    val aiPlayer = gameSession.getPlayerSession(aiPlayerId)
                    if (aiPlayer != null) {
                        sendMulliganDecision(gameSession, aiPlayer)
                    }
                }
                is GameSession.MulliganActionResult.NeedsBottomCards -> {
                    val aiPlayer = gameSession.getPlayerSession(aiPlayerId)
                    if (aiPlayer != null) {
                        val msg = gameSession.getChooseBottomCardsMessage(aiPlayerId)
                        if (msg != null) sender.send(aiPlayer.webSocketSession, msg)
                    }
                }
                is GameSession.MulliganActionResult.Failure -> {
                    logger.warn("AI mulligan take failed: ${result.reason}")
                }
            }
        } catch (e: Exception) {
            logger.error("Error handling AI mulligan take", e)
        }
    }

    fun handleAiBottomCards(gameSession: GameSession, aiPlayerId: EntityId, cardIds: List<EntityId>) {
        try {
            val result = gameSession.chooseBottomCards(aiPlayerId, cardIds)
            when (result) {
                is GameSession.MulliganActionResult.Success -> {
                    logger.info("AI chose bottom cards")
                    checkMulliganPhaseComplete(gameSession)
                }
                is GameSession.MulliganActionResult.NeedsBottomCards -> {
                    logger.warn("AI bottom cards: unexpected NeedsBottomCards")
                }
                is GameSession.MulliganActionResult.Failure -> {
                    logger.warn("AI bottom cards failed: ${result.reason}")
                }
            }
        } catch (e: Exception) {
            logger.error("Error handling AI bottom cards", e)
        }
    }

    // Callbacks to avoid circular dependencies with LobbyHandler
    var joinSealedGameCallback: ((WebSocketSession, ClientMessage.JoinSealedGame) -> Unit)? = null
    var joinLobbyCallback: ((WebSocketSession, ClientMessage.JoinLobby) -> Unit)? = null
}
