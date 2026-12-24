package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BossUramonShadowsReachScenarioTest : ScenarioTestBase() {

    init {
        test("the attacking Rogue gains deathtouch and makes a Rat on contact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Boss Uramon, Shadow's Reach")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Boss Uramon, Shadow's Reach" to 2)).error shouldBe null

            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Boss Uramon, Shadow's Reach")!!, Keyword.DEATHTOUCH) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.findPermanents("Rat Rogue Token").size shouldBe 1
        }
    }
}
