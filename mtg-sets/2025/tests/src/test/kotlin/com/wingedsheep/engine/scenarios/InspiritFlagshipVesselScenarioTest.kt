package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InspiritFlagshipVesselScenarioTest : ScenarioTestBase() {
    init {
        test("the last station threshold protects only other artifacts") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Inspirit, Flagship Vessel")
                .withCardOnBattlefield(1, "Bonesplitter")
                .withCardOnBattlefield(2, "Howling Mine")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val vessel = game.findPermanent("Inspirit, Flagship Vessel")!!
            val equipment = game.findPermanent("Bonesplitter")!!
            game.state.projectedState.hasKeyword(equipment, Keyword.HEXPROOF) shouldBe false
            game.state = game.state.updateEntity(vessel) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 8)))
            }
            val view = game.state.projectedState
            view.isCreature(vessel) shouldBe true
            view.hasKeyword(vessel, Keyword.FLYING) shouldBe true
            view.hasKeyword(vessel, Keyword.HEXPROOF) shouldBe false
            view.hasKeyword(equipment, Keyword.HEXPROOF) shouldBe true
            view.hasKeyword(equipment, Keyword.INDESTRUCTIBLE) shouldBe true
            view.hasKeyword(game.findPermanent("Howling Mine")!!, Keyword.INDESTRUCTIBLE) shouldBe false
        }
    }
}
