package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.RandomTargetChosenEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * One permanent, player or card "chosen at random": the pick, the state with the advanced RNG, and
 * the event that tells every client what the pick was made from.
 */
internal data class RandomTargetDraw(
    val chosenId: EntityId,
    val state: GameState,
    val event: RandomTargetChosenEvent
) {
    companion object {
        /**
         * Draws one of [candidates] uniformly with the game's seeded RNG. [sourceId] is the object
         * the choice is made for: a permanent whose ability picks, or the spell being retargeted.
         */
        fun draw(
            state: GameState,
            controllerId: EntityId,
            sourceId: EntityId?,
            candidates: List<EntityId>,
            sourceName: String? = sourceId?.let { nameOf(state, it) }
        ): RandomTargetDraw {
            val (pick, advanced) = state.nextRandom { nextInt(candidates.size) }
            val chosen = candidates[pick]
            return RandomTargetDraw(
                chosen, advanced,
                RandomTargetChosenEvent(
                    controllerId = controllerId,
                    sourceId = sourceId,
                    sourceName = sourceName ?: "An effect",
                    candidateIds = candidates,
                    chosenId = chosen,
                    chosenName = nameOf(state, chosen) ?: "a target"
                )
            )
        }

        private fun nameOf(state: GameState, id: EntityId): String? = state.getEntity(id)?.let {
            it.get<CardComponent>()?.name ?: it.get<PlayerComponent>()?.name
        }
    }
}
