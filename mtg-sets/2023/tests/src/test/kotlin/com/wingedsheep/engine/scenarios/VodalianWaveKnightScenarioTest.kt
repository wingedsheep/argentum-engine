package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VodalianWaveKnightScenarioTest : ScenarioTestBase() {

    init {
        test("a Merfolk Knight receives one counter for each draw and the source is excluded") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vodalian Wave-Knight")
                .withCardOnBattlefield(1, "Galina's Knight")
                .withCardOnBattlefield(1, "White Knight")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Vodalian Wave-Knight")!!) shouldBe 3
            projected.getPower(game.findPermanent("White Knight")!!) shouldBe 4
            projected.getPower(game.findPermanent("Galina's Knight")!!) shouldBe 4
        }
    }
}
