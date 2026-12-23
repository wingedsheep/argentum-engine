package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GhostlyFlameScenarioTest : ScenarioTestBase() {
    init {
        test("red damage bypasses protection but a red spell still cannot target the protected creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ghostly Flame")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Repentant Blacksmith")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val acolyte = game.findPermanent("Repentant Blacksmith")!!
            (game.castSpell(1, "Lightning Bolt", acolyte).error != null) shouldBe true
            game.state.projectedState.hasColor(game.findPermanent("Hill Giant")!!, Color.RED) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Repentant Blacksmith" to listOf("Hill Giant"))).error shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isInGraveyard(2, "Repentant Blacksmith") shouldBe true
        }
    }
}
