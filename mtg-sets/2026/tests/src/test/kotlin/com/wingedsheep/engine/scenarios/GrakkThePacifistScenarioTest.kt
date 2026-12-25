package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrakkThePacifistScenarioTest : ScenarioTestBase() {

    init {
        test("cannot be declared as an attacker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grakk the Pacifist")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Grakk the Pacifist" to 2)).error != null) shouldBe true
        }
    }
}
