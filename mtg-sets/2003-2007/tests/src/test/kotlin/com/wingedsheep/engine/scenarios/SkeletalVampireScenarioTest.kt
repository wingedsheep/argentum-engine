package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SkeletalVampireScenarioTest : ScenarioTestBase() {
    init {
        test("two bats enter with the vampire") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Skeletal Vampire")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .build()
            game.castSpell(1, "Skeletal Vampire").error shouldBe null
            game.resolveStack()

            game.findPermanents("Bat Token").size shouldBe 2
        }
    }
}
