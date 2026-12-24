package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TolarianEntrancerScenarioTest : ScenarioTestBase() {
    init {
        test("control changes after combat damage even if the Entrancer dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tolarian Entrancer")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Tolarian Entrancer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val giant = game.findPermanent("Hill Giant")!!
            game.declareBlockers(mapOf("Hill Giant" to listOf("Tolarian Entrancer"))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(giant) shouldBe game.player2Id
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isInGraveyard(1, "Tolarian Entrancer") shouldBe true
            game.state.projectedState.getController(giant) shouldBe game.player1Id
        }
    }
}
