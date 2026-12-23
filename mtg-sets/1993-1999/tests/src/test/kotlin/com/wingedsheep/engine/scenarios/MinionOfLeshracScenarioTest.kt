package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MinionOfLeshracScenarioTest : ScenarioTestBase() {
    init {
        test("without another creature its upkeep deals five damage and taps it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Minion of Leshrac")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 15
            game.state.getEntity(game.findPermanent("Minion of Leshrac")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
