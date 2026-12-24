package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KindleScenarioTest : ScenarioTestBase() {
    init {
        test("counts copies across both graveyards and excludes the resolving spell") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Kindle")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInGraveyard(1, "Kindle")
                .withCardInGraveyard(2, "Kindle")
                .build()
            game.castSpellTargetingPlayer(1, "Kindle", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
