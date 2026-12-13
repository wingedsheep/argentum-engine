package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Synapse Sliver — Whenever a Sliver deals combat damage to a player, its controller may draw a card. */
class SynapseSliverScenarioTest : ScenarioTestBase() {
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

        test("the Sliver's controller, not Synapse Sliver's, chooses and draws") {
            val game = board()
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardOnBattlefield(2, "Synapse Sliver")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            game.fight("Metallic Sliver")
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(true)
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
        }
    }
}
