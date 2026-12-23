package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ColdSnapScenarioTest : ScenarioTestBase() {
    init {
        test("damages the active player for each snow land that player controls") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cold Snap")
                .withLandsOnBattlefield(1, "Snow-Covered Forest", 1)
                .withLandsOnBattlefield(2, "Snow-Covered Island", 2)
                .withLandsOnBattlefield(2, "Forest", 1)
                .inPhase(Phase.ENDING, Step.END)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
