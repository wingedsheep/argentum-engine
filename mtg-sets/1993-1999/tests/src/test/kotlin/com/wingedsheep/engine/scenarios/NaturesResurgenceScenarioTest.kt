package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NaturesResurgenceScenarioTest : ScenarioTestBase() {
    init {
        test("draw counts are determined separately for each graveyard") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Nature's Resurgence")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Nature's Resurgence").error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
            game.isInHand(2, "Mountain") shouldBe true
        }
    }
}
