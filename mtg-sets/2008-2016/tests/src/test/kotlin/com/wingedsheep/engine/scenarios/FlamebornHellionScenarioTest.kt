package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Flameborn Hellion (SOM #89, {5}{R}, Creature — Hellion 5/4).
 *
 *   Haste
 *   This creature attacks each combat if able.
 */
class FlamebornHellionScenarioTest : ScenarioTestBase() {
    init {
        test("the turn it arrives, haste makes it able to attack, so it must") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Flameborn Hellion", summoningSickness = true)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.execute(DeclareAttackers(game.player1Id, emptyMap())).error shouldNotBe null
            game.declareAttackers(mapOf("Flameborn Hellion" to 2)).error shouldBe null
        }
    }
}
