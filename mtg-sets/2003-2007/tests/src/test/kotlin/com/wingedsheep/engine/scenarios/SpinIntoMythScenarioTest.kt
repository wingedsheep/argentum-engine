package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spin into Myth (FUT #60).
 *
 * Put target creature on top of its owner's library, then fateseal 2 (CR 701.29a: look at the top
 * two cards of an opponent's library, put any number on the bottom and the rest on top in any order).
 *
 * Under test: the fateseal runs *after* the creature moves, so when the creature's owner is the
 * fatesealed opponent the creature is one of the two cards seen — and can be buried on the bottom,
 * or kept on top under the other card. With the caster's own creature, the creature goes onto the
 * caster's library while the fateseal still reads the opponent's (ruling: the fatesealed opponent
 * needn't be the creature's controller).
 */
class SpinIntoMythScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Spin into Myth")
        .withLandsOnBattlefield(1, "Island", 5)
        .withCardOnBattlefield(1, "Wind Drake")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .apply {
            listOf("Centaur Courser", "Llanowar Elves", "Island").forEach {
                withCardInLibrary(1, it)
                withCardInLibrary(2, it)
            }
        }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.library(playerId: EntityId) = state.getLibrary(playerId)

    /** Answer every library-order prompt the fateseal piles raise, ordering each with [order]. */
    private fun TestGame.answerReorders(order: (List<EntityId>) -> List<EntityId> = { it }) {
        while (true) {
            val decision = getPendingDecision() as? ReorderLibraryDecision ?: break
            submitDecision(OrderedResponse(decision.id, order(decision.cards))).error shouldBe null
        }
    }

    /** Cast Spin into Myth on [creature] and resolve it up to the fateseal look. */
    private fun TestGame.castOn(creature: EntityId): SelectCardsDecision {
        castSpell(1, "Spin into Myth", creature).error shouldBe null
        resolveStack()
        return getPendingDecision() as SelectCardsDecision
    }

    init {
        test("an opponent's creature lands on top of the library being fatesealed and can be buried") {
            val game = board()
            val ownBefore = game.library(game.player1Id)
            val theirsBefore = game.library(game.player2Id)

            val look = game.castOn(game.findPermanent("Grizzly Bears")!!)

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            val bears = game.findCardsInLibrary(2, "Grizzly Bears").single()
            withClue("the creature went on top first, so the fateseal sees it and the old top card") {
                game.library(game.player2Id).first() shouldBe bears
                look.playerId shouldBe game.player1Id
                look.options.toSet() shouldBe setOf(bears, theirsBefore.first())
            }

            game.selectCards(listOf(bears))
            game.answerReorders()
            game.resolveStack()

            val theirsAfter = game.library(game.player2Id)
            theirsAfter.size shouldBe theirsBefore.size + 1
            theirsAfter.last() shouldBe bears
            theirsAfter.first() shouldBe theirsBefore.first()
            game.library(game.player1Id) shouldBe ownBefore
        }

        test("keeping both fatesealed cards on top lets the caster tuck the creature under the other card") {
            val game = board()
            val theirsBefore = game.library(game.player2Id)
            val oldTop = theirsBefore.first()

            game.castOn(game.findPermanent("Grizzly Bears")!!)
            val bears = game.findCardsInLibrary(2, "Grizzly Bears").single()

            game.skipSelection()
            game.answerReorders { cards ->
                if (cards.toSet() == setOf(bears, oldTop)) listOf(oldTop, bears) else cards
            }
            game.resolveStack()

            val theirsAfter = game.library(game.player2Id)
            theirsAfter.take(2) shouldBe listOf(oldTop, bears)
            theirsAfter.drop(2) shouldBe theirsBefore.drop(1)
        }

        test("the caster's own creature goes onto their library while the fateseal reads the opponent's") {
            val game = board()
            val ownBefore = game.library(game.player1Id)
            val theirsBefore = game.library(game.player2Id)

            val look = game.castOn(game.findPermanent("Wind Drake")!!)

            val drake = game.findCardsInLibrary(1, "Wind Drake").single()
            withClue("the fateseal looks at the opponent's top two, never the creature's new library") {
                look.options.toSet() shouldBe theirsBefore.take(2).toSet()
            }

            game.selectCards(theirsBefore.take(2))
            game.answerReorders()
            game.resolveStack()

            game.library(game.player1Id) shouldBe listOf(drake) + ownBefore
            val theirsAfter = game.library(game.player2Id)
            theirsAfter.first() shouldBe theirsBefore[2]
            theirsAfter.takeLast(2).toSet() shouldBe theirsBefore.take(2).toSet()
        }
    }
}
