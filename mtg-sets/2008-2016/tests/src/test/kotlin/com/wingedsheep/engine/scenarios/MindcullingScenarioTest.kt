package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mindculling (NPH #39) — {5}{U} Sorcery.
 *
 *   You draw two cards and target opponent discards two cards.
 */
class MindcullingScenarioTest : ScenarioTestBase() {
    init {
        context("Mindculling") {
            test("caster draws two and the opponent discards two of their choice") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Mindculling")
                    .withLandsOnBattlefield(1, "Island", 6)
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(1, "Plains")
                    .withCardInHand(2, "Grizzly Bears")
                    .withCardInHand(2, "Hill Giant")
                    .withCardInHand(2, "Swamp")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpellTargetingPlayer(1, "Mindculling", 2)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                withClue("the opponent chooses what to discard") {
                    game.getPendingDecision()?.playerId shouldBe game.player2Id
                }
                val chosen = game.findCardsInHand(2, "Grizzly Bears") + game.findCardsInHand(2, "Swamp")
                game.selectCards(chosen).error shouldBe null
                game.resolveStack()

                game.handSize(1) shouldBe 2
                game.librarySize(1) shouldBe 1
                game.handSize(2) shouldBe 1
                game.isInHand(2, "Hill Giant") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Swamp") shouldBe true
            }
        }
    }
}
