package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CinderCloudScenarioTest : FunSpec({
    for ((name, life) in listOf("Serra Angel" to 16, "Hill Giant" to 20)) {
        test("destroying $name leaves its controller at $life") {
            val d = GameTestDriver()
            d.registerCards(TestCards.all)
            d.initMirrorMatch(Deck.of("Mountain" to 40))
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val creature = d.putCreatureOnBattlefield(d.player2, name)
            val spell = d.putCardInHand(d.player1, "Cinder Cloud")
            d.giveMana(d.player1, Color.RED, 5)
            d.castSpell(d.player1, spell, listOf(creature)).outcome shouldBe Outcome.Done
            d.bothPass()
            d.findPermanent(d.player2, name) shouldBe null
            d.getLifeTotal(d.player2) shouldBe life
            d.getLifeTotal(d.player1) shouldBe 20
        }
    }
})
