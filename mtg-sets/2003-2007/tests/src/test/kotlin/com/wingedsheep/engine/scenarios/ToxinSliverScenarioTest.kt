package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Toxin Sliver — Whenever a Sliver deals combat damage to a creature, destroy that creature. It can't be regenerated. */
class ToxinSliverScenarioTest : ScenarioTestBase() {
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

        test("destroys the creature that was dealt the damage, not the Sliver") {
            val game = board()
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardOnBattlefield(1, "Toxin Sliver")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build()
            game.fight("Toxin Sliver", "Craw Wurm")
            game.isOnBattlefield("Craw Wurm") shouldBe false
            game.isOnBattlefield("Muscle Sliver") shouldBe true
        }
    }
}
