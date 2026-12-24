package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BorderlandExplorerScenarioTest : FunSpec({
    test("only players who discarded may search, and the discards happen together") {
        val game = GameTestDriver().apply { registerCards(TestCards.all) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Forest" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        game.giveMana(you, Color.GREEN, 2)
        game.castSpell(you, game.putCardInHand(you, "Borderland Explorer")).error shouldBe null
        val hands = listOf(you, left, right).associateWith(game::getHandSize)
        val searched = mutableSetOf<EntityId>()
        var guard = 0
        while ((game.stackSize > 0 || game.isPaused) && guard++ < 60) {
            val decision = game.pendingDecision
            when {
                decision is SelectCardsDecision && decision.prompt.startsWith("Discard") -> {
                    // Nobody's card is in a graveyard while others still choose.
                    hands.keys.all { game.getGraveyard(it).isEmpty() } shouldBe true
                    game.submitCardSelection(decision.playerId, if (decision.playerId == left) emptyList() else decision.options.take(1))
                }
                decision is SelectCardsDecision -> {
                    searched += decision.playerId
                    game.submitCardSelection(decision.playerId, decision.options.take(1))
                }
                decision is YesNoDecision -> game.submitYesNo(decision.playerId, true)
                decision != null -> game.autoResolveDecision()
                else -> game.passPriority(game.state.priorityPlayerId!!)
            }
        }
        game.getGraveyard(you).size shouldBe 1
        game.getGraveyard(left).size shouldBe 0
        game.getGraveyard(right).size shouldBe 1
        (left in searched) shouldBe false
        hands.keys.map(game::getHandSize) shouldBe hands.values.toList()
    }
})
