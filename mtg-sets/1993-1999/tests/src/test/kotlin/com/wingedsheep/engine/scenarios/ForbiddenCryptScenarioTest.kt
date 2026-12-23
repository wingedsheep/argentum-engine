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

        test("cards are exiled instead of dying, but a token still dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forbidden Crypt")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions", isToken = true)
                .withCardOnBattlefield(2, "Blood Artist")
                .withCardInHand(1, "Pyroclasm")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Pyroclasm") shouldBe true
            // Blood Artist (0/1) dies alongside them and sees itself and the token die, not the Bears.
            repeat(2) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
            }
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
