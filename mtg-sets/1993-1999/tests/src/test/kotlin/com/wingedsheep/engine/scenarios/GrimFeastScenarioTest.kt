package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GrimFeastScenarioTest : ScenarioTestBase() {
    init {
        test("opposing creature's last toughness determines life gain") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grim Feast")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
