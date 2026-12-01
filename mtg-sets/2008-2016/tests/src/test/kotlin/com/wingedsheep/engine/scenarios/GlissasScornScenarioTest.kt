package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Glissa's Scorn (NPH #110) — {1}{G} Instant.
 *
 *   Destroy target artifact. Its controller loses 1 life.
 */
class GlissasScornScenarioTest : ScenarioTestBase() {
    init {
        context("Glissa's Scorn") {
            test("destroys the artifact and its controller loses 1 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Glissa's Scorn")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardOnBattlefield(2, "Ornithopter")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val thopter = game.findPermanent("Ornithopter")!!
                val cast = game.castSpell(1, "Glissa's Scorn", thopter)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isInGraveyard(2, "Ornithopter") shouldBe true
                withClue("the artifact's controller loses the life, not the caster") {
                    game.getLifeTotal(2) shouldBe 19
                    game.getLifeTotal(1) shouldBe 20
                }
            }
        }
    }
}
