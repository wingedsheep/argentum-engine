package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NakedSingularityScenarioTest : ScenarioTestBase() {
    init {
        test("a Mountain can pay for a blue spell instead of a red spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Naked Singularity")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Mountain Goat")
                .withCardInHand(1, "Merfolk of the Pearl Trident")
                .build()
            (game.castSpell(1, "Mountain Goat").error != null) shouldBe true
            game.castSpell(1, "Merfolk of the Pearl Trident").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Merfolk of the Pearl Trident") shouldBe true
        }
    }
}
