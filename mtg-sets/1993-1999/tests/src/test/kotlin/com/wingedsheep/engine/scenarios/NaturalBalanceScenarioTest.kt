package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NaturalBalanceScenarioTest : ScenarioTestBase() {
    init {
        test("one player keeps five lands and the other searches up to five") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(2, "Mountain", 4)
                .withCardInHand(1, "Natural Balance")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Swamp")
                .build()
            val island = game.findCardsInLibrary(2, "Island").single()
            game.castSpell(1, "Natural Balance").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findPermanents("Forest").take(5)).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            (game.getPendingDecision() as SelectCardsDecision).maxSelections shouldBe 1
            game.selectCards(listOf(island)).error shouldBe null
            game.resolveStack()
            game.findPermanents("Forest").size shouldBe 5
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
            game.state.getEntity(island)!!.has<TappedComponent>() shouldBe false
        }
    }
}
