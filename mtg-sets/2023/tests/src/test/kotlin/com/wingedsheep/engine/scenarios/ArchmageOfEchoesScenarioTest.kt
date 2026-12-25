package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArchmageOfEchoesScenarioTest : ScenarioTestBase() {

    init {
        test("copies a Faerie permanent spell only once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Archmage of Echoes")
                .withCardInHand(1, "Cloud Sprite")
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Cloud Sprite").error shouldBe null
            game.resolveStack()
            game.findPermanents("Cloud Sprite").size shouldBe 2
        }
    }
}
