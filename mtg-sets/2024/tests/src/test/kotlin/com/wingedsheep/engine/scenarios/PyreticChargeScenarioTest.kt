package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PyreticChargeScenarioTest : ScenarioTestBase() {
    init {
        test("Only cards discarded from hand count toward the team bonus") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Pyretic Charge")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Pyretic Charge").error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 4
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
