package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Brood Sliver — Whenever a Sliver deals combat damage to a player, its controller may create a 1/1 Sliver token. */
class BroodSliverScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.fight(attacker: String, blocker: String? = null) {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf(attacker to 2)).error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            if (blocker != null) declareBlockers(mapOf(blocker to listOf(attacker))).error shouldBe null
            else declareNoBlockers().error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            resolveStack()
        }

        test("the Sliver's controller, not Brood Sliver's, chooses and gets the token") {
            val game = board().withCardOnBattlefield(1, "Metallic Sliver").withCardOnBattlefield(2, "Brood Sliver").build()
            val before = game.state.getBattlefield().toSet()
            game.fight("Metallic Sliver")
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(true)
            val token = (game.state.getBattlefield() - before).single()
            game.state.projectedState.getController(token) shouldBe game.player1Id
        }
    }
}
