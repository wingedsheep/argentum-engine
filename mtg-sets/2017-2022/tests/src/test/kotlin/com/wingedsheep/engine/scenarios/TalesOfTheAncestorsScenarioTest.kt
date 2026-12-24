package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TalesOfTheAncestorsScenarioTest : FunSpec({
    test("draw up to the largest hand after the spell leaves hand") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        repeat(3) { d.putCardInHand(opp, "Plains") }
        val most = d.getHandSize(opp)
        d.giveMana(p, Color.BLUE, 4)
        d.castSpell(p, d.putCardInHand(p, "Tales of the Ancestors")).error shouldBe null
        d.bothPass()
        d.getHandSize(p) shouldBe most
        d.getHandSize(opp) shouldBe most
    }
})
