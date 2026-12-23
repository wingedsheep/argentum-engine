package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PathbreakerIbexScenarioTest : ScenarioTestBase() {
    init {
        test("every creature gets the same greatest power bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pathbreaker Ibex")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pathbreaker Ibex" to 2)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Pathbreaker Ibex")!!) shouldBe 6
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 5
            projected.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.TRAMPLE) shouldBe true
        }
    }
}
