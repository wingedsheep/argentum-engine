package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Sosuke, Son of Seshiro — a creature dealt combat damage by a Warrior you control is destroyed at end of combat. */
class SosukeSonOfSeshiroScenarioTest : ScenarioTestBase() {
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

        test("the damaged creature dies at end of combat and the Warrior lives") {
            val game = board().withCardOnBattlefield(1, "Sosuke, Son of Seshiro").withCardOnBattlefield(2, "Wall of Stone").build()
            game.fight("Sosuke, Son of Seshiro", "Wall of Stone")
            game.isOnBattlefield("Wall of Stone") shouldBe true
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isOnBattlefield("Wall of Stone") shouldBe false
            game.isOnBattlefield("Sosuke, Son of Seshiro") shouldBe true
        }
    }
}
