package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OvercookedScenarioTest : ScenarioTestBase() {

    init {
        test("without celebration the end step makes Food") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Overcooked")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.findPermanents("Food").size shouldBe 1
            game.isOnBattlefield("Food Fight") shouldBe false
        }
    }
}
