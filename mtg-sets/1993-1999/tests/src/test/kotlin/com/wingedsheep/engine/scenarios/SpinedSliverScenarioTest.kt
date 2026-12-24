package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.sth.cards.SpinedSliver
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Spined Sliver (STH #130) — "Whenever a Sliver becomes blocked, that Sliver gets +1/+1 until end of
 * turn for each creature blocking it."
 */
class SpinedSliverScenarioTest : FunSpec({
    val cards = TestCards.all + SpinedSliver

    fun driver() = GameTestDriver().apply {
        registerCards(cards)
        initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
    }

    test("the blocked Sliver gets the bonus for each blocker, even under an opponent's Spined Sliver") {
        val d = driver()
        val blocked = d.putCreatureOnBattlefield(d.player1, "Metallic Sliver")
        d.removeSummoningSickness(blocked)
        val spined = d.putCreatureOnBattlefield(d.player2, "Spined Sliver")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val giant = d.putCreatureOnBattlefield(d.player2, "Hill Giant")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(blocked), d.player2).error shouldBe null
        d.bothPass()
        d.declareBlockers(d.player2, mapOf(bears to listOf(blocked), giant to listOf(blocked))).error shouldBe null
        d.stackSize shouldBe 1
        d.bothPass()

        d.state.projectedState.getPower(blocked) shouldBe 3
        d.state.projectedState.getToughness(blocked) shouldBe 3
        d.state.projectedState.getPower(spined) shouldBe 2
    }

    test("a blocked creature that isn't a Sliver gets nothing") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Spined Sliver")
        val attacker = d.putCreatureOnBattlefield(d.player1, "Hill Giant")
        d.removeSummoningSickness(attacker)
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), d.player2).error shouldBe null
        d.bothPass()
        d.declareBlockers(d.player2, mapOf(bears to listOf(attacker))).error shouldBe null
        d.stackSize shouldBe 0
    }
})
