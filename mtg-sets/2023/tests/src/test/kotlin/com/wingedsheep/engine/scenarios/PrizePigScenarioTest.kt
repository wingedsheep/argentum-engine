package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrizePigScenarioTest : ScenarioTestBase() {

    init {
        test("crossing three ribbons untaps the creature and clears all ribbons") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Prize Pig", tapped = true)
                .withCardInHand(1, "Chaplain's Blessing")
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Chaplain's Blessing").error shouldBe null
            game.resolveStack()
            val pig = game.state.getEntity(game.findPermanent("Prize Pig")!!)!!
            pig.has<TappedComponent>() shouldBe false
            (pig.get<CountersComponent>()?.getCount(CounterType("RIBBON")) ?: 0) shouldBe 0
        }
    }
}
