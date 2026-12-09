package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Lich's Mirror — "If you would lose the game, instead shuffle your hand, your graveyard, and all
 * permanents you own into your library, then draw seven cards and your life total becomes 20."
 * The loss routes themselves are pinned by the engine's GameLossReplacementTest; this proves the
 * printed card's reset, for a life loss and for a draw from an empty library.
 */
class LichsMirrorScenarioTest : ScenarioTestBase() {

    init {
        context("Lich's Mirror") {
            test("a lethal Lightning Bolt resets hand, graveyard and permanents into a fresh seven at 20 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Lich's Mirror")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Hill Giant")
                    .withCardInHand(1, "Hill Giant")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(1, "Forest")
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withLifeTotal(1, 2)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
                game.resolveStack()

                game.state.gameOver shouldBe false
                game.getLifeTotal(1) shouldBe 20
                // 9 cards in all: 2 permanents + 2 in hand + 2 in graveyard + 3 in library.
                game.handSize(1) shouldBe 7
                game.librarySize(1) shouldBe 2
                game.graveyardSize(1) shouldBe 0
                game.findPermanent("Lich's Mirror") shouldBe null
                game.findPermanent("Grizzly Bears") shouldBe null
            }

            test("drawing from an empty library is replaced too") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Lich's Mirror")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Hill Giant")
                    .withCardInHand(1, "Hill Giant")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInGraveyard(1, "Savannah Lions")
                    .withCardInHand(2, "Ancestral Recall")
                    .withLandsOnBattlefield(2, "Island", 1)
                    .withLifeTotal(1, 5)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.librarySize(1) shouldBe 0
                game.castSpellTargetingPlayer(2, "Ancestral Recall", 1).error shouldBe null
                game.resolveStack()

                game.state.gameOver shouldBe false
                game.getLifeTotal(1) shouldBe 20
                // 7 cards in all: 2 permanents + 2 in hand + 3 in graveyard, so the fresh seven empties
                // the library again — and the game goes on, since no draw from it was attempted.
                game.handSize(1) shouldBe 7
                game.librarySize(1) shouldBe 0
                game.graveyardSize(1) shouldBe 0
                game.findPermanent("Lich's Mirror") shouldBe null
            }
        }
    }
}
