package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.som.cards.PlatinumEmperion
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Sangrophage
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sangrophage (TSP #127): "At the beginning of your upkeep, tap this creature unless you pay 2 life."
 */
class SangrophageScenarioTest : FunSpec({

    /**
     * Sangrophage under the non-active player's control, advanced to that player's upkeep with the
     * trigger on the stack. Returns the driver, Sangrophage's controller and Sangrophage.
     */
    fun atUpkeep(alsoControls: String? = null): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Sangrophage, PlatinumEmperion))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val controller = driver.getOpponent(driver.activePlayer!!)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val sangrophage = driver.putCreatureOnBattlefield(controller, "Sangrophage")
        alsoControls?.let { driver.putCreatureOnBattlefield(controller, it) }
        driver.passPriorityUntil(Step.UPKEEP, controller)
        withClue("the upkeep trigger is on the stack") {
            driver.state.stack.size shouldBe 1
        }
        return Triple(driver, controller, sangrophage)
    }

    test("paying 2 life keeps it untapped") {
        val (driver, controller, sangrophage) = atUpkeep()
        driver.bothPass()

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().prompt shouldBe
            "Pay 2 life or tap Sangrophage?"
        driver.submitYesNo(controller, true)

        driver.getLifeTotal(controller) shouldBe 18
        driver.isTapped(sangrophage) shouldBe false
    }

    test("declining taps it and costs no life") {
        val (driver, controller, sangrophage) = atUpkeep()
        driver.bothPass()
        driver.submitYesNo(controller, false)

        driver.getLifeTotal(controller) shouldBe 20
        driver.isTapped(sangrophage) shouldBe true
    }

    test("2 life can be paid while it is already tapped, which doesn't untap it") {
        val (driver, controller, sangrophage) = atUpkeep()
        driver.tapPermanent(sangrophage)
        driver.bothPass()
        driver.submitYesNo(controller, true)

        driver.getLifeTotal(controller) shouldBe 18
        driver.isTapped(sangrophage) shouldBe true
    }

    test("a controller at 1 life can't pay, so it is tapped without asking") {
        val (driver, controller, sangrophage) = atUpkeep()
        driver.setLifeTotal(controller, 1)
        driver.bothPass()

        driver.pendingDecision shouldBe null
        driver.getLifeTotal(controller) shouldBe 1
        driver.isTapped(sangrophage) shouldBe true
    }

    test("a controller whose life total can't change can't pay, so it is tapped without asking") {
        val (driver, controller, sangrophage) = atUpkeep(alsoControls = "Platinum Emperion")
        driver.bothPass()

        driver.pendingDecision shouldBe null
        driver.getLifeTotal(controller) shouldBe 20
        driver.isTapped(sangrophage) shouldBe true
    }
})
