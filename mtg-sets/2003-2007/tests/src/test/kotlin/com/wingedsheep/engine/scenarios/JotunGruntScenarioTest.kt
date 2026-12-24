package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JotunGruntScenarioTest : ScenarioTestBase() {
    init {
        test("a single card in each graveyard cannot pay the first upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jötun Grunt")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(2, "Island")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Jötun Grunt") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
        }

        test("two cards from one graveyard pay the first upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jötun Grunt")
                .withCardInGraveyard(2, "Island")
                .withCardInGraveyard(2, "Island")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            repeat(8) {
                when (val decision = game.getPendingDecision()) {
                    is YesNoDecision -> game.answerYesNo(true).error shouldBe null
                    is ChooseTargetsDecision -> game.selectTargets(listOf(game.player2Id)).error shouldBe null
                    is SelectCardsDecision -> game.selectCards(decision.options.take(decision.minSelections)).error shouldBe null
                    is ReorderLibraryDecision -> game.keepLibraryOrder().error shouldBe null
                    null -> game.resolveStack()
                    else -> error("Unexpected decision: $decision")
                }
            }
            game.isOnBattlefield("Jötun Grunt") shouldBe true
            game.graveyardSize(2) shouldBe 0
            game.findCardsInLibrary(2, "Island").size shouldBe 2
        }
    }
}
