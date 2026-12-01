package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Porcelain Legionnaire (NPH #19) — {2}{W/P} Artifact Creature — Phyrexian Soldier, 3/1.
 *
 *   ({W/P} can be paid with either {W} or 2 life.)
 *   First strike
 */
class PorcelainLegionnaireScenarioTest : ScenarioTestBase() {
    init {
        context("Porcelain Legionnaire") {
            test("first strike kills a 2/2 blocker before it can strike back") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Porcelain Legionnaire")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Porcelain Legionnaire" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Porcelain Legionnaire"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("the Bears die in the first-strike step") { game.isInGraveyard(2, "Grizzly Bears") shouldBe true }
                withClue("the 3/1 Legionnaire takes no damage") { game.isOnBattlefield("Porcelain Legionnaire") shouldBe true }
            }
        }
    }
}
