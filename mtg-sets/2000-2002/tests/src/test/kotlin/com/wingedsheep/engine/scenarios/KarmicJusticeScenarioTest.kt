package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KarmicJusticeScenarioTest : ScenarioTestBase() {
    init {
        test("destruction by the opposing player lets the enchantment controller retaliate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Karmic Justice")
                .withCardOnBattlefield(2, "Sol Ring")
                .withCardInHand(1, "Naturalize")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Naturalize", game.findPermanent("Sol Ring")!!).error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
        }
    }
}
