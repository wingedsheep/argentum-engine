package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class UrborgJusticeScenarioTest : ScenarioTestBase() {
    init {
        test("only creatures put into your graveyard count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Pyroclasm")
                .withCardInHand(1, "Urborg Justice")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.castSpellTargetingPlayer(1, "Urborg Justice", 2).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Serra Angel") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
