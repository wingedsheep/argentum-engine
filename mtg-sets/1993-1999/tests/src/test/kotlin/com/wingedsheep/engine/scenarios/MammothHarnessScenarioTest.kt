package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MammothHarnessScenarioTest : ScenarioTestBase() {
    init {
        test("the opposing creature gets first strike and the enchanted flyer loses flying") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Willow Faerie")
                .withCardAttachedTo(2, "Mammoth Harness", "Willow Faerie")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val flyer = game.findPermanent("Willow Faerie")!!
            val blocker = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(flyer, Keyword.FLYING) shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Willow Faerie" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Willow Faerie"))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(blocker, Keyword.FIRST_STRIKE) shouldBe true
            game.state.projectedState.hasKeyword(flyer, Keyword.FIRST_STRIKE) shouldBe false
        }
    }
}
