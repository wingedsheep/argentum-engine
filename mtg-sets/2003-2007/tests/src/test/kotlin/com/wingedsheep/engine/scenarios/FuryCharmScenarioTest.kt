package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.FuryCharm
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Fury Charm — {1}{R} Instant (Planar Chaos #100).
 *
 * Covers the third mode, "Remove two time counters from target permanent or suspended card":
 * the cross-zone target (a suspended card in exile), the ruling that a lone time counter is
 * still removed, and emptying a suspended card's pile firing suspend's cast trigger right away.
 */
class FuryCharmScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FuryCharm, AncestralVision))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        return driver
    }

    fun timeCounters(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun setTimeCounters(driver: GameTestDriver, id: EntityId, amount: Int) {
        driver.replaceState(
            driver.state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.TIME, amount)) }
        )
    }

    fun suspendVision(driver: GameTestDriver, me: EntityId): EntityId {
        val vision = driver.putCardInHand(me, "Ancestral Vision")
        driver.giveMana(me, Color.BLUE, 1)
        driver.submitSuccess(SuspendCardFromHand(me, vision))
        return vision
    }

    /** Casts Fury Charm choosing its time-counter mode (index 2) aimed at [target]. */
    fun castTimeMode(driver: GameTestDriver, me: EntityId, target: ChosenTarget): EntityId {
        val charm = driver.putCardInHand(me, "Fury Charm")
        driver.giveMana(me, Color.RED, 1)
        driver.giveColorlessMana(me, 1)
        val targets = listOf(target)
        driver.submit(
            CastSpell(
                me,
                charm,
                targets,
                paymentStrategy = PaymentStrategy.FromPool,
                chosenModes = listOf(2),
                modeTargetsOrdered = listOf(targets),
            )
        ).error shouldBe null
        return charm
    }

    test("removes two time counters from a suspended card in exile") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        timeCounters(driver, vision) shouldBe 4

        val charm = castTimeMode(driver, me, ChosenTarget.Card(vision, me, Zone.EXILE))
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 2
        driver.getExile(me).contains(vision) shouldBe true
        driver.getGraveyard(me).contains(charm) shouldBe true
        driver.state.stack.isEmpty() shouldBe true
    }

    test("a suspended card with one time counter loses it and its owner casts it right away") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        setTimeCounters(driver, vision, 1)

        castTimeMode(driver, me, ChosenTarget.Card(vision, me, Zone.EXILE))
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 0
        // Suspend's cast trigger is on the stack now — no waiting for the next upkeep.
        driver.state.stack.size shouldBe 1
        driver.state.getEntity(driver.state.stack.single())
            ?.get<TriggeredAbilityOnStackComponent>()?.sourceId shouldBe vision
        val handBefore = driver.getHand(me).size
        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.submitTargetSelection(me, listOf(me))
        driver.bothPass()

        driver.getExile(me).contains(vision) shouldBe false
        driver.getHand(me).size shouldBe handBefore + 3
    }

    test("removes time counters from a permanent") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, bears, 3)

        castTimeMode(driver, me, ChosenTarget.Permanent(bears))
        driver.bothPass()

        timeCounters(driver, bears) shouldBe 1
    }
})
