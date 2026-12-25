package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AncestralMaskScenarioTest : ScenarioTestBase() {

    init {
        test("counts other enchantments controlled by either player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Ancestral Mask", "Grizzly Bears")
                .withCardAttachedTo(2, "Pacifism", "Grizzly Bears")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 7
        }
    }
}
