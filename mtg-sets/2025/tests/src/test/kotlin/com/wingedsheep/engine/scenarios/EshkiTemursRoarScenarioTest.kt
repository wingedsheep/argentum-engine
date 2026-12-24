package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.EshkiTemursRoar
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EshkiTemursRoarScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + EshkiTemursRoar)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a six power spell draws and deals damage using the new counter") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val commander = d.putCreatureOnBattlefield(me, EshkiTemursRoar.name)
        d.giveMana(me, Color.GREEN, 6)
        d.castSpell(me, d.putCardInHand(me, "Craw Wurm")).error shouldBe null
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
        d.state.projectedState.getPower(commander) shouldBe 3
        d.getLifeTotal(opp) shouldBe 17
        d.stackSize shouldBe 1
    }
})
