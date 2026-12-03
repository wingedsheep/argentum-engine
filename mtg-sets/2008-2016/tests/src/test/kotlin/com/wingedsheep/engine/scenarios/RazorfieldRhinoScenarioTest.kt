package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Razorfield Rhino (MBS #127) — {6} Artifact Creature — Rhino, 4/4.
 *
 * "Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts."
 *
 * The Rhino counts itself, so two other artifacts switch metalcraft on.
 */
class RazorfieldRhinoScenarioTest : ScenarioTestBase() {

    private fun rhinoWith(otherArtifacts: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Razorfield Rhino")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(otherArtifacts) { builder.withCardOnBattlefield(1, "Ornithopter") }
        return builder.build()
    }

    init {
        context("Razorfield Rhino") {
            test("with only two artifacts it stays a 4/4") {
                val game = rhinoWith(1)
                val rhino = game.findPermanent("Razorfield Rhino")!!
                game.state.projectedState.getPower(rhino) shouldBe 4
                game.state.projectedState.getToughness(rhino) shouldBe 4
            }

            test("with three artifacts, itself included, it is a 6/6") {
                val game = rhinoWith(2)
                val rhino = game.findPermanent("Razorfield Rhino")!!
                game.state.projectedState.getPower(rhino) shouldBe 6
                game.state.projectedState.getToughness(rhino) shouldBe 6
            }

            test("artifacts an opponent controls don't count") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Razorfield Rhino")
                    .withCardOnBattlefield(2, "Ornithopter")
                    .withCardOnBattlefield(2, "Ornithopter")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val rhino = game.findPermanent("Razorfield Rhino")!!
                game.state.projectedState.getPower(rhino) shouldBe 4
            }
        }
    }
}
