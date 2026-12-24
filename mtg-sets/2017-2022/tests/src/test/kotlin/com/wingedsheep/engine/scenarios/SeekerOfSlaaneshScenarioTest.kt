package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SeekerOfSlaaneshScenarioTest : ScenarioTestBase() {
    init {
        test("one attacker satisfies Allure while an empty declaration fails") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Seeker of Slaanesh")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(emptyMap()).error shouldNotBe null
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        }
    }
}
