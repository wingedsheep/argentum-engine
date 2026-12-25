package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.DivinerOfMist
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DivinerOfMistScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + DivinerOfMist)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("an attacking Diviner can cast a freshly milled instant and exiles it on resolution") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val dragon = d.putCreatureOnBattlefield(me, DivinerOfMist.name)
        d.removeSummoningSickness(dragon)
        val bolt = d.putCardOnTopOfLibrary(me, "Lightning Bolt")
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(dragon), opp).error shouldBe null
        d.bothPass()
        d.getGraveyard(me).size shouldBe 4
        d.submitCardSelection(me, listOf(bolt)).error shouldBe null
        d.submitTargetSelection(me, listOf(opp)).error shouldBe null
        d.bothPass()
        d.getLifeTotal(opp) shouldBe 17
        d.getExile(me) shouldBe listOf(bolt)
    }
})
