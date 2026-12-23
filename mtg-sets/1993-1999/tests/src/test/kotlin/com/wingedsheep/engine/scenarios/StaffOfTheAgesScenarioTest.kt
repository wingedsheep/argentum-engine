package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StaffOfTheAgesScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent with a Mountain can block a Mountain Goat without removing mountainwalk") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mountain Goat")
                .withCardOnBattlefield(2, "Staff of the Ages")
                .withCardOnBattlefield(2, "Mountain")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val goat = game.findPermanent("Mountain Goat")!!
            game.state.projectedState.hasKeyword(goat, Keyword.MOUNTAINWALK) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Mountain Goat" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Mountain Goat"))).error shouldBe null
        }
    }
}
