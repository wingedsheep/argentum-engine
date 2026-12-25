package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OperationsOfficerScenarioTest : ScenarioTestBase() {

    init {
        test("the enter trigger draws one card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Operations Officer")
                .withLandsOnBattlefield(1, "Plains", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Operations Officer").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.findCardsInHand(1, "Forest").size shouldBe 1
        }
    }
}
