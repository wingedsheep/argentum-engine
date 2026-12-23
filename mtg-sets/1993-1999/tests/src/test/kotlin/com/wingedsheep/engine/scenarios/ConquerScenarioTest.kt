package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ConquerScenarioTest : ScenarioTestBase() {
    init {
        test("control of the enchanted land changes on resolution") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Island")
                .withCardInHand(1, "Conquer")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            val land = game.findPermanent("Island")!!
            game.castSpell(1, "Conquer", land).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(land) shouldBe game.player1Id
        }
    }
}
