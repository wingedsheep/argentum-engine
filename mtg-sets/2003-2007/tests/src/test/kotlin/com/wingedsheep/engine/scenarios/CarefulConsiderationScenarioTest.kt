package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Careful Consideration (TSP #52, {2}{U}{U}, Instant).
 *
 *   Target player draws four cards, then discards three cards. If you cast this spell during
 *   your main phase, instead that player draws four cards, then discards two cards.
 *
 * The main-phase check belongs to the caster: their own main phase discards two, the opponent's
 * main phase discards three, and a targeted opponent makes the discard choice either way.
 */
class CarefulConsiderationScenarioTest : ScenarioTestBase() {

    /** Six cards in each library, so both draws of four leave two behind. */
    private fun build(activePlayer: Int): TestGame {
        val builder = scenario()
            .withPlayers("Caster", "Opponent")
            .withCardInHand(1, "Careful Consideration")
            .withLandsOnBattlefield(1, "Island", 4)
        repeat(6) {
            builder.withCardInLibrary(1, "Island")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder
            .withActivePlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    private fun TestGame.discard(playerNumber: Int, count: Int) {
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the targeted player discards exactly $count") {
            decision.playerId shouldBe if (playerNumber == 1) player1Id else player2Id
            decision.minSelections shouldBe count
            decision.maxSelections shouldBe count
        }
        selectCards(decision.options.take(count)).error shouldBe null
    }

    init {
        context("Careful Consideration") {

            test("cast during your main phase: draw four, then discard two") {
                val game = build(activePlayer = 1)

                game.castSpellTargetingPlayer(1, "Careful Consideration", 1).error shouldBe null
                game.resolveStack()
                game.discard(1, 2)

                game.handSize(1) shouldBe 2
                game.librarySize(1) shouldBe 2
                game.graveyardSize(1) shouldBe 3
            }

            test("cast during the opponent's main phase: draw four, then discard three") {
                val game = build(activePlayer = 2)

                withClue("the opponent passes, giving the caster priority in their main phase") {
                    game.passPriority().error shouldBe null
                }
                game.castSpellTargetingPlayer(1, "Careful Consideration", 1).error shouldBe null
                game.resolveStack()
                game.discard(1, 3)

                game.handSize(1) shouldBe 1
                game.librarySize(1) shouldBe 2
                game.graveyardSize(1) shouldBe 4
            }

            test("targeting the opponent during your main phase: they draw four and choose two to discard") {
                val game = build(activePlayer = 1)

                game.castSpellTargetingPlayer(1, "Careful Consideration", 2).error shouldBe null
                game.resolveStack()
                game.discard(2, 2)

                game.handSize(2) shouldBe 2
                game.librarySize(2) shouldBe 2
                game.graveyardSize(2) shouldBe 2
                game.handSize(1) shouldBe 0
                game.librarySize(1) shouldBe 6
            }
        }
    }
}
