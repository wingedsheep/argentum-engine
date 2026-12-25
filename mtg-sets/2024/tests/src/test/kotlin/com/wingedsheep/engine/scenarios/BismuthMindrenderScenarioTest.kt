package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BismuthMindrenderScenarioTest : ScenarioTestBase() {

    init {
        test("combat damage exiles every land when no nonland remains") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bismuth Mindrender")
                .apply { repeat(3) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bismuth Mindrender" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.librarySize(2) shouldBe 0
            game.isInExile(2, "Island") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
