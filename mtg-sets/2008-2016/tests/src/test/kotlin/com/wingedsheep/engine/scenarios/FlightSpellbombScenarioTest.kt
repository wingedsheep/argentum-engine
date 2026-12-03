package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.FlightSpellbomb
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Flight Spellbomb (SOM #155, {1}, Artifact).
 *
 *   {T}, Sacrifice this artifact: Target creature gains flying until end of turn.
 *   When this artifact is put into a graveyard from the battlefield, you may pay {U}. If you do,
 *   draw a card.
 */
class FlightSpellbombScenarioTest : ScenarioTestBase() {
    private val abilityId = FlightSpellbomb.activatedAbilities.single().id

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Flight Spellbomb")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Island", 1)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activate() {
        val bears = findPermanent("Grizzly Bears")!!
        execute(
            ActivateAbility(
                player1Id, findPermanent("Flight Spellbomb")!!, abilityId,
                targets = listOf(ChosenTarget.Permanent(bears))
            )
        ).error shouldBe null
        isInGraveyard(1, "Flight Spellbomb") shouldBe true
        resolveStack()
    }

    init {
        test("grants flying, and paying {U} on the way to the graveyard draws a card") {
            val game = board()
            val handBefore = game.handSize(1)
            game.activate()

            withClue("the graveyard trigger offers the may-pay {U}") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.handSize(1) shouldBe handBefore + 1
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FLYING) shouldBe true
        }

        test("declining the payment draws nothing") {
            val game = board()
            val handBefore = game.handSize(1)
            game.activate()

            game.answerYesNo(false)
            game.resolveStack()

            game.handSize(1) shouldBe handBefore
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FLYING) shouldBe true
        }
    }
}
