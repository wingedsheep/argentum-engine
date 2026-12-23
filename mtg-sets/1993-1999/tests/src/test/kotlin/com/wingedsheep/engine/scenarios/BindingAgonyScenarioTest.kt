package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BindingAgonyScenarioTest : ScenarioTestBase() {
    init {
        test("damage to an opponent's enchanted creature hurts that opponent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Binding Agony", "Hill Giant")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
