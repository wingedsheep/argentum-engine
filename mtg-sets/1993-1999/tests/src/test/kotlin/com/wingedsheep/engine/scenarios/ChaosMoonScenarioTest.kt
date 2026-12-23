package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChaosMoonScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep counts both battlefields for its red creature bonus") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chaos Moon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 4
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
