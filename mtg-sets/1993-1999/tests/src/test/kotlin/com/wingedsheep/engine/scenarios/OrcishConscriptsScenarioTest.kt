package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OrcishConscriptsScenarioTest : ScenarioTestBase() {
    init {
        test("two other attackers are required") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orcish Conscripts")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val pair = mapOf("Orcish Conscripts" to 2, "Hill Giant" to 2)
            (game.declareAttackers(pair).error != null) shouldBe true
            game.declareAttackers(pair + ("Grizzly Bears" to 2)).error shouldBe null
        }
    }
}
