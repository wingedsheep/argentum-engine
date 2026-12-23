package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class IllicitAuctionScenarioTest : FunSpec({
    fun auction(players: Int): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMultiplayer(List(players) { Deck.of("Mountain" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val caster = d.activePlayer!!
        val creature = d.putCreatureOnBattlefield(d.state.turnOrder[1], "Grizzly Bears")
        val spell = d.putCardInHand(caster, "Illicit Auction")
        d.giveMana(caster, Color.RED, 5)
        d.castSpell(caster, spell, listOf(creature)).outcome shouldBe Outcome.Done
        repeat(players) { d.passPriority(d.state.priorityPlayerId!!) }
        return d to creature
    }

    test("the caster gains control for free when nobody raises") {
        val (d, creature) = auction(2)
        val (a, b) = d.state.turnOrder
        d.submitYesNo(b, false)
        d.state.projectedState.getController(creature) shouldBe a
        d.getLifeTotal(a) shouldBe 20
    }

    test("a passed bidder may rejoin after another player raises and the winning noncaster gets the creature") {
        val (d, creature) = auction(3)
        val (a, b, c) = d.state.turnOrder
        d.submitYesNo(b, false)
        (d.pendingDecision as YesNoDecision).playerId shouldBe c
        d.submitYesNo(c, true)
        val bid = d.pendingDecision as ChooseNumberDecision
        bid.minValue shouldBe 1
        d.submitDecision(c, NumberChosenResponse(bid.id, 5))
        d.submitYesNo(a, false)
        (d.pendingDecision as YesNoDecision).playerId shouldBe b
        d.submitYesNo(b, false)
        d.state.projectedState.getController(creature) shouldBe c
        d.getLifeTotal(c) shouldBe 15
        d.getLifeTotal(a) shouldBe 20
    }

    test("a bidder who concedes mid-auction is skipped") {
        val (d, creature) = auction(3)
        val (a, b, c) = d.state.turnOrder
        d.submitYesNo(b, false)
        d.submitYesNo(c, true)
        d.concede(b)
        val bid = d.pendingDecision as ChooseNumberDecision
        d.submitDecision(c, NumberChosenResponse(bid.id, 2))
        (d.pendingDecision as YesNoDecision).playerId shouldBe a
        d.submitYesNo(a, false)
        d.pendingDecision shouldBe null
        d.getLifeTotal(c) shouldBe 18
    }

    test("any number is a legal bid, and a doubled billion-life loss doesn't overflow") {
        val (d, _) = auction(2)
        val (a, b) = d.state.turnOrder
        // Doubles life an opponent loses during its controller's turn.
        d.putCreatureOnBattlefield(a, "Bloodletter of Aclazotz")
        d.submitYesNo(b, true)
        val bid = d.pendingDecision as ChooseNumberDecision
        bid.maxValue shouldBe GameLimits.MAX_QUANTITY
        bid.practicalRange shouldBe 1..19
        d.submitDecision(b, NumberChosenResponse(bid.id, GameLimits.MAX_QUANTITY))
        d.pendingDecision shouldBe null
        d.getLifeTotal(b) shouldBe 20 - GameLimits.MAX_QUANTITY
        d.state.winnerId shouldBe a
    }
})
