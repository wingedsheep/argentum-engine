package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RocHatchlingScenarioTest : ScenarioTestBase() {
    init {
        test("flying and the power bonus turn on as the last shell is removed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Roc Hatchling")
                .build()
            val bird = game.findPermanent("Roc Hatchling")!!
            game.state = game.state.updateEntity(bird) {
                it.with(CountersComponent(mapOf(CounterType.SHELL to 1)))
            }
            game.state.projectedState.getPower(bird) shouldBe 0
            game.state.projectedState.hasKeyword(bird, Keyword.FLYING) shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.state.projectedState.getPower(bird) shouldBe 3
            game.state.projectedState.getToughness(bird) shouldBe 3
            game.state.projectedState.hasKeyword(bird, Keyword.FLYING) shouldBe true
        }
    }
}
