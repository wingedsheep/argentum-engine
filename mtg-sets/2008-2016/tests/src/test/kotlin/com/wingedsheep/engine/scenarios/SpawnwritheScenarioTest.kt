package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spawnwrithe (SHM #129) — {2}{G} Creature — Elemental 2/2, trample.
 * "Whenever this creature deals combat damage to a player, create a token that's a copy of this
 * creature."
 */
class SpawnwritheScenarioTest : ScenarioTestBase() {

    init {
        test("combat damage to a player creates a token copy of it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Spawnwrithe")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Spawnwrithe" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            val writhes = game.findPermanents("Spawnwrithe")
            withClue("the original plus one token copy") { writhes.size shouldBe 2 }
            writhes.forEach { game.state.projectedState.hasKeyword(it, Keyword.TRAMPLE) shouldBe true }
        }
    }
}
