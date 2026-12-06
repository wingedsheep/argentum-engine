package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import kotlin.reflect.KClass

/**
 * Executor for GiveControlToTargetPlayerEffect.
 *
 * Gives control of a permanent to a targeted player (not the ability's controller).
 * Used by Custody Battle to give control of enchanted creature to a target opponent.
 */
class GiveControlToTargetPlayerExecutor : EffectExecutor<GiveControlToTargetPlayerEffect> {

    override val effectType: KClass<GiveControlToTargetPlayerEffect> = GiveControlToTargetPlayerEffect::class

    override fun execute(
        state: GameState,
        effect: GiveControlToTargetPlayerEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.permanent, state)
            ?: return EffectResult.success(state)

        val targetContainer = state.getEntity(targetId)
            ?: return EffectResult.success(state)

        // CR 110.2a — only a permanent has a controller, so a target that has left the battlefield
        // between targeting and resolution simply isn't affected (CR 608.2b). Silently, and with no
        // ControlChangedEvent: `SuccessCriterion.ControlChanged` riders ("...gains control of target
        // permanent you control. If they do, you draw a card") read that event to decide whether the
        // control change really happened, so emitting one here would pay out for a permanent that is
        // sitting in a graveyard.
        if (targetId !in state.getBattlefield()) return EffectResult.success(state)

        val cardComponent = targetContainer.get<CardComponent>()
            ?: return EffectResult.error(state, "Target is not a card")

        // State-aware overload: the new controller may be a relational / stored player reference
        // (Player.ChosenOpponent for Wishclaw Talisman's "an opponent gains control of this
        // artifact", Player.ControllerOf, …), none of which the stateless resolver can see.
        val newControllerId = context.resolvePlayerTarget(effect.newController, state)
            ?: return EffectResult.error(state, "No valid player target for control change")

        // Use projected controller so floating-effect-based control changes are respected
        val currentControllerId = state.projectedState.getController(targetId)
            ?: targetContainer.get<ControllerComponent>()?.playerId

        // Remove any previous Layer.CONTROL floating effects from the same source on the same target
        val filteredEffects = state.floatingEffects.filter { floating ->
            !(floating.sourceId == context.sourceId &&
              floating.effect.layer == Layer.CONTROL &&
              targetId in floating.effect.affectedEntities)
        }

        // The default controller — who controls the permanent once every control-changing effect
        // has ended.
        val baseControllerId = targetContainer.get<ControllerComponent>()?.playerId
        val controlChanges = currentControllerId != newControllerId

        // A new control effect is created whenever the new controller isn't the default one — even
        // when they already control the permanent through some other, possibly temporary, effect.
        // It's a fresh timestamp in layer 2, so it outlasts that effect: targeting yourself and a
        // creature you hold with Act of Treason with Bazaar Trader keeps it indefinitely (Bazaar
        // Trader 2010-03-01 ruling). Only when the default controller already is the new one is the
        // effect a no-op worth skipping.
        val withControl = if (controlChanges || baseControllerId != newControllerId) {
            state.copy(floatingEffects = filteredEffects)
                .addFloatingEffect(
                    layer = Layer.CONTROL,
                    modification = SerializableModification.ChangeController(newControllerId),
                    affectedEntities = setOf(targetId),
                    duration = effect.duration,
                    context = context.copy(controllerId = newControllerId)
                )
        } else {
            state.copy(floatingEffects = filteredEffects)
        }

        // Rule 302.6: summoning sickness only when control actually moves — a player who already
        // controls the permanent has had it continuously since their turn began.
        val newState = if (controlChanges) {
            withControl
                .updateEntity(targetId) { it.with(SummoningSicknessComponent) }
                .let { clearRingBearerOnControlChange(it, targetId, newControllerId) }
        } else {
            withControl
        }

        val events = listOf(
            ControlChangedEvent(
                permanentId = targetId,
                permanentName = cardComponent.name,
                oldControllerId = currentControllerId ?: context.controllerId,
                newControllerId = newControllerId
            )
        )

        return EffectResult.success(newState, events)
    }
}
