package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KaerveksPurgeScenarioTest : ScenarioTestBase() {
    init {
        test("matching X destroys the victim and hits its controller") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Kaervek's Purge")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.castXSpell(1, "Kaervek's Purge", 2, game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
