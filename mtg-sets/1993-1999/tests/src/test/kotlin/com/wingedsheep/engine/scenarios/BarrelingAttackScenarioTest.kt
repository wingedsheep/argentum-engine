package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BarrelingAttackScenarioTest : FunSpec({
    test("the watched creature gets one bonus for each blocker") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val attacker = d.putCreatureOnBattlefield(a, "Hill Giant")
        val first = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        val second = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, listOf(attacker), b)
        val spell = d.putCardInHand(a, "Barreling Attack")
        d.giveMana(a, Color.RED, 4)
        d.castSpell(a, spell, listOf(attacker)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.state.projectedState.getPower(attacker) shouldBe 3
        d.bothPass()
        d.declareBlockers(b, mapOf(first to listOf(attacker), second to listOf(attacker)))
        d.bothPass()
        d.state.projectedState.getPower(attacker) shouldBe 5
    }
})
