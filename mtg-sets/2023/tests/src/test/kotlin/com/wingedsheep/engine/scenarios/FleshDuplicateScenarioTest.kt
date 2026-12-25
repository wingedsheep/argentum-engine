package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FleshDuplicateScenarioTest : ScenarioTestBase() {
    init {
        test("a copied bear enters with vanishing three") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Flesh Duplicate")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val copy = game.findCardsInHand(1, "Flesh Duplicate").single()
            game.castSpell(1, "Flesh Duplicate").error shouldBe null
            game.resolveStack()

            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(copy) shouldBe 2
            game.state.projectedState.hasKeyword(copy, Keyword.VANISHING) shouldBe true
            game.state.getEntity(copy)!!.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 3
        }
    }
}
