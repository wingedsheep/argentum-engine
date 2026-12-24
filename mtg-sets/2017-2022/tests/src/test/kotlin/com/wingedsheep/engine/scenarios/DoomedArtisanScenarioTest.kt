package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DoomedArtisanScenarioTest : ScenarioTestBase() {
    init {
        test("a first Sculpture enters with one power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Doomed Artisan")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Sculpture Token")!!) shouldBe 1
        }
    }
}
