package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.plc.cards.SophicCentaur
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sophic Centaur (PLC #139) — {3}{G} Creature — Centaur Spellshaper 1/1.
 *
 *   {2}{G}{G}, {T}, Discard a card: You gain 2 life for each card in your hand.
 *
 * The hand is counted on resolution: the card discarded as a cost no longer counts, and only the
 * controller's hand matters (not the opponent's).
 */
class SophicCentaurScenarioTest : ScenarioTestBase() {

    init {
        val abilityId = SophicCentaur.activatedAbilities.first().id

        fun setup(handCards: Int) = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Sophic Centaur")
            .withLandsOnBattlefield(1, "Forest", 4)
            .apply { repeat(handCards) { withCardInHand(1, "Grizzly Bears") } }
            .apply { repeat(5) { withCardInHand(2, "Grizzly Bears") } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("gains 2 life per card left in your hand after the discard; opponent's hand doesn't count") {
            val game = setup(handCards = 4)
            val centaur = game.findPermanent("Sophic Centaur")!!
            val fodder = game.findCardsInHand(1, "Grizzly Bears").first()
            val lifeBefore = game.getLifeTotal(1)
            val opponentLifeBefore = game.getLifeTotal(2)

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = centaur,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
                )
            )
            withClue("${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.handSize(1) shouldBe 3
            withClue("3 cards left in hand -> 6 life") { game.getLifeTotal(1) shouldBe lifeBefore + 6 }
            game.getLifeTotal(2) shouldBe opponentLifeBefore
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("discarding your last card gains no life") {
            val game = setup(handCards = 1)
            val centaur = game.findPermanent("Sophic Centaur")!!
            val fodder = game.findCardsInHand(1, "Grizzly Bears").single()
            val lifeBefore = game.getLifeTotal(1)

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = centaur,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
                )
            )
            withClue("${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.handSize(1) shouldBe 0
            game.getLifeTotal(1) shouldBe lifeBefore
        }
    }
}
