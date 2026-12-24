package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BalefulForceScenarioTest : ScenarioTestBase() {
    init {
        test("its controller draws and loses life on the opposing upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Baleful Force")
                .withCardInLibrary(1, "Forest")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.findCardsInHand(1, "Forest").size shouldBe 1
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
