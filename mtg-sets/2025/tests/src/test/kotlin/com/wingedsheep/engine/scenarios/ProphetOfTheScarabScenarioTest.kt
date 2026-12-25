package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ProphetOfTheScarabScenarioTest : ScenarioTestBase() {

    init {
        test("draws the greater Zombie count without adding the two groups") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Prophet of the Scarab")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInGraveyard(1, "Walking Corpse")
                .withCardInGraveyard(1, "Walking Corpse")
                .withCardInGraveyard(1, "Grizzly Bears")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Prophet of the Scarab").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 2
        }
    }
}
