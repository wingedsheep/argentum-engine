package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PiaNalaarChiefMechanicScenarioTest : ScenarioTestBase() {

    init {
        test("energy spent on the Vehicle fixes both stats when it is crewed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pia Nalaar, Chief Mechanic")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 5)))
            }
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.chooseNumber(3).error shouldBe null
            game.resolveStack()
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 2

            val jet = game.findPermanent("Nalaar Aetherjet")!!
            val pilot = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.isCreature(jet) shouldBe false
            game.execute(CrewVehicle(game.player1Id, jet, listOf(pilot))).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.isCreature(jet) shouldBe true
            projected.hasKeyword(jet, Keyword.FLYING) shouldBe true
            projected.getPower(jet) shouldBe 3
            projected.getToughness(jet) shouldBe 3
        }
    }
}
