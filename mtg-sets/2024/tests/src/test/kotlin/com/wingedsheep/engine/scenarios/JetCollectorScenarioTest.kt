package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JetCollectorScenarioTest : ScenarioTestBase() {

    init {
        test("the graveyard threshold counts all card types") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jet Collector")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Plains")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Shock")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.resolveStack()

            game.isInHand(1, "Mox Jet") shouldBe true
            game.handSize(1) shouldBe 1
        }
    }
}
