package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NobleBenefactorScenarioTest : ScenarioTestBase() {
    init {
        test("a player declining the search does not stop the next player from searching") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Noble Benefactor")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Noble Benefactor")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.selectCards(game.findCardsInLibrary(2, "Mountain")).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Mountain") shouldBe true
            game.isInHand(1, "Island") shouldBe false
        }

        test("all searches finish before shuffling in active player order") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Noble Benefactor")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Noble Benefactor")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            (game.getPendingDecision() as SelectCardsDecision).minSelections shouldBe 1
            val first = game.selectCards(game.findCardsInLibrary(2, "Forest"))
            first.error shouldBe null
            first.events.filterIsInstance<LibraryShuffledEvent>().size shouldBe 0
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            val second = game.selectCards(game.findCardsInLibrary(1, "Island"))
            second.error shouldBe null
            second.events.filterIsInstance<LibraryShuffledEvent>().map { it.playerId } shouldBe
                listOf(game.player2Id, game.player1Id)
            game.isInHand(1, "Island") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
        }
    }
}
