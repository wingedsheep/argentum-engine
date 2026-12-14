package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Dust Elemental (PLC) — "When this creature enters, return three creatures you control to their
 * owner's hand." The three are chosen on resolution (no target), the Elemental is a legal choice,
 * and a controller with fewer than three creatures returns all of them.
 */
class DustElementalScenarioTest : ScenarioTestBase() {

    init {
        context("Dust Elemental enters trigger") {
            test("with three other creatures: exactly three are chosen and the Elemental may stay") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Dust Elemental")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withCardOnBattlefield(2, "Elvish Warrior")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Dust Elemental").error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision() as SelectCardsDecision
                val others = listOf("Grizzly Bears", "Hill Giant", "Savannah Lions")
                    .map { game.findPermanent(it)!! }
                decision.options shouldContainExactlyInAnyOrder
                    others + game.findPermanent("Dust Elemental")!!
                decision.minSelections shouldBe 3
                decision.maxSelections shouldBe 3
                game.selectCards(others).error shouldBe null

                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Hill Giant") shouldBe true
                game.isInHand(1, "Savannah Lions") shouldBe true
                game.isOnBattlefield("Dust Elemental") shouldBe true
                game.isOnBattlefield("Elvish Warrior") shouldBe true
            }

            test("the Elemental may be one of the three") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Dust Elemental")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withCardOnBattlefield(2, "Elvish Warrior")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Dust Elemental").error shouldBe null
                game.resolveStack()

                val chosen = listOf("Dust Elemental", "Grizzly Bears", "Hill Giant")
                    .map { game.findPermanent(it)!! }
                game.selectCards(chosen).error shouldBe null

                game.isInHand(1, "Dust Elemental") shouldBe true
                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Hill Giant") shouldBe true
                game.isOnBattlefield("Savannah Lions") shouldBe true
            }

            test("with fewer than three creatures: all of them return, the Elemental included") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Dust Elemental")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Elvish Warrior")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Dust Elemental").error shouldBe null
                game.resolveStack()

                game.hasPendingDecision() shouldBe false
                game.isInHand(1, "Dust Elemental") shouldBe true
                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isOnBattlefield("Elvish Warrior") shouldBe true
            }
        }
    }
}
