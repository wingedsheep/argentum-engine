package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KaerveksTorchScenarioTest : FunSpec({
    test("a counterspell targeting the Torch costs two more") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val torch = d.putCardInHand(a, "Kaervek's Torch")
        d.giveMana(a, Color.RED, 4)
        d.castXSpell(a, torch, 3, listOf(b)).outcome shouldBe Outcome.Done
        d.passPriority(a)
        val counter = d.putCardInHand(b, "Counterspell")
        val target = listOf(ChosenTarget.Spell(torch))
        d.giveMana(b, Color.BLUE, 2)
        (d.castSpellWithTargets(b, counter, target).error != null) shouldBe true
        d.giveMana(b, Color.BLUE, 2)
        d.castSpellWithTargets(b, counter, target).outcome shouldBe Outcome.Done
        d.bothPass()
        d.stackSize shouldBe 0
        d.getLifeTotal(b) shouldBe 20
    }
})
