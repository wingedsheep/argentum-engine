package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.DynaheirInvokerAdept
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DynaheirInvokerAdeptScenarioTest : FunSpec({
    val relic = card("Test Invoker Relic") {
        typeLine = "Artifact"
        activatedAbility { cost = Costs.Mana("{3}"); effect = Effects.GainLife(1) }
        activatedAbility { cost = Costs.Mana("{4}"); effect = Effects.GainLife(2) }
    }

    test("the delayed copy waits for four mana spent and is consumed only once") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(DynaheirInvokerAdept, relic))
        d.initMirrorMatch(Deck.of("Island" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val invoker = d.putCreatureOnBattlefield(me, DynaheirInvokerAdept.name)
        val source = d.putPermanentOnBattlefield(me, relic.name)
        d.submit(ActivateAbility(me, invoker, DynaheirInvokerAdept.script.activatedAbilities.single().id)).error shouldBe null
        d.bothPass()
        val life = d.getLifeTotal(me)
        for ((index, spent) in listOf(3, 4, 4).withIndex()) {
            d.giveColorlessMana(me, spent)
            d.submit(ActivateAbility(me, source, relic.script.activatedAbilities[spent - 3].id)).error shouldBe null
            d.state.stack.size shouldBe if (index == 1) 2 else 1
            repeat(if (index == 1) 3 else 1) { d.bothPass() }
        }
        d.getLifeTotal(me) shouldBe life + 7
    }
})
