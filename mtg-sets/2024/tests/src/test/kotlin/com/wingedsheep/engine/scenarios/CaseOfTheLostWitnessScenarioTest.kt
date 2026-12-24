package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CaseOfTheLostWitnessScenarioTest : ScenarioTestBase() {

    init {
        test("conjures four Fblthps before drawing") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Case of the Lost Witness")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Case of the Lost Witness").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe 3
            game.isInHand(1, "Fblthp, the Lost") shouldBe true
        }
    }
}
