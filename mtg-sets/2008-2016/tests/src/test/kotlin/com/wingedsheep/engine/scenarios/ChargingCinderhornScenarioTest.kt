package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChargingCinderhornScenarioTest : ScenarioTestBase() {
    init {
        test("a quiet turn puts the first fury counter on before dealing damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Charging Cinderhorn")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
