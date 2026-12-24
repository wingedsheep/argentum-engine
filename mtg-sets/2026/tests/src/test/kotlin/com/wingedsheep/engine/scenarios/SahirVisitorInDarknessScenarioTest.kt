package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SahirVisitorInDarknessScenarioTest : ScenarioTestBase() {

    init {
        test("the upkeep damage gives Sahir a single counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Sahir, Visitor in Darkness")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.state.projectedState.getPower(game.findPermanent("Sahir, Visitor in Darkness")!!) shouldBe 4
        }
    }
}
