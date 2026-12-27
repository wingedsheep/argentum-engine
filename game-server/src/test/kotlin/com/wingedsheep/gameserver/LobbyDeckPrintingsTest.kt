package com.wingedsheep.gameserver

import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.DeckEntryDTO
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import kotlin.time.Duration.Companion.seconds

/** The printing a player picked in the deckbuilder is the art their cards show in the game. */
class LobbyDeckPrintingsTest : GameServerTestBase() {

    @Autowired
    lateinit var printingRegistry: PrintingRegistry

    init {
        test("quick lobby: library, commander and the AI's chosen deck keep their printings") {
            val plains = printingRegistry.pickablePrintingsOf("Plains")
                .first { it.ref != printingRegistry.defaultPrinting("Plains")?.ref }
            // A printing of a set we haven't authored, as the picker offers.
            val zetalpa = printingRegistry.getPrinting("C19", "79").shouldNotBeNull()
            val commander = "Zetalpa, Primal Dawn"
            val library = mapOf("Plains" to 99)

            val client = createClient()
            client.connectAs("Art Picker")
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }
            client.send(
                ClientMessage.SetQuickGameAiDeck(
                    AiDeckSpec.Fixed(library, commander = commander, printings = mapOf(commander to zetalpa.ref)),
                ),
            )
            client.send(
                ClientMessage.SubmitQuickGameLobbyDeck(
                    deckList = library,
                    commander = commander,
                    cardEntries = List(99) { DeckEntryDTO("Plains", plains.ref) },
                    commanderPrinting = zetalpa.ref,
                ),
            )
            client.send(ClientMessage.SetQuickGameLobbyReady(true))
            eventually(10.seconds) { client.messages.any { it is ServerMessage.MulliganDecision } shouldBe true }
            client.send(ClientMessage.KeepHand())
            eventually(30.seconds) { client.messages.any { it is ServerMessage.StateUpdate } shouldBe true }
            client.send(ClientMessage.RequestResync)
            eventually(10.seconds) {
                val state = client.latestState().shouldNotBeNull()
                val commanders = state.zones.filter { it.zoneId.zoneType == Zone.COMMAND }
                    .flatMap { it.cardIds }.mapNotNull { state.cards[it] }.filter { it.name == commander }
                commanders.map { it.imageUri } shouldBe listOf(zetalpa.imageUri, zetalpa.imageUri)
                val hand = state.zones.filter { it.zoneId.zoneType == Zone.HAND }
                    .flatMap { it.cardIds }.mapNotNull { state.cards[it] }
                hand.shouldNotBeEmpty()
                hand.map { it.imageUri }.toSet() shouldBe setOf(plains.imageUri)
            }
            client.allErrors() shouldBe emptyList()
        }

        for (mode in listOf("FREE_FOR_ALL", "TOURNAMENT")) {
            test("premade $mode lobby: a brought deck keeps its printings over the lobby's land art") {
                val forest = printingRegistry.pickablePrintingsOf("Forest")
                    .first { it.setCode != "POR" && it.ref != printingRegistry.defaultPrinting("Forest")?.ref }
                val host = createClient()
                host.connectAs("Host $mode")
                host.send(
                    ClientMessage.CreateTournamentLobby(
                        setCodes = listOf("POR"), format = "PREMADE_DECKS", maxPlayers = 2, gameMode = mode,
                    ),
                )
                val lobbyId = eventually(5.seconds) {
                    host.messages.filterIsInstance<ServerMessage.LobbyCreated>().first().lobbyId
                }
                val guest = createClient()
                guest.connectAs("Guest $mode")
                guest.send(ClientMessage.JoinLobby(lobbyId))
                val clients = listOf(host, guest)
                eventually(5.seconds) { guest.messages.any { it is ServerMessage.LobbyUpdate } shouldBe true }
                for (client in clients) {
                    client.send(
                        ClientMessage.SubmitSealedDeck(
                            deckList = mapOf("Forest" to 40),
                            cardEntries = List(40) { DeckEntryDTO("Forest", forest.ref) },
                        ),
                    )
                }
                eventually(5.seconds) {
                    clients.all { c -> c.messages.any { it is ServerMessage.DeckSubmitted } } shouldBe true
                }
                host.send(ClientMessage.StartTournamentLobby)
                if (mode == "TOURNAMENT") {
                    eventually(10.seconds) {
                        clients.all { c -> c.messages.any { it is ServerMessage.TournamentStarted } } shouldBe true
                    }
                    clients.forEach { it.send(ClientMessage.ReadyForNextRound) }
                }
                eventually(10.seconds) {
                    clients.all { c -> c.messages.any { it is ServerMessage.MulliganDecision } } shouldBe true
                }
                clients.forEach { it.send(ClientMessage.KeepHand()) }
                eventually(10.seconds) {
                    clients.all { c -> c.messages.any { it is ServerMessage.StateUpdate } } shouldBe true
                }
                host.send(ClientMessage.RequestResync)
                eventually(10.seconds) {
                    val state = host.latestState().shouldNotBeNull()
                    val hand = state.zones.filter { it.zoneId.zoneType == Zone.HAND }
                        .flatMap { it.cardIds }.mapNotNull { state.cards[it] }
                    hand.shouldNotBeEmpty()
                    hand.map { it.imageUri }.toSet() shouldBe setOf(forest.imageUri)
                }
                clients.flatMap { it.allErrors() } shouldBe emptyList()
            }
        }
    }
}
