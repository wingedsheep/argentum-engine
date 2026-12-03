package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Glissa's Courier (MBS #80) — {1}{G}{G} Creature — Phyrexian Horror, 2/3.
 *
 * "Mountainwalk"
 */
class GlissasCourierScenarioTest : ScenarioTestBase() {

    private fun attackInto(defenderLand: String): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Glissa's Courier", summoningSickness = false)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLandsOnBattlefield(2, defenderLand, 1)
            .withActivePlayer(1)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            .build()
        game.declareAttackers(mapOf("Glissa's Courier" to 2)).error shouldBe null
        game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        return game
    }

    init {
        context("Glissa's Courier") {
            test("can't be blocked while the defending player controls a Mountain") {
                val game = attackInto("Mountain")
                withClue("mountainwalk makes the block illegal") {
                    game.declareBlockers(mapOf("Grizzly Bears" to listOf("Glissa's Courier"))).error shouldNotBe null
                }
            }

            test("can be blocked when the defending player controls no Mountain") {
                val game = attackInto("Forest")
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Glissa's Courier"))).error shouldBe null
            }
        }
    }
}
