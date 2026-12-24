package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MistmoonGriffinScenarioTest : ScenarioTestBase() {
    init {
        test("exile precedes the search for the most recently buried creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mistmoon Griffin")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Mistmoon Griffin")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Mistmoon Griffin") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
        }
    }
}
