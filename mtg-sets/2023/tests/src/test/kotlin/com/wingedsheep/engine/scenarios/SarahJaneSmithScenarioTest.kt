package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SarahJaneSmithScenarioTest : ScenarioTestBase() {

    init {
        test("two historic casts still create only one Clue") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sarah Jane Smith")
                .withCardInHand(1, "Sol Ring")
                .withCardInHand(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sol Ring").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Mind Stone").error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 1
        }
    }
}
