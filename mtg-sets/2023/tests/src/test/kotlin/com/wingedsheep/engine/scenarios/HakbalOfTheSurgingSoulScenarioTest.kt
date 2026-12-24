package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HakbalOfTheSurgingSoulScenarioTest : ScenarioTestBase() {

    init {
        test("Merfolk explore before combat and an attack with no land to put draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hakbal of the Surging Soul")
                .apply { repeat(2) { withCardInLibrary(1, "Grizzly Bears") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Hakbal of the Surging Soul")!!) shouldBe 4
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hakbal of the Surging Soul" to 2)).error shouldBe null

            game.resolveStack()
            game.handSize(1) shouldBe 1
        }
    }
}
