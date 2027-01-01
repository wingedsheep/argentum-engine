package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActionProcessor
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.mtg.sets.definitions.por.PortalSet
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** The AI uses all it can from its opening hand, with a card that exiles another from it last. */
class OpeningHandDecisionAiTest : FunSpec({
    val leyline = card("Test Leyline") {
        manaCost = "{2}{W}"
        typeLine = "Enchantment"
        mayBeginGameOnBattlefield()
    }
    val caverns = card("Test Caverns") {
        typeLine = "Land"
        mayBeginGameOnBattlefield(then = Patterns.Hand.exileFromHand(1, EffectTarget.Controller))
    }

    test("cards with an \"if you do\" come after the ones they could exile") {
        val cards = PortalSet.cards + PortalSet.basicLands + leyline + caverns
        val driver = GameTestDriver().apply {
            registerCards(cards)
            initMirrorMatch(deck = Deck.of("Forest" to 40))
        }
        val first = driver.putCardInHand(driver.player1, "Test Caverns")
        val second = driver.putCardInHand(driver.player1, "Test Leyline")
        driver.replaceState(ActionProcessor(driver.services).beginGame(driver.state).state)

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options shouldBe listOf(first, second)
        val responder = DecisionResponder(GameSimulator(CardRegistry().apply { register(cards) }), AIPlayer.defaultEvaluator())
        responder.respond(driver.state, decision, driver.player1) shouldBe CardsSelectedResponse(decision.id, listOf(second, first))
    }
})
