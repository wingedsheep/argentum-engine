package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FloodgateScenarioTest : ScenarioTestBase() {
    init {
        test("granting flying sacrifices Floodgate and deals half the Island count to nonblue ground creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Floodgate")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardInHand(1, "Sapphire Charm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Merfolk of the Pearl Trident")
                .withCardOnBattlefield(2, "Scryb Sprites")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpellWithMode(1, "Sapphire Charm", 1, game.findPermanent("Floodgate")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Floodgate") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            for (survivor in listOf("Merfolk of the Pearl Trident", "Scryb Sprites", "Hill Giant")) {
                (game.findPermanent(survivor) != null) shouldBe true
            }
        }
    }
}
