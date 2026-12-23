package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArcticFoxesScenarioTest : ScenarioTestBase() {
    init {
        test("a snow land protects the attacker from larger blockers only") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arctic Foxes")
                .withCardOnBattlefield(2, "Snow-Covered Mountain")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Mons's Goblin Raiders")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Arctic Foxes" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Grizzly Bears" to listOf("Arctic Foxes"))).error != null) shouldBe true
            game.declareBlockers(mapOf("Mons's Goblin Raiders" to listOf("Arctic Foxes"))).error shouldBe null
        }
    }
}
