package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.SpellboundDragon
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Spellbound Dragon (ARB #90) — "Whenever this creature attacks, draw a card, then discard a card.
 * This creature gets +X/+0 until end of turn, where X is the discarded card's mana value."
 *
 * Pins that X is read off the card actually discarded (already in the graveyard when the pump
 * applies): Force of Nature (mana value 5) makes it a 10/5, a land leaves it 5/5.
 */
class SpellboundDragonScenarioTest : FunSpec({

    fun attackAndDiscard(discardForce: Boolean): Pair<Int?, Int?> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + SpellboundDragon)
        d.initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        val me = d.player1
        val opp = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val dragon = d.putCreatureOnBattlefield(me, "Spellbound Dragon")
        d.removeSummoningSickness(dragon)
        val force = d.putCardInHand(me, "Force of Nature")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, mapOf(dragon to opp)).error shouldBe null

        var guard = 0
        while (d.pendingDecision == null && d.stackSize > 0 && guard++ < 20) d.passPriority(d.state.priorityPlayerId!!)

        val decision = d.pendingDecision
        withClue("you choose the discard after drawing: $decision") {
            (decision is SelectCardsDecision) shouldBe true
            decision!!.playerId shouldBe me
        }
        decision as SelectCardsDecision
        val pick = if (discardForce) force else decision.options.first { it != force }
        d.submitCardSelection(me, listOf(pick)).error shouldBe null

        guard = 0
        while (d.stackSize > 0 && guard++ < 20) d.passPriority(d.state.priorityPlayerId!!)

        withClue("the chosen card was discarded") { (pick in d.getGraveyard(me)) shouldBe true }
        return d.state.projectedState.getPower(dragon) to d.state.projectedState.getToughness(dragon)
    }

    test("discarding a mana value 5 card gives +5/+0") {
        attackAndDiscard(discardForce = true) shouldBe (10 to 5)
    }

    test("discarding a land gives +0/+0") {
        attackAndDiscard(discardForce = false) shouldBe (5 to 5)
    }
})
