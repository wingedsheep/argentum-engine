package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ShelteredValleyScenarioTest : ScenarioTestBase() {

    init {
        test("entry replaces every other copy you control but leaves opposing copies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sheltered Valley")
                .withCardOnBattlefield(2, "Sheltered Valley")
                .withCardInHand(1, "Sheltered Valley").build()
            val land = game.findCardsInHand(1, "Sheltered Valley").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Sheltered Valley") shouldBe true
            game.isInGraveyard(2, "Sheltered Valley") shouldBe false
            game.state.getBattlefield(game.player1Id).contains(land) shouldBe true
        }
    }
}
