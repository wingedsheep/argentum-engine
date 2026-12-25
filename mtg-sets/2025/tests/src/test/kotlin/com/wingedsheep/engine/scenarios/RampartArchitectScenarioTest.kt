package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.RampartArchitect
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RampartArchitectScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + RampartArchitect)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the entering Architect creates a Wall whose death offers a land search") {
        val d = game()
        val me = d.player1
        d.giveMana(me, Color.GREEN, 4)
        d.castSpell(me, d.putCardInHand(me, RampartArchitect.name)).error shouldBe null
        d.bothPass()
        d.bothPass()
        val wall = d.getCreatures(me).single { d.state.projectedState.hasSubtype(it, "Wall") }
        d.state.projectedState.hasKeyword(wall, Keyword.DEFENDER) shouldBe true
        d.state.projectedState.getToughness(wall) shouldBe 3
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(wall)).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.submitYesNo(me, true).error shouldBe null
        val forest = (d.pendingDecision as SelectCardsDecision).options.first()
        d.submitCardSelection(me, listOf(forest)).error shouldBe null
        d.isTapped(forest) shouldBe true
        d.getLands(me) shouldBe listOf(forest)
    }
})
