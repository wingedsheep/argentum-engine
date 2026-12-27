package com.wingedsheep.gameserver

import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.ErrorCode
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.engine.core.PassPriority
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.seconds

class GameMulliganTest : GameServerTestBase() {
    init {
        context("Mulligan") {
            test("exiling the opening hand replaces it without using a mulligan") {
                val ctx = setupGame(mapOf("Serum Powder" to 40), skipMulligan = false)
                val client = ctx.player1.client
                val original = client.latestMulliganDecision()!!
                original.canExileAndRedraw shouldBe true

                client.send(ClientMessage.ExileAndRedraw())
                eventually(5.seconds) {
                    val decision = client.latestMulliganDecision()!!
                    decision.hand shouldHaveSize 7
                    decision.hand.intersect(original.hand.toSet()) shouldBe emptySet()
                    decision.mulliganCount shouldBe 0
                    decision.cardsToPutOnBottom shouldBe 0
                    decision.canExileAndRedraw shouldBe true
                }
            }

            test("a redraw after a counted mulligan uses the six remaining cards") {
                val client = setupGame(mapOf("Serum Powder" to 40), skipMulligan = false).player1.client
                client.send(ClientMessage.Mulligan)
                eventually(5.seconds) {
                    client.messages.any { it is ServerMessage.ChooseBottomCards } shouldBe true
                }
                val choose = client.messages.filterIsInstance<ServerMessage.ChooseBottomCards>().last()
                choose.cardsToPutOnBottom shouldBe 1
                choose.beforeKeeping shouldBe true
                client.send(ClientMessage.ChooseBottomCards(choose.hand.take(1)))
                eventually(5.seconds) {
                    client.latestMulliganDecision()!!.hand shouldHaveSize 6
                    client.latestMulliganDecision()!!.canExileAndRedraw shouldBe true
                }
                client.send(ClientMessage.ExileAndRedraw())
                eventually(5.seconds) {
                    val decision = client.latestMulliganDecision()!!
                    decision.hand shouldHaveSize 6
                    decision.hand.intersect(choose.hand.toSet()) shouldBe emptySet()
                    decision.mulliganCount shouldBe 1
                    decision.cardsToPutOnBottom shouldBe 0
                }
                client.send(ClientMessage.KeepHand())
                eventually(5.seconds) {
                    client.messages.any { it is ServerMessage.MulliganComplete } shouldBe true
                }
            }

            test("players receive mulligan decision after game starts") {
                val ctx = setupGame(monoGreenLands, skipMulligan = false)
                withClue("Player 1 should receive MulliganDecision") {
                    val decision1 = ctx.player1.client.latestMulliganDecision()
                    decision1 shouldNotBe null
                    decision1!!.hand shouldHaveSize 7
                    decision1.mulliganCount shouldBe 0
                }
            }

            test("keeping opening hand with no mulligans completes immediately") {
                val ctx = setupGame(monoGreenLands, skipMulligan = false)
                val client = ctx.player1.client
                client.send(ClientMessage.KeepHand())

                eventually(5.seconds) {
                    client.messages.any { it is ServerMessage.MulliganComplete } shouldBe true
                }
                val msg = client.messages.filterIsInstance<ServerMessage.MulliganComplete>().first()
                msg.finalHandSize shouldBe 7
            }

            test("mulligan gives new hand with same size") {
                val ctx = setupGame(monoGreenLands, skipMulligan = false)
                val client = ctx.player1.client
                val originalHand = client.latestMulliganDecision()!!.hand
                val countBefore = client.messages.filterIsInstance<ServerMessage.MulliganDecision>().size

                client.send(ClientMessage.Mulligan)

                eventually(5.seconds) {
                    client.messages.filterIsInstance<ServerMessage.MulliganDecision>().size shouldBeGreaterThan countBefore
                }

                val newDecision = client.latestMulliganDecision()!!
                newDecision.hand shouldHaveSize 7
                newDecision.mulliganCount shouldBe 1
                newDecision.cardsToPutOnBottom shouldBe 1
                (newDecision.hand != originalHand) shouldBe true
            }

            test("keeping after mulligan requires choosing cards to put on bottom") {
                val ctx = setupGame(monoGreenLands, skipMulligan = false)
                val client = ctx.player1.client

                // Mulligan first
                val countBefore = client.messages.filterIsInstance<ServerMessage.MulliganDecision>().size
                client.send(ClientMessage.Mulligan)

                eventually(5.seconds) {
                    client.messages.filterIsInstance<ServerMessage.MulliganDecision>().size shouldBeGreaterThan countBefore
                }

                // Then keep
                client.send(ClientMessage.KeepHand())
                eventually(5.seconds) {
                    client.messages.filterIsInstance<ServerMessage.ChooseBottomCards>().isNotEmpty() shouldBe true
                }

                val chooseMsg = client.messages.filterIsInstance<ServerMessage.ChooseBottomCards>().last()
                chooseMsg.hand shouldHaveSize 7
                chooseMsg.cardsToPutOnBottom shouldBe 1
                chooseMsg.beforeKeeping shouldBe false

                // A reconnect asks again with the same cards, and the answer still counts.
                val token = client.messages.filterIsInstance<ServerMessage.Connected>().first().token
                client.close()
                val returned = createClient()
                returned.connect()
                returned.send(ClientMessage.Connect("Alice", token))
                eventually(5.seconds) {
                    returned.latestChooseBottomCards() shouldBe chooseMsg
                }
                returned.send(ClientMessage.ChooseBottomCards(chooseMsg.hand.take(1)))
                eventually(5.seconds) {
                    returned.messages.filterIsInstance<ServerMessage.MulliganComplete>().single().finalHandSize shouldBe 6
                }
            }

            test("cannot submit game action during mulligan phase") {
                val ctx = setupGame(monoGreenLands, skipMulligan = false)
                ctx.player1.client.send(ClientMessage.SubmitAction(PassPriority(ctx.player1.id)))

                eventually(5.seconds) {
                    ctx.player1.client.allErrors().isNotEmpty() shouldBe true
                }
                ctx.player1.client.latestError()?.code shouldBe ErrorCode.INVALID_ACTION
            }
        }
    }
}
