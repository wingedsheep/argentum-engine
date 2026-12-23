package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class FreyalisesWindsScenarioTest : ScenarioTestBase() {
    init {
        test("tapping creates a counter and all wind counters replace a single untap") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Freyalise's Winds")
                .withCardOnBattlefield(2, "Forest", tapped = true)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val land = game.findPermanent("Forest")!!
            game.state = game.state.updateEntity(land) {
                it.with(CountersComponent(mapOf(CounterType.WIND to 2)))
            }
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bear)!!.get<CountersComponent>()?.getCount(CounterType.WIND) shouldBe 1
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(land)!!.get<CountersComponent>()?.getCount(CounterType.WIND) shouldBe 0
        }
    }
}
