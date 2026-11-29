package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Pride Guardian (M12 #31) — {W} Creature — Cat Monk 0/3.
 *
 *   Defender
 *   Whenever this creature blocks, you gain 3 life.
 */
class PrideGuardianScenarioTest : ScenarioTestBase() {
    init {
        context("Pride Guardian") {
            test("blocking gains its controller 3 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Pride Guardian")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Pride Guardian" to listOf("Grizzly Bears"))).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 23
            }
        }
    }
}
