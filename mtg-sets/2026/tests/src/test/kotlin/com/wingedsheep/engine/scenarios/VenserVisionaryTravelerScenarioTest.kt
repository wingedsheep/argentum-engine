package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VenserVisionaryTravelerScenarioTest : ScenarioTestBase() {

    init {
        test("a creature cast from hand enters normally") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Venser, Visionary Traveler")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 2
        }
    }
}
