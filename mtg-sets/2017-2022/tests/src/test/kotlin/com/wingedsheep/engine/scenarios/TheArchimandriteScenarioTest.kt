package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheArchimandriteScenarioTest : ScenarioTestBase() {
    init {
        test("life gain inspires Advisors without affecting unrelated creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Archimandrite")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardOnBattlefield(1, "Plains")
                .withCardInHand(1, "Revitalize")
                .withCardOnBattlefield(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Revitalize").error shouldBe null
            game.resolveStack()
            val advisor = game.findPermanent("The Archimandrite")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(advisor) shouldBe 3
            game.state.projectedState.hasKeyword(advisor, Keyword.VIGILANCE) shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 2
        }
    }
}
