package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.TipTheScales
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TipTheScalesScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + TipTheScales)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a separate reflexive trigger uses the sacrificed creature’s last toughness") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val spider = d.putCreatureOnBattlefield(me, "Giant Spider")
        val enemy = d.putCreatureOnBattlefield(opp, TestCards.ForceOfNature.name)
        d.giveMana(me, Color.BLACK, 3)
        d.castSpell(me, d.putCardInHand(me, TipTheScales.name)).error shouldBe null
        (spider in d.getCreatures(me)) shouldBe true
        d.bothPass()
        (spider in d.getGraveyard(me)) shouldBe true
        d.stackSize shouldBe 1
        d.state.projectedState.getPower(enemy) shouldBe 5
        d.bothPass()
        d.state.projectedState.getPower(enemy) shouldBe 1
        d.state.projectedState.getToughness(enemy) shouldBe 1
    }

    test("without a creature to sacrifice there is no second stack object") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val enemy = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.giveMana(me, Color.BLACK, 3)
        d.castSpell(me, d.putCardInHand(me, TipTheScales.name)).error shouldBe null
        d.bothPass()
        d.stackSize shouldBe 0
        d.state.projectedState.getPower(enemy) shouldBe 2
    }
})
