package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VelaTheNightCladScenarioTest : ScenarioTestBase() {
    init {
        test("an allied creature leaving play causes loss of life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Vela the Night-Clad")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
