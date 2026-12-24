package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HomerTheHermitScenarioTest : ScenarioTestBase() {

    init {
        test("one Crab doubles to two cards milled by the chosen player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Homer, the Hermit")
                .withCardInHand(1, "Forest")
                .apply { repeat(4) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }

            game.resolveStack()
            game.librarySize(2) shouldBe 2
        }
    }
}
