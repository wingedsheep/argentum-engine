package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.AeonChronicler
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Aeon Chronicler (PLC #32): suspended for X, it draws a card for every time counter removed. */
class AeonChroniclerScenarioTest : FunSpec({

    test("suspended for X = 2 it draws at each upkeep, then arrives with haste and your hand size as P/T") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(AeonChronicler))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val chronicler = driver.putCardInHand(me, "Aeon Chronicler")
        driver.giveMana(me, Color.BLUE, 6)
        driver.submitSuccess(SuspendCardFromHand(me, chronicler, xValue = 2))

        fun toMyNextUpkeep() {
            do {
                driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
                driver.passPriorityUntil(Step.UPKEEP)
            } while (driver.activePlayer != me)
        }

        toMyNextUpkeep()
        val hand = driver.getHandSize(me)
        driver.bothPass() // countdown
        driver.state.stack.size shouldBe 1
        driver.bothPass() // draw
        driver.getHandSize(me) shouldBe hand + 1

        toMyNextUpkeep()
        val secondHand = driver.getHandSize(me)
        driver.bothPass() // countdown removes the last one: draw trigger and suspend's cast trigger
        driver.state.stack.size shouldBe 2
        driver.bothPass() // suspend's cast trigger resolves first by default
        driver.submitYesNo(me, true)
        driver.bothPass() // the Chronicler
        driver.findPermanent(me, "Aeon Chronicler") shouldBe chronicler
        driver.state.projectedState.hasKeyword(chronicler, Keyword.HASTE) shouldBe true
        driver.state.projectedState.getPower(chronicler) shouldBe secondHand

        driver.bothPass() // the draw still happens after the card left exile
        driver.getHandSize(me) shouldBe secondHand + 1
        driver.state.projectedState.getPower(chronicler) shouldBe secondHand + 1
        driver.state.projectedState.getToughness(chronicler) shouldBe secondHand + 1
    }
})
