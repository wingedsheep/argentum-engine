package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.Contagion
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ContagionScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(Contagion)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("pitching a black card pays life and places two distinct -2/-1 counters") {
        val d = driver()
        val me = d.player1
        val spell = d.putCardInHand(me, "Contagion")
        val pitch = d.putCardInHand(me, "Doom Blade")
        val creature = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        d.submit(CastSpell(
            me, spell,
            targets = listOf(ChosenTarget.Permanent(creature)),
            useAlternativeCost = true,
            alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
            additionalCostPayment = AdditionalCostPayment(exiledCards = listOf(pitch)),
            damageDistribution = mapOf(creature to 2)
        )).error shouldBe null
        d.getLifeTotal(me) shouldBe 19
        d.bothPass()
        d.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.MINUS_TWO_MINUS_ONE) shouldBe 2
        d.state.projectedState.getPower(creature) shouldBe -1
        d.state.projectedState.getToughness(creature) shouldBe 1
    }
})
