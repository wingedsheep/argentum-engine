package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ShadowbaneScenarioTest : FunSpec({
    test("a black spell targeting your creature is prevented and grants you the prevented life") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bears = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        val thirst = d.putCardInHand(a, "Sorin's Thirst")
        d.giveMana(a, Color.BLACK, 2)
        d.castSpell(a, thirst, listOf(bears)).outcome shouldBe Outcome.Done
        d.passPriority(a)
        val shield = d.putCardInHand(b, "Shadowbane")
        d.giveMana(b, Color.WHITE, 2)
        d.castSpell(b, shield).outcome shouldBe Outcome.Done
        d.bothPass()
        d.submitCardSelection(b, listOf(thirst))
        d.bothPass()
        d.findPermanent(b, "Grizzly Bears") shouldBe bears
        d.getLifeTotal(b) shouldBe 22
    }

    test("one source's simultaneous damage to you and your creatures is prevented together") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bears = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        val pestilence = d.putPermanentOnBattlefield(a, "Pestilence")
        d.giveMana(a, Color.BLACK, 1)
        d.submit(
            ActivateAbility(a, pestilence, d.cardRegistry.getCard("Pestilence")!!.script.activatedAbilities.single().id)
        ).error shouldBe null
        d.passPriority(a)
        val shield = d.putCardInHand(b, "Shadowbane")
        d.giveMana(b, Color.WHITE, 2)
        d.castSpell(b, shield).outcome shouldBe Outcome.Done
        d.bothPass()
        d.submitCardSelection(b, listOf(pestilence))
        d.bothPass()
        d.getLifeTotal(a) shouldBe 19
        // 1 to the player and 1 to the Bears, both prevented by the one shield.
        d.getLifeTotal(b) shouldBe 22
        d.findPermanent(b, "Grizzly Bears") shouldBe bears
    }
})
