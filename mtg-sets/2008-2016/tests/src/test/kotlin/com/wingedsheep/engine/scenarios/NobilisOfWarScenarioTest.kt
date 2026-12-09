package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Nobilis of War (EVE #144) — {R/W}x5 Creature — Spirit Avatar 3/4.
 *
 *   Flying
 *   Attacking creatures you control get +2/+0.
 */
class NobilisOfWarScenarioTest : ScenarioTestBase() {

    init {
        test("only your attacking creatures get +2/+0") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Nobilis of War")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val nobilis = game.findPermanent("Nobilis of War")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!

            withClue("nothing is attacking yet") {
                game.state.projectedState.getPower(bears) shouldBe 2
            }

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

            val projected = game.state.projectedState
            withClue("the attacking Bears get +2/+0") {
                projected.getPower(bears) shouldBe 4
                projected.getToughness(bears) shouldBe 2
            }
            withClue("the non-attacking Nobilis and the opponent's Giant are unchanged") {
                projected.getPower(nobilis) shouldBe 3
                projected.getPower(giant) shouldBe 3
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
