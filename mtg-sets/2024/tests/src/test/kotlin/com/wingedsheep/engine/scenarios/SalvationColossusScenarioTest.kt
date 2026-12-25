package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SalvationColossusScenarioTest : ScenarioTestBase() {

    init {
        test("an attack protects and boosts the other attackers but not the source") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Salvation Colossus")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Salvation Colossus" to 2)).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 4

            game.state.projectedState.hasKeyword(permanent, Keyword.INDESTRUCTIBLE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Salvation Colossus")!!, Keyword.INDESTRUCTIBLE) shouldBe false
        }
    }
}
