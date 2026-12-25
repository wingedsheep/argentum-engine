package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CloudshredderSliverScenarioTest : ScenarioTestBase() {

    init {
        test("Slivers get both keywords only on their controller’s side") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cloudshredder Sliver")
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardOnBattlefield(2, "Sinew Sliver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val board = game.state.projectedState
            val sliver = game.findPermanent("Muscle Sliver")!!
            val opponent = game.findPermanent("Sinew Sliver")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            for (keyword in listOf(Keyword.FLYING, Keyword.HASTE)) {
                board.hasKeyword(sliver, keyword) shouldBe true
                board.hasKeyword(opponent, keyword) shouldBe false
                board.hasKeyword(bears, keyword) shouldBe false
            }
        }
    }
}
