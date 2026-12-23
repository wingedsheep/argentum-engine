package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FrontierWarmongerScenarioTest : ScenarioTestBase() {
    init {
        test("the attackers against an opposing planeswalker are captured as a group") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Frontier Warmonger")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Teferi, Master of Time")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackersWithPermanentTargets(
                permanentAttackers = mapOf("Grizzly Bears" to "Teferi, Master of Time", "Hill Giant" to "Teferi, Master of Time")
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.MENACE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Hill Giant")!!, Keyword.MENACE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Frontier Warmonger")!!, Keyword.MENACE) shouldBe false
        }
    }
}
