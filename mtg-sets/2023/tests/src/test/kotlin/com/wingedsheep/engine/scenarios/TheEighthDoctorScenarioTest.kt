package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheEighthDoctorScenarioTest : ScenarioTestBase() {

    init {
        test("the Doctor mills three on entry") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Eighth Doctor")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Eighth Doctor").error shouldBe null
            game.resolveStack()
            game.graveyardSize(1) shouldBe 3
        }
    }
}
