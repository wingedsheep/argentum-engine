package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class InciteRebellionScenarioTest : ScenarioTestBase() {
    init {
        test("each player and their creatures take damage using that player’s own count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Runeclaw Bear")
                .withCardInHand(1, "Incite Rebellion")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .build()
            game.castSpell(1, "Incite Rebellion").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.isInGraveyard(2, "Runeclaw Bear") shouldBe true
        }
    }
}
