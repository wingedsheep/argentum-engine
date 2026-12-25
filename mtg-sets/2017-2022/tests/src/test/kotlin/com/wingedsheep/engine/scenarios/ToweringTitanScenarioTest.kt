package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.jmp.cards.ToweringTitan
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ToweringTitanScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ToweringTitan)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("sums other friendly toughness and grants trample to both sides") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val wall = d.putCreatureOnBattlefield(me, "Wall of Wood")
        d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val enemy = d.putCreatureOnBattlefield(opp, "Craw Wurm")
        val titan = d.putCardInHand(me, ToweringTitan.name)
        d.giveMana(me, Color.GREEN, 6)
        d.castSpell(me, titan).error shouldBe null
        d.bothPass()
        d.state.projectedState.getPower(titan) shouldBe 5
        d.submit(ActivateAbility(
            me, titan, ToweringTitan.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(wall))
        )).error shouldBe null
        d.bothPass()
        d.state.projectedState.hasKeyword(titan, Keyword.TRAMPLE) shouldBe true
        d.state.projectedState.hasKeyword(enemy, Keyword.TRAMPLE) shouldBe true
    }
})
