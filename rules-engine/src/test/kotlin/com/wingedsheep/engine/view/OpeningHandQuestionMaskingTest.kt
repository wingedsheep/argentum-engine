package com.wingedsheep.engine.view

import com.wingedsheep.engine.core.ActionProcessor
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The opening-hand question (CR 103.6) is about cards in a hidden hand. Every player is asked it
 * once, so neither the question nor how often it is asked tells the opponent whether the hand holds
 * a card to use. While it is open and after it is declined, the opponent learns no name, art or id
 * either. The deciding player sees the cards and what each of them does.
 */
class OpeningHandQuestionMaskingTest : FunSpec({
    val leyline = card("Test Leyline") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        oracleText = "If Test Leyline is in your opening hand, you may begin the game with it on the battlefield."
        mayBeginGameOnBattlefield()
    }

    /** A game about to ask player 1 about an opening hand with [leylines] Test Leylines in it. */
    fun openingHandWith(leylines: Int): GameTestDriver {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + leyline)
            initGame(Deck.of("Island" to 40), Deck.of("Island" to 40), skipMulligans = true)
        }
        repeat(leylines) {
            val outgoing = d.state.getHand(d.player1).first()
            d.putCardInHand(d.player1, "Test Leyline")
            d.replaceState(d.state.removeFromZone(ZoneKey(d.player1, Zone.HAND), outgoing)
                .addToZone(ZoneKey(d.player1, Zone.LIBRARY), outgoing))
        }
        d.replaceState(ActionProcessor(d.services).beginGame(d.state).state)
        return d
    }

    fun GameTestDriver.leylinesInHand() =
        state.getHand(player1).filter { state.getEntity(it)?.get<CardComponent>()?.name == "Test Leyline" }

    fun logFor(events: List<com.wingedsheep.engine.core.GameEvent>, viewer: EntityId) =
        ClientEventTransformer.transform(events, viewer).filterIsInstance<ClientEvent.DecisionMade>().map { it.description }

    test("the opponent sees the same questions and the same answers with zero, one or two cards to use") {
        /** All the opponent is shown from the first question to the first upkeep, when nothing is used. */
        fun seenByOpponent(leylines: Int): List<Any?> {
            val d = openingHandWith(leylines)
            d.leylinesInHand().size shouldBe leylines
            val enricher = DecisionEnricher(d.cardRegistry)
            val seen = mutableListOf<Any?>()
            while (true) {
                val decision = d.pendingDecision ?: break
                val asked = if (decision.playerId == d.player1) "player 1" else "player 2"
                val status = enricher.opponentDecisionStatus(decision, d.state, d.player2)
                seen.add(listOf(asked, status.decisionType, status.displayText, status.sourceName, status.sourceId, status.sourceImageUri))
                val result = d.submitCardSelection(decision.playerId, emptyList())
                result.error shouldBe null
                seen.add(logFor(result.events, d.player2))
            }
            d.state.step shouldBe Step.UPKEEP
            return seen
        }

        val withNone = seenByOpponent(0)
        withNone.filterIsInstance<List<*>>().count { it.firstOrNull() == "player 1" } shouldBe 1
        seenByOpponent(1) shouldBe withNone
        seenByOpponent(2) shouldBe withNone
    }

    test("the decider is offered each card with its own text; nobody else is shown that text") {
        val d = openingHandWith(2)
        val enricher = DecisionEnricher(d.cardRegistry)
        fun shownTo(viewer: EntityId) = enricher.enrich(d.pendingDecision!!, d.state, viewer).shouldBeInstanceOf<SelectCardsDecision>()

        shownTo(d.player1).options shouldBe d.leylinesInHand()
        shownTo(d.player1).optionHints shouldBe d.leylinesInHand().associateWith { leyline.oracleText }
        shownTo(d.player2).optionHints shouldBe emptyMap()
        shownTo(d.player2).context.sourceId shouldBe null
    }

    test("declining logs no card name for the opponent") {
        val d = openingHandWith(1)
        val result = d.submitCardSelection(d.player1, emptyList())
        result.error shouldBe null
        logFor(result.events, d.player2).forEach { it shouldNotContain "Test Leyline" }
    }
})
