package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rekindled Flame (EVE #61) — {2}{R}{R} Sorcery.
 *
 *   Rekindled Flame deals 4 damage to any target.
 *   At the beginning of your upkeep, if an opponent has no cards in hand, you may return this card
 *   from your graveyard to your hand.
 */
class RekindledFlameScenarioTest : ScenarioTestBase() {

    /** Player 2's main phase, Rekindled Flame in player 1's graveyard; pass into player 1's upkeep. */
    private fun toYourUpkeep(opponentHandCard: String?): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInGraveyard(1, "Rekindled Flame")
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (opponentHandCard != null) builder.withCardInHand(2, opponentHandCard)
        val game = builder.build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player1Id
        return game
    }

    init {
        test("deals 4 damage to any target") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Rekindled Flame")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpellTargetingPlayer(1, "Rekindled Flame", 2)
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 16
            game.isInGraveyard(1, "Rekindled Flame") shouldBe true
        }

        test("an opponent with no cards in hand lets you return it to hand at your upkeep") {
            val game = toYourUpkeep(opponentHandCard = null)
            game.resolveStack()

            withClue("the may-return prompt surfaces") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Rekindled Flame") shouldBe true
            game.isInGraveyard(1, "Rekindled Flame") shouldBe false
        }

        test("declining leaves it in the graveyard") {
            val game = toYourUpkeep(opponentHandCard = null)
            game.resolveStack()

            game.hasPendingDecision() shouldBe true
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Rekindled Flame") shouldBe true
            game.isInHand(1, "Rekindled Flame") shouldBe false
        }

        test("an opponent holding a card means the ability does not trigger") {
            val game = toYourUpkeep(opponentHandCard = "Mountain")

            withClue("no upkeep trigger on the stack and no prompt") {
                game.state.stack.isEmpty() shouldBe true
                game.hasPendingDecision() shouldBe false
            }
            game.isInGraveyard(1, "Rekindled Flame") shouldBe true
        }
    }
}
