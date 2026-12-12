package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.ShahOfNaarIsle
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Shah of Naar Isle (FUT #119) — "Trample. Echo {0}. When this creature's echo cost is paid, each
 * opponent may draw up to three cards."
 *
 * Its rulings are the test: {0} is still a cost you may pay or not; paying triggers the last ability,
 * declining sacrifices it; and each opponent in turn order picks a number from zero to three.
 */
class ShahOfNaarIsleScenarioTest : FunSpec({

    val deck = Deck.of("Mountain" to 40)

    fun GameTestDriver.toEchoPrompt(me: EntityId) {
        passPriorityUntil(Step.UPKEEP, me)
        while (pendingDecision == null && stackSize > 0) passPriority(state.priorityPlayerId!!)
        pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
    }

    test("paying {0} keeps it, and each opponent in turn order draws zero to three") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ShahOfNaarIsle))
        val (me, left, right) = d.initMultiplayer(List(3) { deck })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val shah = d.putPermanentOnBattlefield(me, "Shah of Naar Isle")
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, right)
        d.toEchoPrompt(me)
        val hands = listOf(me, left, right).map { d.getHandSize(it) }

        d.submitYesNo(me, true)
        (shah in d.state.getBattlefield()) shouldBe true
        d.stackSize shouldBe 1
        repeat(3) { if (d.pendingDecision == null) d.passPriority(d.state.priorityPlayerId!!) }

        for ((opponent, cards) in listOf(left to 3, right to 0)) {
            val ask = d.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
            ask.playerId shouldBe opponent
            (ask.minValue to ask.maxValue) shouldBe (0 to 3)
            d.submitDecision(opponent, NumberChosenResponse(ask.id, cards))
        }
        listOf(me, left, right).map { d.getHandSize(it) } shouldBe listOf(hands[0], hands[1] + 3, hands[2])
    }

    test("declining to pay {0} sacrifices it, and no one draws") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ShahOfNaarIsle))
        d.initMirrorMatch(deck = deck)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val shah = d.putPermanentOnBattlefield(me, "Shah of Naar Isle")
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.toEchoPrompt(me)

        d.submitYesNo(me, false)
        (shah in d.state.getBattlefield()) shouldBe false
        d.stackSize shouldBe 0
        d.pendingDecision shouldBe null
    }
})
