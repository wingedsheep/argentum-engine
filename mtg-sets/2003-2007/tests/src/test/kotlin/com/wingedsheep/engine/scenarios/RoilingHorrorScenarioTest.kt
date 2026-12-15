package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.RoilingHorror
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Roiling Horror (PLC #79): P/T is your life minus the life of the opponent with the most life,
 * never locked to one opponent and free to go negative; suspended, each time counter removed
 * drains a target player for 1.
 */
class RoilingHorrorScenarioTest : FunSpec({

    test("P/T tracks the opponent with the most life, re-evaluated continuously") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RoilingHorror))
        val players = driver.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        val (me, oppA, oppB) = players
        driver.setLifeTotal(me, 30)
        driver.setLifeTotal(oppA, 22)
        driver.setLifeTotal(oppB, 25)
        val horror = driver.putCreatureOnBattlefield(me, "Roiling Horror")

        driver.state.projectedState.getPower(horror) shouldBe 5
        driver.state.projectedState.getToughness(horror) shouldBe 5

        // The other opponent becomes the one with the most life: no lock-in (ruling 2007-02-01).
        driver.setLifeTotal(oppA, 28)
        driver.state.projectedState.getPower(horror) shouldBe 2
        driver.state.projectedState.getToughness(horror) shouldBe 2
    }

    test("with less life than the opponent its P/T is negative and it dies as a state-based action") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RoilingHorror))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.setLifeTotal(me, 15)
        driver.setLifeTotal(opponent, 20)
        val horror = driver.putCreatureOnBattlefield(me, "Roiling Horror")

        driver.state.projectedState.getPower(horror) shouldBe -5
        driver.state.projectedState.getToughness(horror) shouldBe -5

        driver.bothPass()
        driver.findPermanent(me, "Roiling Horror") shouldBe null
        driver.getGraveyardCardNames(me).contains("Roiling Horror") shouldBe true
    }

    test("suspended, each time counter removed makes the target player lose 1 life and you gain 1") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RoilingHorror))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val horror = driver.putCardInHand(me, "Roiling Horror")
        driver.giveMana(me, Color.BLACK, 5)
        driver.submitSuccess(SuspendCardFromHand(me, horror, xValue = 2))
        driver.getExile(me).contains(horror) shouldBe true

        do {
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            driver.passPriorityUntil(Step.UPKEEP)
        } while (driver.activePlayer != me)

        val myLife = driver.getLifeTotal(me)
        val theirLife = driver.getLifeTotal(opponent)
        driver.bothPass() // countdown removes one of two time counters
        (driver.pendingDecision is ChooseTargetsDecision) shouldBe true
        driver.submitTargetSelection(me, listOf(opponent))
        driver.stackSize shouldBe 1
        driver.bothPass() // the drain

        driver.getLifeTotal(opponent) shouldBe theirLife - 1
        driver.getLifeTotal(me) shouldBe myLife + 1
        driver.getExile(me).contains(horror) shouldBe true
    }
})
