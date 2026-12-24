package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ForetellCard
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SageOfTheBeyondScenarioTest : FunSpec({
    test("the discount applies to a foretold spell and leaves a spell in hand at full price") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        d.putCreatureOnBattlefield(p, "Sage of the Beyond")
        val farmer = d.putCardInHand(p, "Stoic Farmer")
        d.giveColorlessMana(p, 2)
        d.submitSuccess(ForetellCard(p, farmer))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p)
        d.giveMana(p, Color.WHITE)
        val other = d.putCardInHand(p, "Stoic Farmer")
        d.submitExpectFailure(CastSpell(p, other))
        d.submitSuccess(CastSpell(p, farmer))
    }
})
