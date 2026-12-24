package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ForetellCard
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RanarTheEverWatchfulScenarioTest : FunSpec({
    test("only the first foretell is free, and exiling from hand makes one Spirit") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        d.putCreatureOnBattlefield(p, "Ranar the Ever-Watchful")
        val first = d.putCardInHand(p, "Stoic Farmer")
        val second = d.putCardInHand(p, "Cosmic Intervention")
        d.submitSuccess(ForetellCard(p, first))
        d.assertStackSize(1)
        d.bothPass()
        d.assertPermanentExists(p, "Spirit Token")
        d.submitExpectFailure(ForetellCard(p, second))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p)
        val next = d.putCardInHand(p, "Stoic Farmer")
        d.submitSuccess(ForetellCard(p, next))
    }
})
