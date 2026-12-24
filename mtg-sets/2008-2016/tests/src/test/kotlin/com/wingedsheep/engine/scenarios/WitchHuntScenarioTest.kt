package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WitchHuntScenarioTest : ScenarioTestBase() {
    init {
        test("the only opponent gains control without a target decision and takes damage at upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Witch Hunt")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.state.projectedState.getController(game.findPermanent("Witch Hunt")!!) shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
