package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.BenalishCommander
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Benalish Commander (PLC #2): a Soldier per time counter removed, then a body that counts them and itself. */
class BenalishCommanderScenarioTest : FunSpec({

    test("suspended for X = 2 it makes two Soldiers and enters as a 3/3") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(BenalishCommander))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        fun soldiers() = driver.getCreatures(me).count { driver.state.getEntity(it)!!.has<TokenComponent>() }
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val commander = driver.putCardInHand(me, "Benalish Commander")
        driver.giveMana(me, Color.WHITE, 4)
        driver.submitSuccess(SuspendCardFromHand(me, commander, xValue = 2))

        fun toMyNextUpkeep() {
            do {
                driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
                driver.passPriorityUntil(Step.UPKEEP)
            } while (driver.activePlayer != me)
        }

        toMyNextUpkeep()
        driver.bothPass() // countdown
        driver.bothPass() // Soldier
        soldiers() shouldBe 1

        toMyNextUpkeep()
        driver.bothPass() // countdown
        driver.bothPass() // suspend's cast trigger resolves first by default
        driver.submitYesNo(me, true)
        driver.bothPass() // the Commander
        driver.state.projectedState.getPower(commander) shouldBe 2
        driver.bothPass() // second Soldier
        soldiers() shouldBe 2
        driver.state.projectedState.getPower(commander) shouldBe 3
        driver.state.projectedState.getToughness(commander) shouldBe 3
    }
})
