package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.BodyDouble
import com.wingedsheep.mtg.sets.definitions.plc.cards.Chronozoa
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chronozoa (PLC #37) — "Flying. Vanishing 3. When this creature dies, if it had no time counters
 * on it, create two tokens that are copies of it."
 */
class ChronozoaScenarioTest : FunSpec({

    val kill = card("Chronozoa Test Kill") {
        manaCost = "{B}"; typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Chronozoa, BodyDouble, kill))
        initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.settle() { while (stackSize > 0 && state.pendingDecision == null) bothPass() }

    fun GameTestDriver.castChronozoa(): EntityId {
        giveMana(player1, Color.BLUE, 4)
        val id = putCardInHand(player1, "Chronozoa")
        castSpell(player1, id).error shouldBe null
        bothPass()
        return id
    }

    fun GameTestDriver.destroy(victim: EntityId) {
        giveMana(player1, Color.BLACK, 1)
        castSpell(player1, putCardInHand(player1, kill.name), listOf(victim)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.timeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** As though every time counter had been removed, with vanishing's sacrifice already dealt with. */
    fun GameTestDriver.emptyTimeCounters(id: EntityId) = addComponent(id, CountersComponent())

    fun GameTestDriver.tokens(): List<EntityId> =
        getPermanents(player1).filter { state.getEntity(it)?.has<TokenComponent>() == true }

    fun GameTestDriver.shouldHaveChronozoaTokens(count: Int) {
        val tokens = tokens()
        tokens shouldHaveSize count
        tokens.forEach { getCardName(it) shouldBe "Chronozoa" }
    }

    test("vanishing away makes two Chronozoas that each enter with three time counters") {
        val d = driver()
        val original = d.castChronozoa()
        d.timeCounters(original) shouldBe 3

        repeat(3) {
            d.passPriorityUntil(Step.END)
            d.passPriorityUntil(Step.UPKEEP, d.player1)
            d.settle()
        }

        d.getGraveyard(d.player1) shouldContain original
        d.shouldHaveChronozoaTokens(2)
        d.tokens().forEach {
            d.timeCounters(it) shouldBe 3
            d.state.projectedState.hasKeyword(it, Keyword.FLYING) shouldBe true
            d.state.projectedState.getPower(it) shouldBe 3
        }
    }

    test("dying with time counters on it makes nothing") {
        val d = driver()
        val original = d.castChronozoa()
        d.destroy(original)
        d.settle()

        d.getGraveyard(d.player1) shouldContain original
        d.tokens().shouldBeEmpty()
    }

    test("destroyed with no time counters left, it still makes two") {
        val d = driver()
        val original = d.castChronozoa()
        d.emptyTimeCounters(original)
        d.destroy(original)
        d.settle()
        d.shouldHaveChronozoaTokens(2)
    }

    test("a token copy that dies with no time counters makes two more") {
        val d = driver()
        val original = d.castChronozoa()
        d.emptyTimeCounters(original)
        d.destroy(original)
        d.settle()

        val first = d.tokens().first()
        d.emptyTimeCounters(first)
        d.destroy(first)
        d.settle()
        d.shouldHaveChronozoaTokens(3)
    }

    test("Body Double that died as a copy of Chronozoa makes two Chronozoas") {
        val d = driver()
        val buried = d.putCardInGraveyard(d.player2, "Chronozoa")
        d.giveMana(d.player1, Color.BLUE, 5)
        val double = d.putCardInHand(d.player1, "Body Double")
        d.castSpell(d.player1, double).error shouldBe null
        d.bothPass()
        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.submitCardSelection(d.player1, listOf(buried)).error shouldBe null
        d.timeCounters(double) shouldBe 3

        d.emptyTimeCounters(double)
        d.destroy(double)
        d.settle()
        d.shouldHaveChronozoaTokens(2)
    }
})
