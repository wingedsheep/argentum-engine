package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EkthiContaminatorPriestScenarioTest : ScenarioTestBase() {

    init {
        test("entering Equipment creates and equips a Germ") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ekthi, Contaminator Priest")
                .withCardInHand(1, "Bonesplitter")
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Bonesplitter").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val germ = game.findPermanents("Phyrexian Germ Token").single()
            game.state.projectedState.getPower(germ) shouldBe 3
            game.state.projectedState.getToughness(germ) shouldBe 1
        }
    }
}
