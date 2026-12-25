package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.TranscendentDragon
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TranscendentDragonScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + TranscendentDragon)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the Dragon’s controller can cast the countered spell during trigger resolution") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val bear = d.putCardInHand(me, "Grizzly Bears")
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, bear).error shouldBe null
        val spell = d.getTopOfStack()!!
        d.passPriority(me)
        d.giveMana(opp, Color.BLUE, 6)
        d.castSpell(opp, d.putCardInHand(opp, TranscendentDragon.name)).error shouldBe null
        d.bothPass()
        if (d.pendingDecision is ChooseTargetsDecision) d.submitTargetSelection(opp, listOf(spell))
        d.bothPass()
        val offer = d.pendingDecision as SelectCardsDecision
        offer.playerId shouldBe opp
        val exiled = offer.options.single()
        d.getCardName(exiled) shouldBe "Grizzly Bears"
        d.submitCardSelection(opp, listOf(exiled)).error shouldBe null
        d.bothPass()
        d.getCreatures(opp).map { d.getCardName(it) }.toSet() shouldBe setOf(TranscendentDragon.name, "Grizzly Bears")
        d.getCreatures(me).size shouldBe 0
    }
})
