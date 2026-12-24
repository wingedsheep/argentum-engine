package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class StoicFarmerScenarioTest : FunSpec({
    test("a basic Plains enters tapped when an opponent controls more lands") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        d.putLandOnBattlefield(opp, "Island")
        d.giveMana(p, Color.WHITE, 4)
        d.castSpell(p, d.putCardInHand(p, "Stoic Farmer")).error shouldBe null
        d.bothPass()
        d.bothPass()
        val choice = d.state.pendingDecision as SelectCardsDecision
        d.submitCardSelection(p, listOf(choice.options.first())).error shouldBe null
        d.getLands(p).size shouldBe 1
        d.getUntappedLands(p).size shouldBe 0
    }
})
