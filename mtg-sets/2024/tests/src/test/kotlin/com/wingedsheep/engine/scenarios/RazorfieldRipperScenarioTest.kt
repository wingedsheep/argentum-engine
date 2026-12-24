package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RazorfieldRipperScenarioTest : ScenarioTestBase() {

    init {
        test("the attack counts the energy just gained") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Razorfield Ripper")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 1)))
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Razorfield Ripper" to 2)).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Razorfield Ripper")!!
            game.state.projectedState.getPower(permanent) shouldBe 5
            game.state.projectedState.getToughness(permanent) shouldBe 5
        }
    }
}
