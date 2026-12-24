package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BlasterHulkScenarioTest : ScenarioTestBase() {

    init {
        test("an attack generates two energy even when eight cannot be paid") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Blaster Hulk")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Blaster Hulk" to 2)).error shouldBe null

            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 2
        }
    }
}
