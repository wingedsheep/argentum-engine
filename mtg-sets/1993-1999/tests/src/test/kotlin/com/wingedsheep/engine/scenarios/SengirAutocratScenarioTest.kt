package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SengirAutocratScenarioTest : ScenarioTestBase() {
    init {
        test("if the Autocrat dies before its arrival trigger resolves, all three Serfs stay") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sengir Autocrat")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(1, "Mountain")
                .build()
            game.castSpell(1, "Sengir Autocrat").error shouldBe null
            game.passPriority()
            game.passPriority()
            val autocrat = game.findPermanent("Sengir Autocrat")!!
            game.castSpell(1, "Lightning Bolt", autocrat).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Sengir Autocrat") shouldBe true
            game.findPermanents("Serf Token").size shouldBe 3
        }

        test("when an Autocrat leaves, Serfs created by both Autocrats are exiled") {
            val game = scenario().withPlayers()
                .withCardsInHand(1, "Sengir Autocrat", 2)
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(1, "Mountain")
                .build()
            repeat(2) {
                game.castSpell(1, "Sengir Autocrat").error shouldBe null
                game.resolveStack()
            }
            game.findPermanents("Serf Token").size shouldBe 6
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Sengir Autocrat")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Serf Token") shouldBe false
        }
    }
}
