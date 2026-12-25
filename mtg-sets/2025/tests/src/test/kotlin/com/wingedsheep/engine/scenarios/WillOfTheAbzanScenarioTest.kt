package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.WillOfTheAbzan
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WillOfTheAbzanScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + WillOfTheAbzan)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the greatest power is evaluated among the targeted player’s creatures") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        d.putCreatureOnBattlefield(me, "Craw Wurm")
        val small = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val large = d.putCreatureOnBattlefield(opp, "Centaur Courser")
        d.giveMana(me, Color.BLACK, 4)
        d.submit(CastSpell(
            me, d.putCardInHand(me, WillOfTheAbzan.name),
            chosenModes = listOf(0), targets = listOf(ChosenTarget.Player(opp)),
            paymentStrategy = PaymentStrategy.FromPool
        )).error shouldBe null
        d.bothPass()
        d.getGraveyard(opp) shouldBe listOf(large)
        d.getCreatures(opp) shouldBe listOf(small)
        d.getLifeTotal(opp) shouldBe 17
    }
})
