package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LandCapScenarioTest : ScenarioTestBase() {
    init {
        test("paying for a white spell with Land Cap skips exactly one untap") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Land Cap")
                .withCardInHand(1, "Savannah Lions")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Island")
                .build()
            val land = game.findPermanent("Land Cap")!!
            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            fun depleted() = game.state.getEntity(land)!!.get<CountersComponent>()?.getCount(CounterType.DEPLETION) ?: 0
            fun nextTurn() {
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            depleted() shouldBe 1
            nextTurn()
            nextTurn()
            depleted() shouldBe 0
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            nextTurn()
            nextTurn()
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
        }
    }
}
