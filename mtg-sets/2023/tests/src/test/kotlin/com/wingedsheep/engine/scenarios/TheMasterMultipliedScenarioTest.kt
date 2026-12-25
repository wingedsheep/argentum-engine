package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheMasterMultipliedScenarioTest : ScenarioTestBase() {
    init {
        test("a token copy coexists with its original and a token ignores its own sacrifice trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Master, Multiplied")
                .withCardOnBattlefield(1, "The Master, Multiplied", isToken = true)
                .withCardOnBattlefield(1, "Ball Lightning", isToken = true)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.checkStateBasedActions().error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.findPermanents("The Master, Multiplied").size shouldBe 2
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Ball Lightning") shouldBe true
        }
    }
}
