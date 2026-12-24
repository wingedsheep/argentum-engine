package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DeadlyTempestScenarioTest : ScenarioTestBase() {
    init {
        test("each controller loses life for destroyed creatures and indestructible creatures are skipped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Darksteel Myr")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Deadly Tempest")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .build()
            game.castSpell(1, "Deadly Tempest").error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Darksteel Myr") shouldBe true
        }
    }
}
