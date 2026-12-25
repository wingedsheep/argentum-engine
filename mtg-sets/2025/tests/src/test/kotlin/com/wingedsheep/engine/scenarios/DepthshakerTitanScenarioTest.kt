package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DepthshakerTitanScenarioTest : ScenarioTestBase() {
    init {
        test("multiple animated artifacts gain haste and trample and are sacrificed together at the next end step") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Depthshaker Titan")
                .withCardOnBattlefield(1, "Bonesplitter")
                .withCardOnBattlefield(1, "Howling Mine")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val animated = listOf(game.findPermanent("Bonesplitter")!!, game.findPermanent("Howling Mine")!!)
            game.castSpell(1, "Depthshaker Titan").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseTargetsDecision
            game.submitDecision(TargetsResponse(choice.id, mapOf(0 to animated))).error shouldBe null
            game.resolveStack()
            for (id in animated) {
                game.state.projectedState.getPower(id) shouldBe 3
                game.state.projectedState.hasKeyword(id, Keyword.HASTE) shouldBe true
                game.state.projectedState.hasKeyword(id, Keyword.TRAMPLE) shouldBe true
            }
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Bonesplitter") shouldBe true
            game.isInGraveyard(1, "Howling Mine") shouldBe true
        }
    }
}
