package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TeferisImpScenarioTest : ScenarioTestBase() {
    init {
        test("phasing out triggers discard even though the Imp is absent, then phasing in draws") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Teferi's Imp")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Forest")
                .build()
            val imp = game.findPermanent("Teferi's Imp")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getBattlefield().contains(imp) shouldBe false
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.findPermanent("Teferi's Imp") shouldBe imp
            game.resolveStack()
            game.state.getHand(game.player2Id).size shouldBe 2
        }
    }
}
