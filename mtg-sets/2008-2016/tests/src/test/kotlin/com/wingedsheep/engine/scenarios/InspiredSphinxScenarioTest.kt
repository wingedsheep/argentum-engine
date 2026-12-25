package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.pz2.cards.InspiredSphinx
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class InspiredSphinxScenarioTest : FunSpec({
    test("the Sphinx draws for each opponent and can create a flying Thopter") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val sphinx = d.putCardInHand(p, "Inspired Sphinx")
        val before = d.getHandSize(p)
        d.giveMana(p, Color.BLUE, 7)
        d.castSpell(p, sphinx).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.getHandSize(p) shouldBe before
        d.giveMana(p, Color.BLUE, 4)
        d.submitSuccess(ActivateAbility(p, sphinx, InspiredSphinx.activatedAbilities.single().id))
        d.bothPass()
        val token = d.getCreatures(p).single { it != sphinx }
        d.state.projectedState.hasKeyword(token, Keyword.FLYING) shouldBe true
        d.state.projectedState.hasSubtype(token, "Thopter") shouldBe true
    }
})
