package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Puncture Bolt (SHM #102): "Puncture Bolt deals 1 damage to target creature. Put a -1/-1 counter
 * on that creature."
 */
class PunctureBoltScenarioTest : ScenarioTestBase() {

    private fun game(target: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Puncture Bolt")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardOnBattlefield(2, target)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a 3/3 becomes a 2/2 with 1 damage marked and survives") {
            val game = game("Hill Giant")
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Puncture Bolt", giant).error shouldBe null
            game.resolveStack()

            withClue("the -1/-1 counter shrinks it to 2/2") {
                game.state.projectedState.getPower(giant) shouldBe 2
                game.state.projectedState.getToughness(giant) shouldBe 2
            }
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("a 2/2 dies: 1 damage on a 1/1") {
            val game = game("Grizzly Bears")
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Puncture Bolt", bears).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
