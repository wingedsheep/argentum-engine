package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EumidianWastewakerScenarioTest : ScenarioTestBase() {
    init {
        test("both players choose before the discard and sacrifice, then the attacker draws for both lands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Eumidian Wastewaker")
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(2, "Plains")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            game.declareAttackers(mapOf("Eumidian Wastewaker" to 2)).error shouldBe null
            game.resolveStack()
            val mine = game.getPendingDecision() as SelectCardsDecision
            mine.playerId shouldBe game.player1Id
            game.submitDecision(CardsSelectedResponse(mine.id, game.findCardsInHand(1, "Forest"))).error shouldBe null
            val theirs = game.getPendingDecision() as SelectCardsDecision
            theirs.playerId shouldBe game.player2Id
            game.isInHand(1, "Forest") shouldBe true
            game.submitDecision(CardsSelectedResponse(theirs.id, listOf(game.findPermanent("Plains")!!))).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(2, "Plains") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 2
        }
    }
}
