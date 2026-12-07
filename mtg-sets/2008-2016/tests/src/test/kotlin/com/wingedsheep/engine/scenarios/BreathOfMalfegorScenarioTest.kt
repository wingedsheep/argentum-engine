package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.BreathOfMalfegor
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Breath of Malfegor (Alara Reborn #35) — {3}{B}{R} Instant.
 *
 * "Breath of Malfegor deals 5 damage to each opponent."
 */
class BreathOfMalfegorScenarioTest : FunSpec({

    test("it deals 5 damage to each opponent and none to its caster") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + BreathOfMalfegor)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val breath = driver.putCardInHand(me, "Breath of Malfegor")
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveMana(me, Color.RED, 1)
        driver.giveColorlessMana(me, 3)
        driver.castSpell(me, breath).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.getLifeTotal(opponent) shouldBe 15
        driver.getLifeTotal(me) shouldBe 20
    }
})
