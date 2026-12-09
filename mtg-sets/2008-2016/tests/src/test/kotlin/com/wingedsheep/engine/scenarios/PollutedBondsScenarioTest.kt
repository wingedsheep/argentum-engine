package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Polluted Bonds (SHM #74) — {3}{B}{B} Enchantment.
 * "Whenever a land an opponent controls enters, that player loses 2 life and you gain 2 life."
 */
class PollutedBondsScenarioTest : ScenarioTestBase() {

    init {
        fun game(activePlayer: Int) = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Polluted Bonds")
            .withCardInHand(activePlayer, "Forest")
            .withActivePlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("an opponent's land entering drains that player for 2") {
            val game = game(activePlayer = 2)
            val forest = game.findCardsInHand(2, "Forest").single()
            game.execute(PlayLand(game.player2Id, forest)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 22
        }

        test("your own land entering does nothing") {
            val game = game(activePlayer = 1)
            val forest = game.findCardsInHand(1, "Forest").single()
            game.execute(PlayLand(game.player1Id, forest)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
