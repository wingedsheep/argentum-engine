package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ZhulodokVoidGorgerScenarioTest : ScenarioTestBase() {

    init {
        test("a colorless spell from hand at exactly seven grants two cascade triggers") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Zhulodok, Void Gorger")
                .withCardInHand(1, "Myr Battlesphere")
                .withLandsOnBattlefield(1, "Island", 7)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Myr Battlesphere").error shouldBe null
            game.state.stack.size shouldBe 3
        }
    }
}
