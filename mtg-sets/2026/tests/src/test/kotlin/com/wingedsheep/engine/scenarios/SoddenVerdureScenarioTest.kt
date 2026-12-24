package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SoddenVerdureScenarioTest : ScenarioTestBase() {

    init {
        test("enters tapped with 1 basics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sodden Verdure")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Sodden Verdure").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }

        test("enters untapped with 2 basics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sodden Verdure")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Sodden Verdure").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
        }
    }
}
