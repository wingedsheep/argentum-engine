package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Koth's Courier (MBS #68) — {1}{R}{R} Creature — Human Rogue, 2/3.
 *
 * "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)"
 */
class KothsCourierScenarioTest : ScenarioTestBase() {

    private fun attackInto(defenderLand: String): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Koth's Courier", summoningSickness = false)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLandsOnBattlefield(2, defenderLand, 1)
            .withActivePlayer(1)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            .build()
        game.declareAttackers(mapOf("Koth's Courier" to 2)).error shouldBe null
        game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        return game
    }

    init {
        context("Koth's Courier") {
            test("can't be blocked while the defending player controls a Forest") {
                val game = attackInto("Forest")
                withClue("forestwalk makes the block illegal") {
                    game.declareBlockers(mapOf("Grizzly Bears" to listOf("Koth's Courier"))).error shouldNotBe null
                }
            }

            test("can be blocked when the defending player controls no Forest") {
                val game = attackInto("Mountain")
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Koth's Courier"))).error shouldBe null
            }
        }
    }
}
