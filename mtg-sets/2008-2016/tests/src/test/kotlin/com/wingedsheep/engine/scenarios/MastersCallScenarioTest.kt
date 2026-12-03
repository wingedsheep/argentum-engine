package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Master's Call (MBS #13) — {2}{W} Instant.
 *
 * "Create two 1/1 colorless Myr artifact creature tokens."
 */
class MastersCallScenarioTest : ScenarioTestBase() {

    init {
        context("Master's Call") {
            test("creates two 1/1 Myr artifact creature tokens") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Master's Call")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Master's Call").error shouldBe null
                game.resolveStack()

                val myr = game.findPermanents("Myr Token")
                withClue("exactly two Myr tokens") { myr.size shouldBe 2 }
                val projected = game.state.projectedState
                for (token in myr) {
                    withClue("each token is a colorless 1/1 Myr artifact creature") {
                        projected.getPower(token) shouldBe 1
                        projected.getToughness(token) shouldBe 1
                        projected.isCreature(token) shouldBe true
                        projected.hasType(token, "ARTIFACT") shouldBe true
                        projected.hasSubtype(token, "Myr") shouldBe true
                        projected.getColors(token).isEmpty() shouldBe true
                    }
                }
            }
        }
    }
}
