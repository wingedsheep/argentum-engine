package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Artillerize (NPH #79) — {3}{R} Instant.
 *
 *   As an additional cost to cast this spell, sacrifice an artifact or creature.
 *   Artillerize deals 5 damage to any target.
 */
class ArtillerizeScenarioTest : ScenarioTestBase() {
    init {
        context("Artillerize") {
            test("sacrificing an artifact pays the cost; 5 damage kills the targeted creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Artillerize")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withCardOnBattlefield(1, "Ornithopter")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val spell = game.findCardsInHand(1, "Artillerize").single()
                val thopter = game.findPermanent("Ornithopter")!!
                val giant = game.findPermanent("Hill Giant")!!
                val cast = game.execute(
                    CastSpell(
                        game.player1Id, spell, listOf(ChosenTarget.Permanent(giant)),
                        additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(thopter))
                    )
                )
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                withClue("the sacrificed artifact is gone as a cost") { game.isInGraveyard(1, "Ornithopter") shouldBe true }
                game.resolveStack()

                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }

            test("sacrificing a creature and targeting a player deals 5 to that player") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Artillerize")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpellWithSacrifice(1, "Artillerize", "Grizzly Bears", 2)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.getLifeTotal(2) shouldBe 15
            }
        }
    }
}
