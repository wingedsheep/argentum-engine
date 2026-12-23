package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GorillaPackScenarioTest : ScenarioTestBase() {
    init {
        test("own Forest keeps the creature in play but does not enable attacking") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gorilla Pack")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Plains")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            (game.declareAttackers(mapOf("Gorilla Pack" to 2)).error != null) shouldBe true
            game.isOnBattlefield("Gorilla Pack") shouldBe true
        }
    }
}
