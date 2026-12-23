package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StenchOfEvilScenarioTest : ScenarioTestBase() {
    init {
        test("the former controller of each destroyed Plains takes a separate point of damage") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(2, "Snow-Covered Plains", 1)
                .withLandsOnBattlefield(2, "Plains", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(1, "Stench of Evil")
                .build()
            game.castSpell(1, "Stench of Evil").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Snow-Covered Plains") shouldBe true
            game.isInGraveyard(2, "Plains") shouldBe true
            game.isInGraveyard(1, "Plains") shouldBe true
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
