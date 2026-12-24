package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SophiaDoggedDetectiveScenarioTest : ScenarioTestBase() {

    init {
        test("Tiny enters as a trampling Dog Detective") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sophia, Dogged Detective")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sophia, Dogged Detective").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val tiny = game.findPermanent("Tiny")!!
            game.state.projectedState.hasSubtype(tiny, "Dog") shouldBe true
            game.state.projectedState.hasSubtype(tiny, "Detective") shouldBe true
            game.state.projectedState.hasKeyword(tiny, Keyword.TRAMPLE) shouldBe true
        }
    }
}
