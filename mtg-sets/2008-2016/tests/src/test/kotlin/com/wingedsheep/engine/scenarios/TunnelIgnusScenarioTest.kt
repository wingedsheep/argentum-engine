package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Tunnel Ignus (SOM #105) — "Whenever a land enters under an opponent's control, if that player
 * had another land enter the battlefield under their control this turn, this creature deals 3
 * damage to that player."
 *
 * The intervening-if reads the opponent's lands-entered log: their first land of the turn doesn't
 * trigger it, their second does, and lands entering under the Ignus controller's own control never
 * do. Exploration supplies the extra land drop.
 */
class TunnelIgnusScenarioTest : ScenarioTestBase() {

    private fun TestGame.playLand(playerNumber: Int, name: String) {
        val playerId = if (playerNumber == 1) player1Id else player2Id
        val land = findCardsInHand(playerNumber, name).first()
        withClue("playing $name is legal") { execute(PlayLand(playerId, land)).error shouldBe null }
    }

    private fun board(activePlayer: Int) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Tunnel Ignus")
        .withCardOnBattlefield(activePlayer, "Exploration")
        .withCardInHand(activePlayer, "Mountain")
        .withCardInHand(activePlayer, "Mountain")
        .withActivePlayer(activePlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        context("Tunnel Ignus") {

            test("an opponent's second land this turn deals 3 damage to them, the first doesn't") {
                val game = board(activePlayer = 2).build()

                game.playLand(2, "Mountain")
                withClue("the first land of the turn fails the intervening-if, so nothing triggers") {
                    game.state.stack.isEmpty() shouldBe true
                }

                game.playLand(2, "Mountain")
                withClue("the second land triggers Tunnel Ignus") {
                    game.state.stack.size shouldBe 1
                }
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
                game.getLifeTotal(1) shouldBe 20
            }

            test("lands entering under its controller's own control never trigger it") {
                val game = board(activePlayer = 1).build()

                game.playLand(1, "Mountain")
                game.playLand(1, "Mountain")

                game.state.stack.isEmpty() shouldBe true
                game.getLifeTotal(1) shouldBe 20
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
