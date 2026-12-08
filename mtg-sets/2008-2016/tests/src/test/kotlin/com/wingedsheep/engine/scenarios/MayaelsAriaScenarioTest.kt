package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Mayael's Aria (ARB) — at the beginning of your upkeep, three thresholds checked in order on
 * resolution: power 5+ puts a +1/+1 counter on each creature you control, then power 10+ gains
 * 10 life, then power 20+ wins the game. Each later check sees the counters the first one added.
 */
class MayaelsAriaScenarioTest : ScenarioTestBase() {

    private fun TestGame.plusOneCounters(name: String): Int =
        state.getEntity(findPermanent(name)!!)?.get<CountersComponent>()
            ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    private fun TestGame.setPlusOneCounters(name: String, count: Int) {
        val id = findPermanent(name)!!
        state = state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, count)) }
    }

    private fun aria(wurmCounters: Int?) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Mayael's Aria")
        .apply { if (wurmCounters != null) withCardOnBattlefield(1, "Craw Wurm") }   // 6/4
        .withCardOnBattlefield(1, "Grizzly Bears")                                     // 2/2
        .withCardOnBattlefield(2, "Hill Giant")                                        // opponent's
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.BEGINNING, Step.UNTAP)
        .build()
        .also { game -> if (wurmCounters != null && wurmCounters > 0) game.setPlusOneCounters("Craw Wurm", wurmCounters) }

    init {
        test("no creature with power 5 or greater: nothing happens") {
            val game = aria(wurmCounters = null)
            val life = game.getLifeTotal(1)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.plusOneCounters("Grizzly Bears") shouldBe 0
            game.getLifeTotal(1) shouldBe life
            game.state.gameOver shouldBe false
        }

        test("power 5+ puts a counter on each creature you control, but not the opponent's") {
            val game = aria(wurmCounters = 0)   // Craw Wurm 6/4
            val life = game.getLifeTotal(1)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.plusOneCounters("Craw Wurm") shouldBe 1
            game.plusOneCounters("Grizzly Bears") shouldBe 1
            game.plusOneCounters("Hill Giant") shouldBe 0
            game.getLifeTotal(1) shouldBe life   // 7 power, below 10
            game.state.gameOver shouldBe false
        }

        test("a 9-power creature gets its counter first, then reaches 10 and gains 10 life") {
            val game = aria(wurmCounters = 3)   // Craw Wurm 9/7
            val life = game.getLifeTotal(1)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.plusOneCounters("Craw Wurm") shouldBe 4
            game.getLifeTotal(1) shouldBe life + 10
            game.state.gameOver shouldBe false
        }

        test("a 19-power creature reaches 20 after its counter and you win the game") {
            val game = aria(wurmCounters = 13)  // Craw Wurm 19/17
            val life = game.getLifeTotal(1)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe life + 10
            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player1Id
        }
    }
}
