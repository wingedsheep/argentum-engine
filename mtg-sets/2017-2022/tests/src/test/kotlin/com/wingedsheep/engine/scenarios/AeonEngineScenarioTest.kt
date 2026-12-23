package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class AeonEngineScenarioTest : ScenarioTestBase() {
    init {
        test("reversal immediately changes the next player and keeps the active player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aeon Engine")
                .build()
            val third = EntityId.of("third")
            game.state = game.state.withEntity(third, game.state.getEntity(game.player2Id)!!)
                .copy(turnOrder = game.state.turnOrder + third)
            game.state.getNextPlayer(game.player1Id) shouldBe game.player2Id
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Aeon Engine")!!,
                cardRegistry.getCard("Aeon Engine")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.state.activePlayerId shouldBe game.player1Id
            game.state.getNextPlayer(game.player1Id) shouldBe third
            game.isInExile(1, "Aeon Engine") shouldBe true
        }
    }
}
