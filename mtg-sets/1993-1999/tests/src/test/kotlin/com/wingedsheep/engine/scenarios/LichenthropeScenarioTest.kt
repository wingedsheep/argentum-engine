package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LichenthropeScenarioTest : ScenarioTestBase() {

    init {
        test("damage is replaced by counters and one is removed at its controller's upkeep") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Lichenthrope")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val plant = game.findPermanent("Lichenthrope")!!
            game.castSpell(1, "Lightning Bolt", plant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getToughness(plant) shouldBe 2
            game.state.getEntity(plant)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getToughness(plant) shouldBe 3
        }
    }
}
