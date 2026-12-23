package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BenevolentUnicornScenarioTest : FunSpec({
    test("spell damage to a player is reduced by one") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putCreatureOnBattlefield(b, "Benevolent Unicorn")
        val bolt = d.putCardInHand(a, "Lightning Bolt")
        d.giveMana(a, Color.RED, 1)
        d.castSpell(a, bolt, listOf(b)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.getLifeTotal(b) shouldBe 18
    }
})
