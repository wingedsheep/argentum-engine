package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class LifebloodHydraScenarioTest : ScenarioTestBase() {
    init {
        test("both life gained and cards drawn include X counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lifeblood Hydra")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .build()
            game.castXSpell(1, "Lifeblood Hydra", 3).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Lifeblood Hydra")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
            game.state.getHand(game.player1Id).size shouldBe 3
        }
    }
}
