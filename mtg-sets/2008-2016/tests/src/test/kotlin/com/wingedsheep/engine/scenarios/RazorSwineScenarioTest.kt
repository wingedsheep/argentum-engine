package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Razor Swine — 2/1 with first strike and infect. */
class RazorSwineScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.attackWithSwine(): EntityId {
        val swine = putCreatureOnBattlefield(player1, "Razor Swine").also { removeSummoningSickness(it) }
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(swine), player2).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
        return swine
    }

    fun GameTestDriver.counters(id: EntityId, type: CounterType): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    test("unblocked, it gives two poison counters, once, and no life loss") {
        val d = driver()
        d.attackWithSwine()
        d.declareNoBlockers(d.player2).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.counters(d.player2, CounterType.POISON) shouldBe 2
        d.assertLifeTotal(d.player2, 20)
    }

    // Giant Spider (2/4) is 0/2 by the time it deals regular damage. Without either keyword it would kill the Swine.
    test("blocked, its first-strike -1/-1 counters shrink the blocker before it deals damage") {
        val d = driver()
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")
        val swine = d.attackWithSwine()
        d.declareBlockers(d.player2, mapOf(spider to listOf(swine))).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.counters(spider, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
        d.state.projectedState.getPower(spider) shouldBe 0
        d.state.projectedState.getToughness(spider) shouldBe 2
        d.findPermanent(d.player1, "Razor Swine") shouldBe swine
        d.counters(d.player2, CounterType.POISON) shouldBe 0
    }
})
