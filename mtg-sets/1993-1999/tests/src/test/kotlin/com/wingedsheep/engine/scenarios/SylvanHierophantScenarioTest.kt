package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SylvanHierophantScenarioTest : ScenarioTestBase() {
    init {
        test("the dead Hierophant cannot return itself") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sylvan Hierophant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Sylvan Hierophant")!!).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(game.findCardsInGraveyard(1, "Grizzly Bears")).error shouldBe null
                game.resolveStack()
            }
            game.isInExile(1, "Sylvan Hierophant") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
