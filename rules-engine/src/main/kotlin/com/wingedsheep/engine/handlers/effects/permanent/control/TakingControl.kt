package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.engine.mechanics.monarch.DesignationDurations
import com.wingedsheep.engine.mechanics.sba.permanent.EndedDurationExpiryCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration

/** Whether [playerId] may gain control of it: "other players can't gain control of" it (Guardian Beast). */
internal fun canGainControl(state: GameState, permanentId: EntityId, playerId: EntityId): Boolean =
    !state.projectedState.hasKeyword(permanentId, AbilityFlag.CANT_GAIN_CONTROL) ||
        state.projectedState.getController(permanentId) == playerId

/**
 * [playerId] gains control of a permanent for [duration], whoever's effect says so. Nothing happens to
 * an object that isn't a permanent (any longer, CR 110.2a, 608.2b), to one they can't gain control of,
 * or when [duration] has ended before it began (CR 611.2b); and then there is no [ControlChangedEvent]
 * either, which "if they do" reads.
 *
 * [context] is what the control effect is made from: its source, and the "you" of its duration.
 */
internal fun gainControlOfPermanent(
    state: GameState,
    permanentId: EntityId,
    playerId: EntityId,
    duration: Duration,
    context: EffectContext,
): EffectResult {
    val container = state.getEntity(permanentId)
    val card = container?.get<CardComponent>()
    if (card == null || permanentId !in state.getBattlefield()) return EffectResult.success(state)
    if (!canGainControl(state, permanentId, playerId)) return EffectResult.success(state)
    if (!DesignationDurations.begins(state, duration, context)) return EffectResult.success(state)
    if (context.sourceReferenceLost && duration.isSourceKeyed()) return EffectResult.success(state)

    val ownController = container.get<ControllerComponent>()?.playerId
    val oldController = state.projectedState.getController(permanentId) ?: ownController
    if (oldController != playerId) {
        val moved = moveControl(state, permanentId, playerId, duration, context)
        if (alreadyEnded(moved, duration)) return EffectResult.success(state)
        return EffectResult.success(
            moved, listOf(ControlChangedEvent(permanentId, card.name, oldController ?: context.controllerId, playerId))
        )
    }

    // They control it already, so nothing that follows from a change of control does. The effect is
    // still made when something could take that control away: it is the latest, so a creature held
    // "until end of turn" (Threaten) and then gained for good (Brand, Bazaar Trader) stays. It replaces
    // only what it repeats, as an older effect may be what lasts longer.
    val controlEffects = state.floatingEffects.filter { it.effect.layer == Layer.CONTROL && permanentId in it.effect.affectedEntities }
    if (ownController == playerId && controlEffects.isEmpty()) return EffectResult.success(state)
    val change = SerializableModification.ChangeController(playerId)
    val repeated = controlEffects.filter {
        it.sourceId == context.sourceId && it.duration == duration && it.effect.modification == change
    }
    val kept = state.copy(floatingEffects = state.floatingEffects - repeated.toSet())
        .addFloatingEffect(Layer.CONTROL, change, setOf(permanentId), duration, context)
    return EffectResult.success(if (alreadyEnded(kept, duration)) state else kept)
}

/**
 * Control of a permanent passes to [playerId]: the effect in Layer 2, replacing any this source had on
 * it, and what follows from it. Asks nothing, for an exchange that has settled every part beforehand.
 */
internal fun moveControl(
    state: GameState,
    permanentId: EntityId,
    playerId: EntityId,
    duration: Duration,
    context: EffectContext,
    timestamp: Long = state.timestamp,
): GameState {
    val replaced = state.floatingEffects.filterNot {
        it.sourceId == context.sourceId && it.effect.layer == Layer.CONTROL && permanentId in it.effect.affectedEntities
    }
    val moved = state.copy(floatingEffects = replaced).addFloatingEffect(
        layer = Layer.CONTROL,
        modification = SerializableModification.ChangeController(playerId),
        affectedEntities = setOf(permanentId),
        duration = duration,
        context = context,
        timestamp = timestamp,
    )
    // Its controller hasn't had it continuously since their turn began (CR 302.6). Old Man of the Sea's
    // duration is the exception in this engine: what it holds stays usable.
    val settled = if (duration is Duration.WhileSourceTappedAndAffectedPowerAtMostSource) moved
        else moved.updateEntity(permanentId) { it.with(SummoningSicknessComponent) }
    return afterControlChange(settled, permanentId, playerId)
}

/**
 * Whether the control effect just made is already over (CR 611.2b): Dragonlord Silumgar left the
 * battlefield or changed hands before its enters trigger resolved. Asked of the very gate that ends
 * such effects, so the two can't disagree.
 */
private fun alreadyEnded(state: GameState, duration: Duration): Boolean {
    val canHaveEnded = duration.isSourceKeyed() || when (duration) {
        Duration.WhileSourceAttachedToAffected,
        Duration.WhileAffectedAttachedToSource,
        Duration.WhileControlledByController,
        Duration.WhileAffectedTapped,
        Duration.WhileAffectedEnchanted,
        is Duration.WhileAffectedHasCounter -> true
        else -> false
    }
    return canHaveEnded && EndedDurationExpiryCheck.activeAffectedEntities(
        state, state.projectedState, state.floatingEffects.last()
    ).isEmpty()
}
