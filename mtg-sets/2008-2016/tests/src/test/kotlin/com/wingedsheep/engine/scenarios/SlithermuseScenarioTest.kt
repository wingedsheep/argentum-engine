package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Slithermuse (MOR #50) — {2}{U}{U} Creature — Elemental 3/3
 *
 *   When this creature leaves the battlefield, choose an opponent. If that player has more cards in
 *   hand than you, draw cards equal to the difference.
 *   Evoke {3}{U}
 *
 * The opponent is chosen as the trigger resolves, after Slithermuse is already in the graveyard, so
 * this proves the resolution-scoped chosen opponent still feeds the hand-size count once the source
 * is gone — and that a smaller opposing hand draws nothing rather than a negative amount.
 */
class SlithermuseScenarioTest : ScenarioTestBase() {

    init {
        context("Slithermuse") {

            test("evoked, it draws the difference when the opponent holds more cards") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Slithermuse")
                    .withCardInHand(1, "Grizzly Bears")
                    // Exactly the evoke cost.
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withCardsInHand(2, "Grizzly Bears", 5)
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellWithAlternativeCost(1, "Slithermuse").error shouldBe null
                game.resolveStack()

                withClue("Slithermuse was sacrificed by evoke") {
                    game.isOnBattlefield("Slithermuse") shouldBe false
                    game.isInGraveyard(1, "Slithermuse") shouldBe true
                }
                withClue("opponent had 5 cards against your 1, so you drew 4") {
                    game.handSize(1) shouldBe 5
                    game.handSize(2) shouldBe 5
                }
            }

            test("draws nothing when the opponent has no more cards in hand than you") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Slithermuse")
                    .withCardsInHand(1, "Grizzly Bears", 3)
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withCardInHand(2, "Grizzly Bears")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellWithAlternativeCost(1, "Slithermuse").error shouldBe null
                game.resolveStack()

                withClue("Slithermuse left the battlefield") {
                    game.isInGraveyard(1, "Slithermuse") shouldBe true
                }
                withClue("opponent's 1 card is fewer than your 3 — no draw") {
                    game.handSize(1) shouldBe 3
                    game.librarySize(1) shouldBe 2
                }
            }
        }
    }
}
