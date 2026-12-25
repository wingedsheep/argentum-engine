package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RainSlickedCopseScenarioTest : ScenarioTestBase() {

    init {
        test("enters tapped with 2 basics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rain-Slicked Copse")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Rain-Slicked Copse").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
        }
    }
}
