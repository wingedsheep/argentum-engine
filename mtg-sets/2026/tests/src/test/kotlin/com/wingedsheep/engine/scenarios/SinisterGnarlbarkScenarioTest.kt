package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SinisterGnarlbarkScenarioTest : ScenarioTestBase() {

    init {
        test("draws first and then blights the chosen creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sinister Gnarlbark")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.handSize(1) shouldBe 1
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 1
        }
    }
}
