package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MarathWillOfTheWildScenarioTest : ScenarioTestBase() {
    init {
        test("enters with a counter for each mana spent on the spell") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Marath, Will of the Wild")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Marath, Will of the Wild").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Marath, Will of the Wild")!!) shouldBe 3
        }
    }
}
