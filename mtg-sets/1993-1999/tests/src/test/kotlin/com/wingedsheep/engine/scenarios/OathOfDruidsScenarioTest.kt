package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OathOfDruidsScenarioTest : ScenarioTestBase() {
    init {
        test("the active opponent can use the Oath to catch up on creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oath of Druids")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(2, "Serra Angel")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
            }
            game.resolveStack()
            game.state.pendingDecision?.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Serra Angel")!!) shouldBe game.player2Id
        }

        test("the other cards revealed go to the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oath of Druids")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Serra Angel")
                .withCardInLibrary(2, "Forest")
                .build()
            val untouched = if (game.state.getLibrary(game.player2Id).first() == game.findCardsInLibrary(2, "Island").single()) "Forest" else "Island"
            val milled = if (untouched == "Forest") "Island" else "Forest"
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Serra Angel") shouldBe true
            game.isInGraveyard(2, milled) shouldBe true
            game.findCardsInLibrary(2, untouched).size shouldBe 1
        }

        test("with no opponent ahead on creatures nothing happens") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Oath of Druids")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(2, "Serra Angel")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.pendingDecision shouldBe null
            game.state.stack.size shouldBe 0
        }
    }
}
