package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CoastalPeakScenarioTest : ScenarioTestBase() {
    init {
        test("Cycling the typed dual land discards it and draws a card") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Coastal Peak")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.cycleCard(1, "Coastal Peak").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Coastal Peak") shouldBe true
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
