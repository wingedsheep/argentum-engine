package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HarvestWurmScenarioTest : ScenarioTestBase() {
    init {
        test("returning a basic land keeps the Wurm") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Harvest Wurm")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Forest")
                .build()
            game.castSpell(1, "Harvest Wurm").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInGraveyard(1, "Forest")).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
            game.isOnBattlefield("Harvest Wurm") shouldBe true
        }

        test("a nonbasic land cannot pay for the Wurm") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Harvest Wurm")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Taiga")
                .build()
            game.castSpell(1, "Harvest Wurm").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Harvest Wurm") shouldBe true
        }
    }
}
