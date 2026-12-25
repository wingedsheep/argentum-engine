package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TurbulentWetlandsScenarioTest : ScenarioTestBase() {

    init {
        test("opponent controls 7 lands") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Turbulent Wetlands")
                .withLandsOnBattlefield(2, "Forest", 7)
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Turbulent Wetlands").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }

        test("opponent controls 8 lands") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Turbulent Wetlands")
                .withLandsOnBattlefield(2, "Forest", 8)
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Turbulent Wetlands").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
        }
    }
}
