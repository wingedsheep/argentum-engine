package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SteelPlumeMarshalScenarioTest : ScenarioTestBase() {
    init {
        test("only other attacking flyers get +2/+2 and the bonus lasts until end of turn") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Steel-Plume Marshal", summoningSickness = false)
                .withCardOnBattlefield(1, "Suntail Hawk", summoningSickness = false)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(1, "Wind Drake", summoningSickness = false)
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            fun stats(name: String): Pair<Int?, Int?> {
                val id = game.findPermanent(name)!!
                val projected = game.state.projectedState
                return projected.getPower(id) to projected.getToughness(id)
            }

            game.declareAttackers(
                mapOf("Steel-Plume Marshal" to 2, "Suntail Hawk" to 2, "Grizzly Bears" to 2)
            ).error shouldBe null
            game.resolveStack()

            stats("Steel-Plume Marshal") shouldBe (3 to 3)
            stats("Suntail Hawk") shouldBe (3 to 3)
            stats("Grizzly Bears") shouldBe (2 to 2)
            stats("Wind Drake") shouldBe (2 to 2)

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 12
            stats("Suntail Hawk") shouldBe (3 to 3)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            stats("Suntail Hawk") shouldBe (1 to 1)
        }
    }
}
