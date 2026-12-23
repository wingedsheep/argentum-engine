package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RimeDryadScenarioTest : ScenarioTestBase() {
    init {
        test("a snow Forest enables snow forestwalk") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rime Dryad")
                .withCardOnBattlefield(2, "Snow-Covered Forest")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Rime Dryad" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Grizzly Bears" to listOf("Rime Dryad"))).error != null) shouldBe true
        }
    }
}
