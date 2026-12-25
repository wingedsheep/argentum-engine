package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrisonersDilemmaScenarioTest : ScenarioTestBase() {

    init {
        test("unanimous silence deals four") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Prisoner's Dilemma")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Prisoner's Dilemma").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.submitDecision(OptionChosenResponse(game.getPendingDecision()!!.id, 0)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
        }

        test("unanimous snitch deals eight") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Prisoner's Dilemma")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Prisoner's Dilemma").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.submitDecision(OptionChosenResponse(game.getPendingDecision()!!.id, 1)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 12
        }
    }
}
