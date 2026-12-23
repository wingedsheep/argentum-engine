package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.CandlesOfLeng
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Candles of Leng (TSP #250) — "{4}, {T}: Reveal the top card of your library. If it has the same
 * name as a card in your graveyard, put it into your graveyard. Otherwise, draw a card."
 *
 * Horizon Chimera ("Whenever you draw a card, you gain 1 life") tells a draw from a move.
 */
class CandlesOfLengScenarioTest : ScenarioTestBase() {

    private val abilityId = CandlesOfLeng.activatedAbilities.single().id

    private fun base() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Candles of Leng")
        .withCardOnBattlefield(1, "Horizon Chimera")
        .withLandsOnBattlefield(1, "Island", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** Activates the Candles and resolves the stack, returning the events of the resolution. */
    private fun TestGame.lightCandles(): List<GameEvent> {
        val candles = findPermanent("Candles of Leng")!!
        execute(ActivateAbility(player1Id, candles, abilityId)).error shouldBe null
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay().error shouldBe null
        return resolveStack().flatMap { it.events }
    }

    private fun List<GameEvent>.revealed(): List<String> =
        filterIsInstance<CardsRevealedEvent>().flatMap { it.cardNames }

    init {
        test("a card named like one in your graveyard is revealed and put there, not drawn") {
            val game = base()
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInLibrary(1, "Lightning Bolt")
                .withCardInLibrary(1, "Forest")
                .build()

            game.lightCandles().revealed() shouldBe listOf("Lightning Bolt")

            game.findCardsInGraveyard(1, "Lightning Bolt").size shouldBe 2
            game.handSize(1) shouldBe 0
            game.librarySize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 20
        }

        test("a card with another name is revealed and then drawn") {
            val game = base()
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .build()

            game.lightCandles().revealed() shouldBe listOf("Grizzly Bears")

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 1
            game.graveyardSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 21
        }

        test("an opponent's graveyard does not count") {
            val game = base()
                .withCardInGraveyard(2, "Lightning Bolt")
                .withCardInLibrary(1, "Lightning Bolt")
                .withCardInLibrary(1, "Forest")
                .build()

            game.lightCandles()

            game.isInHand(1, "Lightning Bolt") shouldBe true
            game.graveyardSize(1) shouldBe 0
        }

        test("the draw can be replaced by dredge") {
            val game = base()
                .withCardInGraveyard(1, "Grave-Shell Scarab")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .build()

            game.lightCandles().revealed() shouldBe listOf("Forest")
            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grave-Shell Scarab") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.handSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 20
        }

        test("with an empty library nothing is revealed and the attempted draw loses the game") {
            val game = base()
                .withCardInGraveyard(1, "Lightning Bolt")
                .build()

            game.lightCandles().revealed() shouldBe emptyList()

            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player2Id
        }
    }
}
