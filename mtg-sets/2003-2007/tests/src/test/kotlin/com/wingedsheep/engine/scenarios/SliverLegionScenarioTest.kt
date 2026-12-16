package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Sliver Legion (FUT #158) — Legendary Creature — Sliver, 7/7.
 *   All Sliver creatures get +1/+1 for each other Sliver on the battlefield.
 *
 * Pins that "other" is relative to each affected Sliver (not to Sliver Legion), that both
 * players' Slivers are counted and pumped, and that a non-Sliver gets nothing.
 */
class SliverLegionScenarioTest : ScenarioTestBase() {

    init {
        test("with two other Slivers, each Sliver gets +2/+2 and a non-Sliver gets nothing") {
            val game = scenario().withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Sliver Legion")
                .withCardOnBattlefield(1, "Homing Sliver")
                .withCardOnBattlefield(2, "Mesmeric Sliver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            fun size(name: String) = game.findPermanent(name)!!.let {
                projected.getPower(it) to projected.getToughness(it)
            }

            size("Sliver Legion") shouldBe (9 to 9)
            size("Homing Sliver") shouldBe (4 to 4)
            size("Mesmeric Sliver") shouldBe (4 to 4)
            size("Grizzly Bears") shouldBe (2 to 2)
        }

        test("alone, Sliver Legion counts no other Slivers and stays 7/7") {
            val game = scenario().withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Sliver Legion")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val legion = game.findPermanent("Sliver Legion")!!
            game.state.projectedState.getPower(legion) shouldBe 7
            game.state.projectedState.getToughness(legion) shouldBe 7
        }
    }
}
