package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Essence Sliver — Whenever a Sliver deals damage, its controller gains that much life. */
class EssenceSliverScenarioTest : ScenarioTestBase() {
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

        test("an opponent's Sliver gains life for its own controller") {
            val game = board().withCardOnBattlefield(1, "Metallic Sliver").withCardOnBattlefield(2, "Essence Sliver").build()
            game.fight("Metallic Sliver")
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 19
        }

        test("a Sliver that dies dealing the damage still gains its controller life") {
            val game = board()
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardOnBattlefield(2, "Essence Sliver")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.fight("Metallic Sliver", "Hill Giant")
            game.isOnBattlefield("Metallic Sliver") shouldBe false
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 20
        }

        test("the Slivers it watches gain no ability") {
            val game = board()
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardOnBattlefield(1, "Essence Sliver")
                .withCardOnBattlefield(1, "Muraganda Petroglyphs")
                .build()
            game.state.projectedState.getPower(game.findPermanent("Metallic Sliver")!!) shouldBe 3
        }
    }
}
