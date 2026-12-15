package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.Timecrafting
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Timecrafting — {X}{R} Instant (Planar Chaos #109).
 *
 * "Choose one — • Remove X time counters from target permanent or suspended card. • Put X time
 * counters on target permanent with a time counter on it or suspended card."
 *
 * Covers X reaching each mode's counter count, removal clamping to what is there (and emptying a
 * suspended card's pile firing suspend's cast trigger), and the put mode's "with a time counter on
 * it" restriction on permanents.
 */
class TimecraftingScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Timecrafting, AncestralVision))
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

    /** Casts Timecrafting for [x], choosing [mode] (0 = remove, 1 = put) aimed at [target]. */
    fun cast(driver: GameTestDriver, me: EntityId, x: Int, mode: Int, target: ChosenTarget): ExecutionResult {
        val spell = driver.putCardInHand(me, "Timecrafting")
        driver.giveMana(me, Color.RED, 1)
        if (x > 0) driver.giveColorlessMana(me, x)
        val targets = listOf(target)
        return driver.submit(
            CastSpell(
                me,
                spell,
                targets,
                paymentStrategy = PaymentStrategy.FromPool,
                chosenModes = listOf(mode),
                modeTargetsOrdered = listOf(targets),
                xValue = x,
            )
        )
    }

    test("removes X time counters from a suspended card in exile") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        timeCounters(driver, vision) shouldBe 4

        cast(driver, me, x = 3, mode = 0, target = ChosenTarget.Card(vision, me, Zone.EXILE)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 1
        driver.getExile(me).contains(vision) shouldBe true
        driver.state.stack.isEmpty() shouldBe true
    }

    test("X larger than the pile removes every counter and suspend's cast trigger fires right away") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        setTimeCounters(driver, vision, 2)

        cast(driver, me, x = 5, mode = 0, target = ChosenTarget.Card(vision, me, Zone.EXILE)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 0
        driver.state.stack.size shouldBe 1
        driver.state.getEntity(driver.state.stack.single())
            ?.get<TriggeredAbilityOnStackComponent>()?.sourceId shouldBe vision
    }

    test("puts X time counters on a permanent that already has one") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, bears, 1)

        cast(driver, me, x = 2, mode = 1, target = ChosenTarget.Permanent(bears)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, bears) shouldBe 3
    }

    test("puts X time counters on a suspended card") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)

        cast(driver, me, x = 3, mode = 1, target = ChosenTarget.Card(vision, me, Zone.EXILE)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 7
    }

    test("the put mode cannot target a permanent without a time counter") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val bare = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        cast(driver, me, x = 2, mode = 1, target = ChosenTarget.Permanent(bare)).error shouldNotBe null
    }
})
