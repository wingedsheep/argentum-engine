package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.FelotharTheSteadfast
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FelotharTheSteadfastScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + FelotharTheSteadfast)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("sacrificing a zero power Wall draws three cards without a discard") {
        val d = game()
        val me = d.player1
        val leader = d.putCreatureOnBattlefield(me, FelotharTheSteadfast.name)
        d.removeSummoningSickness(leader)
        val wall = d.putCreatureOnBattlefield(me, "Wall of Wood")
        val before = d.getHandSize(me)
        d.giveMana(me, Color.GREEN, 3)
        d.submit(ActivateAbility(
            me, leader, FelotharTheSteadfast.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(wall)),
            paymentStrategy = PaymentStrategy.FromPool
        )).error shouldBe null
        d.getGraveyard(me) shouldBe listOf(wall)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 3
        d.pendingDecision shouldBe null
    }
})
