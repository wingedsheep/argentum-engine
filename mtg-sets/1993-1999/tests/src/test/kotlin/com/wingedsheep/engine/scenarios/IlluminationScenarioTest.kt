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

class IlluminationScenarioTest : FunSpec({
    test("the countered spell grants life to its caster after it leaves the stack") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val ring = d.putCardInHand(a, "Sol Ring")
        d.giveMana(a, Color.RED, 1)
        d.castSpell(a, ring).outcome shouldBe Outcome.Done
        d.passPriority(a)
        val spell = d.putCardInHand(b, "Illumination")
        d.giveMana(b, Color.WHITE, 2)
        d.castSpellWithTargets(b, spell, listOf(ChosenTarget.Spell(ring))).outcome shouldBe Outcome.Done
        d.bothPass()
        d.stackSize shouldBe 0
        d.getLifeTotal(a) shouldBe 21
        d.getLifeTotal(b) shouldBe 20
    }
})
