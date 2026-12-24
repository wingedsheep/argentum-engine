package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LynaVeilOfVengeanceScenarioTest : ScenarioTestBase() {

    init {
        test("shadow damage draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lyna, Veil of Vengeance")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Lyna, Veil of Vengeance" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.handSize(1) shouldBe 1
        }
    }
}
