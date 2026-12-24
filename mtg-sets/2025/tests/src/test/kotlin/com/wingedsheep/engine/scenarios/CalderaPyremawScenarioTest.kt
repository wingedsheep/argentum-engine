package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.CalderaPyremaw
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CalderaPyremawScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + CalderaPyremaw)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the counter is added before measuring the Dragon’s power") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val dragon = d.putCreatureOnBattlefield(me, CalderaPyremaw.name)
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
        if (d.pendingDecision is ChooseTargetsDecision) d.submitTargetSelection(me, listOf(opp))
        d.bothPass()
        d.state.projectedState.getPower(dragon) shouldBe 4
        d.getLifeTotal(opp) shouldBe 16
        d.bothPass()
        d.getLifeTotal(opp) shouldBe 13
    }
})
