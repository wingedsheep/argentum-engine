package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ElshaThreefoldMaster
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ElshaThreefoldMasterScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ElshaThreefoldMaster)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("prowess increases combat damage and the number of Monk tokens") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val elsha = d.putCreatureOnBattlefield(me, ElshaThreefoldMaster.name)
        d.removeSummoningSickness(elsha)
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(elsha), opp).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.getLifeTotal(opp) shouldBe 15
        val monks = d.getCreatures(me).filter { it != elsha }
        monks.size shouldBe 2
        monks.all { d.state.projectedState.hasKeyword(it, Keyword.PROWESS) } shouldBe true
    }
})
