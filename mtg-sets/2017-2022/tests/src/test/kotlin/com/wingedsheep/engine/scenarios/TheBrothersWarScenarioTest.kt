package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheBrothersWarScenarioTest : ScenarioTestBase() {
    init {
        test("chapter one makes two tapped Powerstones") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Brothers' War")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Brothers' War").error shouldBe null
            game.resolveStack()
            val stones = game.findPermanents("Powerstone")
            stones.size shouldBe 2
            stones.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
        }
    }
}
