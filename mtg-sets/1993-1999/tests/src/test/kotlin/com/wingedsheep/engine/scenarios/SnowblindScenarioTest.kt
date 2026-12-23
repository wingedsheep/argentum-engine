package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SnowblindScenarioTest : ScenarioTestBase() {
    init {
        test("switches snow counts on attack and leaves at least one toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(2, "Snowblind", "Grizzly Bears")
                .withLandsOnBattlefield(1, "Snow-Covered Forest", 1)
                .withLandsOnBattlefield(2, "Snow-Covered Plains", 3)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 1
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.projectedState.getPower(bear) shouldBe -1
            game.state.projectedState.getToughness(bear) shouldBe 1
        }

        test("counters change the toughness Y is measured against") {
            fun toughness(vararg counters: Pair<CounterType, Int>, lands: Int): Pair<Int?, Int?> {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(2, "Snowblind", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Snow-Covered Forest", lands)
                    .build()
                val bear = game.findPermanent("Grizzly Bears")!!
                game.state = game.state.updateEntity(bear) { it.with(CountersComponent(mapOf(*counters))) }
                return game.state.projectedState.getPower(bear) to game.state.projectedState.getToughness(bear)
            }
            // 4/4 with counters: Y is the smaller of 5 and 3.
            toughness(CounterType.PLUS_ONE_PLUS_ONE to 2, lands = 5) shouldBe (-1 to 1)
            toughness(CounterType.PLUS_ONE_PLUS_ONE to 2, lands = 2) shouldBe (2 to 2)
            // 1/1 with a counter: Y is 0, so the Aura can't finish it off.
            toughness(CounterType.MINUS_ONE_MINUS_ONE to 1, lands = 3) shouldBe (-2 to 1)
        }
    }
}
