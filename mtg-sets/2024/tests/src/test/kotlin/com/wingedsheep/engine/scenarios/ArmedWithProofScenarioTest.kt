package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArmedWithProofScenarioTest : ScenarioTestBase() {

    init {
        test("both Clues are Equipment in addition to being Clues") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Armed with Proof")
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Armed with Proof").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 2

            game.findPermanents("Clue").forEach {
                game.state.projectedState.hasSubtype(it, "Equipment") shouldBe true
                game.state.projectedState.hasSubtype(it, "Clue") shouldBe true
            }
        }
    }
}
