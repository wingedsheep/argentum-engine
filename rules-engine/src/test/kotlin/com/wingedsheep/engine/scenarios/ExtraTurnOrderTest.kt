package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.player.TakeExtraTurnExecutor
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ReverseTurnOrderEffect
import io.kotest.matchers.shouldBe

/**
 * Whose turn comes next when several players have an extra turn waiting: the most recently created
 * one is taken first (CR 500.7), then regular turns resume after the last regular one, in the
 * direction the turn order has by then.
 */
class ExtraTurnOrderTest : ScenarioTestBase() {
    private val third = EntityId.of("third")

    /** Three seats, player 1's regular turn. */
    private fun table(): TestGame {
        val game = scenario().withPlayers().build()
        game.state = game.state.withEntity(third, game.state.getEntity(game.player2Id)!!)
            .copy(turnOrder = listOf(game.player1Id, game.player2Id, third))
        return game
    }

    private fun TestGame.extraTurnFor(player: EntityId) {
        state = TakeExtraTurnExecutor.insertExtraTurn(state, player)
    }

    private fun TestGame.nextTurn(): Pair<EntityId?, Boolean> {
        state = services.turnManager.endTurn(state).state
        return state.activePlayerId to state.isExtraTurn
    }

    private fun TestGame.reverse() {
        state = services.effectExecutorRegistry
            .execute(state, ReverseTurnOrderEffect, EffectContext(sourceId = null, controllerId = player1Id)).state
    }

    init {
        test("two players' extra turns are taken newest first, then regular turns resume") {
            val game = table()
            game.extraTurnFor(game.player2Id)
            game.extraTurnFor(third)

            game.nextTurn() shouldBe (third to true)
            game.nextTurn() shouldBe (game.player2Id to true)
            game.nextTurn() shouldBe (game.player2Id to false)
            game.nextTurn() shouldBe (third to false)
        }

        test("reversing the turn order leaves the extra turns alone and turns the regular ones around") {
            val game = table()
            game.extraTurnFor(third)
            game.extraTurnFor(game.player2Id)

            game.nextTurn() shouldBe (game.player2Id to true)
            game.reverse()
            game.nextTurn() shouldBe (third to true)
            game.nextTurn() shouldBe (third to false)
            game.nextTurn() shouldBe (game.player2Id to false)
        }

        test("an extra turn made during an extra turn comes before the ones already waiting") {
            val game = table()
            game.extraTurnFor(game.player1Id)
            game.extraTurnFor(third)

            game.nextTurn() shouldBe (third to true)
            game.extraTurnFor(game.player2Id)
            game.nextTurn() shouldBe (game.player2Id to true)
            game.nextTurn() shouldBe (game.player1Id to true)
            game.nextTurn() shouldBe (game.player2Id to false)
        }

        test("a player told to skip a turn skips their extra turn and nobody else's") {
            val game = table()
            game.extraTurnFor(game.player2Id)
            game.extraTurnFor(third)
            game.state = game.state.updateEntity(third) { it.with(SkipNextTurnComponent()) }

            game.nextTurn() shouldBe (game.player2Id to true)
            game.nextTurn() shouldBe (game.player2Id to false)
            game.nextTurn() shouldBe (third to false)
        }
    }
}
