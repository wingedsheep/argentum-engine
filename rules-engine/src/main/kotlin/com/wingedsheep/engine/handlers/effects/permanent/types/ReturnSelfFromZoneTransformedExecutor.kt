package com.wingedsheep.engine.handlers.effects.permanent.types

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.FlippedComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.scripting.effects.ReturnSelfFromZoneTransformedEffect
import kotlin.reflect.KClass

/**
 * Return the ability source from the indicated zone under its owner's control or a controller
 * named by the effect. If the source has left that zone, the return does nothing.
 *
 * A transformed return requires a double-faced card and uses [returnDfcFace]. A flipped return
 * sets the permanent's flipped status and applies any alternative characteristics it has.
 * Both prepare the destination characteristics before the battlefield entry.
 */
class ReturnSelfFromZoneTransformedExecutor(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry
) : EffectExecutor<ReturnSelfFromZoneTransformedEffect> {

    override val effectType: KClass<ReturnSelfFromZoneTransformedEffect> =
        ReturnSelfFromZoneTransformedEffect::class

    override fun execute(
        state: GameState,
        effect: ReturnSelfFromZoneTransformedEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.error(state, "ReturnSelfFromZoneTransformed has no source")
        val source = state.getEntity(sourceId) ?: return EffectResult.success(state)

        // Fizzle quietly if the card already left the expected zone.
        val currentZone = state.zones.entries.firstOrNull { sourceId in it.value }?.key
            ?: return EffectResult.success(state)
        if (currentZone.zoneType != effect.fromZone) {
            return EffectResult.success(state)
        }

        if (effect.flipped) {
            // A dies trigger tracks only the card its source became in the graveyard.
            val ref = context.objectReferences.source
            if (ref != null && !state.isCurrentObject(ref) && state.successorZone(ref) != currentZone) {
                return EffectResult.success(state)
            }
            val upright = source.get<CardComponent>() ?: return EffectResult.success(state)
            val controller = effect.controllerOverride?.let { context.resolveTarget(it, state) }
                ?: source.get<OwnerComponent>()?.playerId ?: upright.ownerId ?: return EffectResult.success(state)
            val prepared = state.updateEntity(sourceId) {
                it.with(FlippedComponent(upright)).withCopyIdentity(upright, cardRegistry)
            }
            val moved = returnPreparedFace(zones, state, prepared, cardRegistry, sourceId, controller, effect.tapped)
            return EffectResult.success(moved.state, moved.events)
        }

        // A non-DFC instructed to enter transformed stays where it is. DFC-ness comes from the
        // card definition, not the component: DoubleFacedComponent is only stamped when a DFC
        // spell resolves onto the battlefield, so a card that was discarded or milled straight
        // into the graveyard doesn't carry one yet.
        val workingState = ensureDoubleFacedComponent(state, cardRegistry, sourceId)
            ?: return EffectResult.success(state)

        // "...under your control" (Journey to Eternity): the ability's controller, not the owner.
        val controllerId = effect.controllerOverride?.let { context.resolveTarget(it, state) }

        val transition = returnDfcFace(
            zones,
            workingState, cardRegistry, sourceId, DoubleFacedComponent.Face.BACK,
            tapped = effect.tapped, controllerId = controllerId
        )
        return EffectResult.success(transition.state, transition.events)
    }
}
