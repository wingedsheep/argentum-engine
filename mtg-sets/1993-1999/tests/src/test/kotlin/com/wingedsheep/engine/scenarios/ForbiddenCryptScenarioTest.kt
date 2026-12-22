package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ForbiddenCryptScenarioTest : ScenarioTestBase() {
    init {
        test("replaces the first draw then loses when the graveyard is exhausted") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forbidden Crypt")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .withCardInHand(1, "Ancestral Recall")
                .withCardOnBattlefield(1, "Island")
                .build()
            val cards = game.state.getLibrary(game.player1Id)
            game.castSpellTargetingPlayer(1, "Ancestral Recall", 1).error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision != null) game.selectCards(game.findCardsInGraveyard(1, "Hill Giant"))
            game.resolveStack()
            game.isInHand(1, "Hill Giant") shouldBe true
            game.state.getLibrary(game.player1Id) shouldBe cards
            game.state.gameOver shouldBe true
        }
    }
}
