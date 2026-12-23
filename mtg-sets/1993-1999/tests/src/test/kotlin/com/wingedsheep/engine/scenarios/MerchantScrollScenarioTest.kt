package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MerchantScrollScenarioTest : ScenarioTestBase() {
    init {
        test("only blue instants are eligible") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Merchant Scroll")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Unsummon")
                .withCardInLibrary(1, "Lightning Bolt")
                .withCardInLibrary(1, "Merchant Scroll")
                .build()
            game.castSpell(1, "Merchant Scroll").error shouldBe null
            game.resolveStack()
            val legal = game.findCardsInLibrary(1, "Unsummon")
            (game.getPendingDecision() as SelectCardsDecision).options shouldBe legal
            game.selectCards(legal).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Unsummon") shouldBe true
        }
    }
}
