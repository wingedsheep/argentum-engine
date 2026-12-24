package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LongRangeSensorScenarioTest : ScenarioTestBase() {
    init {
        test("two creatures attacking the same player add only one charge counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Long-Range Sensor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val sensor = game.findPermanent("Long-Range Sensor")!!
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Llanowar Elves" to 2)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(sensor)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 1
        }
    }
}
