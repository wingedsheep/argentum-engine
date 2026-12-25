package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AuroraShifterScenarioTest : ScenarioTestBase() {

    init {
        test("combat damage to a player produces that much energy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aurora Shifter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Aurora Shifter" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 1
        }
    }
}
