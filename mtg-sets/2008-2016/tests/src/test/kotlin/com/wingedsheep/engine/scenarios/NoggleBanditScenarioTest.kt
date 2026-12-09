package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Noggle Bandit (EVE #106) — {1}{U/R}{U/R} Creature — Noggle Rogue 2/2.
 *
 *   This creature can't be blocked except by creatures with defender.
 */
class NoggleBanditScenarioTest : ScenarioTestBase() {

    init {
        fun attackingGame() = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Noggle Bandit")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardOnBattlefield(2, "Wall of Wood")
            .withActivePlayer(1)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            .build()
            .also {
                it.declareAttackers(mapOf("Noggle Bandit" to 2)).error shouldBe null
                it.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            }

        test("a creature without defender can't block it") {
            val game = attackingGame()
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Noggle Bandit"))).error shouldNotBe null
        }

        test("a creature with defender can block it") {
            val game = attackingGame()
            game.declareBlockers(mapOf("Wall of Wood" to listOf("Noggle Bandit"))).error shouldBe null
        }
    }
}
