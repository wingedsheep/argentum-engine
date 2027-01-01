package com.wingedsheep.gameserver

import com.wingedsheep.engine.view.ClientGameState
import com.wingedsheep.engine.view.ClientPlayer
import com.wingedsheep.engine.view.ClientZone
import com.wingedsheep.engine.view.StateDiffCalculator
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.engine.view.LegalActionInfo
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.*
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.ints.shouldBeGreaterThan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketHttpHeaders
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.client.standard.StandardWebSocketClient
import org.springframework.web.socket.handler.TextWebSocketHandler
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.seconds

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class GameServerTestBase : FunSpec() {

    @LocalServerPort
    protected var port: Int = 0

    protected val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        classDiscriminator = "type"
        serializersModule = engineSerializersModule
    }

    protected val activeClients = mutableListOf<TestWebSocketClient>()
    private val activeContainers = mutableListOf<org.apache.tomcat.websocket.WsWebSocketContainer>()

    override suspend fun afterTest(testCase: io.kotest.core.test.TestCase, result: io.kotest.engine.test.TestResult) {
        activeClients.forEach { it.close() }
        activeClients.clear()
        activeContainers.forEach { runCatching { it.destroy() } }
        activeContainers.clear()
        super.afterTest(testCase, result)
    }

    protected fun createWsContainer() = org.apache.tomcat.websocket.WsWebSocketContainer().apply {
        defaultMaxSessionIdleTimeout = 300_000L
        defaultMaxTextMessageBufferSize = 1024 * 1024
        defaultMaxBinaryMessageBufferSize = 1024 * 1024
    }.also { activeContainers.add(it) }

    protected fun createClient(): TestWebSocketClient {
        val client = TestWebSocketClient(json, createWsContainer(), wsUrl())
        activeClients.add(client)
        return client
    }

    protected fun wsUrl(): String = "ws://localhost:$port/game"

    // Fixtures
    protected val monoGreenLands = mapOf("Forest" to 40)
    protected val greenCreatures = mapOf("Forest" to 24, "Grizzly Bears" to 16)
    protected val portalDeck = mapOf(
        "Forest" to 24,
        "Grizzly Bears" to 12,
        "Elite Cat Warrior" to 4
    )

    // =========================================================================
    // TestWebSocketClient (Nested Class with Helpers)
    // =========================================================================
    class TestWebSocketClient(
        private val json: Json,
        private val container: jakarta.websocket.WebSocketContainer,
        private val url: String
    ) {
        private var session: WebSocketSession? = null
        val messages = CopyOnWriteArrayList<ServerMessage>()
        private val connectLatch = CountDownLatch(1)
        private val closed = AtomicBoolean(false)
        private val stateUpdateCounter = java.util.concurrent.atomic.AtomicInteger(0)

        /** The latest resolved (full) game state, built by applying deltas */
        @Volatile
        private var resolvedState: ClientGameState? = null

        /** The latest legal actions from any state update (full or delta) */
        @Volatile
        private var resolvedLegalActions: List<LegalActionInfo> = emptyList()

        /** The latest pending decision from any state update (full or delta) */
        @Volatile
        private var resolvedPendingDecision: com.wingedsheep.engine.core.PendingDecision? = null

        @Volatile
        private var resolvedInteractionEpoch: String? = null

        val isOpen: Boolean get() = session?.isOpen == true && !closed.get()

        fun stateUpdateCount(): Int = stateUpdateCounter.get()

        suspend fun connect() {
            withContext(Dispatchers.IO) {
                val client = StandardWebSocketClient(container)
                session = client.execute(
                    object : TextWebSocketHandler() {
                        override fun afterConnectionEstablished(session: WebSocketSession) {
                            connectLatch.countDown()
                        }

                        override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
                            if (closed.get()) return
                            try {
                                val serverMessage = json.decodeFromString<ServerMessage>(message.payload)
                                messages.add(serverMessage)
                                when (serverMessage) {
                                    is ServerMessage.StateUpdate -> {
                                        resolvedState = serverMessage.state
                                        resolvedLegalActions = serverMessage.legalActions
                                        resolvedPendingDecision = serverMessage.pendingDecision
                                        resolvedInteractionEpoch = serverMessage.interactionEpoch
                                        stateUpdateCounter.incrementAndGet()
                                        answerEmptyOpeningHand(serverMessage.pendingDecision, serverMessage.autoAnswer, serverMessage.interactionEpoch)
                                    }
                                    is ServerMessage.StateDeltaUpdate -> {
                                        val prev = resolvedState
                                        if (prev != null) {
                                            resolvedState = applyDelta(prev, serverMessage.delta)
                                            resolvedLegalActions = serverMessage.legalActions
                                            resolvedPendingDecision = serverMessage.pendingDecision
                                            resolvedInteractionEpoch = serverMessage.interactionEpoch
                                        }
                                        stateUpdateCounter.incrementAndGet()
                                        answerEmptyOpeningHand(serverMessage.pendingDecision, serverMessage.autoAnswer, serverMessage.interactionEpoch)
                                    }
                                    else -> { /* other message types */ }
                                }
                            } catch (e: Exception) {
                                // Ignore cleanup errors
                            }
                        }

                        override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
                            closed.set(true)
                        }

                        override fun handleTransportError(session: WebSocketSession, exception: Throwable) {
                            closed.set(true)
                        }
                    },
                    WebSocketHttpHeaders(),
                    URI.create(url)
                ).get(10, TimeUnit.SECONDS)

                if (!connectLatch.await(10, TimeUnit.SECONDS)) {
                    error("WebSocket connection timeout")
                }
            }
        }

        /**
         * Every game opens by asking each player about their opening hand (CR 103.6). Like the browser,
         * pass on the server's answer when there is nothing in it to use.
         */
        private fun answerEmptyOpeningHand(
            decision: com.wingedsheep.engine.core.PendingDecision?,
            autoAnswer: com.wingedsheep.engine.core.DecisionResponse?,
            interactionEpoch: String?,
        ) {
            if (autoAnswer == null || (decision as? com.wingedsheep.engine.core.SelectCardsDecision)?.openingHand != true) return
            val answer = com.wingedsheep.engine.core.SubmitDecision(decision.playerId, autoAnswer)
            send(ClientMessage.SubmitAction(answer, interactionEpoch = interactionEpoch))
        }

        /** Synchronized: the socket's own thread answers opening-hand questions while a test sends. */
        @Synchronized
        fun send(message: ClientMessage) {
            check(!closed.get()) { "Cannot send on closed connection" }
            check(session?.isOpen == true) { "WebSocket session is not open" }
            session?.sendMessage(TextMessage(json.encodeToString(message)))
        }

        fun close() {
            if (closed.compareAndSet(false, true)) {
                runCatching { session?.close() }
            }
        }

        // --- Public Helper Methods ---

        suspend fun connectAs(playerName: String): String {
            connect()
            send(ClientMessage.Connect(playerName))
            eventually(5.seconds) {
                messages.any { it is ServerMessage.Connected } shouldBe true
            }
            return messages.filterIsInstance<ServerMessage.Connected>().first().playerId
        }

        fun latestState(): ClientGameState? = resolvedState

        fun requireLatestState(): ClientGameState =
            latestState() ?: error("No state update received")

        fun allStateUpdates(): List<ServerMessage.StateUpdate> =
            messages.filterIsInstance<ServerMessage.StateUpdate>()

        fun allErrors(): List<ServerMessage.Error> =
            messages.filterIsInstance<ServerMessage.Error>()

        fun latestError(): ServerMessage.Error? =
            allErrors().lastOrNull()

        fun latestMulliganDecision(): ServerMessage.MulliganDecision? =
            messages.filterIsInstance<ServerMessage.MulliganDecision>().lastOrNull()

        fun latestChooseBottomCards(): ServerMessage.ChooseBottomCards? =
            messages.filterIsInstance<ServerMessage.ChooseBottomCards>().lastOrNull()

        fun mulliganComplete(): Boolean =
            messages.any { it is ServerMessage.MulliganComplete }

        fun latestLegalActions(): List<LegalActionInfo> = resolvedLegalActions

        fun latestPendingDecision(): com.wingedsheep.engine.core.PendingDecision? = resolvedPendingDecision

        fun latestInteractionEpoch(): String? = resolvedInteractionEpoch

        suspend fun submitAndWait(action: GameAction): ClientGameState {
            val countBefore = stateUpdateCount()
            send(ClientMessage.SubmitAction(action, interactionEpoch = resolvedInteractionEpoch))
            eventually(5.seconds) {
                stateUpdateCount() shouldBeGreaterThan countBefore
            }
            return requireLatestState()
        }

        private fun applyDelta(previous: ClientGameState, delta: com.wingedsheep.engine.view.StateDelta): ClientGameState {
            val prevCards = previous.cards.toMutableMap()
            delta.removedCardIds?.forEach { prevCards.remove(it) }
            delta.addedCards?.forEach { (id, card) -> prevCards[id] = card }
            delta.updatedCards?.forEach { (id, card) -> prevCards[id] = card }

            val updatedZones = delta.updatedZones
            val zones = if (updatedZones != null) {
                val updatedMap = updatedZones.associateBy { it.zoneId }
                previous.zones.map { updatedMap[it.zoneId] ?: it }
            } else {
                previous.zones
            }

            val newLogEntries = delta.newLogEntries
            val gameLog = if (newLogEntries != null) {
                previous.gameLog + newLogEntries
            } else {
                previous.gameLog
            }

            val combat = when {
                delta.combatCleared == true -> null
                delta.combat != null -> delta.combat
                else -> previous.combat
            }

            return previous.copy(
                cards = prevCards,
                zones = zones,
                players = delta.players,
                currentPhase = delta.currentPhase ?: previous.currentPhase,
                currentStep = delta.currentStep ?: previous.currentStep,
                activePlayerId = delta.activePlayerId ?: previous.activePlayerId,
                priorityPlayerId = delta.priorityPlayerId ?: previous.priorityPlayerId,
                turnNumber = delta.turnNumber ?: previous.turnNumber,
                isGameOver = delta.isGameOver ?: previous.isGameOver,
                winnerId = if (delta.winnerId != null) delta.winnerId else previous.winnerId,
                combat = combat,
                gameLog = gameLog,
            )
        }
    }

    data class GameContext(
        val sessionId: String,
        val player1: PlayerContext,
        val player2: PlayerContext
    )

    data class PlayerContext(
        val id: EntityId,
        val client: TestWebSocketClient,
        val name: String
    )

    // Helper functions for setup
    protected suspend fun setupGame(
        deck: Map<String, Int> = greenCreatures,
        player1Name: String = "Alice",
        player2Name: String = "Bob",
        skipMulligan: Boolean = true
    ): GameContext {
        val client1 = createClient()
        val client2 = createClient()

        val player1Id = client1.connectAs(player1Name)
        val player2Id = client2.connectAs(player2Name)

        client1.send(ClientMessage.CreateGame(deck))
        eventually(5.seconds) {
            client1.messages.any { it is ServerMessage.GameCreated } shouldBe true
        }

        val sessionId = client1.messages.filterIsInstance<ServerMessage.GameCreated>().first().sessionId
        client2.send(ClientMessage.JoinGame(sessionId, deck))

        eventually(5.seconds) {
            client1.messages.any { it is ServerMessage.GameStarted } shouldBe true
            client2.messages.any { it is ServerMessage.GameStarted } shouldBe true
        }

        eventually(5.seconds) {
            (client1.latestMulliganDecision() != null && client2.latestMulliganDecision() != null) shouldBe true
        }

        val ctx = GameContext(
            sessionId = sessionId,
            player1 = PlayerContext(EntityId.of(player1Id), client1, player1Name),
            player2 = PlayerContext(EntityId.of(player2Id), client2, player2Name)
        )

        if (skipMulligan) {
            client1.send(ClientMessage.KeepHand())
            client2.send(ClientMessage.KeepHand())
            eventually(5.seconds) {
                // Past the opening-hand questions and into the first turn.
                listOf(client1, client2).forEach { it.latestState().shouldNotBeNull().currentStep shouldNotBe Step.UNTAP }
            }
        }
        return ctx
    }

    protected fun GameContext.activePlayer(): PlayerContext {
        val state = player1.client.requireLatestState()
        return if (state.activePlayerId == player1.id) player1 else player2
    }

    protected fun ClientGameState.hand(playerId: EntityId): ClientZone =
        zones.find { it.zoneId.zoneType == Zone.HAND && it.zoneId.ownerId == playerId }
            ?: error("Hand zone for $playerId not found")

    protected fun ClientGameState.battlefield(): ClientZone =
        zones.find { it.zoneId.zoneType == Zone.BATTLEFIELD }
            ?: error("Battlefield zone not found")

    protected fun ClientGameState.player(playerId: EntityId): ClientPlayer =
        players.find { it.playerId == playerId } ?: error("Player $playerId not found")
}
