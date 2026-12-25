package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JovenAndChandlerScenarioTest : ScenarioTestBase() {

    init {
        test("backup grants haste and two counters to another creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Joven and Chandler")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Joven and Chandler").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bear = game.findPermanent("Grizzly Bears")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(bear)).error shouldBe null
                game.resolveStack()
            }

            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe true
        }
    }
}
