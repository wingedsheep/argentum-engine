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
    }
}
