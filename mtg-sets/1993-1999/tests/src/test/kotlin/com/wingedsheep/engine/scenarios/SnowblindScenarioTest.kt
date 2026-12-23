package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SnowblindScenarioTest : ScenarioTestBase() {
    init {
        test("switches snow counts on attack and leaves at least one toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(2, "Snowblind", "Grizzly Bears")
                .withLandsOnBattlefield(1, "Snow-Covered Forest", 1)
                .withLandsOnBattlefield(2, "Snow-Covered Plains", 3)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 1
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.projectedState.getPower(bear) shouldBe -1
            game.state.projectedState.getToughness(bear) shouldBe 1
        }
    }
}
