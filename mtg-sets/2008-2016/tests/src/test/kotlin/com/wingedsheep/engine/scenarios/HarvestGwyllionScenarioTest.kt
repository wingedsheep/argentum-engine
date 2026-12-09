package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Harvest Gwyllion (EVE #90) — {2}{W/B}{W/B} Creature — Hag 2/4.
 *
 *   Wither
 */
class HarvestGwyllionScenarioTest : ScenarioTestBase() {

    init {
        test("its combat damage to a blocker arrives as -1/-1 counters") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Harvest Gwyllion")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Harvest Gwyllion" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Harvest Gwyllion"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("the Giant carries two -1/-1 counters and is now a 1/1") {
                game.state.getEntity(giant)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
                game.state.projectedState.getPower(giant) shouldBe 1
                game.state.projectedState.getToughness(giant) shouldBe 1
            }
            withClue("the 2/4 Gwyllion survives the Giant's 3 damage") {
                game.isOnBattlefield("Harvest Gwyllion") shouldBe true
            }
        }
    }
}
