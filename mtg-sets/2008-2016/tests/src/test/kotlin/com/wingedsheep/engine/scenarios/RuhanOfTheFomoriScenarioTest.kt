package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RuhanOfTheFomoriScenarioTest : FunSpec({
    test("after choosing at random only that opponent is a legal attack if able") {
        val d = GameTestDriver().apply { registerCards(TestCards.all) }
        val (caster, first, last) = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val ruhan = d.putCreatureOnBattlefield(caster, "Ruhan of the Fomori")
        d.removeSummoningSickness(ruhan)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        val chosen = d.state.getEntity(ruhan)!!.chosenOpponent()!!
        val other = listOf(first, last).single { it != chosen }
        (d.declareAttackers(caster, listOf(ruhan), other).error != null) shouldBe true
        d.declareAttackers(caster, listOf(ruhan), chosen).error shouldBe null
    }
})
