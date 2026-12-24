package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BarishiScenarioTest : ScenarioTestBase() {
    init {
        test("exiles itself before shuffling creatures but leaves noncreatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Barishi")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Barishi")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Barishi") shouldBe true
            game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
            game.isInGraveyard(1, "Island") shouldBe true
        }
    }
}
