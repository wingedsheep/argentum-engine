package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.effects.player.TakeExtraTurnExecutor
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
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

        for (skipLast in listOf(false, true)) {
            val suffix = if (skipLast) "with a real skip on the last seat" else "without a skip"
            test("reversing during another player's extra turn resumes after the last regular turn $suffix") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(2, "Aeon Engine")
                    .build()
                val second = EntityId.of("second")
                val last = EntityId.of("last")
                val seat = game.state.getEntity(game.player2Id)!!
                game.state = game.state.withEntity(second, seat).withEntity(last, seat)
                    .copy(turnOrder = listOf(game.player1Id, second, game.player2Id, last))
                if (skipLast) game.state = game.state.updateEntity(last) { it.with(SkipNextTurnComponent()) }

                // Give the player opposite us an extra turn. Reversal during that turn
                // should bypass the second seat instead of the last seat.
                game.state = TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player2Id)
                game.state = services.turnManager.endTurn(game.state).state
                game.state.activePlayerId shouldBe game.player2Id
                game.state.isExtraTurn shouldBe true
                game.execute(ActivateAbility(
                    game.player2Id, game.findPermanent("Aeon Engine")!!,
                    cardRegistry.getCard("Aeon Engine")!!.activatedAbilities.single().id,
                )).error shouldBe null
                game.resolveStack()
                game.isInExile(2, "Aeon Engine") shouldBe true

                val next = services.turnManager.endTurn(game.state).state
                next.isExtraTurn shouldBe false
                next.activePlayerId shouldBe (if (skipLast) game.player2Id else last)
                next.getEntity(second)!!.has<SkipNextTurnComponent>() shouldBe false
                next.getEntity(last)!!.has<SkipNextTurnComponent>() shouldBe false
            }
        }

        test("seats keep their place on screen while the turn direction flips") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Aeon Engine").build()
            val third = EntityId.of("third")
            game.state = game.state.withEntity(third, game.state.getEntity(game.player2Id)!!)
                .copy(turnOrder = game.state.turnOrder + third)
            val seats = game.getClientState(1).players.map { it.playerId }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Aeon Engine")!!,
                cardRegistry.getCard("Aeon Engine")!!.activatedAbilities.single().id,
            )).error shouldBe null
            game.resolveStack()
            game.getClientState(1).players.map { it.playerId } shouldBe seats
            game.getClientState(1).turnOrderReversed shouldBe true
        }
    }
}
