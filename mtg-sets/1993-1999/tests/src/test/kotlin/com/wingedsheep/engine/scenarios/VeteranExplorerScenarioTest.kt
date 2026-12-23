package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VeteranExplorerScenarioTest : ScenarioTestBase() {
    init {
        test("the first searcher can decline without skipping the next search") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Veteran Explorer")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Plains")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Veteran Explorer")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(false).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.selectCards(game.findCardsInLibrary(2, "Island") + game.findCardsInLibrary(2, "Plains")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Island") shouldBe true
            game.isOnBattlefield("Plains") shouldBe true
            game.isOnBattlefield("Forest") shouldBe false
        }
    }
}
