package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FirstResponderScenarioTest : ScenarioTestBase() {

    init {
        test("the returned creature contributes its power before it leaves the battlefield") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "First Responder")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.state.getEntity(game.findPermanent("First Responder")!!)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
        }
    }
}
