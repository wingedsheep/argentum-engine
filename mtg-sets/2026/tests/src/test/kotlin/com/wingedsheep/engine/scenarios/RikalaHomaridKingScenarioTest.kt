package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RikalaHomaridKingScenarioTest : ScenarioTestBase() {

    init {
        test("each tide counter boosts only the power of friendly creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rikala, Homarid King")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val king = game.findPermanent("Rikala, Homarid King")!!
            game.state = game.state.updateEntity(king) {
                it.with(CountersComponent(mapOf(CounterType.TIDE to 3)))
            }

            val projected = game.state.projectedState
            val bears = game.findPermanent("Grizzly Bears")!!
            projected.getPower(bears) shouldBe 5
            projected.getToughness(bears) shouldBe 2
            projected.getPower(king) shouldBe 3
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
