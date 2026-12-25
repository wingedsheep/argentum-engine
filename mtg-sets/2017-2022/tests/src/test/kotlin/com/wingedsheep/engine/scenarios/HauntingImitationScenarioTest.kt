package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HauntingImitationScenarioTest : ScenarioTestBase() {
    init {
        test("two noncreatures leave the top cards in place and return the spell") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInHand(1, "Haunting Imitation")
                .withCardInLibrary(1, "Lightning Bolt")
                .withCardInLibrary(2, "Forest")
                .build()

            game.castSpell(1, "Haunting Imitation").error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Haunting Imitation") shouldBe true
            game.librarySize(1) shouldBe 1
            game.librarySize(2) shouldBe 1
        }
    }
}
