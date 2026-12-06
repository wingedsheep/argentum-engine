package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Diminish (M11) — target creature has base power and toughness 1/1 until end of turn. */
class DiminishScenarioTest : ScenarioTestBase() {
    init {
        test("sets base power and toughness to 1/1 until end of turn") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Diminish")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(2, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpell(1, "Diminish", wurm).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(wurm) shouldBe 1
            game.state.projectedState.getToughness(wurm) shouldBe 1
        }
    }
}
