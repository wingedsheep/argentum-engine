package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JujuBubbleScenarioTest : ScenarioTestBase() {

    init {
        test("playing a land triggers the sacrifice even without casting a spell") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Juju Bubble")
                .withCardInHand(1, "Island")
                .build()

            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Island").single())).error shouldBe null
            game.isOnBattlefield("Juju Bubble") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Juju Bubble") shouldBe true
        }
    }
}
