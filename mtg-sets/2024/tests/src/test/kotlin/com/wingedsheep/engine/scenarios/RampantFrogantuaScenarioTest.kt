package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RampantFrogantuaScenarioTest : ScenarioTestBase() {

    init {
        test("combat damage offers to mill three and permits declining") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rampant Frogantua")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Rampant Frogantua" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 10
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
