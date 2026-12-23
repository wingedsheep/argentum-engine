package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SoulEchoScenarioTest : FunSpec({
    test("emptying the counters still replaces damage until the next upkeep") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val spell = d.putCardInHand(a, "Soul Echo")
        d.giveMana(a, Color.WHITE, 3)
        d.castXSpell(a, spell, 1).outcome shouldBe Outcome.Done
        d.bothPass()
        d.passPriorityUntil(Step.UPKEEP, a)
        if (d.pendingDecision != null) d.submitTargetSelection(a, listOf(b))
        d.bothPass()
        (d.pendingDecision as YesNoDecision).playerId shouldBe b
        d.submitYesNo(b, true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(2) {
            val bolt = d.putCardInHand(a, "Lightning Bolt")
            d.giveMana(a, Color.RED, 1)
            d.castSpell(a, bolt, listOf(a)).outcome shouldBe Outcome.Done
            d.bothPass()
            d.getLifeTotal(a) shouldBe 20
        }
        d.passPriorityUntil(Step.UPKEEP, a)
        if (d.pendingDecision != null) d.submitTargetSelection(a, listOf(b))
        d.bothPass()
        d.findPermanent(a, "Soul Echo") shouldBe null
    }
})
