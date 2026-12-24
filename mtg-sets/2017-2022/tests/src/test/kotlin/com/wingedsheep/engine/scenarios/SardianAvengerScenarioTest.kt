package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SardianAvengerScenarioTest : ScenarioTestBase() {
    init {
        test("opponents lose life when their artifacts go to the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sardian Avenger")
                .withCardOnBattlefield(2, "Mind Stone")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Shatter", game.findPermanent("Mind Stone")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
