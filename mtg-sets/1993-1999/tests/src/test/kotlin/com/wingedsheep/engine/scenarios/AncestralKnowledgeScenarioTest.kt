package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AncestralKnowledgeScenarioTest : ScenarioTestBase() {
    init {
        test("a short library still permits exiling a subset and retaining the rest") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ancestral Knowledge")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Plains")
                .build()
            game.castSpell(1, "Ancestral Knowledge").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Forest")).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Forest") shouldBe true
            game.findCardsInLibrary(1, "Plains").size shouldBe 1
        }
    }
}
