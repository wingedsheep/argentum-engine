package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NecrogoyfScenarioTest : ScenarioTestBase() {

    init {
        test("only creature cards increase the goyf’s power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Necrogoyf")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val permanent = game.findPermanent("Necrogoyf")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 4
        }
    }
}
