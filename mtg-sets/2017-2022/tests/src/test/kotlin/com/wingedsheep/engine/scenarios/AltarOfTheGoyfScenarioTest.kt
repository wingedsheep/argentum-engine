package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AltarOfTheGoyfScenarioTest : ScenarioTestBase() {

    init {
        test("a lone Lhurgoyf gets the type count again from the altar") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Altar of the Goyf")
                .withCardOnBattlefield(1, "Tarmogoyf")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Tarmogoyf" to 2)).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Tarmogoyf")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 5
            game.state.projectedState.hasKeyword(permanent, Keyword.TRAMPLE) shouldBe true
        }
    }
}
