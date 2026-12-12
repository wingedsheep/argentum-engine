package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.mechanics.includes
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Utility functions for finding entities on the battlefield matching filters.
 *
 * Always uses projected state to account for type-changing, color-changing,
 * and control-changing continuous effects.
 */
object BattlefieldFilterUtils {

    /**
     * Find all entities on the battlefield matching the given filter using projected state.
     *
     * This is the canonical way to filter battlefield permanents — it ensures projected state
     * is always used (accounting for type-changing, color-changing, and control-changing effects).
     *
     * @param excludeSelfId If non-null, excludes this entity from results (for GroupFilter.excludeSelf).
     */
    fun findMatchingOnBattlefield(
        state: GameState,
        filter: GameObjectFilter,
        context: PredicateContext,
        excludeSelfId: EntityId? = null,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        val projected = state.projectedState
        return state.getBattlefield().filter { entityId ->
            if (excludeSelfId != null && entityId == excludeSelfId) return@filter false
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /**
     * Convenience overload that builds a [PredicateContext] from an [EffectContext].
     */
    fun findMatchingOnBattlefield(
        state: GameState,
        filter: GameObjectFilter,
        context: EffectContext,
        excludeSelfId: EntityId? = null,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        return findMatchingOnBattlefield(state, filter, PredicateContext.fromEffectContext(context), excludeSelfId, predicateEvaluator = predicateEvaluator)
    }

    /** Both the real pipeline and its destruction preview must gather the same objects. */
    internal fun gatherBattlefield(
        state: GameState,
        source: CardSource.BattlefieldMatching,
        context: EffectContext,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        val controllers = if (source.player == Player.Each) null else
            TargetResolutionUtils.resolvePlayerTargets(EffectTarget.PlayerRef(source.player), state, context)
        if (controllers != null && controllers.isEmpty()) return emptyList()
        val group = if (source.excludeChosenTargets) {
            source.group.copy(excludedEntities = source.group.excludedEntities + context.targets.map { it.toEntityId() })
        } else source.group
        return resolveGroup(state, group, context, predicateEvaluator, controllers, source.includeAttachments)
    }

    /** Snapshot a group in battlefield order. Relative references use the same object bindings as single effects. */
    fun resolveGroup(
        state: GameState,
        filter: GroupFilter,
        context: EffectContext,
        predicateEvaluator: PredicateEvaluator,
        controllers: List<EntityId>? = null,
        includeAttachments: Boolean = false
    ): List<EntityId> {
        val subtype = filter.chosenSubtypeKey?.let { context.pipeline.chosenValues[it] ?: return emptyList() }
        val excludedIds = ResolutionFilterBaker.bakeExclusions(filter, context, state).excludedEntities
        val source = if (filter.excludeSelf || filter.scope != Scope.Battlefield) {
            context.resolveTarget(EffectTarget.Self, state)
        } else null
        fun excluded(id: EntityId) = id in excludedIds || (filter.excludeSelf && id == source)
        val scope = when (filter.scope) {
            Scope.AttachedTo -> Scope.Specific(context.resolveTarget(EffectTarget.EnchantedPermanent, state) ?: return emptyList())
            Scope.ChosenCreature -> Scope.Specific(context.resolveTarget(EffectTarget.ChosenCreature, state) ?: return emptyList())
            else -> filter.scope
        }
        val projected = state.projectedState
        val predicates = PredicateContext.fromEffectContext(context)
        val matched = state.getBattlefield().filter { id ->
            if (excluded(id) || (subtype != null && !projected.hasSubtype(id, subtype))) return@filter false
            if (controllers != null && projected.getController(id) !in controllers) return@filter false
            if (scope != Scope.Battlefield) return@filter scope.includes(state, source, id)
            predicateEvaluator.matches(state, projected, id, filter.baseFilter, predicates)
        }
        if (!includeAttachments) return matched

        val result = matched.toMutableSet()
        for (id in matched) {
            state.getEntity(id)?.get<AttachmentsComponent>()?.attachedIds?.filterNotTo(result, ::excluded)
        }
        return result.toList()
    }
}
