package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdvancedReconstructionScenarioTest : ScenarioTestBase() {
    init {
        test("The second level sees the card milled and exiled during the first main phase") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Advanced Reconstruction", classLevel = 2)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.DRAW)
                .build()

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.resolveStack()
            game.isInExile(1, "Mountain") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
