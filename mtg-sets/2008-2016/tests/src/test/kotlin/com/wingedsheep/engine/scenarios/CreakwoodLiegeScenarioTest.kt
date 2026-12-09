package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Creakwood Liege (EVE #117) — {1}{B/G}{B/G}{B/G} Creature — Horror 2/2.
 *
 *   Other black creatures you control get +1/+1.
 *   Other green creatures you control get +1/+1.
 *   At the beginning of your upkeep, you may create a 1/1 black and green Worm creature token.
 */
class CreakwoodLiegeScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("P1", "P2")
        .withCardOnBattlefield(1, "Creakwood Liege")
        .withCardOnBattlefield(1, "Grizzly Bears") // green 2/2
        .withCardOnBattlefield(1, "Savannah Lions") // white 1/1 in TestCards
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("pumps your other black and green creatures only") {
            val game = board()
            val projected = game.state.projectedState
            val bears = game.findPermanents("Grizzly Bears")
            val myBears = bears.single { it in game.state.getBattlefield(game.player1Id) }
            val theirBears = bears.single { it in game.state.getBattlefield(game.player2Id) }

            projected.getPower(myBears) shouldBe 3
            projected.getPower(theirBears) shouldBe 2
            projected.getPower(game.findPermanent("Savannah Lions")!!) shouldBe 1
            projected.getPower(game.findPermanent("Creakwood Liege")!!) shouldBe 2
        }

        test("at your upkeep you may create a Worm, which both lord clauses pump") {
            val game = board()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            val worm = game.findPermanent("Worm Token")!!
            withClue("a 1/1 black and green Worm gets +1/+1 twice") {
                game.state.projectedState.getPower(worm) shouldBe 3
                game.state.projectedState.getToughness(worm) shouldBe 3
            }
        }

        test("declining creates no token") {
            val game = board()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.findPermanent("Worm Token") shouldBe null
        }
    }
}
