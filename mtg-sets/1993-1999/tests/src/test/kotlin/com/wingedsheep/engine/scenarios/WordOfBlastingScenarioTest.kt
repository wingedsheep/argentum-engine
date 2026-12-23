package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class WordOfBlastingScenarioTest : ScenarioTestBase() {
    init {
        test("the destroyed Wall's mana value determines damage to its last controller") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Word of Blasting")
                .withCardOnBattlefield(2, "Wall of Air")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpell(1, "Word of Blasting", game.findPermanent("Wall of Air")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Wall of Air") shouldBe true
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
