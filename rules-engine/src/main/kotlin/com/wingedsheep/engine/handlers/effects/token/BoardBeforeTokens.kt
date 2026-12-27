package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.event.GrantedReplacementEffect
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectIdentity
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * What stood on the battlefield as a token-creation event began, kept with the event
 * ([com.wingedsheep.engine.core.AdditionalTokensContinuation]) because the event can change it before
 * it is over: the first token of a "for each …" loop devours a creature, or its price to enter is
 * one. That permanent was there as the tokens would be created, so it still modifies every one of
 * them (CR 614.4, 614.12).
 *
 * Also used by simultaneous departures to keep the sources of zone replacements in view.
 * The permanents and the players as they were, and the continuous effects on them. The other zones
 * are read as they are now, less what left the battlefield for them during the event.
 */
@Serializable
data class BoardBeforeTokens(
    val battlefields: Map<EntityId, List<EntityId>>,
    val containers: Map<EntityId, ComponentContainer>,
    val identities: Map<EntityId, ObjectIdentity>,
    val floatingEffects: List<ActiveFloatingEffect>,
    val grantedStaticAbilities: List<GrantedStaticAbility>,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val grantedReplacementEffects: List<GrantedReplacementEffect> = emptyList(),
) {
    /** [state] with this board in place of its own; [state] itself while nothing has entered or left. */
    fun over(state: GameState): GameState {
        val before = containers.keys
        val current = state.getBattlefield()
        val here = current.toHashSet()
        val departed = battlefields.values.flatten().filterNotTo(HashSet()) { it in here }
        if (departed.isEmpty() && current.all { it in before }) return state
        val elsewhere = state.zones.filterKeys { it.zoneType != Zone.BATTLEFIELD }
            .mapValues { (_, ids) -> if (departed.isEmpty()) ids else ids.filterNot { it in departed } }
        var board = state.copy(
            zones = elsewhere + battlefields.mapKeys { (player, _) -> ZoneKey(player, Zone.BATTLEFIELD) },
            objectIdentities = state.objectIdentities + identities,
            floatingEffects = floatingEffects,
            grantedStaticAbilities = grantedStaticAbilities,
            grantedReplacementEffects = grantedReplacementEffects,
        )
        for ((id, container) in containers) board = board.withEntity(id, container)
        return board
    }

    companion object {
        fun of(state: GameState): BoardBeforeTokens {
            val permanents = state.getBattlefield()
            return BoardBeforeTokens(
                battlefields = state.zones.filterKeys { it.zoneType == Zone.BATTLEFIELD }.mapKeys { it.key.ownerId },
                containers = (permanents + state.turnOrder).mapNotNull { id -> state.getEntity(id)?.let { id to it } }.toMap(),
                identities = permanents.mapNotNull { id -> state.objectIdentities[id]?.let { id to it } }.toMap(),
                floatingEffects = state.floatingEffects,
                grantedStaticAbilities = state.grantedStaticAbilities,
                grantedReplacementEffects = state.grantedReplacementEffects,
            )
        }
    }
}
