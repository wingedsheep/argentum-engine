package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spitemare (EVE #147) — {2}{R/W}{R/W} 3/3 Elemental.
 *
 *   Whenever this creature is dealt damage, it deals that much damage to any target.
 *
 * The amount is the damage dealt, and the ruling says lethal damage still triggers the ability:
 * the departed Spitemare deals the full amount as it last existed.
 */
class SpitemareScenarioTest : ScenarioTestBase() {

    private fun board(spell: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Spitemare")
        .withCardInHand(1, spell)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Spitemare") {
            test("non-lethal damage is reflected for the amount dealt") {
                val game = board("Shock")
                game.castSpell(1, "Shock", game.findPermanent("Spitemare")!!).error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Spitemare") shouldBe true
                withClue("Shock dealt 2, so Spitemare deals 2") {
                    game.getLifeTotal(2) shouldBe 18
                }
            }

            test("lethal damage still triggers and the departed Spitemare deals the full amount") {
                val game = board("Lightning Bolt")
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Spitemare")!!).error shouldBe null
                game.resolveStack()

                withClue("Spitemare died to the 3 damage") {
                    game.isInGraveyard(1, "Spitemare") shouldBe true
                }
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                withClue("the trigger still resolves, dealing 3 from the departed source") {
                    game.getLifeTotal(2) shouldBe 17
                }
            }
        }
    }
}
