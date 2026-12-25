package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HakbalOfTheSurgingSoulScenarioTest : ScenarioTestBase() {

    init {
        test("Merfolk explore before combat and an attack with no land to put draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hakbal of the Surging Soul")
                .apply { repeat(2) { withCardInLibrary(1, "Grizzly Bears") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Hakbal of the Surging Soul")!!) shouldBe 4
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hakbal of the Surging Soul" to 2)).error shouldBe null

            game.resolveStack()
            game.handSize(1) shouldBe 1
        }

        test("you choose which Merfolk explores next after seeing what the last one revealed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hakbal of the Surging Soul")
                .withCardOnBattlefield(1, "Merfolk of the Pearl Trident")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val hakbal = game.findPermanent("Hakbal of the Surging Soul")!!
            val pearl = game.findPermanent("Merfolk of the Pearl Trident")!!

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val order = game.getPendingDecision() as SelectCardsDecision
            order.options.toSet() shouldBe setOf(hakbal, pearl)
            game.submitDecision(CardsSelectedResponse(order.id, listOf(pearl))).error shouldBe null
            // The land went to hand, and the last Merfolk explores without another question.
            game.handSize(1) shouldBe 1
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(pearl) shouldBe 1
            game.state.projectedState.getPower(hakbal) shouldBe 4
        }
    }
}
