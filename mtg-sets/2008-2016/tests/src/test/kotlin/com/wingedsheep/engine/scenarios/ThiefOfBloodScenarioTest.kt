package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class ThiefOfBloodScenarioTest : ScenarioTestBase() {
    init {
        test("entry removes permanent counters of every kind and leaves player counters alone") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Thief of Blood")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val ring = game.findPermanent("Sol Ring")!!
            game.state = game.state.updateEntity(bear) {
                it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 2))
            }.updateEntity(ring) {
                it.with(CountersComponent().withAdded(CounterType.CHARGE, 3))
            }.updateEntity(game.player1Id) {
                it.with(CountersComponent().withAdded(CounterType.EXPERIENCE, 1))
            }
            game.castSpell(1, "Thief of Blood").error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Thief of Blood")!!) shouldBe 6
            game.state.projectedState.getPower(bear) shouldBe 2
            game.state.getEntity(ring)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 0
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.EXPERIENCE) shouldBe 1
        }
    }
}
