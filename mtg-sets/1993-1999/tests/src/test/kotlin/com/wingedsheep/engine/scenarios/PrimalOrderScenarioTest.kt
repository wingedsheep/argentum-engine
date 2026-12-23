package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrimalOrderScenarioTest : ScenarioTestBase() {
    init {
        test("only the upkeep player's nonbasic lands count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Primal Order")
                .withCardOnBattlefield(1, "Aysen Abbey")
                .withCardOnBattlefield(2, "Castle Sengir")
                .withCardOnBattlefield(2, "Koskun Keep")
                .withCardOnBattlefield(2, "Swamp")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
