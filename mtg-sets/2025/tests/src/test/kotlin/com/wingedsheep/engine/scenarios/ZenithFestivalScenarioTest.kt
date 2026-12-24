package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ZenithFestival
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ZenithFestivalScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ZenithFestival)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("harmonize reduces the payment without changing the number of cards exiled") {
        val d = game()
        val me = d.player1
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val spell = d.putCardInGraveyard(me, ZenithFestival.name)
        d.giveMana(me, Color.RED, 2)
        d.submit(CastSpell(
            me, spell, xValue = 2, useAlternativeCost = true,
            paymentStrategy = PaymentStrategy.FromPool,
            alternativePayment = AlternativePaymentChoice(harmonizeCreature = bear)
        )).error shouldBe null
        d.isTapped(bear) shouldBe true
        d.bothPass()
        d.getExileCardNames(me).count { it == "Forest" } shouldBe 2
        (spell in d.getExile(me)) shouldBe true
    }
})
