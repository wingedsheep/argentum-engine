package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ForgetScenarioTest : ScenarioTestBase() {
    init {
        test("a one-card hand only draws one replacement") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Forget")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(2, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Plains")
                .build()
            game.castSpellTargetingPlayer(1, "Forget", 2).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.selectCards(game.state.getHand(game.player2Id)).error shouldBe null
            game.isInGraveyard(2, "Mountain") shouldBe true
            game.handSize(2) shouldBe 1
            game.librarySize(2) shouldBe 1
        }
    }
}
