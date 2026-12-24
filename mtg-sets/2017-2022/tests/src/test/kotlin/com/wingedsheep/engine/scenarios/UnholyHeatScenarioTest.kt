package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UnholyHeatScenarioTest : ScenarioTestBase() {
    init {
        test("Four card types turn the damage into six") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Unholy Heat")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Sol Ring")
                .withCardInGraveyard(1, "Divination")
                .withCardOnBattlefield(2, "Serra Angel")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Unholy Heat", game.findPermanent("Serra Angel")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Serra Angel") shouldBe true
        }
    }
}
