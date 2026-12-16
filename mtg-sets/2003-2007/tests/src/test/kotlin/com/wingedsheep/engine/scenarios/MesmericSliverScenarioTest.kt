package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mesmeric Sliver (FUT #53).
 *
 * All Slivers have "When this permanent enters, you may fateseal 1." (CR 701.29a: look at the top
 * card of an opponent's library, then you may put it on the bottom of that library.)
 *
 * Under test: Mesmeric Sliver triggers for itself and moves the *opponent's* top card (never its
 * controller's own), keeping it on top is a legal fateseal, "you may" can be declined without a
 * look, and an opponent's entering Sliver fateseals for *that* opponent — into our library.
 */
class MesmericSliverScenarioTest : ScenarioTestBase() {

    /** Player 1 may already control Mesmeric Sliver; [caster] holds [spell] with mana to cast it. */
    private fun board(caster: Int, spell: String, mesmericInPlay: Boolean): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .apply { if (mesmericInPlay) withCardOnBattlefield(1, "Mesmeric Sliver") }
        .withCardInHand(caster, spell)
        .withLandsOnBattlefield(caster, "Island", 4)
        .withLandsOnBattlefield(caster, "Plains", 2)
        .apply {
            listOf("Grizzly Bears", "Centaur Courser", "Llanowar Elves").forEach {
                withCardInLibrary(1, it)
                withCardInLibrary(2, it)
            }
        }
        .withActivePlayer(caster)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Cast [spell], resolve it, and answer the granted trigger's "you may" with [fateseal]. */
    private fun TestGame.castAndAnswerMay(caster: Int, spell: String, fateseal: Boolean) {
        castSpell(caster, spell).error shouldBe null
        resolveStack()
        getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        answerYesNo(fateseal)
    }

    private fun TestGame.library(playerId: EntityId) = state.getLibrary(playerId)

    init {
        test("Mesmeric Sliver fateseals for itself: the opponent's top card goes to the bottom") {
            val game = board(caster = 1, spell = "Mesmeric Sliver", mesmericInPlay = false)
            val ownBefore = game.library(game.player1Id)
            val theirsBefore = game.library(game.player2Id)
            val top = theirsBefore.first()

            game.castAndAnswerMay(1, "Mesmeric Sliver", fateseal = true)

            val look = game.getPendingDecision() as SelectCardsDecision
            withClue("the controller decides, looking at exactly the opponent's top card") {
                look.playerId shouldBe game.player1Id
                look.options shouldBe listOf(top)
            }
            game.selectCards(listOf(top))
            game.resolveStack()

            val theirsAfter = game.library(game.player2Id)
            theirsAfter.size shouldBe theirsBefore.size
            theirsAfter.last() shouldBe top
            theirsAfter.first() shouldBe theirsBefore[1]
            withClue("fateseal never touches its controller's own library") {
                game.library(game.player1Id) shouldBe ownBefore
            }
        }

        test("leaving the looked-at card on top is a legal fateseal") {
            val game = board(caster = 1, spell = "Mesmeric Sliver", mesmericInPlay = false)
            val theirsBefore = game.library(game.player2Id)

            game.castAndAnswerMay(1, "Mesmeric Sliver", fateseal = true)
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.skipSelection()
            game.resolveStack()

            game.library(game.player2Id) shouldBe theirsBefore
        }

        test("declining the may skips the look and leaves both libraries alone") {
            val game = board(caster = 1, spell = "Mesmeric Sliver", mesmericInPlay = false)
            val ownBefore = game.library(game.player1Id)
            val theirsBefore = game.library(game.player2Id)

            game.castAndAnswerMay(1, "Mesmeric Sliver", fateseal = false)
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.library(game.player1Id) shouldBe ownBefore
            game.library(game.player2Id) shouldBe theirsBefore
        }

        test("an opponent's entering Sliver gets the trigger, and that opponent fateseals our library") {
            val game = board(caster = 2, spell = "Sinew Sliver", mesmericInPlay = true)
            val ourBefore = game.library(game.player1Id)
            val theirBefore = game.library(game.player2Id)
            val ourTop = ourBefore.first()

            game.castAndAnswerMay(2, "Sinew Sliver", fateseal = true)

            val look = game.getPendingDecision() as SelectCardsDecision
            look.playerId shouldBe game.player2Id
            look.options shouldBe listOf(ourTop)
            game.selectCards(listOf(ourTop))
            game.resolveStack()

            game.library(game.player1Id).last() shouldBe ourTop
            game.library(game.player2Id) shouldBe theirBefore
        }

        test("a non-Sliver creature gets no fateseal trigger") {
            val game = board(caster = 1, spell = "Wind Drake", mesmericInPlay = true)
            game.castSpell(1, "Wind Drake").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Wind Drake") shouldBe true
            game.hasPendingDecision() shouldBe false
        }
    }
}
