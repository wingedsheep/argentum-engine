package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TolabowLochRascalScenarioTest : ScenarioTestBase() {

    init {
        test("the new Otter was not present to see the first spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tolabow, Loch Rascal")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Otter Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 1
            game.state.projectedState.getToughness(permanent) shouldBe 1
        }
    }
}
