package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PrimalVigorScenarioTest : ScenarioTestBase() {
    init {
        test("the replacement doubles tokens for an opponent as well as the controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Primal Vigor")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()
            game.findPermanents("Soldier Token").size shouldBe 4
        }
    }
}
