package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ardent Recruit (MBS #2) — {W} Creature — Human Soldier, 1/1.
 *
 * "Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts."
 */
class ArdentRecruitScenarioTest : ScenarioTestBase() {

    private fun gameWithOrnithopters(count: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Ardent Recruit")
        repeat(count) { builder.withCardOnBattlefield(1, "Ornithopter") }
        return builder
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    init {
        context("Ardent Recruit") {
            test("with only two artifacts it stays a 1/1") {
                val game = gameWithOrnithopters(2)
                val recruit = game.findPermanent("Ardent Recruit")!!
                game.state.projectedState.getPower(recruit) shouldBe 1
                game.state.projectedState.getToughness(recruit) shouldBe 1
            }

            test("with three artifacts metalcraft makes it a 3/3") {
                val game = gameWithOrnithopters(3)
                val recruit = game.findPermanent("Ardent Recruit")!!
                withClue("metalcraft is active with three artifacts") {
                    game.state.projectedState.getPower(recruit) shouldBe 3
                    game.state.projectedState.getToughness(recruit) shouldBe 3
                }
            }
        }
    }
}
