package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AncientCellarspawnScenarioTest : ScenarioTestBase() {
    init {
        test("casting a discounted Horror loses the opponent only the mana saved") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ancient Cellarspawn")
                .withCardInHand(1, "Phyrexian Rager")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Swamp")
                .build()
            game.castSpell(1, "Phyrexian Rager").error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
