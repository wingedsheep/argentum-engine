package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.dis.cards.WakestoneGargoyle
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WakestoneGargoyleScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + WakestoneGargoyle)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the activation lets other defenders attack this turn without losing defender") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val gargoyle = d.putCreatureOnBattlefield(me, WakestoneGargoyle.name)
        val wall = d.putCreatureOnBattlefield(me, "Wall of Wood")
        d.removeSummoningSickness(wall)
        d.giveMana(me, Color.WHITE, 2)
        d.submit(ActivateAbility(me, gargoyle, WakestoneGargoyle.activatedAbilities.single().id,
            paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.bothPass()
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.state.projectedState.hasKeyword(wall, Keyword.DEFENDER) shouldBe true
        d.declareAttackers(me, listOf(wall), opp).error shouldBe null
    }
})
