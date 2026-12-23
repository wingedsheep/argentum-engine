package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class KathrilAspectWarperScenarioTest : ScenarioTestBase() {
    init {
        test("duplicate flying cards produce one flying counter and vigilance still counts separately") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Kathril, Aspect Warper")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Wind Drake")
                .build()
            game.castSpell(1, "Kathril, Aspect Warper").error shouldBe null
            game.resolveStack()
            val kathril = game.findPermanent("Kathril, Aspect Warper")!!
            val counters = game.state.getEntity(kathril)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.FLYING) shouldBe 1
            counters.getCount(CounterType.VIGILANCE) shouldBe 1
            counters.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.state.projectedState.getPower(kathril) shouldBe 5
        }
    }
}
