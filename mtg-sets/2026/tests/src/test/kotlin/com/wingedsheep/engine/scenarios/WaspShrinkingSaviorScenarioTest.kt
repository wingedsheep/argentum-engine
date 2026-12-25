package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WaspShrinkingSaviorScenarioTest : ScenarioTestBase() {

    init {
        test("the draw counts the newly negative creature and excludes one with zero power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wasp, Shrinking Savior")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Wasp, Shrinking Savior" to 2)).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe -1
            game.handSize(1) shouldBe 1
        }
    }
}
