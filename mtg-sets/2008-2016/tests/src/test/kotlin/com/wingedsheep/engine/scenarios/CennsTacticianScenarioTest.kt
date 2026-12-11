package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.CennsTactician
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Cenn's Tactician (MOR #5) — "Each creature you control with a +1/+1 counter on it can block an
 * additional creature each combat."
 *
 * The block allowance is filtered by a counter predicate and scoped to its controller's creatures,
 * and it stacks per Tactician (2008-04-01 ruling).
 */
class CennsTacticianScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(CennsTactician))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.giveCounter(id: EntityId) {
        replaceState(state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
        })
    }

    test("only creatures you control with a +1/+1 counter get the extra block") {
        val d = driver()
        val p1 = d.player1
        val p2 = d.getOpponent(p1)
        d.putCreatureOnBattlefield(p2, "Cenn's Tactician")
        val countered = d.putCreatureOnBattlefield(p2, "Grizzly Bears").also { d.giveCounter(it) }
        val plain = d.putCreatureOnBattlefield(p2, "Grizzly Bears")
        val opposing = d.putCreatureOnBattlefield(p1, "Grizzly Bears").also { d.giveCounter(it) }

        val projected = d.state.projectedState
        withClue("countered creature you control") { projected.getAdditionalBlockCount(countered) shouldBe 1 }
        withClue("no counter") { projected.getAdditionalBlockCount(plain) shouldBe 0 }
        withClue("opponent's countered creature") { projected.getAdditionalBlockCount(opposing) shouldBe 0 }
    }

    test("two Tacticians stack: a countered creature blocks three attackers but not four") {
        fun blockWith(attackerCount: Int): String? {
            val d = driver()
            val p1 = d.player1
            val p2 = d.getOpponent(p1)
            val bears = (1..attackerCount).map {
                d.putCreatureOnBattlefield(p1, "Grizzly Bears").also { id -> d.removeSummoningSickness(id) }
            }
            d.putCreatureOnBattlefield(p2, "Cenn's Tactician")
            d.putCreatureOnBattlefield(p2, "Cenn's Tactician")
            val blocker = d.putCreatureOnBattlefield(p2, "Grizzly Bears").also { d.giveCounter(it) }
            d.state.projectedState.getAdditionalBlockCount(blocker) shouldBe 2

            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(p1, bears, p2).outcome shouldBe Outcome.Done
            d.bothPass()
            return d.declareBlockers(p2, mapOf(blocker to bears)).error
        }
        withClue("1 + 2 blocks") { blockWith(3) shouldBe null }
        withClue("four exceeds 1 + 2") { blockWith(4) shouldNotBe null }
    }
})
