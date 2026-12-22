package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KaerveksSpiteScenarioTest : ScenarioTestBase() {
    init {
        test("the whole board and hand are paid before the life loss resolves") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Kaervek's Spite")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpellTargetingPlayer(1, "Kaervek's Spite", 2).error shouldBe null
            game.isInGraveyard(1, "Kaervek's Spite") shouldBe false
            game.isInGraveyard(1, "Forest") shouldBe true
            game.findCardsInGraveyard(1, "Swamp").size shouldBe 3
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 20
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 15
        }
    }
}
