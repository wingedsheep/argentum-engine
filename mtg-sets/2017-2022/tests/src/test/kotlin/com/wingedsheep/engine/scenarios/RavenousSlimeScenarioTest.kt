package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class RavenousSlimeScenarioTest : ScenarioTestBase() {
    init {
        test("the exiled creature contributes its power including counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ravenous Slime")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
            }
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Ravenous Slime")!!) shouldBe 4
        }
    }
}
