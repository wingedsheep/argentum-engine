package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MaddeningWindScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature’s controller takes the damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Maddening Wind", "Grizzly Bears")
                .inPhase(Phase.ENDING, Step.END)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
