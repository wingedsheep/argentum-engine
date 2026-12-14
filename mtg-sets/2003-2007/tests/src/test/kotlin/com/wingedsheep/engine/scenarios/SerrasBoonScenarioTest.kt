package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Serra's Boon (PLC #17) — "Enchanted creature gets +1/+2 as long as it's white. Otherwise, it gets -2/-1."
 *
 * The colour is read continuously: a colour-changing effect swaps one branch for the other, and the
 * two are never applied together.
 */
class SerrasBoonScenarioTest : ScenarioTestBase() {

    private fun enchanted(host: String): TestGame = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, host)
        .withCardAttachedTo(1, "Serra's Boon", host)
        .withCardInHand(1, "Purelace")
        .withCardInHand(1, "Deathlace")
        .withLandsOnBattlefield(1, "Plains", 1)
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.stats(name: String): Pair<Int?, Int?> {
        val id = findPermanent(name)!!
        return state.projectedState.getPower(id) to state.projectedState.getToughness(id)
    }

    private fun TestGame.lace(spell: String, host: String) {
        castSpell(1, spell, findPermanent(host)!!).error shouldBe null
        resolveStack()
    }

    init {
        test("a white creature gets +1/+2 until it stops being white") {
            // Savannah Lions (test stub): 1/1 white.
            val game = enchanted("Savannah Lions")
            game.stats("Savannah Lions") shouldBe (2 to 3)

            withClue("a black Savannah Lions would be -1/0 and dies") {
                game.lace("Deathlace", "Savannah Lions")
                game.isOnBattlefield("Savannah Lions") shouldBe false
            }
        }

        test("a nonwhite creature gets -2/-1, and the bonus follows its colour both ways") {
            // Hill Giant: 3/3 red.
            val game = enchanted("Hill Giant")
            game.stats("Hill Giant") shouldBe (1 to 2)

            withClue("now white") {
                game.lace("Purelace", "Hill Giant")
                game.stats("Hill Giant") shouldBe (4 to 5)
            }
            withClue("no longer white") {
                game.lace("Deathlace", "Hill Giant")
                game.stats("Hill Giant") shouldBe (1 to 2)
            }
        }
    }
}
