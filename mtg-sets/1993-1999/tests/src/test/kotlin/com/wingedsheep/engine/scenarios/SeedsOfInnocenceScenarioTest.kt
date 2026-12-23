package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SeedsOfInnocenceScenarioTest : ScenarioTestBase() {
    init {
        test("each artifact controller gains the mana value of their own artifacts") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Juggernaut")
                .withCardInHand(1, "Seeds of Innocence")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.castSpell(1, "Seeds of Innocence").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Sol Ring") shouldBe true
            game.isInGraveyard(2, "Juggernaut") shouldBe true
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 24
        }
    }
}
