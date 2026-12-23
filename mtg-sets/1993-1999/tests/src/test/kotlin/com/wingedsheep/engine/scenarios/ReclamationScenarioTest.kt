package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ReclamationScenarioTest : ScenarioTestBase() {
    init {
        test("a black attacker cannot evade simultaneous land costs from two enchantments") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Reclamation")
                .withCardOnBattlefield(1, "Reclamation")
                .withCardOnBattlefield(1, "Black Knight")
                .withCardOnBattlefield(1, "White Knight")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Black Knight" to 2)).error != null) shouldBe true
            game.declareAttackers(mapOf("White Knight" to 2)).error shouldBe null
            game.isOnBattlefield("Swamp") shouldBe true
        }
    }
}
