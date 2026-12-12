package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Whether any of [targetIds] is a permanent [group] matches, read relative to the cost static on
 * [staticSourceId] controlled by [controllerId] — the "that target …" half of a cost modifier:
 * a spell tax ([com.wingedsheep.sdk.scripting.SpellCostTarget.OpponentsCastTargeting]) or an
 * activated-ability one (`ReduceActivatedAbilityCost.targeting` /
 * `IncreaseActivatedAbilityCost.targeting`). `any`, not a count: a spell or ability targeting
 * several matching permanents is modified once (Kopala, Warden of Waves' ruling).
 */
internal fun anyTargetInGroup(
    state: GameState,
    predicateEvaluator: PredicateEvaluator,
    staticSourceId: EntityId,
    controllerId: EntityId,
    group: GroupFilter,
    targetIds: List<EntityId>,
): Boolean {
    if (targetIds.isEmpty()) return false
    val projected = state.projectedState
    val battlefield = state.getBattlefield()
    return targetIds.any { targetId ->
        targetId in battlefield &&
            predicateEvaluator.matchesStaticGroup(state, projected, staticSourceId, targetId, group, controllerId)
    }
}
