package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DreadWightScenarioTest : ScenarioTestBase() {
    init {
        test("a blocker surviving combat is tapped and paralyzed at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dread Wight")
                .withCardOnBattlefield(2, "Wall of Stone")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dread Wight" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Dread Wight"))).error shouldBe null

            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            val wall = game.state.getEntity(game.findPermanent("Wall of Stone")!!)!!
            wall.has<TappedComponent>() shouldBe true
            wall.get<CountersComponent>()!!.getCount(CounterType.PARALYZATION) shouldBe 1
        }
    }
}
