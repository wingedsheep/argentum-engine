package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class BloodsporeThrinaxScenarioTest : ScenarioTestBase() {
    init {
        test("the entry bonus reads counters on the grantor") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bloodspore Thrinax")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val thrinax = game.findPermanent("Bloodspore Thrinax")!!
            game.state = game.state.updateEntity(thrinax) {
                it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 3))
            }
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 5
        }
    }
}
