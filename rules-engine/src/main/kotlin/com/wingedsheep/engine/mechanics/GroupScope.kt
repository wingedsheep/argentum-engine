package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/** Identity check for a candidate in the caller's zone. No projection or characteristic tests. */
internal fun Scope.includes(state: GameState, source: EntityId?, candidate: EntityId): Boolean = when (this) {
    Scope.Battlefield -> true
    Scope.Self -> source == candidate
    is Scope.Specific -> entityId == candidate
    Scope.AttachedTo -> source != null && state.getEntity(source)?.get<AttachedToComponent>()?.targetId == candidate
    Scope.ChosenCreature -> source != null && state.chosenCreatureOf(source) == candidate
    Scope.SoulbondPair -> source != null && SoulbondPairing.isInPairOf(state, source, candidate)
}

/**
 * Does a static on [source] reach [candidate]? The caller checks the recipient zone, since
 * grants can reach cards in other zones. Relative scopes name objects directly. Only a
 * battlefield query needs the static's controller and the candidate's projected characteristics.
 */
internal fun PredicateEvaluator.matchesStaticGroup(
    state: GameState,
    projected: ProjectedState,
    source: EntityId,
    candidate: EntityId,
    group: GroupFilter,
    controller: EntityId? = projected.getController(source)
): Boolean {
    if (candidate in group.excludedEntities) return false
    if (group.scope != Scope.Battlefield) return group.scope.includes(state, source, candidate)
    if (controller == null || (group.excludeSelf && candidate == source)) return false
    if (group.chosenSubtypeKey != null) {
        val subtype = state.getEntity(source)?.chosenSubtype() ?: return false
        if (!projected.hasSubtype(candidate, subtype)) return false
    }
    return matches(state, projected, candidate, group.baseFilter, PredicateContext(controllerId = controller, sourceId = source))
}
