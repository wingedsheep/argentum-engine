package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class WildfireDevilsScenarioTest : ScenarioTestBase() {
    init {
        fun entered(accept: Boolean): TestGame {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Wildfire Devils")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInGraveyard(1, "Divination")
                .withCardInGraveyard(2, "Divination")
                .withCardInLibrary(1, "Island").withCardInLibrary(1, "Island").withCardInLibrary(1, "Island")
                .build()
            game.castSpell(1, "Wildfire Devils").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as? SelectCardsDecision)?.let { game.selectCards(it.options.take(1)).error shouldBe null }
            game.answerYesNo(accept).error shouldBe null
            game.resolveStack()
            return game
        }

        test("the copy may be cast for free") {
            val game = entered(accept = true)
            game.handSize(1) shouldBe 2
            (game.isInExile(1, "Divination") || game.isInExile(2, "Divination")) shouldBe true
        }

        test("declining leaves the original exiled and casts nothing") {
            val game = entered(accept = false)
            game.handSize(1) shouldBe 0
            (game.isInExile(1, "Divination") || game.isInExile(2, "Divination")) shouldBe true
        }
    }
}
