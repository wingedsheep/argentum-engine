package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Disorient (M10) — target creature gets -7/-0 until end of turn. */
class DisorientScenarioTest : ScenarioTestBase() {
    init {
        test("target creature gets -7/-0") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardInHand(1, "Disorient")
                .withLandsOnBattlefield(1, "Island", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpell(1, "Disorient", wurm).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(wurm) shouldBe -1
            game.state.projectedState.getToughness(wurm) shouldBe 4
        }
    }
}
