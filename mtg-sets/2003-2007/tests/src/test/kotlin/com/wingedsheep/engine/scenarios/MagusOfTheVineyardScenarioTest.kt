package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Magus of the Vineyard — "At the beginning of each player's first main phase, that player adds
 * {G}{G}." The mana goes to whoever's main phase it is, including the Magus's controller's opponent.
 */
class MagusOfTheVineyardScenarioTest : ScenarioTestBase() {

    private fun TestGame.green(playerId: EntityId) =
        state.getEntity(playerId)?.get<ManaPoolComponent>()?.green ?: 0

    private fun ScenarioBuilder.withLibraries(): ScenarioBuilder {
        repeat(5) { withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest") }
        return this
    }

    init {
        test("its controller adds {G}{G} at the start of their own first main phase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Vineyard")
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.DRAW)
                .build()

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.resolveStack()

            game.green(game.player1Id) shouldBe 2
            game.green(game.player2Id) shouldBe 0
        }

        test("on the opponent's turn the opponent adds {G}{G}, not the Magus's controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Vineyard")
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.ENDING, Step.END)
                .build()

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id
            game.resolveStack()

            game.green(game.player2Id) shouldBe 2
            game.green(game.player1Id) shouldBe 0
        }
    }
}
