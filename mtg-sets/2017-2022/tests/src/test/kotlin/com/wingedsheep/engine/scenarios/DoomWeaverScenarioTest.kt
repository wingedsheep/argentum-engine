package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DoomWeaverScenarioTest : ScenarioTestBase() {
    init {
        test("the partner draws from its own last known power on death") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Doom Weaver")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Forest")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Doom Weaver").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears))

            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 2
        }
    }
}
