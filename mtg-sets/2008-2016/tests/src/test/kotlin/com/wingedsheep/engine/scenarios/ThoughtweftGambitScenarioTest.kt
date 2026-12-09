package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Thoughtweft Gambit (SHM #154) — {4}{W/U}{W/U} Instant.
 * "Tap all creatures your opponents control and untap all creatures you control."
 */
class ThoughtweftGambitScenarioTest : ScenarioTestBase() {
    init {
        test("taps the opponent's creatures and untaps the caster's") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Thoughtweft Gambit")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Thoughtweft Gambit").error shouldBe null
            game.resolveStack()

            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!
                .has<TappedComponent>() shouldBe true
            game.state.getEntity(game.findPermanent("Savannah Lions")!!)!!
                .has<TappedComponent>() shouldBe false
        }
    }
}
