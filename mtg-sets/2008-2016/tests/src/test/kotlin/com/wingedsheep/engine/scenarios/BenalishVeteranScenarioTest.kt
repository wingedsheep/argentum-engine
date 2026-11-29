package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Benalish Veteran (M12 #10) — {2}{W} Creature — Human Soldier 2/2.
 *
 *   Whenever this creature attacks, it gets +1/+1 until end of turn.
 */
class BenalishVeteranScenarioTest : ScenarioTestBase() {
    init {
        test("attacking makes it a 3/3 that deals 3 combat damage") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Benalish Veteran")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val veteran = game.findPermanent("Benalish Veteran")!!
            game.state.projectedState.getPower(veteran) shouldBe 2

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Benalish Veteran" to 2)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(veteran) shouldBe 3
            game.state.projectedState.getToughness(veteran) shouldBe 3

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
