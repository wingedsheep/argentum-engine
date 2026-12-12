package com.wingedsheep.engine.handlers.effects.zones

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import kotlin.reflect.KClass

/**
 * Executor for SacrificeSelfEffect.
 *
 * Sacrifices the source permanent (the card that has this effect), if the ability's controller still
 * controls it.
 */
class SacrificeSelfExecutor(private val zones: ZoneTransitionService) : EffectExecutor<SacrificeSelfEffect> {

    override val effectType: KClass<SacrificeSelfEffect> = SacrificeSelfEffect::class

    override fun execute(
        state: GameState,
        effect: SacrificeSelfEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId
            ?: return EffectResult.success(state) // No source to sacrifice

        val controllerId = context.controllerId
        // A permanent under someone else's control may still be filed under the zone of the player it
        // entered for, so find its zone by membership and ask projection who controls it.
        val battlefieldZone = state.zones.entries
            .find { (zone, cards) -> zone.zoneType == Zone.BATTLEFIELD && sourceId in cards }?.key
            ?: return EffectResult.success(state)

        // You can only sacrifice a permanent you control, and only one that can be sacrificed at all
        // (a Warrior token copy of it under Zurgo, Thunder's Decree during your end step stays).
        if (state.projectedState.getController(sourceId) != controllerId ||
            !com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canBeSacrificed(state, sourceId)
        ) {
            return EffectResult.success(state)
        }

        val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Unknown"

        var newState = ZoneTransitionService.trackPermanentSacrifice(state, listOf(sourceId), controllerId)

        val transitionResult = zones.moveToZone(
            newState, sourceId, Zone.GRAVEYARD, fromZoneKey = battlefieldZone
        )

        val events = mutableListOf<GameEvent>()
        events.add(PermanentsSacrificedEvent(controllerId, listOf(sourceId), listOf(sourceName)))
        events.addAll(transitionResult.events)

        return EffectResult.success(transitionResult.state, events)
    }
}
