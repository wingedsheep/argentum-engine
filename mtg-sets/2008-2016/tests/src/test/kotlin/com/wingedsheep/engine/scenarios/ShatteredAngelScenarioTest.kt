package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Shattered Angel (NPH #23) — {3}{W}{W} Creature — Phyrexian Angel, 3/3.
 *
 *   Flying
 *   Whenever a land an opponent controls enters, you may gain 3 life.
 */
class ShatteredAngelScenarioTest : ScenarioTestBase() {
    init {
        context("Shattered Angel") {
            test("an opponent's land entering lets you gain 3 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Shattered Angel")
                    .withCardInHand(2, "Forest")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val forest = game.findCardsInHand(2, "Forest").single()
                game.execute(PlayLand(game.player2Id, forest)).error shouldBe null
                // The trigger asks "you may" as it resolves, not as it goes on the stack.
                game.resolveStack()
                game.answerYesNo(true)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 23
            }

            test("your own land entering doesn't trigger it") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Shattered Angel")
                    .withCardInHand(1, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val plains = game.findCardsInHand(1, "Plains").single()
                game.execute(PlayLand(game.player1Id, plains)).error shouldBe null

                withClue("no trigger for a land you control") {
                    game.hasPendingDecision() shouldBe false
                    game.state.stack.isEmpty() shouldBe true
                }
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
