package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ConspiracyComponent
import com.wingedsheep.engine.core.activeConspiracies
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.ZoneStaticEffectsComponent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/** "Swamps you control have '{T}: Add {B}'" on an emblem or a face-up conspiracy, which no battlefield scan reaches. */
internal data class CommandZoneGrant(
    val sourceId: EntityId,
    val controllerId: EntityId,
    val filter: GroupFilter,
    val abilities: List<ActivatedAbility>,
) {
    /** The abilities of this grant that [entityId] has. */
    fun abilitiesOn(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicates: PredicateEvaluator,
    ): List<ActivatedAbility> {
        if (filter.excludeSelf && entityId == sourceId) return emptyList()
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        if (!predicates.matches(state, projected, entityId, filter.baseFilter, context)) return emptyList()
        return abilities.filterNot { projected.abilityGrantFromLost(entityId, sourceId, it.isManaAbility) }
    }
}

internal fun GameState.commandZoneActivatedGrants(): List<CommandZoneGrant> {
    val hasConspiracies = anyEntityHas<ConspiracyComponent>()
    if (emblems.isEmpty() && !hasConspiracies) return emptyList()
    return buildList {
        for (emblemId in emblems) {
            val emblem = getEntity(emblemId) ?: continue
            val grant = emblem.get<EmblemActivatedAbilityComponent>() ?: continue
            val controller = emblem.get<ControllerComponent>()?.playerId ?: continue
            add(CommandZoneGrant(emblemId, controller, grant.filter, grant.abilities))
        }
        if (hasConspiracies) for (player in turnOrder) for (source in activeConspiracies(player)) {
            for (grant in getEntity(source)?.get<ConspiracyComponent>()?.activatedGrants.orEmpty()) {
                add(CommandZoneGrant(source, player, grant.filter, listOf(grant.ability)))
            }
        }
    }
}

/** The triggered abilities face-up conspiracies grant, each with its source and that source's controller. */
internal inline fun GameState.forEachConspiracyTriggeredGrant(
    action: (source: EntityId, controller: EntityId, grant: GrantTriggeredAbility) -> Unit,
) {
    if (!anyEntityHas<ConspiracyComponent>()) return
    for (player in turnOrder) for (source in activeConspiracies(player)) {
        for (grant in getEntity(source)?.get<ConspiracyComponent>()?.triggeredGrants.orEmpty()) action(source, player, grant)
    }
}

/** The casting rules of type [T] that function from the command zone, each with its source and its owner. */
internal inline fun <reified T : StaticAbility> GameState.forEachCommandZoneRule(
    action: (source: EntityId, owner: EntityId, rule: T) -> Unit,
) {
    for (player in turnOrder) for (source in getZone(player, Zone.COMMAND)) {
        for (rule in getEntity(source)?.get<ZoneStaticEffectsComponent>()?.commandZoneRules.orEmpty()) {
            if (rule is T) action(source, player, rule)
        }
    }
}
