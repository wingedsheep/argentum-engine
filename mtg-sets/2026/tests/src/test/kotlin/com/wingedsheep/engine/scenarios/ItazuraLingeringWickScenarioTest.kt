package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ItazuraLingeringWickScenarioTest : ScenarioTestBase() {

    init {
        test("the winning opponent takes the bid as damage and the controller takes one land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Itazura, Lingering Wick")
                .apply { repeat(3) { withCardInLibrary(2, "Mountain") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.chooseNumber(4).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 16
            val pick = game.getPendingDecision() as SelectCardsDecision
            pick.playerId shouldBe game.player2Id
            pick.options.size shouldBe 3
            game.selectCards(pick.options.take(1)).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Mountain") shouldBe true
        }
    }
}
