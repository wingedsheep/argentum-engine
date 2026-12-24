package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SereneMasterScenarioTest : ScenarioTestBase() {
    init {
        test("the blocker exchanges its power with the attacking creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Serene Master")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Serene Master" to listOf("Grizzly Bears"))).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(bears))
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Serene Master")!!) shouldBe 2
        }
    }
}
