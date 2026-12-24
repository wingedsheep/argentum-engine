package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OmoQueenOfVesuvaScenarioTest : ScenarioTestBase() {

    init {
        test("everything counters change both kinds of permanent while the queen is present") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Omo, Queen of Vesuva")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Mountain")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val mountain = game.findPermanent("Mountain")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            for (id in listOf(mountain, bears)) {
                game.state = game.state.updateEntity(id) {
                    it.with(CountersComponent(mapOf(CounterType("EVERYTHING") to 1)))
                }
            }
            game.state.projectedState.hasSubtype(mountain, "Forest") shouldBe true
            game.state.projectedState.hasSubtype(mountain, "Gate") shouldBe true
            game.state.projectedState.hasSubtype(bears, "Forest") shouldBe false
        }
    }
}
