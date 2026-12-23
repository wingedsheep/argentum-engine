package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BlizzardScenarioTest : ScenarioTestBase() {
    init {
        test("ordinary Forests cannot satisfy the snow casting condition") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Blizzard")
                .build()

            (game.castSpell(1, "Blizzard").error != null) shouldBe true
        }
    }
}
