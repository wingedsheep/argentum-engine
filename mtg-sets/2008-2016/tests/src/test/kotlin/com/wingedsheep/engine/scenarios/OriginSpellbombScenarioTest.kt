package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.OriginSpellbomb
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Origin Spellbomb (SOM #189, {1}, Artifact).
 *
 *   {1}, {T}, Sacrifice this artifact: Create a 1/1 colorless Myr artifact creature token.
 *   When this artifact is put into a graveyard from the battlefield, you may pay {W}. If you do,
 *   draw a card.
 */
class OriginSpellbombScenarioTest : ScenarioTestBase() {
    private val abilityId = OriginSpellbomb.activatedAbilities.single().id

    init {
        test("creates a 1/1 Myr artifact token, and paying {W} draws a card") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Origin Spellbomb")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val handBefore = game.handSize(1)
            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Origin Spellbomb")!!, abilityId)
            ).error shouldBe null
            game.resolveStack()

            withClue("the graveyard trigger offers the may-pay {W}") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.handSize(1) shouldBe handBefore + 1
            val myr = game.findPermanents("Myr Token").single()
            val projected = game.state.projectedState
            projected.getPower(myr) shouldBe 1
            projected.getToughness(myr) shouldBe 1
            projected.hasType(myr, "ARTIFACT") shouldBe true
        }
    }
}
