package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JusticeScenarioTest : ScenarioTestBase() {
    init {
        test("a red spell damages its caster even after leaving the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Justice")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 17
        }
    }
}
