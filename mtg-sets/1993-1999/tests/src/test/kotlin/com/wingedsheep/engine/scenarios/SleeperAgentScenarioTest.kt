package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sleeper Agent — {B} 3/3.
 * When this creature enters, target opponent gains control of it.
 * At the beginning of your upkeep, this creature deals 2 damage to you.
 *
 * "You" is its current controller: once donated, it hurts the opponent on their upkeeps, not the caster.
 */
class SleeperAgentScenarioTest : ScenarioTestBase() {
    init {
        context("Sleeper Agent") {
            test("enters, goes to the opponent, and damages its new controller on their upkeep only") {
                val builder = scenario()
                    .withPlayers("P1", "P2")
                    .withCardInHand(1, "Sleeper Agent")
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(10) {
                    builder.withCardInLibrary(1, "Swamp")
                    builder.withCardInLibrary(2, "Forest")
                }
                val game = builder.build()

                game.castSpell(1, "Sleeper Agent").error shouldBe null
                game.resolveStack()
                if (game.hasPendingDecision()) {
                    game.selectTargets(listOf(game.player2Id))
                }
                game.resolveStack()

                val agent = game.findPermanent("Sleeper Agent")!!
                withClue("the opponent now controls Sleeper Agent") {
                    game.state.projectedState.getController(agent) shouldBe game.player2Id
                }

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.activePlayerId shouldBe game.player2Id
                game.resolveStack()
                withClue("its controller takes 2 on their upkeep") {
                    game.getLifeTotal(2) shouldBe 18
                    game.getLifeTotal(1) shouldBe 20
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.activePlayerId shouldBe game.player1Id
                game.resolveStack()
                withClue("the caster's upkeep doesn't trigger it") {
                    game.getLifeTotal(1) shouldBe 20
                    game.getLifeTotal(2) shouldBe 18
                }
                game.state.projectedState.getController(agent) shouldBe game.player2Id
            }
        }
    }
}
