package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.Timebender
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Timebender — {U} Creature — Human Wizard 1/1 (Planar Chaos #50).
 *
 * "Morph {U}. When this creature is turned face up, choose one — • Remove two time counters from
 * target permanent or suspended card. • Put two time counters on target permanent with a time
 * counter on it or suspended card."
 *
 * Covers the cross-zone target (a suspended card in exile), removal emptying a suspended card's
 * pile firing suspend's cast trigger right away, and the add mode's "with a time counter on it"
 * restriction on permanents.
 */
class TimebenderScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Timebender, AncestralVision))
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

    /** Casts Timebender face down, resolves it, and turns it face up for {U}. */
    fun flipTimebender(driver: GameTestDriver, me: EntityId) {
        val bender = driver.putCardInHand(me, "Timebender")
        driver.giveColorlessMana(me, 3)
        driver.submit(CastSpell(me, bender, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
        driver.bothPass()
        driver.giveMana(me, Color.BLUE, 1)
        driver.submit(TurnFaceUp(playerId = me, sourceId = bender, paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
    }

    fun chooseMode(driver: GameTestDriver, player: EntityId, labelStart: String) {
        val decision = driver.state.pendingDecision as ChooseOptionDecision
        val index = decision.options.indexOfFirst { it.startsWith(labelStart) }
        driver.submitDecision(player, OptionChosenResponse(decision.id, index)).error shouldBe null
    }

    fun suspendVision(driver: GameTestDriver, me: EntityId): EntityId {
        val vision = driver.putCardInHand(me, "Ancestral Vision")
        driver.giveMana(me, Color.BLUE, 1)
        driver.submitSuccess(SuspendCardFromHand(me, vision))
        return vision
    }

    test("removing a suspended card's last two time counters lets its owner cast it right away") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        setTimeCounters(driver, vision, 2)

        flipTimebender(driver, me)
        chooseMode(driver, me, "Remove")
        driver.submitTargetSelection(me, listOf(vision)).error shouldBe null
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

    test("putting two time counters on a suspended card delays it") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val vision = suspendVision(driver, me)
        timeCounters(driver, vision) shouldBe 4

        flipTimebender(driver, me)
        chooseMode(driver, me, "Put")
        driver.submitTargetSelection(me, listOf(vision)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, vision) shouldBe 6
        driver.state.stack.isEmpty() shouldBe true
    }

    test("putting counters needs a permanent that already has a time counter on it") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val ticking = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, ticking, 1)
        val bare = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        flipTimebender(driver, me)
        chooseMode(driver, me, "Put")
        val legal = (driver.state.pendingDecision as ChooseTargetsDecision).legalTargets[0].orEmpty()
        legal shouldContain ticking
        legal shouldNotContain bare
        driver.submitTargetSelection(me, listOf(ticking)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, ticking) shouldBe 3
    }

    test("removing from a permanent with fewer than two time counters takes what is there") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        setTimeCounters(driver, bears, 1)

        flipTimebender(driver, me)
        chooseMode(driver, me, "Remove")
        driver.submitTargetSelection(me, listOf(bears)).error shouldBe null
        driver.bothPass()

        timeCounters(driver, bears) shouldBe 0
    }
})
