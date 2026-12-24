package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DawnbreakReclaimerScenarioTest : ScenarioTestBase() {
    init {
        test("the selected opponent chooses the second creature before the controller opts in") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dawnbreak Reclaimer")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Ornithopter")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.selectCards(game.findCardsInGraveyard(2, "Hill Giant")).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInGraveyard(1, "Llanowar Elves")).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player2Id
            game.state.projectedState.getController(game.findPermanent("Llanowar Elves")!!) shouldBe game.player1Id
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Ornithopter") shouldBe true
        }

        test("you can decline after the opponent picks even with no opposing creature cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dawnbreak Reclaimer")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInGraveyard(1, "Grizzly Bears")).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
