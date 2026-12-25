package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FalseFloorScenarioTest : ScenarioTestBase() {

    init {
        test("the Floor and subsequent creatures enter tapped") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "False Floor")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "False Floor").error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            for (name in listOf("False Floor", "Grizzly Bears")) {
                game.state.getEntity(game.findPermanent(name)!!)?.has<TappedComponent>() shouldBe true
            }
        }
    }
}
