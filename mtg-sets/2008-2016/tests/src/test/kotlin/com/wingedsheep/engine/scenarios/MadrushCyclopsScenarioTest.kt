package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Madrush Cyclops (Alara Reborn #119) — {1}{B}{R}{G} Creature — Cyclops Warrior 3/4.
 *
 * "Creatures you control have haste."
 */
class MadrushCyclopsScenarioTest : ScenarioTestBase() {
    init {
        test("creatures you control have haste and can attack the turn they arrive") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Madrush Cyclops", summoningSickness = true)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = true)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!

            withClue("your creatures have haste; the opponent's don't") {
                game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
                game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe false
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Madrush Cyclops" to 2)).error shouldBe null
        }
    }
}
