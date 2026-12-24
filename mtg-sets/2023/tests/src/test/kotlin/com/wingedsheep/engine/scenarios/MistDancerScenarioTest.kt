package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MistDancerScenarioTest : ScenarioTestBase() {

    init {
        test("only other Merfolk get power and flying") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mist Dancer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Merfolk of the Pearl Trident")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val merfolk = game.findPermanent("Merfolk of the Pearl Trident")!!
            game.state.projectedState.getPower(merfolk) shouldBe 2
            game.state.projectedState.hasKeyword(merfolk, Keyword.FLYING) shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Mist Dancer")!!) shouldBe 3
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FLYING) shouldBe false
        }
    }
}
