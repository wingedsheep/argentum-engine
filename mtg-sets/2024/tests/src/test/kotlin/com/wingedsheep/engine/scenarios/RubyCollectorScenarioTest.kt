package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RubyCollectorScenarioTest : ScenarioTestBase() {

    init {
        test("attacking with three conjures a Ruby") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ruby Collector")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Ruby Collector" to 2, "Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Mox Ruby") shouldBe true
        }
    }
}
