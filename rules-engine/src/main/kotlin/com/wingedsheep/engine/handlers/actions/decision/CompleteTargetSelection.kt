package com.wingedsheep.engine.handlers.actions.decision

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.legalTargetsFor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId

/**
 * An answer to this decision that fills every requirement to its minimum and that
 * [DecisionValidators] accepts, or null when there is none: enough candidates for each requirement
 * on its own doesn't mean the requirements can be filled *together* ("target creature … another
 * target creature" with one creature left), nor that any set of that size keeps the restrictions on
 * the set ("controlled by different players", "with total mana value 6 or less").
 *
 * Every restriction the validator reads holds for a subset of any set it holds for, so a pick it
 * refuses rules out everything built on it, and the search never needs more than the minimum.
 * Candidates are tried cheapest first where a total is capped, which ends the search for that
 * requirement as soon as the cheapest remaining picks go over.
 */
fun ChooseTargetsDecision.completeSelection(state: GameState): Map<Int, List<EntityId>>? {
    val slots = targetRequirements.sortedBy { it.index }
    if (slots.any { it.minTargets > it.maxTargets }) return null
    val partial = copy(targetRequirements = slots.map { it.copy(minTargets = 0) })

    fun fill(slot: Int, picked: Map<Int, List<EntityId>>, from: Int): Map<Int, List<EntityId>>? {
        val requirement = slots.getOrNull(slot) ?: return picked
        val mine = picked[requirement.index].orEmpty()
        val missing = requirement.minTargets - mine.size
        if (missing <= 0) return fill(slot + 1, picked + (requirement.index to mine), 0)

        val cap = requirement.totalCap
        fun value(id: EntityId) = requirement.targetValues?.get(id) ?: 0
        val candidates = legalTargetsFor(requirement.index, picked).let { if (cap == null) it else it.sortedBy(::value) }
        for (i in from..candidates.size - missing) {
            if (cap != null && (mine + candidates.subList(i, i + missing)).sumOf(::value) > cap) return null
            val next = picked + (requirement.index to mine + candidates[i])
            if (DecisionValidators.validate(partial, TargetsResponse(id, next), state) != null) continue
            fill(slot, next, i + 1)?.let { return it }
        }
        return null
    }
    return fill(0, emptyMap(), 0)
}

/** [answer], or a [completeSelection] when the engine would refuse it and there is one. */
fun ChooseTargetsDecision.legalOrComplete(state: GameState, answer: DecisionResponse): DecisionResponse =
    if (DecisionValidators.validate(this, answer, state) == null) answer
    else completeSelection(state)?.let { TargetsResponse(id, it) } ?: answer
