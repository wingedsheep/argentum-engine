package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OathOfLimDulScenarioTest : ScenarioTestBase() {
    init {
        test("each point of damage requires its own sacrifice with an empty hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oath of Lim-Dûl")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Lightning Bolt")
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            while (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(listOf(game.findPermanents("Mountain").first())).error shouldBe null
                game.resolveStack()
            }
            game.getLifeTotal(1) shouldBe 17
            game.isOnBattlefield("Oath of Lim-Dûl") shouldBe true
            game.findPermanents("Mountain").size shouldBe 0
        }
    }
}
