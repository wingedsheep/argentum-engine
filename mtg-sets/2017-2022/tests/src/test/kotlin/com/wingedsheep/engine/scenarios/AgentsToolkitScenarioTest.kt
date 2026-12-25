package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AgentsToolkitScenarioTest : ScenarioTestBase() {

    init {
        test("all four counter types are present as the Clue enters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Agent's Toolkit")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Agent's Toolkit").error shouldBe null
            game.resolveStack()

            val toolkit = game.findPermanent("Agent's Toolkit")!!
            val counters = game.state.getEntity(toolkit)!!.get<CountersComponent>()!!
            for (type in listOf(CounterType.PLUS_ONE_PLUS_ONE, CounterType.FLYING, CounterType.DEATHTOUCH, CounterType.SHIELD)) {
                counters.getCount(type) shouldBe 1
            }
        }
    }
}
