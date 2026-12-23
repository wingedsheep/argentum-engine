package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TruceScenarioTest : ScenarioTestBase() {
    init {
        test("each player gains life only for cards they declined to draw") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Truce")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Forest").withCardInLibrary(2, "Swamp")
                .build()
            game.castSpell(1, "Truce").error shouldBe null
            game.resolveStack()
            game.chooseNumber(1).error shouldBe null
            game.chooseNumber(0).error shouldBe null
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
            game.getLifeTotal(1) shouldBe 22
            game.getLifeTotal(2) shouldBe 24
        }
    }
}
