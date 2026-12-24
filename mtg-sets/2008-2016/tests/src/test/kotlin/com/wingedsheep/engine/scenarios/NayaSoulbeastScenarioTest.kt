package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NayaSoulbeastScenarioTest : ScenarioTestBase() {
    init {
        test("both revealed cards count toward the entry counters and stay in the libraries") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Naya Soulbeast")
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(2, "Llanowar Elves")
                .build()
            game.castSpell(1, "Naya Soulbeast").error shouldBe null
            game.resolveStack()
            val beast = game.findPermanent("Naya Soulbeast")!!
            game.state.projectedState.getPower(beast) shouldBe 3
            game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
            game.findCardsInLibrary(2, "Llanowar Elves").size shouldBe 1
        }
    }
}
