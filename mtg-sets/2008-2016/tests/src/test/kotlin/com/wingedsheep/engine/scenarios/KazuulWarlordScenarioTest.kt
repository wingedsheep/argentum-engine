package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Kazuul Warlord (ZEN #134) — {4}{R} 3/3 Ally. "Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on each Ally creature you control."
 */
class KazuulWarlordScenarioTest : ScenarioTestBase() {
    init {
        test("its own arrival puts a counter on each Ally creature you control, not on non-Allies") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Kazuul Warlord")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Kazuul Warlord").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            fun counters(name: String) = game.state.getEntity(game.findPermanent(name)!!)
                ?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
            counters("Kazuul Warlord") shouldBe 1
            counters("Grizzly Bears") shouldBe 0
        }

        test("declining adds no counters") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Kazuul Warlord")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Kazuul Warlord").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Kazuul Warlord")!!) shouldBe 3
        }
    }
}
