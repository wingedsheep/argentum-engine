package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.engine.support.pendingExtraTurns
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Time Warp (TMP).
 *
 * Oracle: "Target player takes an extra turn after this one."
 *
 * Reuses [com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect] with a player target.
 * The test confirms the extra turn waits for the targeted player.
 */
class TimeWarpScenarioTest : ScenarioTestBase() {

    init {
        context("Time Warp — target player takes an extra turn") {
            test("self-target: the caster takes the extra turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Time Warp")
                    .withLandsOnBattlefield(1, "Island", 5) // {3}{U}{U}
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.castSpellTargetingPlayer(1, "Time Warp", targetPlayerNumber = 1)
                withClue("Casting Time Warp should succeed: ${result.error}") {
                    result.error shouldBe null
                }
                game.resolveStack()

                withClue("Player 1 takes the extra turn") {
                    game.state.pendingExtraTurns(game.player1Id) shouldBe 1
                    game.state.pendingExtraTurns(game.player2Id) shouldBe 0
                }
            }

            test("targeting the opponent: opponent takes the extra turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Time Warp")
                    .withLandsOnBattlefield(1, "Island", 5)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.castSpellTargetingPlayer(1, "Time Warp", targetPlayerNumber = 2)
                withClue("Casting Time Warp should succeed: ${result.error}") {
                    result.error shouldBe null
                }
                game.resolveStack()

                withClue("Player 2 takes the extra turn") {
                    game.state.pendingExtraTurns(game.player2Id) shouldBe 1
                    game.state.pendingExtraTurns(game.player1Id) shouldBe 0
                }
            }
        }
    }
}
