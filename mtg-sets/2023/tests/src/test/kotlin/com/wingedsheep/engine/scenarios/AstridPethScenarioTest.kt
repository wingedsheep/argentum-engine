package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AstridPethScenarioTest : ScenarioTestBase() {

    init {
        test("Astrid makes a Food token when she enters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Astrid Peth")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Astrid Peth").error shouldBe null
            game.resolveStack()
            game.findPermanents("Food").size shouldBe 1
        }
    }
}
