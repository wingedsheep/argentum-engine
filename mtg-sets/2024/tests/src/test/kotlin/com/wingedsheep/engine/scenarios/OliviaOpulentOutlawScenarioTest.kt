package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OliviaOpulentOutlawScenarioTest : ScenarioTestBase() {
    init {
        test("Multiple outlaws hitting the same opponent create one Treasure") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Olivia, Opulent Outlaw")
                .withCardOnBattlefield(1, "Vihaan, Goldwaker")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Olivia, Opulent Outlaw" to 2, "Vihaan, Goldwaker" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.getBattlefield().count { game.state.projectedState.hasSubtype(it, "Treasure") } shouldBe 1
        }
    }
}
