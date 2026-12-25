package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class LowlandBasiliskScenarioTest : ScenarioTestBase() {
    init {
        test("A surviving blocker is destroyed at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lowland Basilisk")
                .withCardOnBattlefield(2, "Wall of Blossoms")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Lowland Basilisk" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Blossoms" to listOf("Lowland Basilisk"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.findPermanent("Wall of Blossoms") shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.isInGraveyard(2, "Wall of Blossoms") shouldBe true
        }
    }
}
