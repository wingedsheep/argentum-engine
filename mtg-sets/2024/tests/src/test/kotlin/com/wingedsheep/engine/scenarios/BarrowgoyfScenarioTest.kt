package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BarrowgoyfScenarioTest : ScenarioTestBase() {

    init {
        test("distinct card types in both graveyards set power and toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Barrowgoyf")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(2, "Mountain")
                .withCardInGraveyard(2, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val permanent = game.findPermanent("Barrowgoyf")!!
            game.state.projectedState.getPower(permanent) shouldBe 3
            game.state.projectedState.getToughness(permanent) shouldBe 4
        }
    }
}
