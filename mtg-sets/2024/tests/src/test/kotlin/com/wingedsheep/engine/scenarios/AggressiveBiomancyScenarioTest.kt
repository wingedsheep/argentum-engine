package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AggressiveBiomancyScenarioTest : ScenarioTestBase() {

    init {
        test("X copies are created when there is no possible fight target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Aggressive Biomancy")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Aggressive Biomancy", 2, game.findPermanent("Grizzly Bears")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 3
        }
    }
}
