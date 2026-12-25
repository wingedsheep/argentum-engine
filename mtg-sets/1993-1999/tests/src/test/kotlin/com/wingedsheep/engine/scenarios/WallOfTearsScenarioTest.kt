package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class WallOfTearsScenarioTest : ScenarioTestBase() {
    init {
        test("The blocked attacker returns only at the end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wall of Tears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Tears" to listOf("Grizzly Bears"))).error shouldBe null
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
