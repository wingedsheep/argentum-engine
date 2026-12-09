package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Smoldering Butcher (EVE #42) — {3}{B} Creature — Elemental Warrior 4/2.
 *
 *   Wither
 *
 * Its combat damage to a blocking creature arrives as -1/-1 counters.
 */
class SmolderingButcherScenarioTest : ScenarioTestBase() {

    init {
        test("combat damage to a blocker becomes -1/-1 counters") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Smoldering Butcher")
                .withCardOnBattlefield(2, "Enormous Baloth")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val baloth = game.findPermanent("Enormous Baloth")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Smoldering Butcher" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Enormous Baloth" to listOf("Smoldering Butcher"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("the 7/7 Baloth carries four -1/-1 counters and is now a 3/3") {
                game.state.getEntity(baloth)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 4
                game.state.projectedState.getPower(baloth) shouldBe 3
                game.state.projectedState.getToughness(baloth) shouldBe 3
            }
        }
    }
}
