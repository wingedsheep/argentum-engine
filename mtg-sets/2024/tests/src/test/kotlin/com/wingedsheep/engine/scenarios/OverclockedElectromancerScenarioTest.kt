package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OverclockedElectromancerScenarioTest : ScenarioTestBase() {

    init {
        test("attacking doubles power without changing toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Overclocked Electromancer")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Overclocked Electromancer" to 2)).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Overclocked Electromancer")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 2
        }
    }
}
