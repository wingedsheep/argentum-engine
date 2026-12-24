package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheSeaDevilsScenarioTest : ScenarioTestBase() {

    init {
        test("the first chapter creates an islandwalking Salamander") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Sea Devils")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Sea Devils").error shouldBe null
            game.resolveStack()
            val token = game.findPermanent("Alien Salamander Token")!!
            game.state.projectedState.getPower(token) shouldBe 2
            game.state.projectedState.hasKeyword(token, Keyword.ISLANDWALK) shouldBe true
        }
    }
}
