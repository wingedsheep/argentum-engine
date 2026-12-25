package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NephilimEpochalScenarioTest : ScenarioTestBase() {

    init {
        test("two Nephilim each count the other once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nephilim Epochal")
                .withCardOnBattlefield(1, "Glint-Eye Nephilim")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Nephilim Epochal")!!) shouldBe 5
            projected.getPower(game.findPermanent("Glint-Eye Nephilim")!!) shouldBe 3
        }
    }
}
