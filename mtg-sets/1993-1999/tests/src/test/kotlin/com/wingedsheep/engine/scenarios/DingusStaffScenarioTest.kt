package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DingusStaffScenarioTest : ScenarioTestBase() {
    init {
        test("the controller of the creature that died takes the damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dingus Staff")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
        }

        test("a stolen creature hurts the player who controlled it, not its owner") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dingus Staff")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Control Magic")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Control Magic", bears).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
