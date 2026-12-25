package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheWarringTriadScenarioTest : ScenarioTestBase() {
    init {
        test("The Triad is only an artifact below eight cards") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "The Warring Triad")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val triad = game.findPermanent("The Warring Triad")!!
            projected.isCreature(triad) shouldBe false
            projected.hasType(triad, "ARTIFACT") shouldBe true
        }
    }
}
