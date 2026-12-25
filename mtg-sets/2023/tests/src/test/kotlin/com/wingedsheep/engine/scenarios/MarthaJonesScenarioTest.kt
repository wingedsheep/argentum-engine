package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarthaJonesScenarioTest : ScenarioTestBase() {

    init {
        test("Martha investigates exactly once on entry") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Martha Jones")
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Martha Jones").error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 1
        }
    }
}
