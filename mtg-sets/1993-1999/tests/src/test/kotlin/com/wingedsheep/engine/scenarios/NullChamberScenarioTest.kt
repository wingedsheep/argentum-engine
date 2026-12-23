package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NullChamberScenarioTest : FunSpec({
    test("two independent names lock a spell and a land while basics cannot be named") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val chamber = d.putCardInHand(a, "Null Chamber")
        d.giveMana(a, Color.WHITE, 4)
        d.castSpell(a, chamber).outcome shouldBe Outcome.Done
        d.bothPass()
        val mine = d.pendingDecision as ChooseOptionDecision
        mine.playerId shouldBe a
        ("Mountain" in mine.options) shouldBe false
        d.submitDecision(a, OptionChosenResponse(mine.id, mine.options.indexOf("Lightning Bolt")))
        val theirs = d.pendingDecision as ChooseOptionDecision
        theirs.playerId shouldBe b
        d.submitDecision(b, OptionChosenResponse(theirs.id, theirs.options.indexOf("City of Brass")))
        val land = d.putCardInHand(a, "City of Brass")
        (d.playLand(a, land).error != null) shouldBe true
        val bolt = d.putCardInHand(a, "Lightning Bolt")
        d.giveMana(a, Color.RED, 1)
        (d.castSpell(a, bolt, listOf(b)).error != null) shouldBe true
        d.playLand(a, d.putCardInHand(a, "Mountain")).outcome shouldBe Outcome.Done
    }
})
