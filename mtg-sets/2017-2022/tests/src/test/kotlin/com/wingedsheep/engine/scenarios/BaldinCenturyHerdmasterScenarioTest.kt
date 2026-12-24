package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.slx.cards.BaldinCenturyHerdmaster
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BaldinCenturyHerdmasterScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + BaldinCenturyHerdmaster)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the toughness rule includes opposing creatures only on the controller’s turn") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        d.putCreatureOnBattlefield(me, BaldinCenturyHerdmaster.name)
        val spider = d.putCreatureOnBattlefield(opp, "Giant Spider")
        val flag = AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS
        d.state.projectedState.hasKeyword(spider, flag) shouldBe true
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.state.projectedState.hasKeyword(spider, flag) shouldBe false
    }
})
