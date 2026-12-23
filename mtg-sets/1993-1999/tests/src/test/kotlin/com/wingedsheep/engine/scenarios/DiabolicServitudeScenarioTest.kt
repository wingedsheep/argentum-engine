package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DiabolicServitudeScenarioTest : ScenarioTestBase() {
    init {
        test("death of the returned creature exiles it and recovers the enchantment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Diabolic Servitude")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Diabolic Servitude").error shouldBe null
            game.resolveStack()

            game.selectTargets(game.findCardsInGraveyard(1, "Serra Angel")).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Murder", game.findPermanent("Serra Angel")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Serra Angel") shouldBe true
            game.findCardsInHand(1, "Diabolic Servitude").size shouldBe 1
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
