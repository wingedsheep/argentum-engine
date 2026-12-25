package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TyphoidMaryFracturedScenarioTest : ScenarioTestBase() {
    init {
        test("attacking without a discard selects exactly one mode without prompting") {
            val mary = "Typhoid Mary, Fractured"
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, mary, summoningSickness = false)
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf(mary to 2)).error shouldBe null
            game.state.pendingDecision shouldBe null
            game.resolveStack()

            listOf(
                game.findPermanent("Treasure") != null,
                game.isInHand(1, "Island"),
                game.getLifeTotal(1) == 22 && game.getLifeTotal(2) == 18
            ).count { it } shouldBe 1
        }
    }
}
