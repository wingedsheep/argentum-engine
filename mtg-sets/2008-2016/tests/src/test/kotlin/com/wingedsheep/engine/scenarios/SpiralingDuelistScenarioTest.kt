package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Spiraling Duelist (MBS #76) — {2}{R}{R} Creature — Human Berserker, 3/1.
 *
 * "Metalcraft — This creature has double strike as long as you control three or more artifacts."
 */
class SpiralingDuelistScenarioTest : ScenarioTestBase() {

    private fun gameWithOrnithopters(count: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Spiraling Duelist")
        repeat(count) { builder.withCardOnBattlefield(1, "Ornithopter") }
        return builder
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    init {
        context("Spiraling Duelist") {
            test("with two artifacts it has no double strike") {
                val game = gameWithOrnithopters(2)
                val duelist = game.findPermanent("Spiraling Duelist")!!
                game.state.projectedState.hasKeyword(duelist, Keyword.DOUBLE_STRIKE) shouldBe false
            }

            test("with three artifacts metalcraft grants double strike") {
                val game = gameWithOrnithopters(3)
                val duelist = game.findPermanent("Spiraling Duelist")!!
                game.state.projectedState.hasKeyword(duelist, Keyword.DOUBLE_STRIKE) shouldBe true
            }
        }
    }
}
