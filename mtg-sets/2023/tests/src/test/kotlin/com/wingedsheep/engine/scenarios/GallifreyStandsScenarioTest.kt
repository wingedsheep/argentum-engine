package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GallifreyStandsScenarioTest : ScenarioTestBase() {

    init {
        test("only Doctors are recovered when Gallifrey enters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Gallifrey Stands")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInGraveyard(1, "The Eleventh Doctor")
                .withCardInGraveyard(1, "The Eighth Doctor")
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Gallifrey Stands").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
