package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RampagingAetherhoodScenarioTest : ScenarioTestBase() {

    init {
        test("upkeep energy can be partly spent for counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rampaging Aetherhood")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            (game.getPendingDecision() as ChooseNumberDecision).maxValue shouldBe 4
            game.chooseNumber(3).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Rampaging Aetherhood")!!) shouldBe 7
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 1
        }
    }
}
