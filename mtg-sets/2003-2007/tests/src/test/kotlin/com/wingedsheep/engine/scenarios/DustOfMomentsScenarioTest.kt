package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.DustOfMoments
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Dust of Moments — {2}{W} Instant (Future Sight #5).
 *
 * "Choose one — • Remove two time counters from each permanent and each suspended card. • Put two
 * time counters on each permanent with a time counter on it and each suspended card."
 *
 * Covers both modes reaching every permanent and every player's suspended cards, leaving alone an
 * exiled card that carries time counters but isn't suspended, the put mode skipping permanents
 * without a time counter, and removal emptying a suspended card's pile firing suspend's cast trigger.
 */
class DustOfMomentsScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(DustOfMoments, AncestralVision))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        return driver
    }

    fun timeCounters(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun setTimeCounters(driver: GameTestDriver, id: EntityId, amount: Int) {
        driver.replaceState(
            driver.state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.TIME, amount)) }
        )
    }

    /** Suspends Ancestral Vision from [me]'s hand the normal way (four time counters). */
    fun suspendVision(driver: GameTestDriver, me: EntityId): EntityId {
        val vision = driver.putCardInHand(me, "Ancestral Vision")
        driver.giveMana(me, Color.BLUE, 1)
        driver.submitSuccess(SuspendCardFromHand(me, vision))
        return vision
    }

    /** An Ancestral Vision already suspended in [owner]'s exile with [counters] time counters. */
    fun suspendedInExile(driver: GameTestDriver, owner: EntityId, counters: Int): EntityId {
        val vision = driver.putCardInExile(owner, "Ancestral Vision")
        driver.replaceState(
            driver.state.updateEntity(vision) {
                it.with(SuspendedComponent).with(CountersComponent().withAdded(CounterType.TIME, counters))
            }
        )
        return vision
    }

    fun cast(driver: GameTestDriver, me: EntityId, mode: Int): ExecutionResult {
        val spell = driver.putCardInHand(me, "Dust of Moments")
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveColorlessMana(me, 2)
        return driver.submit(
            CastSpell(
                me,
                spell,
                emptyList(),
                paymentStrategy = PaymentStrategy.FromPool,
                chosenModes = listOf(mode),
                modeTargetsOrdered = listOf(emptyList()),
            )
        )
    }

    test("remove mode takes two time counters off every permanent and every player's suspended cards") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val myVision = suspendVision(driver, me)
        val theirVision = suspendedInExile(driver, opponent, 3)
        val myBears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        setTimeCounters(driver, myBears, 3)
        val theirBears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, theirBears, 5)
        val bare = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        // Exiled with time counters but not suspended: not "a suspended card".
        val notSuspended = driver.putCardInExile(opponent, "Grizzly Bears")
        setTimeCounters(driver, notSuspended, 4)

        cast(driver, me, mode = 0).error shouldBe null
        driver.bothPass()

        timeCounters(driver, myVision) shouldBe 2
        timeCounters(driver, theirVision) shouldBe 1
        timeCounters(driver, myBears) shouldBe 1
        timeCounters(driver, theirBears) shouldBe 3
        timeCounters(driver, bare) shouldBe 0
        timeCounters(driver, notSuspended) shouldBe 4
        driver.state.stack.isEmpty() shouldBe true
    }

    test("removing the last time counter from a suspended card fires suspend's cast trigger") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val myVision = suspendVision(driver, me)
        val theirVision = suspendedInExile(driver, opponent, 1)

        cast(driver, me, mode = 0).error shouldBe null
        driver.bothPass()

        timeCounters(driver, myVision) shouldBe 2
        timeCounters(driver, theirVision) shouldBe 0
        driver.state.stack.size shouldBe 1
        driver.state.getEntity(driver.state.stack.single())
            ?.get<TriggeredAbilityOnStackComponent>()?.sourceId shouldBe theirVision
    }

    test("put mode adds two time counters to permanents that have one and to every suspended card") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val myVision = suspendVision(driver, me)
        val theirVision = suspendedInExile(driver, opponent, 1)
        val withCounter = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, withCounter, 1)
        val bare = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val notSuspended = driver.putCardInExile(opponent, "Grizzly Bears")
        setTimeCounters(driver, notSuspended, 4)

        cast(driver, me, mode = 1).error shouldBe null
        driver.bothPass()

        timeCounters(driver, myVision) shouldBe 6
        timeCounters(driver, theirVision) shouldBe 3
        timeCounters(driver, withCounter) shouldBe 3
        timeCounters(driver, bare) shouldBe 0
        timeCounters(driver, notSuspended) shouldBe 4
    }
})
