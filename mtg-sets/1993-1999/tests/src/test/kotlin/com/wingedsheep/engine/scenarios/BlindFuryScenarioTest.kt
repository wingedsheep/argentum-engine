package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BlindFuryScenarioTest : FunSpec({
    test("combat damage to creatures doubles but an unblocked creature deals normal damage") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val giant = d.putCreatureOnBattlefield(a, "Hill Giant")
        val bears = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        val idle = d.putCreatureOnBattlefield(a, "Grizzly Bears")
        d.removeSummoningSickness(giant)
        d.removeSummoningSickness(idle)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val spell = d.putCardInHand(a, "Blind Fury")
        d.giveMana(a, Color.RED, 4)
        d.castSpell(a, spell).outcome shouldBe Outcome.Done
        d.bothPass()
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, listOf(giant, idle), b)
        d.bothPass()
        d.declareBlockers(b, mapOf(bears to listOf(giant)))
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.findPermanent(a, "Hill Giant") shouldBe null
        d.getLifeTotal(b) shouldBe 18
    }
})
