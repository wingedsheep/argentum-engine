package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CeaselessConflictScenarioTest : ScenarioTestBase() {
    init {
        test("Only destroyed nontoken creatures of the caster leave Spirits") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Ceaseless Conflict")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Darksteel Myr")
                .withCardOnBattlefield(1, "Llanowar Elves", isToken = true)
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ceaseless Conflict").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Darksteel Myr") shouldBe true
            val spirit = game.findPermanents("Spirit Token").single()
            game.state.projectedState.getPower(spirit) shouldBe 3
            game.state.projectedState.getToughness(spirit) shouldBe 2
        }
    }
}
