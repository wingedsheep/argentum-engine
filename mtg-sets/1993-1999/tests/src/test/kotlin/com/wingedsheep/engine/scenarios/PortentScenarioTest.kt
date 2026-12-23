package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PortentScenarioTest : ScenarioTestBase() {
    init {
        test("the caster orders the opponent's library and draws only on the next upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Portent")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Savannah Lions")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.castSpellTargetingPlayer(1, "Portent", 2).error shouldBe null
            game.resolveStack()
            val order = game.getPendingDecision() as ReorderLibraryDecision
            order.playerId shouldBe game.player1Id
            order.cards.size shouldBe 3
            game.keepLibraryOrder().error shouldBe null
            (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player1Id
            game.answerYesNo(false).error shouldBe null
            game.handSize(1) shouldBe 0
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Savannah Lions") shouldBe true
        }
    }
}
