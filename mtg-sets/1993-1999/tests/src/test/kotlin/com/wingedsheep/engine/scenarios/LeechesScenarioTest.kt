package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class LeechesScenarioTest : ScenarioTestBase() {
    init {
        test("only poison counters are removed and the player takes that much damage") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Leeches")
                .build()
            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 5, CounterType.ENERGY to 2)))
            }
            game.castSpellTargetingPlayer(1, "Leeches", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 15
            val counters = game.state.getEntity(game.player2Id)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.POISON) shouldBe 0
            counters.getCount(CounterType.ENERGY) shouldBe 2
        }
    }
}
