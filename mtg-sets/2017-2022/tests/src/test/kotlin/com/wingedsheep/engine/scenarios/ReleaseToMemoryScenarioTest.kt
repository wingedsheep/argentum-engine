package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ReleaseToMemoryScenarioTest : ScenarioTestBase() {

    init {
        test("exiles the whole opponent graveyard but counts only its creature cards") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Release to Memory")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Walking Corpse")
                .withCardInGraveyard(2, "Centaur Courser")
                .withCardInGraveyard(2, "Forest")
                .build()
            game.castSpellTargetingPlayer(1, "Release to Memory", 2).error shouldBe null
            game.resolveStack()
            game.graveyardSize(2) shouldBe 0
            game.isInExile(2, "Forest") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.findPermanents("Spirit Token").size shouldBe 2
        }
    }
}
