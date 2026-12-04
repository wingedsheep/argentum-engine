package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Clone Shell (SOM #143) — {5} Artifact Creature — Shapeshifter 2/2.
 *
 *   Imprint — When this creature enters, look at the top four cards of your library, exile one face
 *   down, then put the rest on the bottom of your library in any order.
 *   When this creature dies, turn the exiled card face up. If it's a creature card, put it onto the
 *   battlefield under your control.
 *
 * Pins the face-down linked exile surviving the Shell's death: the dies trigger reads the pile of a
 * source that has already left, turns the card face up, and moves it only if it's a creature card —
 * a noncreature card stays exiled, face up (the 2020-08-07 ruling).
 */
class CloneShellScenarioTest : ScenarioTestBase() {

    init {
        context("Clone Shell") {

            fun newGame() = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Clone Shell")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun libraryCard(game: TestGame, name: String): EntityId =
                game.findCardsInLibrary(1, name).single()

            fun isFaceDown(game: TestGame, id: EntityId): Boolean =
                game.state.getEntity(id)?.has<FaceDownComponent>() == true

            /** Cast the Shell and imprint [name] from the top four. Returns the imprinted card. */
            fun castAndImprint(game: TestGame, name: String): EntityId {
                val cast = game.castSpell(1, "Clone Shell")
                withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack() // Shell enters → imprint pauses for the pick

                val pick = libraryCard(game, name)
                withClue("the imprint asks which card to exile") { game.hasPendingDecision() shouldBe true }
                game.selectCards(listOf(pick))
                if (game.state.pendingDecision is ReorderLibraryDecision) game.keepLibraryOrder()
                game.resolveStack()
                return pick
            }

            fun murderShell(game: TestGame) {
                val shell = game.findPermanent("Clone Shell")!!
                val murder = game.castSpell(1, "Murder", shell)
                withClue("Murder should be cast: ${murder.error}") { murder.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack() // Murder resolves, the Shell dies, its trigger resolves
                if (game.state.stack.isNotEmpty()) game.resolveStack()
            }

            test("imprints a card face down, linked to the Shell, and bottoms the rest") {
                val game = newGame()
                val bears = castAndImprint(game, "Grizzly Bears")

                val shell = game.findPermanent("Clone Shell")!!
                withClue("the chosen card is exiled face down, linked to the Shell") {
                    game.state.getExile(game.player1Id).contains(bears) shouldBe true
                    isFaceDown(game, bears) shouldBe true
                    game.state.getEntity(shell)?.get<LinkedExileComponent>()?.exiledIds?.contains(bears) shouldBe true
                }
                withClue("the other three stay in the library") { game.librarySize(1) shouldBe 3 }
            }

            test("when the Shell dies, an imprinted creature card enters under your control") {
                val game = newGame()
                val bears = castAndImprint(game, "Grizzly Bears")

                murderShell(game)

                withClue("the Shell died") { game.isInGraveyard(1, "Clone Shell") shouldBe true }
                withClue("Grizzly Bears left exile onto the battlefield, face up, under player 1") {
                    game.state.getExile(game.player1Id).contains(bears) shouldBe false
                    game.findPermanent("Grizzly Bears") shouldBe bears
                    isFaceDown(game, bears) shouldBe false
                    game.state.projectedState.getController(bears) shouldBe game.player1Id
                }
            }

            test("when the Shell dies, an imprinted noncreature card stays exiled face up") {
                val game = newGame()
                val forest = castAndImprint(game, "Forest")
                withClue("the Forest is exiled face down") { isFaceDown(game, forest) shouldBe true }

                murderShell(game)

                withClue("the Shell died") { game.isInGraveyard(1, "Clone Shell") shouldBe true }
                withClue("the Forest remains in exile, now face up") {
                    game.state.getExile(game.player1Id).contains(forest) shouldBe true
                    isFaceDown(game, forest) shouldBe false
                    game.findPermanent("Forest") shouldBe null
                    game.state.getEntity(forest)?.get<CardComponent>()?.name shouldBe "Forest"
                }
            }
        }
    }
}
