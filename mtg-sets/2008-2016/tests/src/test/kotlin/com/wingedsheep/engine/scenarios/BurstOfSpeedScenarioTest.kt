package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Burst of Speed (M10) — creatures you control gain haste until end of turn. */
class BurstOfSpeedScenarioTest : ScenarioTestBase() {
    init {
        test("a summoning-sick creature gains haste and can attack; the opponent's creatures don't") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = true)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Burst of Speed")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.castSpell(1, "Burst of Speed").error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
            game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe false

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        }
    }
}
