package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class SacredGroundScenarioTest : ScenarioTestBase() {
    init {
        test("Your own Stone Rain leaves the land in the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sacred Ground")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Stone Rain")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            game.castSpell(1, "Stone Rain", game.findPermanent("Forest")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.findPermanent("Forest") shouldBe null
        }

        test("An opposing Stone Rain brings the land back") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Sacred Ground")
                .withCardOnBattlefield(2, "Forest")
                .withCardInHand(1, "Stone Rain")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            game.castSpell(1, "Stone Rain", game.findPermanent("Forest")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Forest") shouldBe false
            game.findPermanent("Forest") shouldNotBe null
        }
    }
}
