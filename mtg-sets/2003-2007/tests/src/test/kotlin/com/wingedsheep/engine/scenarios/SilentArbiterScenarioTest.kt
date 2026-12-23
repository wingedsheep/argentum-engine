package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class SilentArbiterScenarioTest : ScenarioTestBase() {
    init {
        test("two attackers are illegal even when the attackers have different names") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Silent Arbiter")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Serra Angel")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf(
                "Grizzly Bears" to 2,
                "Serra Angel" to 2
            )).error shouldNotBe null
        }
    }
}
