package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spire Monitor (NPH #46) — {4}{U} Creature — Phyrexian Drake, 3/3.
 *
 *   Flash (You may cast this spell any time you could cast an instant.)
 *   Flying
 */
class SpireMonitorScenarioTest : ScenarioTestBase() {
    init {
        context("Spire Monitor") {
            test("flash: casts on the opponent's turn and has flying") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Spire Monitor")
                    .withLandsOnBattlefield(1, "Island", 5)
                    .withActivePlayer(2)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.ENDING, Step.END)
                    .build()

                val cast = game.castSpell(1, "Spire Monitor")
                withClue("flash cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val drake = game.findPermanent("Spire Monitor")!!
                game.state.projectedState.getPower(drake) shouldBe 3
                game.state.projectedState.hasKeyword(drake, Keyword.FLYING) shouldBe true
            }
        }
    }
}
