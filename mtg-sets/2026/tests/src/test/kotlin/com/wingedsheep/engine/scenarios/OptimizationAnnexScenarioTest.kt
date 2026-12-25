package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class OptimizationAnnexScenarioTest : ScenarioTestBase() {
    init {
        test("a landfall placement of four charge counters becomes five, only for your own artifact") {
            for (controller in listOf(1, 2)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(controller, "Optimization Annex")
                    .withCardOnBattlefield(1, "Starship Enterprise")
                    .withCardInHand(1, "Island")
                    .build()

                game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Island").single())).error shouldBe null
                game.resolveStack()

                val ship = game.findPermanent("Starship Enterprise")!!
                val counters = game.state.getEntity(ship)?.get<CountersComponent>()
                counters?.getCount(CounterType.CHARGE) shouldBe (if (controller == 1) 5 else 4)
            }
        }
    }
}
