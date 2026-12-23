package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HecatombScenarioTest : ScenarioTestBase() {
    init {
        test("an insufficient number of creatures leaves them intact and sacrifices the enchantment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Hecatomb")
                .build()
            game.castSpell(1, "Hecatomb").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hecatomb") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
