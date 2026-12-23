package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StuntedGrowthScenarioTest : ScenarioTestBase() {
    init {
        test("a player with fewer than three cards puts the entire hand on top") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardInHand(1, "Stunted Growth")
                .withCardInHand(2, "Grizzly Bears")
                .build()

            game.castSpellTargetingPlayer(1, "Stunted Growth", 2).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                val forced = game.getPendingDecision() as SelectCardsDecision
                forced.playerId shouldBe game.player2Id
                game.selectCards(forced.options).error shouldBe null
                game.resolveStack()
            }
            if (game.getPendingDecision() is ReorderLibraryDecision) {
                game.keepLibraryOrder().error shouldBe null
                game.resolveStack()
            }
            game.isInHand(2, "Grizzly Bears") shouldBe false
            game.findCardsInLibrary(2, "Grizzly Bears").size shouldBe 1
        }
    }
}
