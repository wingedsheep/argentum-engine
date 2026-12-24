package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IllustriousWanderglyphScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent upkeep adds a Gnome and turns on the blessing at ten permanents") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Illustrious Wanderglyph")
                .withLandsOnBattlefield(1, "Plains", 8)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(4) { withCardInLibrary(2, "Swamp") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Gnome Token")!!) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Illustrious Wanderglyph")!!) shouldBe 2
        }
    }
}
