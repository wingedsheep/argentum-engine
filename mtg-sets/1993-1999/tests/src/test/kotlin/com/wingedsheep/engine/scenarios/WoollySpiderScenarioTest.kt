package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WoollySpiderScenarioTest : ScenarioTestBase() {
    init {
        test("blocking an attacker applies the combat bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Scryb Sprites")
                .withCardOnBattlefield(2, "Woolly Spider")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Scryb Sprites" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Woolly Spider" to listOf("Scryb Sprites"))).error shouldBe null
            game.resolveStack()
            val blocker = game.findPermanent("Woolly Spider")!!
            game.state.projectedState.getPower(blocker) shouldBe 2
            game.state.projectedState.getToughness(blocker) shouldBe 5
        }
    }
}
