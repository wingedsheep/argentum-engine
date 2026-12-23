package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GreaterWerewolfScenarioTest : ScenarioTestBase() {
    init {
        test("a surviving blocker gets the counter at end of combat, after combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Greater Werewolf")
                .withCardOnBattlefield(2, "Wall of Stone")
                .build()
            val wall = game.findPermanent("Wall of Stone")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Greater Werewolf" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Greater Werewolf"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.state.projectedState.getToughness(wall) shouldBe 8
            game.resolveStack()
            game.state.getEntity(wall)!!.get<CountersComponent>()!!.getCount(CounterType.MINUS_ZERO_MINUS_TWO) shouldBe 1
            game.state.projectedState.getToughness(wall) shouldBe 6
        }
    }
}
