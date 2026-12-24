package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FortunateFewScenarioTest : ScenarioTestBase() {
    init {
        test("both seats protect a permanent they do not control before the rest are destroyed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Fortunate Few")
                .withLandsOnBattlefield(1, "Plains", 5)
                .build()
            game.castSpell(1, "Fortunate Few").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.selectCards(listOf(game.findPermanent("Llanowar Elves")!!)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Serra Angel") shouldBe true
        }
    }
}
