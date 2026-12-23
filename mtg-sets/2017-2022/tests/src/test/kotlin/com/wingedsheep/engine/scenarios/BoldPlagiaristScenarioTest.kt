package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BoldPlagiaristScenarioTest : ScenarioTestBase() {
    init {
        test("the original placer puts the same number and kind on the opposing Plagiarist") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Bold Plagiarist")
                .withCardInHand(1, "Travel Preparations")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.castSpell(1, "Travel Preparations", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Bold Plagiarist")!!) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }

        test("counters given to another player's creature are ignored") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Bold Plagiarist")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Travel Preparations")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.castSpell(1, "Travel Preparations", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Bold Plagiarist")!!) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }
    }
}
