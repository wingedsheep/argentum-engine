package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SublimeExhalationScenarioTest : ScenarioTestBase() {
    init {
        test("a single opponent reduces the generic cost by exactly one") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Sublime Exhalation")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            game.castSpell(1, "Sublime Exhalation").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Sublime Exhalation") shouldBe true
        }
    }
}
