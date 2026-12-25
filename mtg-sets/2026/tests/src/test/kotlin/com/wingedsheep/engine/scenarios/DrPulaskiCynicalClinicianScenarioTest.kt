package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DrPulaskiCynicalClinicianScenarioTest : ScenarioTestBase() {

    init {
        test("seek out gains life on only the second draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dr. Pulaski, Cynical Clinician")
                .withCardInHand(1, "Divination")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 6)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
        }
    }
}
