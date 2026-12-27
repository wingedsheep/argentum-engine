package com.wingedsheep.engine.handlers.effects.zones

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.CompelledActionImmunity
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import kotlin.reflect.KClass

/**
 * Executor for SacrificeTargetEffect.
 *
 * Sacrifices a specific permanent identified by its target reference.
 * Used in delayed triggers where the exact permanent to sacrifice was
 * determined at ability resolution time (e.g., Skirk Alarmist).
 *
 * Delegates zone movement to [ZoneTransitionService] for consistent cleanup
 * (stripBattlefieldComponents, cleanupCombatReferences, cleanupReverseAttachmentLink,
 * removeFloatingEffectsTargeting).
 */
class SacrificeTargetExecutor(private val zones: ZoneTransitionService) : EffectExecutor<SacrificeTargetEffect> {

    override val effectType: KClass<SacrificeTargetEffect> = SacrificeTargetEffect::class

    override fun execute(
        state: GameState,
        effect: SacrificeTargetEffect,
        context: EffectContext
    ): EffectResult {
        // The state-taking overload — relational targets (the equipped creature, the host an
        // attachment just came off) need the board to resolve at all; the no-state overload
        // silently yields null for them and the sacrifice would quietly no-op.
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state)

        // Find the zone the permanent is in
        val currentZone = state.zones.entries.find { (_, cards) -> targetId in cards }?.key
            ?: return EffectResult.success(state)

        // Must be on the battlefield to sacrifice
        if (currentZone.zoneType != Zone.BATTLEFIELD) {
            return EffectResult.success(state)
        }

        // The zone list still holds phased-out permanents, which nothing can affect (CR 702.26b).
        if (targetId !in state.getBattlefield()) {
            return EffectResult.success(state)
        }

        // "This can't be sacrificed" (projected AbilityFlag) — the sacrifice simply doesn't
        // happen. Backs Zurgo, Thunder's Decree keeping its Mobilize Warrior tokens past the
        // end step. The mobilize delayed-sacrifice trigger still fires; it just no-ops here.
        if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canBeSacrificed(state, targetId, context)) {
            return EffectResult.success(state)
        }

        val container = state.getEntity(targetId)
            ?: return EffectResult.success(state)

        val cardComponent = container.get<CardComponent>()
            ?: return EffectResult.success(state)

        // One of several leaving at once is what it was before the first of them left.
        val remembered = context.remembered(state, targetId)
        val controllerId = remembered?.controllerId
            ?: state.projectedState.getController(targetId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: context.controllerId

        // By default "sacrifice it" only sacrifices a permanent the resolving player controls.
        // When sacrificedByItsController is set, the permanent's own controller sacrifices it
        // ("[that creature]'s controller sacrifices it"), so don't gate on the resolver's control.
        if (!effect.sacrificedByItsController && controllerId != context.controllerId) {
            return EffectResult.success(state)
        }

        // Sigarda, Host of Herons — the permanent's controller can't be made to sacrifice it by an
        // opponent's spell or ability. Killing Wave is the shape this guards: its per-creature
        // "sacrifice it unless you pay" runs under a ForEachPlayer that rebinds the resolution
        // controller to the creature's controller, so the caster is read off effectControllerId.
        if (CompelledActionImmunity.appliesTo(state, controllerId, context.effectControllerId ?: context.controllerId, CompelledAction.SACRIFICE, predicateEvaluator = zones.predicateEvaluator)) {
            return EffectResult.success(state)
        }

        val ownerId = container.get<OwnerComponent>()?.playerId
            ?: cardComponent.ownerId
            ?: controllerId

        // Capture the permanent's characteristics as it last existed on the battlefield
        // (Rule 608.2h) BEFORE the zone change, so a following sibling effect — e.g.
        // "sacrifice it. If you do, you gain life equal to its toughness" — can read its
        // P/T via DynamicAmount.Sacrificed. Composite executors thread this snapshot into
        // the next sub-effect's context.
        val snapshot = remembered?.let(::listOf) ?: zones.predicateEvaluator.lastKnownInformation(state, listOf(targetId))

        // Track Food sacrifice before zone transition
        var newState = ZoneTransitionService.trackPermanentSacrifice(state, listOf(targetId), controllerId) { remembered }

        // Delegate zone movement to ZoneTransitionService
        val transitionResult = zones.moveToZone(
            newState, targetId, Zone.GRAVEYARD,
            ZoneEntryOptions(lookBackGrants = context.lookBackGrants[targetId]), fromZoneKey = currentZone
        )

        val events = mutableListOf<GameEvent>()
        events.add(PermanentsSacrificedEvent(controllerId, listOf(targetId), listOf(cardComponent.name)))
        events.addAll(transitionResult.events)

        return EffectResult.success(transitionResult.state, events)
            .copy(updatedSacrificedPermanents = snapshot)
    }
}
