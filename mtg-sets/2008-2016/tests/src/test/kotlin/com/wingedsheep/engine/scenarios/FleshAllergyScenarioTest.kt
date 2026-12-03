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
 * Flesh Allergy (SOM #62, {2}{B}{B}, Sorcery).
 *
 *   As an additional cost to cast this spell, sacrifice a creature.
 *   Destroy target creature. Its controller loses life equal to the number of creatures that died
 *   this turn.
 *
 * The count includes every player's creatures: the sacrificed one, the destroyed target, and any
 * that died earlier in the turn.
 */
class FleshAllergyScenarioTest : ScenarioTestBase() {
    init {
        test("the target's controller loses life for every creature that died this turn, both sides counted") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Flesh Allergy")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Glory Seeker")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            // One creature dies earlier in the turn.
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Glory Seeker")!!).error shouldBe null
            game.resolveStack()

            val spell = game.findCardsInHand(1, "Flesh Allergy").single()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val cast = game.execute(
                CastSpell(
                    game.player1Id, spell, listOf(ChosenTarget.Permanent(giant)),
                    additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears))
                )
            )
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            withClue("Glory Seeker + sacrificed Grizzly Bears + Hill Giant = 3 creatures died") {
                game.getLifeTotal(2) shouldBe 17
            }
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
