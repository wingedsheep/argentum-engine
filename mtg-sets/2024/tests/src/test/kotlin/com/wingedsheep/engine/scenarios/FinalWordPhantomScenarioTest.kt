package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FinalWordPhantomScenarioTest : ScenarioTestBase() {

    init {
        test("does not grant flash during the opposing main phase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Final-Word Phantom")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            (game.castSpell(1, "Grizzly Bears").error != null) shouldBe true
        }
    }
}
