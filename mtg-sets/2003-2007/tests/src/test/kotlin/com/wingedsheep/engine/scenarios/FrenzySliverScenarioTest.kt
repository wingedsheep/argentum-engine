package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Frenzy Sliver.
 *
 * Oracle: "All Sliver creatures have frenzy 1. (Whenever a Sliver attacks and isn't blocked, it
 * gets +1/+0 until end of turn.)"
 *
 * Covers what reading the script can't confirm: an "attacks and isn't blocked" trigger granted by a
 * lord fires on the Sliver that carries it, each Frenzy Sliver grants its own instance (frenzy
 * stacks), and the bonus reaches only unblocked Slivers — not blocked ones, not non-Slivers.
 */
class FrenzySliverScenarioTest : ScenarioTestBase() {

    init {
        context("Frenzy Sliver — all Sliver creatures have frenzy 1") {

            test("two Frenzy Slivers give an unblocked Sliver +2/+0 until end of turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Frenzy Sliver")
                    .withCardOnBattlefield(1, "Frenzy Sliver")
                    .withCardOnBattlefield(1, "Clot Sliver", summoningSickness = false)
                    .withActivePlayer(1)
                    .build()

                val clot = game.findPermanent("Clot Sliver")!!
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Clot Sliver" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(emptyMap()).error shouldBe null
                game.resolveStack()

                withClue("one frenzy instance per Frenzy Sliver: 1/1 + 2/+0 = 3/1") {
                    game.state.projectedState.getPower(clot) shouldBe 3
                    game.state.projectedState.getToughness(clot) shouldBe 1
                }

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                withClue("the bonus lasts until end of turn, past combat") {
                    game.state.projectedState.getPower(clot) shouldBe 3
                }
            }

            test("a blocked Sliver and an unblocked non-Sliver get nothing") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Frenzy Sliver", summoningSickness = false)
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                    .withActivePlayer(1)
                    .build()

                val frenzy = game.findPermanent("Frenzy Sliver")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Frenzy Sliver" to 2, "Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Frenzy Sliver"))).error shouldBe null
                game.resolveStack()

                withClue("the blocked Frenzy Sliver stays 1/1") {
                    game.state.projectedState.getPower(frenzy) shouldBe 1
                }
                withClue("Grizzly Bears is not a Sliver, so it has no frenzy") {
                    game.state.projectedState.getPower(bears) shouldBe 2
                }
            }
        }
    }
}
