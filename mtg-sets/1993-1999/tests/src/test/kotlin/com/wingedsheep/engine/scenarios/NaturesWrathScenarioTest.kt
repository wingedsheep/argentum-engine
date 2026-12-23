package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NaturesWrathScenarioTest : ScenarioTestBase() {
    init {
        test("the player putting a permanent onto the battlefield sacrifices even when an opponent controls it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Nature's Wrath")
                .withCardOnBattlefield(2, "Storm Crow")
                .withCardOnBattlefield(1, "Island")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInHand(1, "Flicker of Fate")
                .build()
            val crow = game.findPermanent("Storm Crow")!!
            game.castSpell(1, "Flicker of Fate", crow).error shouldBe null
            game.resolveStack()
            game.findPermanent("Storm Crow") shouldBe crow
            game.findPermanent("Island") shouldBe null
        }
    }
}
