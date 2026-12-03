package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Tangle Mantis (MBS #91) — {2}{G}{G} Creature — Insect, 3/4.
 *
 * "Trample"
 */
class TangleMantisScenarioTest : ScenarioTestBase() {
    init {
        test("is a 3/4 with trample") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Tangle Mantis")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val mantis = game.findPermanent("Tangle Mantis")!!
            game.state.projectedState.getPower(mantis) shouldBe 3
            game.state.projectedState.getToughness(mantis) shouldBe 4
            game.state.projectedState.hasKeyword(mantis, Keyword.TRAMPLE) shouldBe true
        }
    }
}
