package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Darksteel Relic (NPH #134) — {0} Artifact.
 *
 *   Indestructible
 */
class DarksteelRelicScenarioTest : ScenarioTestBase() {
    init {
        context("Darksteel Relic") {
            test("survives a destroy effect") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Shatter")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardOnBattlefield(2, "Darksteel Relic")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val relic = game.findPermanent("Darksteel Relic")!!
                val cast = game.castSpell(1, "Shatter", relic)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isOnBattlefield("Darksteel Relic") shouldBe true
                game.isInGraveyard(1, "Shatter") shouldBe true
            }
        }
    }
}
