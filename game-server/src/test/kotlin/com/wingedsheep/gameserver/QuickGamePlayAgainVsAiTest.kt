package com.wingedsheep.gameserver

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.gameserver.ai.AiWebSocketSession
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.beans.factory.annotation.Autowired
import kotlin.time.Duration.Companion.seconds

/**
 * Play Again after a vs-AI quick game replays the same two decks as dealt: a Random pool and the AI's
 * Auto deck are both rolled server-side, so a replay that re-resolved them would hand out new ones.
 */
class QuickGamePlayAgainVsAiTest(
    @param:Autowired private val gameRepository: GameRepository,
) : GameServerTestBase() {

    /** Each seat's deck (library + opening hand) as sorted card names: human first, then the AI. */
    private fun decksOf(sessionId: String): Pair<List<String>, List<String>> {
        val session = gameRepository.findById(sessionId).shouldNotBeNull()
        val state = session.getStateForTesting().shouldNotBeNull()
        fun deck(playerId: com.wingedsheep.sdk.model.EntityId) =
            (state.getZone(playerId, Zone.LIBRARY) + state.getZone(playerId, Zone.HAND))
                .mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }
                .sorted()
        val players = session.getPlayers()
        val human = players.single { it.webSocketSession !is AiWebSocketSession }
        val ai = players.single { it.webSocketSession is AiWebSocketSession }
        return deck(human.playerId) to deck(ai.playerId)
    }

    private suspend fun TestWebSocketClient.gameCreated(count: Int): String = eventually(30.seconds) {
        val created = messages.filterIsInstance<ServerMessage.GameCreated>()
        created.size shouldBe count
        messages.count { it is ServerMessage.MulliganDecision } shouldBe count
        created.last().sessionId
    }

    init {
        test("Play Again preserves the archenemy, scheme deck and starting life") {
            val client = createClient().apply { connectAs("Archenemy") }
            val library = mapOf("Plains" to 99)
            val commander = "Zetalpa, Primal Dawn"
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER, freeMulligans = -1))
            eventually(5.seconds) { client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true }
            client.send(ClientMessage.SetQuickGameCommanderVariant(CommanderVariant.ARCHENEMY))
            client.send(ClientMessage.SetQuickGameAiDeck(
                AiDeckSpec.Fixed(deckList = library, label = "Zetalpa", commander = commander)
            ))
            client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = library, commander = commander))
            client.send(ClientMessage.SetQuickGameLobbyReady(true))

            fun checkSetup(id: String) {
                client.messages.filterIsInstance<ServerMessage.MulliganDecision>().last().freeMulligansRemaining shouldBe -1
                val session = gameRepository.findById(id).shouldNotBeNull()
                val game = session.getStateForTesting().shouldNotBeNull()
                val host = session.getPlayers().single { it.webSocketSession !is AiWebSocketSession }.playerId
                val decks = game.variants.shouldNotBeNull()
                decks.archenemy shouldBe host
                decks.schemeDeck.distinct().size shouldBe 40
                game.activePlayerId shouldBe host
                game.turnOrder.map { game.lifeTotal(it) } shouldBe listOf(60, 60)
            }

            // Check both during mulligans, before a random scheme can change either player's life.
            val first = client.gameCreated(1)
            checkSetup(first)
            client.send(ClientMessage.KeepHand())
            client.send(ClientMessage.Concede())
            eventually(10.seconds) {
                client.messages.filterIsInstance<ServerMessage.GameOver>().lastOrNull()?.canPlayAgain shouldBe true
            }
            client.send(ClientMessage.PlayAgainVsAi(first))
            checkSetup(client.gameCreated(2))
            client.allErrors() shouldBe emptyList()
        }

        test("Play Again against the AI replays the same Random pool and the same AI deck") {
            val client = createClient().apply { connectAs("Play Again Host") }
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true))
            eventually(5.seconds) { client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true }
            // An empty list is the Random tab: the server rolls the pool, and the AI's Auto deck with it.
            client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = emptyMap()))
            client.send(ClientMessage.SetQuickGameLobbyReady(true))

            val firstId = client.gameCreated(1)
            val firstDecks = eventually(10.seconds) { decksOf(firstId).also { it.first.size shouldNotBe 0 } }
            client.send(ClientMessage.KeepHand())
            client.send(ClientMessage.Concede())

            val over = eventually(10.seconds) {
                client.messages.filterIsInstance<ServerMessage.GameOver>().lastOrNull().shouldNotBeNull()
            }
            over.canPlayAgain shouldBe true

            client.send(ClientMessage.PlayAgainVsAi(firstId))
            val secondId = client.gameCreated(2)
            secondId shouldNotBe firstId
            val secondDecks = eventually(10.seconds) { decksOf(secondId).also { it.first.size shouldNotBe 0 } }
            secondDecks.first shouldBe firstDecks.first
            secondDecks.second shouldBe firstDecks.second

            // The recipe was spent; the replay recorded its own, so Play Again chains from the new game.
            client.send(ClientMessage.PlayAgainVsAi(firstId))
            eventually(5.seconds) { client.latestError()?.message shouldBe "That game can no longer be played again" }
        }
    }
}
