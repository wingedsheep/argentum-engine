package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CelestialDawnScenarioTest : FunSpec({
    test("nonwhite mana cannot pay colored pips while white pays any color and lands become Plains") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val island = d.putLandOnBattlefield(a, "Island")
        val giant = d.putCreatureOnBattlefield(a, "Hill Giant")
        val bolt = d.putCardInHand(a, "Lightning Bolt")
        d.putPermanentOnBattlefield(a, "Celestial Dawn")
        val projected = d.state.projectedState
        projected.hasSubtype(island, "Plains") shouldBe true
        projected.hasSubtype(island, "Island") shouldBe false
        projected.getColors(giant) shouldBe setOf("WHITE")
        projected.offBattlefieldColors(bolt) shouldBe setOf("WHITE")
        d.giveMana(a, Color.RED, 1)
        (d.castSpell(a, bolt, listOf(b)).error != null) shouldBe true
        d.giveMana(a, Color.WHITE, 1)
        d.castSpell(a, bolt, listOf(b)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.getLifeTotal(b) shouldBe 17
    }
})
