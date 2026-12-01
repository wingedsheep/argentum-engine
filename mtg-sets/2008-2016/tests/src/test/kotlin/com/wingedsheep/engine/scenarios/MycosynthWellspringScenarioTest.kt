package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mycosynth Wellspring (NPH #145) — {2} Artifact.
 *
 *   When this artifact enters or is put into a graveyard from the battlefield, you may search your
 *   library for a basic land card, reveal it, put it into your hand, then shuffle.
 */
class MycosynthWellspringScenarioTest : ScenarioTestBase() {
    init {
        context("Mycosynth Wellspring") {
            test("entering fetches a basic land card into hand") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Mycosynth Wellspring")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardInLibrary(1, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Mycosynth Wellspring")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val plains = game.findCardsInLibrary(1, "Plains").single()
                game.answerYesNo(true)
                game.selectCards(listOf(plains))
                game.resolveStack()

                game.isInHand(1, "Plains") shouldBe true
            }

            test("being destroyed fetches another basic land card") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mycosynth Wellspring")
                    .withCardInHand(1, "Shatter")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardInLibrary(1, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val wellspring = game.findPermanent("Mycosynth Wellspring")!!
                val cast = game.castSpell(1, "Shatter", wellspring)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()
                game.isInGraveyard(1, "Mycosynth Wellspring") shouldBe true

                val forest = game.findCardsInLibrary(1, "Forest").single()
                game.answerYesNo(true)
                game.selectCards(listOf(forest))
                game.resolveStack()

                game.isInHand(1, "Forest") shouldBe true
            }
        }
    }
}
