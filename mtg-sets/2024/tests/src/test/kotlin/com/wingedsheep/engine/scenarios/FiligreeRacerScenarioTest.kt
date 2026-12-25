package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FiligreeRacerScenarioTest : ScenarioTestBase() {

    init {
        test("a Vehicle grants energy as it enters before being crewed") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Filigree Racer")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Filigree Racer").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 4
        }
    }
}
