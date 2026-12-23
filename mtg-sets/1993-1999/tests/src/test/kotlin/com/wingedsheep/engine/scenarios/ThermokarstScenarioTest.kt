package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ThermokarstScenarioTest : ScenarioTestBase() {
    init {
        test("destroying a snow land gains a life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Snow-Covered Island")
                .withCardInHand(1, "Thermokarst")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()

            game.castSpell(1, "Thermokarst", game.findPermanent("Snow-Covered Island")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Snow-Covered Island") shouldBe true
            game.getLifeTotal(1) shouldBe 21
        }
    }
}
