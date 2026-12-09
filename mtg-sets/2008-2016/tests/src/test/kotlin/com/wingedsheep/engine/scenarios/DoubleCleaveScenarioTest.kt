package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Double Cleave (EVE #135) — {1}{R/W} Instant.
 *
 *   Target creature gains double strike until end of turn.
 */
class DoubleCleaveScenarioTest : ScenarioTestBase() {

    init {
        test("an attacker given double strike deals its combat damage twice") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Double Cleave")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

            game.castSpell(1, "Double Cleave", bears).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
