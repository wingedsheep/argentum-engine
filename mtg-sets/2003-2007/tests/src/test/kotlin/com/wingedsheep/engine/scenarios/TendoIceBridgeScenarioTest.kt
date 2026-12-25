package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TendoIceBridgeScenarioTest : ScenarioTestBase() {

    init {
        test("the charge counter is present immediately after playing the land") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tendo Ice Bridge")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Tendo Ice Bridge").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
        }
    }
}
