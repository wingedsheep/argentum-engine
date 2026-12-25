package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LostMonarchOfIfnirScenarioTest : ScenarioTestBase() {

    init {
        test("a blocked Zombie gets afflict in addition to its own printed afflict") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lost Monarch of Ifnir")
                .withCardOnBattlefield(1, "Khenra Eternal")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Khenra Eternal" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Khenra Eternal"))).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
