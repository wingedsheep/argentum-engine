package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FluctuatorScenarioTest : ScenarioTestBase() {
    init {
        test("cycling a two mana card is free") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fluctuator")
                .withCardInHand(1, "Lull")
                .withCardInLibrary(1, "Forest")
                .build()
            game.cycleCard(1, "Lull").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Lull") shouldBe true
            game.findCardsInHand(1, "Forest").size shouldBe 1
        }
    }
}
