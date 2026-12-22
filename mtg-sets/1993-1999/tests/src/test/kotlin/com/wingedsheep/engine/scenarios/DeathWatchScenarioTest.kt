package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DeathWatchScenarioTest : ScenarioTestBase() {

    init {
        test("dying creature's power and toughness affect different players") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Cudgel Troll")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Death Watch")
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val troll = game.findPermanent("Cudgel Troll")!!
            game.castSpell(1, "Death Watch", troll).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", troll).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Cudgel Troll") shouldBe true
            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
