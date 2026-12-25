package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SphereGridScenarioTest : ScenarioTestBase() {
    init {
        test("Combat damage grows the attacker and unlocks both keywords") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Sphere Grid")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            val projected = game.state.projectedState
            val bear = game.findPermanent("Grizzly Bears")!!
            projected.getPower(bear) shouldBe 3
            projected.hasKeyword(bear, Keyword.REACH) shouldBe true
            projected.hasKeyword(bear, Keyword.TRAMPLE) shouldBe true
        }
    }
}
