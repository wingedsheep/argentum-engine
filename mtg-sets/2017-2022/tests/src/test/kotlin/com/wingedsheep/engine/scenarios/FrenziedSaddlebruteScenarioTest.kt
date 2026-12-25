package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class FrenziedSaddlebruteScenarioTest : ScenarioTestBase() {
    init {
        test("a newly entered creature can attack the controller’s opponent but not the controller") {
            fun battle(active: Int) = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Frenzied Saddlebrute")
                .withCardOnBattlefield(active, "Grizzly Bears", summoningSickness = true)
                .withActivePlayer(active)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            battle(1).declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            battle(2).declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldNotBe null
        }
    }
}
