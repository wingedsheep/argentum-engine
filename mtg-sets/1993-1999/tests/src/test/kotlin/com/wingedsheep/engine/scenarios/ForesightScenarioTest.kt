package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ForesightScenarioTest : ScenarioTestBase() {
    init {
        test("three cards are required from an unrestricted search and the draw comes next upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Foresight")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Plains")
                .build()
            game.castSpell(1, "Foresight").error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision as SelectCardsDecision
            decision.minSelections shouldBe 3
            decision.maxSelections shouldBe 3
            game.selectCards(decision.options.take(3)).error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 1
            game.handSize(1) shouldBe 0
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.handSize(1) shouldBe 1
        }
    }
}
