package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GiantInheritanceScenarioTest : ScenarioTestBase() {

    init {
        test("the Aura returns when the enchanted creature dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Giant Inheritance", "Grizzly Bears")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 7
            game.castSpell(1, "Murder", bears).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Giant Inheritance") shouldBe true
        }
    }
}
