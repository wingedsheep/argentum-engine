package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.BecomeTheAvalanche
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BecomeTheAvalancheScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + BecomeTheAvalanche)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("only large creatures draw but the post-draw hand size boosts all friendly creatures") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putCreatureOnBattlefield(me, "Craw Wurm")
        val enemy = d.putCreatureOnBattlefield(opp, "Craw Wurm")
        d.giveMana(me, Color.GREEN, 6)
        d.castSpell(me, d.putCardInHand(me, BecomeTheAvalanche.name)).error shouldBe null
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
        d.state.projectedState.getPower(bear) shouldBe 2 + before + 1
        d.state.projectedState.getPower(enemy) shouldBe 6
    }
})
