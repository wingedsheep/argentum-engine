package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Demonic Collusion (TSP #103) — {3}{B}{B} Sorcery.
 * "Buyback—Discard two cards. Search your library for a card, put that card into your hand, then shuffle."
 */
class DemonicCollusionScenarioTest : ScenarioTestBase() {

    private val buybackLabel = "Cast Demonic Collusion (Buyback — Discard two cards)"

    /** Player 1 holds Demonic Collusion plus [otherCards] Forests. */
    private fun board(otherCards: Int) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Demonic Collusion")
        .withCardsInHand(1, "Forest", otherCards)
        .withLandsOnBattlefield(1, "Swamp", 5)
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castCollusion(discarded: List<EntityId>? = null): ExecutionResult = execute(
        CastSpell(
            playerId = player1Id,
            cardId = findCardsInHand(1, "Demonic Collusion").first(),
            declaredCostSlot = discarded?.let { ChoiceSlot.BOUGHT_BACK },
            additionalCostPayment = discarded?.let { AdditionalCostPayment(discardedCards = it) },
        )
    )

    private fun TestGame.canBuyBack(): Boolean =
        getLegalActions(1).any { it.description == buybackLabel && it.isAffordable }

    init {
        test("with buyback it discards two cards on cast, tutors, and returns to hand") {
            val game = board(otherCards = 3)
            game.canBuyBack() shouldBe true

            game.castCollusion(game.findCardsInHand(1, "Forest").take(2)).error shouldBe null
            withClue("the cards are discarded as the spell is cast") {
                game.findCardsInGraveyard(1, "Forest").size shouldBe 2
                game.findCardsInHand(1, "Forest").size shouldBe 1
            }

            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Grizzly Bears")).error shouldBe null

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Demonic Collusion") shouldBe true
            game.isInGraveyard(1, "Demonic Collusion") shouldBe false
        }

        test("without buyback nothing is discarded, the find is mandatory and unrevealed, and the card goes to the graveyard") {
            val game = board(otherCards = 2)

            game.castCollusion().error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("a search for 'a card' can't fail to find") {
                decision.minSelections shouldBe 1
                decision.maxSelections shouldBe 1
                game.skipSelection().error.shouldNotBeNull()
            }
            val found = game.selectCards(game.findCardsInLibrary(1, "Grizzly Bears"))
            found.error shouldBe null
            withClue("the found card is not revealed") {
                found.events.none { it is CardsRevealedEvent } shouldBe true
            }

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.findCardsInHand(1, "Forest").size shouldBe 2
            game.librarySize(1) shouldBe 2
            game.isInGraveyard(1, "Demonic Collusion") shouldBe true
        }

        test("Demonic Collusion can't be discarded to pay for its own buyback") {
            val game = board(otherCards = 1)
            val self = game.findCardsInHand(1, "Demonic Collusion").first()
            val forest = game.findCardsInHand(1, "Forest").first()

            withClue("one other card in hand is not enough to offer buyback") {
                game.canBuyBack() shouldBe false
            }
            game.castCollusion(listOf(self, forest)).error.shouldNotBeNull()
            game.castCollusion(listOf(forest)).error.shouldNotBeNull()
            game.handSize(1) shouldBe 2

            withClue("it is still castable without buyback") {
                game.castCollusion().error shouldBe null
            }
        }
    }
}
