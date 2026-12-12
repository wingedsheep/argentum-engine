package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Suspend X—{X}[cost]. X can't be 0." (CR 702.62a with CR 107.3d): X is announced as the special
 * action is taken, pays the cost's {X} and is the number of time counters.
 */
class SuspendXTest : FunSpec({

    val suspendX = card("Test Suspend X") {
        manaCost = "{3}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        oracleText = "Suspend X—{X}{G}{G}. X can't be 0."
        keywordAbility(KeywordAbility.suspendX("{X}{G}{G}"))
    }

    fun setup(vararg lands: String): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(suspendX, PredefinedTokens.Treasure))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        lands.forEach { driver.putLandOnBattlefield(me, it) }
        return Triple(driver, me, driver.putCardInHand(me, "Test Suspend X"))
    }

    fun GameTestDriver.offer(me: EntityId): LegalAction =
        legalActions(me).single { it.action is SuspendCardFromHand }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.untappedLands(me: EntityId): Int =
        getLands(me).count { state.getEntity(it)?.has<TappedComponent>() != true }

    test("the announced X pays the cost and is the number of time counters") {
        val (driver, me, card) = setup("Forest", "Forest", "Forest", "Forest", "Forest", "Forest")
        driver.submitSuccess(SuspendCardFromHand(me, card, xValue = 3))

        driver.getExile(me).contains(card) shouldBe true
        driver.timeCounters(card) shouldBe 3
        driver.state.getEntity(card)!!.has<SuspendedComponent>() shouldBe true
        driver.untappedLands(me) shouldBe 1
        driver.state.stack.isEmpty() shouldBe true
    }

    test("the offer carries the X range, and needs mana for X = 1") {
        val (driver, me, _) = setup("Forest", "Forest", "Forest", "Forest", "Forest")
        with(driver.offer(me)) {
            affordable shouldBe true
            hasXCost shouldBe true
            minX shouldBe 1
            maxAffordableX shouldBe 3
            manaCostString shouldBe "{X}{G}{G}"
        }
        val (poor, poorMe, poorCard) = setup("Forest", "Forest")
        poor.offer(poorMe).affordable shouldBe false
        poor.submitExpectFailure(SuspendCardFromHand(poorMe, poorCard))
    }

    test("the colored part of the cost must be payable beside X") {
        val (driver, me, card) = setup("Forest", "Mountain", "Mountain", "Mountain")
        driver.offer(me).affordable shouldBe false
        driver.submitExpectFailure(SuspendCardFromHand(me, card, xValue = 1))
    }

    test("X can't be 0, negative, or more than the mana pays for") {
        val (driver, me, card) = setup("Forest", "Forest", "Forest", "Forest")
        driver.submitExpectFailure(SuspendCardFromHand(me, card, xValue = 0))
        driver.submitExpectFailure(SuspendCardFromHand(me, card, xValue = -1))
        driver.submitExpectFailure(SuspendCardFromHand(me, card, xValue = 3))
        driver.getHand(me).contains(card) shouldBe true
        driver.untappedLands(me) shouldBe 4
        driver.submitSuccess(SuspendCardFromHand(me, card, xValue = 2))
        driver.timeCounters(card) shouldBe 2
    }

    test("an action without X asks for it before anything is paid") {
        val (driver, me, card) = setup("Forest", "Forest", "Forest", "Forest")
        driver.submit(SuspendCardFromHand(me, card))
        val decision = driver.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        decision.minValue shouldBe 1
        decision.maxValue shouldBe 2
        driver.untappedLands(me) shouldBe 4
        driver.getHand(me).contains(card) shouldBe true

        driver.submitDecision(me, NumberChosenResponse(decision.id, 1))
        driver.pendingDecision shouldBe null
        driver.timeCounters(card) shouldBe 1
        driver.untappedLands(me) shouldBe 1
        driver.state.priorityPlayerId shouldBe me
    }

    test("chosen mana sources must cover the announced X") {
        val (driver, me, card) = setup("Forest", "Forest", "Forest", "Mountain")
        val lands = driver.getLands(me)
        fun pay(count: Int, x: Int?) =
            SuspendCardFromHand(me, card, PaymentStrategy.Explicit(lands.take(count)), xValue = x)
        driver.submitExpectFailure(pay(4, null))
        driver.submitExpectFailure(pay(3, 2))
        driver.submitSuccess(pay(4, 2))
        driver.timeCounters(card) shouldBe 2
        driver.untappedLands(me) shouldBe 0
    }

    test("floating mana pays for X too") {
        val (driver, me, card) = setup("Forest")
        driver.giveMana(me, Color.GREEN, 3)
        driver.offer(me).maxAffordableX shouldBe 2
        driver.submitSuccess(SuspendCardFromHand(me, card, xValue = 2))
        driver.timeCounters(card) shouldBe 2
        driver.untappedLands(me) shouldBe 0
    }

    test("an X cost and a counter count from X go together") {
        shouldThrow<IllegalArgumentException> { KeywordAbility.Suspend(ManaCost.parse("{X}{G}"), 3) }
        shouldThrow<IllegalArgumentException> { KeywordAbility.Suspend(ManaCost.parse("{G}"), null) }
        KeywordAbility.suspendX("{X}{3}{U}").description shouldBe "Suspend X—{X}{3}{U}. X can't be 0."
        KeywordAbility.suspend("{U}", 4).description shouldBe "Suspend 4—{U}"
    }

    test("an absurd X is rejected instead of wrapping around to a cheap cost") {
        // A printed generic part is what wraps: {X}{3}{G} at Int.MAX_VALUE used to price as {G}.
        val generic = card("Test Suspend X Generic") {
            manaCost = "{3}{G}"
            typeLine = "Creature — Bear"
            power = 2
            toughness = 2
            oracleText = "Suspend X—{X}{3}{G}. X can't be 0."
            keywordAbility(KeywordAbility.suspendX("{X}{3}{G}"))
        }
        ManaCost.parse("{X}{3}{G}").withXAs(Int.MAX_VALUE).cmc shouldBeGreaterThan 1_000_000
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(generic))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putLandOnBattlefield(me, "Forest")
        val card = driver.putCardInHand(me, "Test Suspend X Generic")
        driver.submitExpectFailure(SuspendCardFromHand(me, card, xValue = Int.MAX_VALUE))
        driver.getHand(me).contains(card) shouldBe true
    }

    test("the offered maximum is an X the payment goes through for, Treasures counting once cracked") {
        val (driver, me, card) = setup("Forest", "Forest", "Forest")
        driver.putPermanentOnBattlefield(me, "Treasure")
        val offered = driver.offer(me).maxAffordableX!!
        offered shouldBe 1
        driver.submitSuccess(SuspendCardFromHand(me, card, xValue = offered))
        driver.timeCounters(card) shouldBe 1
    }
})
