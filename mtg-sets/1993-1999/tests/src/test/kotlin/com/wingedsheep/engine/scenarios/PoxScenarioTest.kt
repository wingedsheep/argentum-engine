package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PoxScenarioTest : ScenarioTestBase() {
    init {
        test("life, hands, creatures and lands are each reduced by one third rounded up") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Pox")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(2, "Island")
                .withLandsOnBattlefield(2, "Forest", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpell(1, "Pox").error shouldBe null
            game.resolveStack()
            while (game.getPendingDecision() is SelectCardsDecision) {
                val selection = game.getPendingDecision() as SelectCardsDecision
                game.selectCards(selection.options.take(selection.minSelections)).error shouldBe null
                game.resolveStack()
            }
            game.getLifeTotal(1) shouldBe 13
            game.getLifeTotal(2) shouldBe 13
            game.isInGraveyard(2, "Island") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanents("Swamp").size shouldBe 2
            game.findPermanents("Forest").size shouldBe 2
        }
    }
}
