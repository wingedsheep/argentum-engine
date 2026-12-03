package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Unnatural Predation (MBS #93) — {G} Instant.
 *
 * "Target creature gets +1/+1 and gains trample until end of turn."
 */
class UnnaturalPredationScenarioTest : ScenarioTestBase() {
    init {
        test("the target gets +1/+1 and trample") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Unnatural Predation")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            val cast = game.castSpell(1, "Unnatural Predation", bears)
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
            game.state.projectedState.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
        }
    }
}
