package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.BothersomeQuasit
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BothersomeQuasitScenarioTest : FunSpec({
    test("only the opponent's goaded creature loses the ability to block") {
        val prayer = card("Test Quasit Prayer") {
            manaCost = "{1}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(BothersomeQuasit, prayer))
        d.initMirrorMatch(Deck.of("Island" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val foe = d.getOpponent(me)
        d.putCreatureOnBattlefield(me, BothersomeQuasit.name)
        val goaded = d.putCreatureOnBattlefield(foe, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(foe, "Grizzly Bears")
        d.giveColorlessMana(me, 1)
        d.castSpell(me, d.putCardInHand(me, prayer.name))
        d.submitTargetSelection(me, listOf(goaded))
        d.bothPass()
        d.state.projectedState.cantBlock(goaded) shouldBe true
        d.state.projectedState.cantBlock(other) shouldBe false
    }
})
