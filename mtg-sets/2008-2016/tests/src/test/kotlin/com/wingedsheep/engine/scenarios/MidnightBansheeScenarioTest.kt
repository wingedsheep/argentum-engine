package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Midnight Banshee (SHM #72) — {3}{B}{B}{B} Creature — Spirit 5/5.
 * "Wither
 *  At the beginning of your upkeep, put a -1/-1 counter on each nonblack creature."
 */
class MidnightBansheeScenarioTest : ScenarioTestBase() {

    init {
        test("at its controller's upkeep every nonblack creature, on both sides, gets a -1/-1 counter") {
            var builder = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Midnight Banshee")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Drudge Skeletons")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Black Knight")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(5) { builder = builder.withCardInLibrary(1, "Swamp") }
            repeat(5) { builder = builder.withCardInLibrary(2, "Swamp") }
            val game = builder.build()

            game.state.projectedState.hasKeyword(game.findPermanent("Midnight Banshee")!!, Keyword.WITHER) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            fun counters(name: String) = game.state.getEntity(game.findPermanent(name)!!)
                ?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

            withClue("nonblack creatures, yours and the opponent's") {
                counters("Grizzly Bears") shouldBe 1
                counters("Hill Giant") shouldBe 1
            }
            withClue("black creatures, the Banshee included, are spared") {
                counters("Midnight Banshee") shouldBe 0
                counters("Drudge Skeletons") shouldBe 0
                counters("Black Knight") shouldBe 0
            }
        }
    }
}
