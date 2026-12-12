package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Stonecloaker (PLC #19): two separate enters triggers, an untargeted bounce of your own creature and
 * a targeted graveyard exile.
 */
class StonecloakerScenarioTest : ScenarioTestBase() {

    private fun board(withBears: Boolean): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Stonecloaker")
            .withLandsOnBattlefield(1, "Plains", 3)
            .withCardOnBattlefield(2, "Savannah Lions")
            .withCardInGraveyard(2, "Hill Giant")
        if (withBears) builder.withCardOnBattlefield(1, "Grizzly Bears")
        return builder
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    private fun TestGame.castAndTargetGiant() {
        castSpell(1, "Stonecloaker").error shouldBe null
        resolveStack()
        selectTargets(findCardsInGraveyard(2, "Hill Giant")).error shouldBe null
        resolveStack()
    }

    init {
        test("returns the chosen creature you control and exiles the targeted card") {
            val game = board(withBears = true)
            game.castAndTargetGiant()

            val decision = game.getPendingDecision() as SelectCardsDecision
            withClue("only your own creatures, Stonecloaker included") {
                decision.options.toSet() shouldBe
                    setOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Stonecloaker")!!)
            }
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Stonecloaker") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
        }

        test("alone, it must return itself, and the exile still happens after it has left") {
            val game = board(withBears = false)
            game.state = game.state.withManualTriggerOrdering(game.player1Id, true)
            game.castSpell(1, "Stonecloaker").error shouldBe null
            game.resolveStack()

            val order = game.getPendingDecision() as OrderTriggersDecision
            withClue("the default resolves the exile first; put the bounce ahead of it") {
                game.submitDecision(TriggerOrderResponse(order.id, listOf(1, 0))).error shouldBe null
            }
            game.selectTargets(game.findCardsInGraveyard(2, "Hill Giant")).error shouldBe null

            game.passPriority()
            game.passPriority()
            game.isInHand(1, "Stonecloaker") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true

            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }
    }
}
