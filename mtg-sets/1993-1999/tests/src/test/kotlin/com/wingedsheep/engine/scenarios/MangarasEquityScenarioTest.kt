package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MangarasEquityScenarioTest : FunSpec({
    test("damage by a red creature to the controller is dealt back to that creature") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val spell = d.putCardInHand(a, "Mangara's Equity")
        val giant = d.putCreatureOnBattlefield(b, "Hill Giant")
        d.giveMana(a, Color.WHITE, 3)
        d.castSpell(a, spell).outcome shouldBe Outcome.Done
        d.bothPass()
        val choice = d.pendingDecision as ChooseColorDecision
        choice.availableColors shouldBe setOf(Color.RED, Color.BLACK)
        d.submitDecision(a, ColorChosenResponse(choice.id, Color.RED))
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, b)
        d.declareAttackers(b, listOf(giant), a)
        d.bothPass()
        d.declareBlockers(a, emptyMap())
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.findPermanent(b, "Hill Giant") shouldBe null
        d.getLifeTotal(a) shouldBe 17
    }
})
