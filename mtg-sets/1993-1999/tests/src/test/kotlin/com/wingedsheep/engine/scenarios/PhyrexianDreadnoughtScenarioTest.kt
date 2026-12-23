package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class PhyrexianDreadnoughtScenarioTest : ScenarioTestBase() {
    init {
        test("a partial sacrifice is rejected, and two six-power creatures meet the threshold") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(1, "Phyrexian Dreadnought")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Phyrexian Dreadnought").error shouldBe null
            game.resolveStack()
            val wurms = game.findPermanents("Craw Wurm")
            (game.getPendingDecision() as SelectCardsDecision).minTotalPower shouldBe 12
            game.selectCards(wurms.take(1)).error shouldNotBe null
            game.selectCards(wurms).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Phyrexian Dreadnought") shouldBe true
            game.isOnBattlefield("Craw Wurm") shouldBe false
        }

        test("declining the sacrifice puts the Dreadnought in the graveyard") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Phyrexian Dreadnought")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Phyrexian Dreadnought").error shouldBe null
            game.resolveStack()
            game.skipSelection().error shouldBe null
            game.isInGraveyard(1, "Phyrexian Dreadnought") shouldBe true
        }
    }
}
