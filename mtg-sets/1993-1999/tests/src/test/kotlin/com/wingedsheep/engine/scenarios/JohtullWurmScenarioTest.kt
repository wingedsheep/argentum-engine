package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JohtullWurmScenarioTest : ScenarioTestBase() {
    init {
        test("one penalty for the second blocker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Johtull Wurm")
                .withCardOnBattlefield(2, "Wall of Wood")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Johtull Wurm" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Wood" to listOf("Johtull Wurm"), "Hill Giant" to listOf("Johtull Wurm"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            val wurm = game.findPermanent("Johtull Wurm")!!
            game.state.projectedState.getPower(wurm) shouldBe 4
            game.state.projectedState.getToughness(wurm) shouldBe 5
        }
    }
}
