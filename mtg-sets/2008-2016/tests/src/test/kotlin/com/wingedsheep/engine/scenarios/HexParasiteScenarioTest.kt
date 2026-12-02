package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.HexParasite
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Hex Parasite (NPH #137) — {X}{B/P}: Remove up to X counters from target permanent. For each
 * counter removed this way, this creature gets +1/+0 until end of turn.
 */
class HexParasiteScenarioTest : FunSpec({
    val relicDef = card("Test Relic") { manaCost = "{2}"; typeLine = "Artifact" }

    class Board(val d: GameTestDriver, val parasite: EntityId, val relic: EntityId) {
        fun counters(type: CounterType) = d.state.getEntity(relic)?.get<CountersComponent>()?.getCount(type) ?: 0
        fun power() = d.state.projectedState.getPower(parasite)
        fun activate(x: Int, target: EntityId = relic) {
            val offer = d.legalActions(d.player1).single { (it.action as? ActivateAbility)?.sourceId == parasite }
            offer.maxAffordableX shouldBe 3
            d.submit(
                (offer.action as ActivateAbility).copy(targets = listOf(ChosenTarget.Permanent(target)), xValue = x)
            ).error shouldBe null
            d.bothPass()
        }
        fun answer(n: Int) {
            val ask = d.state.pendingDecision as ChooseNumberDecision
            d.submitDecision(ask.playerId, NumberChosenResponse(ask.id, n)).error shouldBe null
        }
    }

    fun board(counters: Map<CounterType, Int>): Board {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.registerCards(listOf(HexParasite, relicDef))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(3) { d.putPermanentOnBattlefield(d.player1, "Forest") }
        val parasite = d.putCreatureOnBattlefield(d.player1, "Hex Parasite")
        val target = d.putPermanentOnBattlefield(d.player2, "Test Relic")
        d.addComponent(target, CountersComponent(counters))
        return Board(d, parasite, target)
    }

    test("removes across kinds within X, and grows by what came off until end of turn") {
        val b = board(mapOf(CounterType.CHARGE to 2, CounterType.OIL to 2))
        b.activate(3)
        b.d.getLifeTotal(b.d.player1) shouldBe 18
        b.answer(2)
        b.answer(1)
        b.counters(CounterType.CHARGE) shouldBe 0
        b.counters(CounterType.OIL) shouldBe 1
        b.power() shouldBe 4

        b.d.passPriorityUntil(Step.UPKEEP)
        b.power() shouldBe 1
    }

    test("an X past the counters there only pays for the counters removed") {
        val b = board(mapOf(CounterType.CHARGE to 1))
        b.activate(3)
        b.answer(1)
        b.power() shouldBe 2
    }

    test("removing none is allowed and gives no bonus") {
        val b = board(mapOf(CounterType.CHARGE to 2))
        b.activate(3)
        b.answer(0)
        b.counters(CounterType.CHARGE) shouldBe 2
        b.power() shouldBe 1
    }

    test("it can eat its own +1/+1 counters") {
        val b = board(emptyMap())
        b.d.addComponent(b.parasite, CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2)))
        b.activate(3, target = b.parasite)
        b.answer(2)
        b.power() shouldBe 3
    }
})
