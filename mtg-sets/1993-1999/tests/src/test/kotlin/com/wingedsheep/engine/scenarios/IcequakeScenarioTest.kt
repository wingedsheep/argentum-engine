package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class IcequakeScenarioTest : ScenarioTestBase() {
    init {
        test("the destroyed snow land’s former controller takes the damage") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(2, "Snow-Covered Forest", 1)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Icequake")
                .build()
            game.castSpell(1, "Icequake", game.findPermanent("Snow-Covered Forest")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Snow-Covered Forest") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
