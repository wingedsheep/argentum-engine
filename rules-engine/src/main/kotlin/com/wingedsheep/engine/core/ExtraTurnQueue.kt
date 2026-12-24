package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.PendingExtraTurn
import com.wingedsheep.sdk.model.EntityId

/**
 * The extra turns waiting to begin, across all players. Extra turns are added directly after the
 * current turn, the most recently created first (CR 500.7), whoever takes them; once none is left,
 * regular turns resume after the seat that took the last one ([regularSeat]), in whichever direction
 * the turn order runs by then.
 */
object ExtraTurnQueue {

    /** Who takes the next extra turn, or null when the next turn is a regular one. */
    fun nextTaker(state: GameState): EntityId? =
        state.activePlayers.filter { pending(state, it).isNotEmpty() }
            .maxByOrNull { pending(state, it).first().created }

    /** Put [turn] on top: it is now the most recently created extra turn. */
    fun add(state: GameState, takerId: EntityId, turn: PendingExtraTurn): GameState {
        val newest = state.turnOrder.flatMap { pending(state, it) }.maxOfOrNull { it.created } ?: 0
        return state.updateEntity(takerId) { container ->
            val extra = container.get<ExtraTurnsComponent>() ?: ExtraTurnsComponent()
            container.with(extra.copy(pending = listOf(turn.copy(created = newest + 1)) + extra.pending))
        }
    }

    /** The seat whose turn was the last regular one: the next regular turn is the one after it. */
    fun regularSeat(state: GameState): EntityId =
        state.lastRegularTurnPlayerId ?: requireNotNull(state.activePlayerId)

    private fun pending(state: GameState, player: EntityId): List<PendingExtraTurn> =
        state.getEntity(player)?.get<ExtraTurnsComponent>()?.pending.orEmpty()
}
