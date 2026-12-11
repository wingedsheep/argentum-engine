package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.LunkErrant
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Lunk Errant (MOR) — "Whenever this creature attacks alone, it gets +1/+1 and gains trample
 * until end of turn." Pins that the self buff and the trample grant both land when it attacks
 * alone, and that neither does when another creature attacks beside it.
 */
class LunkErrantScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(LunkErrant))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    test("attacking alone gives +1/+1 and trample") {
        val d = driver()
        val active = d.activePlayer!!
        val opp = d.getOpponent(active)
        val lunk = d.putCreatureOnBattlefield(active, "Lunk Errant")
        d.removeSummoningSickness(lunk)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(active, listOf(lunk), opp)
        repeat(4) { if (d.pendingDecision != null) d.autoResolveDecision() else d.bothPass() }

        d.state.projectedState.getPower(lunk) shouldBe 5
        d.state.projectedState.getToughness(lunk) shouldBe 5
        d.state.projectedState.hasKeyword(lunk, Keyword.TRAMPLE) shouldBe true
    }

    test("attacking alongside another creature gives no bonus") {
        val d = driver()
        val active = d.activePlayer!!
        val opp = d.getOpponent(active)
        val lunk = d.putCreatureOnBattlefield(active, "Lunk Errant")
        val bear = d.putCreatureOnBattlefield(active, "Grizzly Bears")
        d.removeSummoningSickness(lunk)
        d.removeSummoningSickness(bear)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(active, listOf(lunk, bear), opp)
        repeat(4) { if (d.pendingDecision != null) d.autoResolveDecision() else d.bothPass() }

        d.state.projectedState.getPower(lunk) shouldBe 4
        d.state.projectedState.getToughness(lunk) shouldBe 4
        d.state.projectedState.hasKeyword(lunk, Keyword.TRAMPLE) shouldBe false
    }
})
