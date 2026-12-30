package com.wingedsheep.gameserver

import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.sdk.core.DeckFormat
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class QuickGameLobbyCommanderAiTest : GameServerTestBase() {

    init {
        test("host can fill and reopen a normal 1v1 lobby with an AI opponent") {
            val client = createClient()
            client.connectAs("Flexible Host")
            client.send(ClientMessage.CreateQuickGameLobby())
            eventually(5.seconds) {
                client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>()
                    .lastOrNull()?.players?.size shouldBe 1
            }

            client.send(ClientMessage.AddQuickGameAi)
            eventually(5.seconds) {
                val state = client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().lastOrNull()
                state?.vsAi shouldBe true
                state?.players?.count { it.isAi } shouldBe 1
            }

            client.send(ClientMessage.RemoveQuickGameAi)
            eventually(5.seconds) {
                val state = client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().lastOrNull()
                state?.vsAi shouldBe false
                state?.players?.size shouldBe 1
            }
            client.allErrors() shouldBe emptyList()
        }

        test("a seat on the Random tab is flagged randomDeck so a joining guest can follow it") {
            val host = createClient()
            host.connectAs("Random Host")
            host.send(ClientMessage.CreateQuickGameLobby())
            val lobbyId = eventually(5.seconds) {
                host.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().lobbyId
            }
            // An empty list is the Random tab's "roll me one".
            host.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = emptyMap()))

            val guest = createClient()
            guest.connectAs("Guest")
            guest.send(ClientMessage.JoinQuickGameLobby(lobbyId))
            eventually(5.seconds) {
                val players = guest.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().players
                players shouldHaveSize 2
                players.single { it.playerName == "Random Host" }.randomDeck shouldBe true
                // Nothing chosen is not the same as a rolled deck.
                players.single { it.playerName == "Guest" }.randomDeck shouldBe false
            }

            guest.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = mapOf("Plains" to 40)))
            eventually(5.seconds) {
                guest.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last()
                    .players.single { it.playerName == "Guest" }.randomDeck shouldBe false
            }
            host.allErrors() shouldBe emptyList()
            guest.allErrors() shouldBe emptyList()
        }

        test("only the host can change free mulligans in a casual Commander lobby") {
            val host = createClient()
            host.connectAs("Mulligan Host")
            host.send(ClientMessage.CreateQuickGameLobby(format = DeckFormat.COMMANDER, freeMulligans = 0))
            val lobbyId = eventually(5.seconds) {
                val state = host.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last()
                state.freeMulligans shouldBe 0
                state.lobbyId
            }
            val guest = createClient()
            guest.connectAs("Guest")
            guest.send(ClientMessage.JoinQuickGameLobby(lobbyId))
            eventually(5.seconds) {
                guest.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().freeMulligans shouldBe 0
            }
            guest.send(ClientMessage.SetQuickGameFreeMulligans(3))
            eventually(5.seconds) { guest.allErrors() shouldHaveSize 1 }
            host.send(ClientMessage.SetQuickGameFreeMulligans(-2))
            eventually(5.seconds) { host.allErrors() shouldHaveSize 1 }
            host.send(ClientMessage.SetQuickGameFreeMulligans(-1))
            eventually(5.seconds) {
                guest.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().freeMulligans shouldBe -1
            }
            host.send(ClientMessage.SetQuickGameLobbyFormat(null))
            eventually(5.seconds) {
                guest.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().freeMulligans shouldBe null
            }
            host.send(ClientMessage.SetQuickGameFreeMulligans(1))
            eventually(5.seconds) { host.allErrors() shouldHaveSize 2 }
        }

        test("AI quick lobby starts Commander with a host-supplied commander deck") {
            val client = createClient()
            client.connectAs("Commander Host")
            val library = mapOf("Plains" to 99)
            val commander = "Zetalpa, Primal Dawn"

            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }

            client.send(ClientMessage.SetQuickGameFreeMulligans(2))
            eventually(5.seconds) {
                client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().freeMulligans shouldBe 2
            }
            client.send(
                ClientMessage.SetQuickGameAiDeck(
                    AiDeckSpec.Fixed(
                        deckList = library,
                        label = "Zetalpa",
                        commander = commander,
                    )
                )
            )
            client.send(
                ClientMessage.SubmitQuickGameLobbyDeck(
                    deckList = library,
                    commander = commander,
                )
            )
            client.send(ClientMessage.SetQuickGameLobbyReady(true))

            eventually(10.seconds) {
                client.messages.any { it is ServerMessage.GameCreated } shouldBe true
            }
            for (taken in 0..3) {
                if (taken > 0) client.send(ClientMessage.Mulligan)
                eventually(5.seconds) {
                    val decision = client.messages.filterIsInstance<ServerMessage.MulliganDecision>().last()
                    decision.mulliganCount shouldBe taken
                    decision.freeMulligansRemaining shouldBe (2 - taken).coerceAtLeast(0)
                    decision.cardsToPutOnBottom shouldBe (taken - 2).coerceAtLeast(0)
                    decision.canMulligan shouldBe true
                    decision.hand shouldHaveSize 7
                }
            }
            client.allErrors() shouldBe emptyList()
        }

        test("the host can add a planar deck without putting it in either player's library") {
            val client = createClient()
            client.connectAs("Planar Host")
            val library = mapOf("Plains" to 99)
            val commander = "Zetalpa, Primal Dawn"
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }
            client.send(ClientMessage.SetQuickGameCommanderVariant(CommanderVariant.DOCTOR_WHO))
            eventually(5.seconds) {
                client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().commanderVariant shouldBe
                    CommanderVariant.DOCTOR_WHO
            }
            client.send(ClientMessage.SetQuickGameAiDeck(
                AiDeckSpec.Fixed(deckList = library, label = "Zetalpa", commander = commander)
            ))
            client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = library, commander = commander))
            client.send(ClientMessage.SetQuickGameLobbyReady(true))
            eventually(20.seconds) {
                client.messages.any { it is ServerMessage.MulliganDecision } shouldBe true
            }
            client.send(ClientMessage.KeepHand())
            eventually(20.seconds) {
                client.messages.any { it is ServerMessage.StateUpdate } shouldBe true
            }
            client.send(ClientMessage.RequestResync)
            eventually(10.seconds) {
                val table = client.latestState().shouldNotBeNull()
                table.cards.values.count { it.typeLine.startsWith("Plane —") } shouldBe 1
                table.zones.filter { it.zoneId.zoneType == com.wingedsheep.sdk.core.Zone.COMMAND }
                    .sumOf { it.size } shouldBe 3
            }
            client.allErrors() shouldBe emptyList()
        }

        test("AI quick lobby starts Commander with a generated AI deck") {
            // The Auto spec — the default, and what the lobby seats when the host never picks a
            // deck for the AI. It used to be unstartable under Commander rules: no generated deck
            // named a commander, and the engine refuses to initialise a commander game without one.
            val client = createClient()
            client.connectAs("Auto Commander Host")

            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }

            client.send(
                ClientMessage.SubmitQuickGameLobbyDeck(
                    deckList = mapOf("Plains" to 99),
                    commander = "Zetalpa, Primal Dawn",
                )
            )
            client.send(ClientMessage.SetQuickGameLobbyReady(true))

            eventually(30.seconds) {
                client.messages.any { it is ServerMessage.GameCreated } shouldBe true
            }

            // "Start *and complete*": the AI has to keep its hand and take turns, not just be seated.
            // A seat holding a commander-less deck would have failed at game init instead.
            eventually(30.seconds) {
                client.messages.any { it is ServerMessage.MulliganDecision } shouldBe true
            }
            client.send(ClientMessage.KeepHand())
            eventually(30.seconds) {
                client.messages.any { it is ServerMessage.StateUpdate } shouldBe true
            }
            // Routine updates are deltas; resync for a full state to assert the table's shape on.
            client.send(ClientMessage.RequestResync)
            eventually(30.seconds) {
                val state = client.latestState()
                state.shouldNotBeNull()
                state.players shouldHaveSize 2
                // CR 903.7 — 40 life each — and CR 903.6: every seat's commander in its own
                // command zone, the AI's generated one included.
                state.players.all { it.life == 40 } shouldBe true
                for (player in state.players) {
                    val commandZone = state.zones.firstOrNull {
                        it.zoneId.ownerId == player.playerId &&
                            it.zoneId.zoneType == com.wingedsheep.sdk.core.Zone.COMMAND
                    }
                    commandZone.shouldNotBeNull()
                    // The generated seat may be led by a partner pair (CR 702.124).
                    commandZone.size shouldBeInRange 1..2
                }
            }
            client.allErrors() shouldBe emptyList()
        }

        test("an AI seat plays a partner pair, with both commanders in its command zone (CR 702.124b)") {
            val client = createClient()
            client.connectAs("Partner Host")
            val pair = AiDeckSpec.Fixed(
                deckList = mapOf("Plains" to 98),
                commander = "Ishai, Ojutai Dragonspeaker",
                secondCommander = "Ravos, Soultender",
            )
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }

            // Ishai has partner, Zetalpa doesn't.
            client.send(ClientMessage.SetQuickGameAiDeck(pair.copy(secondCommander = "Zetalpa, Primal Dawn")))
            eventually(5.seconds) { client.allErrors() shouldHaveSize 1 }

            client.send(ClientMessage.SetQuickGameAiDeck(pair))
            eventually(5.seconds) {
                val aiDeck = client.messages.filterIsInstance<ServerMessage.QuickGameLobbyState>().last().aiDeck
                aiDeck?.commander shouldBe pair.commander
                aiDeck?.secondCommander shouldBe pair.secondCommander
                aiDeck?.cardCount shouldBe 100
            }
            client.send(
                ClientMessage.SubmitQuickGameLobbyDeck(mapOf("Plains" to 99), commander = "Zetalpa, Primal Dawn"),
            )
            client.send(ClientMessage.SetQuickGameLobbyReady(true))
            eventually(20.seconds) {
                client.messages.any { it is ServerMessage.MulliganDecision } shouldBe true
            }
            client.send(ClientMessage.KeepHand())
            eventually(20.seconds) {
                client.messages.any { it is ServerMessage.StateUpdate } shouldBe true
            }
            client.send(ClientMessage.RequestResync)
            eventually(10.seconds) {
                val table = client.latestState().shouldNotBeNull()
                table.cards.values.filter { it.isCommander }.map { it.name }.toSet() shouldBe
                    setOf("Ishai, Ojutai Dragonspeaker", "Ravos, Soultender", "Zetalpa, Primal Dawn")
                table.zones.filter { it.zoneId.zoneType == com.wingedsheep.sdk.core.Zone.COMMAND }
                    .map { it.size }.sorted() shouldBe listOf(1, 2)
            }
            client.allErrors() shouldHaveSize 1
        }

        test("a Random-pool human seat gets a commander too under Commander rules") {
            // An empty deck list is "Random pool". Under Commander rules that now means a generated
            // deck *and* its commander for the human seat as well, rather than a 40-card sealed pool
            // the engine then refuses to seat.
            val client = createClient()
            client.connectAs("Random Commander Host")

            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }

            client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = emptyMap()))
            client.send(ClientMessage.SetQuickGameLobbyReady(true))

            eventually(30.seconds) {
                client.messages.any { it is ServerMessage.GameCreated } shouldBe true
            }
            client.allErrors() shouldBe emptyList()
        }

        test("commander-shaped AI deck is rejected without a designated commander") {
            val client = createClient()
            client.connectAs("Commander Host")
            client.send(ClientMessage.CreateQuickGameLobby(vsAi = true, format = DeckFormat.COMMANDER))
            eventually(5.seconds) {
                client.messages.any { it is ServerMessage.QuickGameLobbyState } shouldBe true
            }

            client.send(
                ClientMessage.SetQuickGameAiDeck(
                    AiDeckSpec.Fixed(deckList = mapOf("Plains" to 100))
                )
            )

            eventually(5.seconds) {
                client.latestError()?.message?.contains("commander", ignoreCase = true) shouldBe true
            }
        }
    }
}
