package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Shapeshifter's Marrow: "At the beginning of each opponent's upkeep, that player reveals the top
 * card of their library. If it's a creature card, the player puts the card into their graveyard
 * and this enchantment becomes a copy of that card. (If it does, it loses this ability.)"
 *
 * Pinned: the reveal reads the *opponent's* library, a creature card goes to their graveyard and
 * the Marrow becomes a copy of it for good (no longer an enchantment, and its ability gone, so a
 * later creature on top stays put); a noncreature card stays on top and the Marrow is unchanged.
 */
class ShapeshiftersMarrowScenarioTest : ScenarioTestBase() {

    private fun TestGame.nameOf(entityId: EntityId): String? =
        state.getEntity(entityId)?.get<CardComponent>()?.name

    private fun marrowGame(vararg opponentLibraryTopDown: String): TestGame {
        val builder = scenario()
            .withPlayers("Marrow Player", "Opponent")
            .withCardOnBattlefield(1, "Shapeshifter's Marrow")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        opponentLibraryTopDown.forEach { builder.withCardInLibrary(2, it) }
        return builder.build()
    }

    /** From my main phase to the opponent's upkeep, with the Marrow's trigger resolved. */
    private fun TestGame.toOpponentUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        resolveStack()
    }

    init {
        context("Shapeshifter's Marrow") {

            test("a revealed creature card goes to the graveyard and the Marrow becomes a copy of it") {
                val game = marrowGame("Craw Wurm", "Island", "Island")
                val marrow = game.findPermanent("Shapeshifter's Marrow")!!

                game.toOpponentUpkeep()

                withClue("it's the opponent's upkeep") {
                    game.state.activePlayerId shouldBe game.player2Id
                }
                withClue("the revealed creature card went to its owner's graveyard") {
                    game.isInGraveyard(2, "Craw Wurm") shouldBe true
                    game.findCardsInLibrary(2, "Craw Wurm").isEmpty() shouldBe true
                }
                withClue("the Marrow is now a Craw Wurm: a 6/4 creature, no longer an enchantment") {
                    game.nameOf(marrow) shouldBe "Craw Wurm"
                    val projected = game.state.projectedState
                    projected.isCreature(marrow) shouldBe true
                    projected.hasType(marrow, "ENCHANTMENT") shouldBe false
                    projected.getPower(marrow) shouldBe 6
                    projected.getToughness(marrow) shouldBe 4
                }
                withClue("I still control it") {
                    game.state.projectedState.getController(marrow) shouldBe game.player1Id
                }
            }

            test("a revealed noncreature card stays on top and the Marrow stays an enchantment") {
                val game = marrowGame("Island", "Craw Wurm")
                val marrow = game.findPermanent("Shapeshifter's Marrow")!!
                val island = game.state.getLibrary(game.player2Id).first()

                game.toOpponentUpkeep()

                withClue("the Island is still the top card of the opponent's library") {
                    game.state.getLibrary(game.player2Id).first() shouldBe island
                    game.graveyardSize(2) shouldBe 0
                }
                withClue("the Marrow is unchanged") {
                    game.nameOf(marrow) shouldBe "Shapeshifter's Marrow"
                    game.state.projectedState.hasType(marrow, "ENCHANTMENT") shouldBe true
                    game.state.projectedState.isCreature(marrow) shouldBe false
                }
            }

            test("once it has become a copy it loses the ability and never transforms again") {
                // Top-down: the Wurm is revealed, the Island is drawn that turn, and the Bears are
                // on top at the opponent's next upkeep.
                val game = marrowGame("Craw Wurm", "Island", "Grizzly Bears", "Island")
                val marrow = game.findPermanent("Shapeshifter's Marrow")!!

                game.toOpponentUpkeep()
                game.nameOf(marrow) shouldBe "Craw Wurm"

                // Through my own turn (no trigger on my upkeep) to the opponent's next upkeep.
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.resolveStack()
                withClue("my own upkeep") {
                    game.state.activePlayerId shouldBe game.player1Id
                }
                game.toOpponentUpkeep()

                withClue("back on the opponent's upkeep") {
                    game.state.activePlayerId shouldBe game.player2Id
                }
                withClue("the ex-Marrow has no trigger left, so the Bears stay on top of the library") {
                    game.findCardsInLibrary(2, "Grizzly Bears").size shouldBe 1
                    game.isInGraveyard(2, "Grizzly Bears") shouldBe false
                    game.nameOf(marrow) shouldBe "Craw Wurm"
                }
            }
        }
    }
}
