package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NanogeneConversionScenarioTest : ScenarioTestBase() {

    init {
        test("all other creatures become copies but the original remains") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Nanogene Conversion")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Nanogene Conversion", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 2
            game.state.projectedState.getPower(bear) shouldBe 2
        }
    }
}
