package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.exo.cards.HighGround
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ForiysianInterceptor
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Foriysian Interceptor (TSP #18) — "Flash. Defender. This creature can block an additional
 * creature each combat."
 *
 * Covers the block limit (two, not three), the 2006-09-25 ruling that another extra-block effect
 * is cumulative, and the flash line: cast after attackers are declared, then blocking two of them.
 */
class ForiysianInterceptorScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ForiysianInterceptor, HighGround))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** Player 1 attacks player 2 with [count] Grizzly Bears; stops in the declare-attackers step. */
    fun GameTestDriver.attackWithBears(count: Int): List<EntityId> {
        val bears = (1..count).map {
            putCreatureOnBattlefield(player1, "Grizzly Bears").also { id -> removeSummoningSickness(id) }
        }
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, bears, getOpponent(player1)).outcome shouldBe Outcome.Done
        return bears
    }

    test("blocks two attackers but not three") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val interceptor = d.putCreatureOnBattlefield(p2, "Foriysian Interceptor")
        val bears = d.attackWithBears(3)
        d.bothPass()

        withClue("one additional creature means two in total") {
            d.declareBlockers(p2, mapOf(interceptor to bears)).error shouldNotBe null
        }
        d.declareBlockers(p2, mapOf(interceptor to bears.take(2))).error shouldBe null
    }

    test("another extra-block effect is cumulative") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val interceptor = d.putCreatureOnBattlefield(p2, "Foriysian Interceptor")
        d.putPermanentOnBattlefield(p2, "High Ground")
        val bears = d.attackWithBears(3)
        d.bothPass()

        d.declareBlockers(p2, mapOf(interceptor to bears)).error shouldBe null
    }

    test("flashed in after attackers are declared, it blocks two of them") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val card = d.putCardInHand(p2, "Foriysian Interceptor")
        val bears = d.attackWithBears(2)

        d.passPriority(d.player1)
        d.giveColorlessMana(p2, 3)
        d.giveMana(p2, Color.WHITE, 1)
        d.castSpell(p2, card).outcome shouldBe Outcome.Done
        d.bothPass() // resolve the Interceptor

        val interceptor = d.findPermanent(p2, "Foriysian Interceptor")
        interceptor shouldNotBe null
        d.state.step shouldBe Step.DECLARE_ATTACKERS
        d.bothPass() // advance to declare blockers

        d.declareBlockers(p2, mapOf(interceptor!! to bears)).error shouldBe null
    }
})
