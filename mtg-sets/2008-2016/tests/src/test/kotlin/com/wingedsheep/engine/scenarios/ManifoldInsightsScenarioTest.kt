package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ManifoldInsightsScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent chooses from revealed nonlands and only the chosen card goes to hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Manifold Insights")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            val chosen = game.findCardsInLibrary(1, "Hill Giant").single()
            game.castSpell(1, "Manifold Insights").error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.selectCards(listOf(chosen)).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Hill Giant") shouldBe listOf(chosen)
            game.findCardsInLibrary(1, "Forest").size shouldBe 1
            game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
