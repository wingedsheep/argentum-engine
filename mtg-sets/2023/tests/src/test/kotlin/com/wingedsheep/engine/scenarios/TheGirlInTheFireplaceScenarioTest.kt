package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheGirlInTheFireplaceScenarioTest : ScenarioTestBase() {
    init {
        test("the Human Noble starts with three time counters and prevents damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Girl in the Fireplace")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Girl in the Fireplace").error shouldBe null
            game.resolveStack()

            val token = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Noble") }
            game.state.getEntity(token)!!.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 3
            game.castSpell(1, "Lightning Bolt", token).error shouldBe null
            game.resolveStack()
            (token in game.state.getBattlefield()) shouldBe true
        }
    }
}
