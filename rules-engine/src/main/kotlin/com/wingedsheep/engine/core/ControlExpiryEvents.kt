package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent

/**
 * The [ControlChangedEvent]s a batch of floating-effect expiries produced: for every battlefield
 * permanent a removed control-changing effect ([SerializableModification.ChangeController]) covered,
 * one event when its projected controller differs between [before] and [after].
 *
 * The expiry hooks (cleanup's "until end of turn" effects ending, CR 514.2) drop the floating effect
 * as a plain state transition; this publishes the control change it caused, so "when you lose control
 * of …" triggers fire on a natural revert too (Ogre Geargrabber: the trigger goes on the stack and the
 * active player gets priority in that cleanup step, CR 514.3a). The mid-turn ends of a control
 * effect's duration emit the same event from [com.wingedsheep.engine.mechanics.sba.permanent.EndedDurationExpiryCheck].
 *
 * Comparing projected controllers (rather than reverting to the base controller) keeps a permanent
 * that another, still-running steal holds silent.
 */
fun controlExpiryEvents(before: GameState, after: GameState): List<GameEvent> {
    // Almost every cleanup ends no control effect: skip both projections then.
    val remainingIds = after.floatingEffects.mapTo(HashSet()) { it.id }
    val candidates = before.floatingEffects
        .filter { it.id !in remainingIds && it.effect.modification is SerializableModification.ChangeController }
        .flatMapTo(LinkedHashSet()) { it.effect.affectedEntities }
        .filter { it in after.getBattlefield() }
    if (candidates.isEmpty()) return emptyList()
    val beforeProjected = before.projectedState
    val afterProjected = after.projectedState
    return candidates.mapNotNull { id ->
        val old = beforeProjected.getController(id) ?: return@mapNotNull null
        val new = afterProjected.getController(id) ?: return@mapNotNull null
        if (old == new) null
        else ControlChangedEvent(
            permanentId = id,
            permanentName = after.getEntity(id)?.get<CardComponent>()?.name ?: "",
            oldControllerId = old,
            newControllerId = new
        )
    }
}
