package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MonsoonScenarioTest : ScenarioTestBase() {
    init {
        test("only Islands tapped during the active player’s end step are counted") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Monsoon")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(2, "Island", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
            game.findPermanents("Island").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 2
        }
    }
}
