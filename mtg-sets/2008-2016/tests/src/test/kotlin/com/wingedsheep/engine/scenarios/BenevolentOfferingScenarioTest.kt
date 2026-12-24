package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BenevolentOfferingScenarioTest : ScenarioTestBase() {
    init {
        test("Spirit tokens count toward the independent life gains") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Benevolent Offering")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            game.castSpell(1, "Benevolent Offering").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Spirit Token").size shouldBe 6
            game.getLifeTotal(1) shouldBe 28
            game.getLifeTotal(2) shouldBe 26
        }
    }
}
