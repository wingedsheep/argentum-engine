package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Dungrove Elder (M12 #171) — {2}{G} Creature — Treefolk * / *.
 *
 *   Hexproof
 *   Dungrove Elder's power and toughness are each equal to the number of Forests you control.
 */
class DungroveElderScenarioTest : ScenarioTestBase() {
    init {
        test("P/T counts only the Forests its controller controls") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Dungrove Elder")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(2, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val elder = game.findPermanent("Dungrove Elder")!!
            game.state.projectedState.getPower(elder) shouldBe 3
            game.state.projectedState.getToughness(elder) shouldBe 3
            game.state.projectedState.hasKeyword(elder, Keyword.HEXPROOF) shouldBe true
        }
    }
}
