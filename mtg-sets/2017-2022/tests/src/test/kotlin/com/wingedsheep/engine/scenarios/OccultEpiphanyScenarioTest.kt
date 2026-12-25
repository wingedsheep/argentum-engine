package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OccultEpiphanyScenarioTest : ScenarioTestBase() {
    init {
        test("a single artifact creature discarded after drawing counts as two types") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Occult Epiphany")
                .withCardInLibrary(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()

            game.castXSpell(1, "Occult Epiphany", 1).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.selectCards(game.findCardsInHand(1, "Ornithopter"))
            game.isInGraveyard(1, "Ornithopter") shouldBe true
            game.findPermanents("Spirit Token").size shouldBe 2
        }
    }
}
