package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class JabarisInfluenceScenarioTest : FunSpec({
    test("only the creature that attacked the caster can be stolen after combat") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val attacker = d.putCreatureOnBattlefield(a, "Hill Giant")
        val idle = d.putCreatureOnBattlefield(a, "Grizzly Bears")
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, listOf(attacker), b)
        d.bothPass()
        d.declareBlockers(b, emptyMap())
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.passPriority(a)
        val spell = d.putCardInHand(b, "Jabari's Influence")
        d.giveMana(b, Color.WHITE, 5)
        (d.castSpell(b, spell, listOf(idle)).error != null) shouldBe true
        d.castSpell(b, spell, listOf(attacker)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.state.projectedState.getController(attacker) shouldBe b
        d.state.projectedState.getPower(attacker) shouldBe 2
    }
})
