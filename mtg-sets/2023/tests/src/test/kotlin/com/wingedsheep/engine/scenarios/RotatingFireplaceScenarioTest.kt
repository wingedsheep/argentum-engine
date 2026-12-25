package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RotatingFireplaceScenarioTest : ScenarioTestBase() {

    init {
        test("the Fireplace enters tapped with precisely one time counter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rotating Fireplace")
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Rotating Fireplace").error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Rotating Fireplace")!!)?.get<CountersComponent>()?.getCount(CounterType.TIME) shouldBe 1
            game.state.getEntity(game.findPermanent("Rotating Fireplace")!!)?.has<TappedComponent>() shouldBe true
        }
    }
}
