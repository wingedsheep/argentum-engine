package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AlmsCollectorScenarioTest : ScenarioTestBase() {
    init {
        test("a single draw instruction for two cards becomes one draw each") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Alms Collector")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 1
            game.state.activeReplacementChain shouldBe null
        }

        test("a single draw remains with the drawing player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Alms Collector")
                .withCardInHand(1, "Reach Through Mists")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Reach Through Mists").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
        }
    }
}
