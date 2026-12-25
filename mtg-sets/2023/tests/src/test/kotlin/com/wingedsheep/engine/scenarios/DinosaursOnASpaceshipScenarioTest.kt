package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DinosaursOnASpaceshipScenarioTest : ScenarioTestBase() {

    init {
        test("other Dinosaurs get the bonus and this one does not") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dinosaurs on a Spaceship")
                .withCardOnBattlefield(1, "Dinosaurs on a Spaceship")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val dinosaurs = game.findPermanents("Dinosaurs on a Spaceship")
            dinosaurs.size shouldBe 2
            for (dinosaur in dinosaurs) game.state.projectedState.getPower(dinosaur) shouldBe 8
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
