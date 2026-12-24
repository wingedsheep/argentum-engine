package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OtherworldlyEscortScenarioTest : ScenarioTestBase() {

    init {
        test("the first death returns a Spirit Detective with four charge counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Otherworldly Escort")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val detective = game.findPermanent("Otherworldly Escort")!!
            game.state.projectedState.hasSubtype(detective, "Spirit") shouldBe true
            game.state.projectedState.hasSubtype(detective, "Human") shouldBe false
            game.state.getEntity(detective)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 4
        }
    }
}
