package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrimoTheUnboundedScenarioTest : ScenarioTestBase() {
    init {
        test("Twice X counters are present before state-based actions") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Primo, the Unbounded")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Primo, the Unbounded", 4).error shouldBe null
            game.resolveStack()
            val primo = game.findPermanent("Primo, the Unbounded")!!
            game.state.projectedState.getPower(primo) shouldBe 8
            game.state.getEntity(primo)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 8
        }
    }
}
