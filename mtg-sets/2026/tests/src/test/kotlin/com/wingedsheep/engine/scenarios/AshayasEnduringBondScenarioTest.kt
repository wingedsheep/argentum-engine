package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AshayasEnduringBondScenarioTest : ScenarioTestBase() {

    init {
        test("without a legendary creature or planeswalker the sorcery stays in hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ashaya's Enduring Bond")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            (game.castSpell(1, "Ashaya's Enduring Bond").error != null) shouldBe true
            game.isInHand(1, "Ashaya's Enduring Bond") shouldBe true
        }
    }
}
