package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Plagiarize (TOR #44) — {3}{U} Instant.
 *
 *   Until end of turn, if target player would draw a card, instead that player skips that draw and
 *   you draw a card.
 *
 * Covers the card's real use: cast in the opponent's upkeep, their draw-step draw becomes yours,
 * and the cards come off *your* library, not theirs.
 */
class PlagiarizeScenarioTest : ScenarioTestBase() {

    init {
        context("Plagiarize") {

            test("cast in the opponent's upkeep, it steals their draw-step draw") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Plagiarize")
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Hill Giant")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(2)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.BEGINNING, Step.UPKEEP)
                    .build()

                game.castSpellTargetingPlayer(1, "Plagiarize", 2).error shouldBe null
                game.resolveStack()
                val p1Hand = game.handSize(1)
                val p2Hand = game.handSize(2)
                val p1Library = game.state.getLibrary(game.player1Id).size
                val p2Library = game.state.getLibrary(game.player2Id).size

                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

                withClue("the opponent skipped their draw: hand and library unchanged") {
                    game.handSize(2) shouldBe p2Hand
                    game.state.getLibrary(game.player2Id).size shouldBe p2Library
                }
                withClue("Plagiarize's caster drew instead, from their own library") {
                    game.handSize(1) shouldBe p1Hand + 1
                    game.state.getLibrary(game.player1Id).size shouldBe p1Library - 1
                }
            }
        }
    }
}
