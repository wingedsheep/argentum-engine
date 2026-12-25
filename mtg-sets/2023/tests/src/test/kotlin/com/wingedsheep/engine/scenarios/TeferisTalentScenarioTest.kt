package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TeferisTalentScenarioTest : ScenarioTestBase() {

    init {
        test("the enchanted planeswalker receives one loyalty counter for each draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jace Beleren")
                .withCardAttachedTo(1, "Teferi's Talent", "Jace Beleren")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val jace = game.findPermanent("Jace Beleren")!!
            fun loyalty() = game.state.getEntity(jace)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY)
            val before = loyalty()
            game.castSpell(1, "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            loyalty() shouldBe before + 2
        }
    }
}
