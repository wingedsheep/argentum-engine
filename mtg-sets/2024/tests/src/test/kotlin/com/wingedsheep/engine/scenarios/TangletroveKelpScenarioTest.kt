package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TangletroveKelpScenarioTest : ScenarioTestBase() {

    init {
        test("a Clue becomes a Plant while Kelp keeps its own stats") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tangletrove Kelp")
                .withCardInHand(1, "Armed with Proof")
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Armed with Proof").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val clues = game.findPermanents("Clue")
            clues.size shouldBe 2
            clues.forEach {
                game.state.projectedState.hasSubtype(it, "Plant") shouldBe true
                game.state.projectedState.getPower(it) shouldBe 6
            }
            game.state.projectedState.hasSubtype(game.findPermanent("Tangletrove Kelp")!!, "Plant") shouldBe false
        }
    }
}
