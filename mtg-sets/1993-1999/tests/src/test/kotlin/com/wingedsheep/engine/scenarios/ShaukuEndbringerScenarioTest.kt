package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShaukuEndbringerScenarioTest : ScenarioTestBase() {
    init {
        test("its controller, not an opponent, loses 3 life at upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Shauku, Endbringer")
                .withCardInLibrary(2, "Swamp")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
