package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Kiln Walker (NPH #142) — {3} Artifact Creature — Phyrexian Construct, 0/3.
 *
 *   Whenever this creature attacks, it gets +3/+0 until end of turn.
 */
class KilnWalkerScenarioTest : ScenarioTestBase() {
    init {
        context("Kiln Walker") {
            test("attacking makes it a 3/3 and it deals 3 damage") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Kiln Walker", summoningSickness = false)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val walker = game.findPermanent("Kiln Walker")!!

                game.declareAttackers(mapOf("Kiln Walker" to 2)).error shouldBe null
                game.resolveStack()
                withClue("the attack trigger pumps it to 3/3") {
                    game.state.projectedState.getPower(walker) shouldBe 3
                    game.state.projectedState.getToughness(walker) shouldBe 3
                }

                game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
                if (game.state.pendingDecision != null) game.submitDefaultCombatDamage()
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
