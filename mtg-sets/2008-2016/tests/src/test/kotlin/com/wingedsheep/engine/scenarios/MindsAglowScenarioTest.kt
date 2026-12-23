package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class MindsAglowScenarioTest : FunSpec({
    test("each player draws the total including contributions after a decline") {
        val d = GameTestDriver().apply { registerCards(TestCards.all) }
        val (caster, first, last) = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val spell = d.putCardInHand(caster, "Minds Aglow")
        d.giveMana(caster, Color.BLUE)
        d.giveColorlessMana(caster, 2)
        d.giveColorlessMana(last, 1)
        d.castSpell(caster, spell).error shouldBe null
        val players = listOf(caster, first, last)
        val hands = players.map(d::getHandSize)
        repeat(3) { d.passPriority(d.state.priorityPlayerId!!).error shouldBe null }

        for ((player, amount) in players.zip(listOf(2, 0, 1))) {
            val offer = d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            offer.playerId shouldBe player
            players.map(d::getHandSize) shouldBe hands
            d.submitDecision(player, YesNoResponse(offer.id, amount > 0)).error shouldBe null
            if (amount > 0) {
                val payment = d.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
                payment.maxValue shouldBe amount
                d.submitDecision(player, NumberChosenResponse(payment.id, amount)).error shouldBe null
            }
        }
        d.pendingDecision shouldBe null
        players.map(d::getHandSize) shouldBe hands.map { it + 3 }
    }
})
