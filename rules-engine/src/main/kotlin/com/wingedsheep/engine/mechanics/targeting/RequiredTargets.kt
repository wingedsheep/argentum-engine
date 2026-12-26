package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.handlers.DependentTargetSelection
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.withCount

/** A requirement on a whole announcement. It never makes a target illegal in isolation or at resolution. */
internal object RequiredTargets {
    fun subtypes(state: GameState, controller: EntityId): List<String> {
        val rules = state.projectedState.requiredTargetSubtypes
        if (rules.isEmpty()) return emptyList()
        return rules.mapNotNull { (holder, type) -> type.takeIf { state.isOpponentOf(controller, holder) } }
    }

    /** Narrow the final eligible pick of a suspended cast or activation. Earlier modes may
     * have satisfied the requirement already, and a later mode can still take it. */
    fun forDecision(
        state: GameState,
        controller: EntityId,
        slots: List<TargetRequirementInfo>,
        legal: Map<Int, List<EntityId>>,
        previous: List<ChosenTarget> = emptyList(),
        later: () -> List<EntityId> = { emptyList() },
    ): Map<Int, List<EntityId>> {
        val types = subtypes(state, controller)
        if (types.isEmpty()) return legal
        val projected = state.projectedState
        val needed = types.filterNot { type -> previous.any {
            it is ChosenTarget.Permanent && projected.hasSubtype(it.entityId, type)
        } }
        if (needed.isEmpty()) return legal
        fun matches(id: EntityId) = needed.any { projected.hasSubtype(id, it) }
        val slot = slots.singleOrNull { it.maxTargets > 0 && legal[it.index].orEmpty().any(::matches) }
            ?: return legal
        if (slot.maxTargets != 1 || later().any(::matches)) return legal
        return legal + (slot.index to best(state, needed, legal.getValue(slot.index)))
    }

    /** Say in every slot that can take a match that one is owed, for a prompt [forDecision] can't narrow. */
    fun describe(
        state: GameState,
        controller: EntityId,
        slots: List<TargetRequirementInfo>,
        legal: Map<Int, List<EntityId>>,
    ): List<TargetRequirementInfo> {
        val types = subtypes(state, controller)
        if (types.isEmpty()) return slots
        return slots.map { slot ->
            if (legal[slot.index].orEmpty().none { id -> types.any { state.projectedState.hasSubtype(id, it) } }) slot
            else slot.copy(description = slot.description + acrossTargets(types))
        }
    }

    /** The reminder on each of several slots that share one obligation. */
    fun acrossTargets(types: List<String>): String =
        " (one ${types.distinct().joinToString(" or ")} across all targets if able)"

    fun best(state: GameState, types: List<String>, candidates: List<EntityId>): List<EntityId> {
        val scores = candidates.associateWith { id -> types.count { state.projectedState.hasSubtype(id, it) } }
        val best = scores.values.maxOrNull() ?: return candidates
        return candidates.filter { scores[it] == best }
    }

    /**
     * CR 601.2c: the counts have already been announced. Reject only if another legal assignment
     * with those counts would satisfy more requirements. A single matching permanent can satisfy
     * several. Check the entire assignment: e.g. "two target creatures controlled by the same
     * player" may have to switch both targets, or a lone Flagbearer may have no legal companion.
     */
    fun error(
        state: GameState,
        controller: EntityId,
        requirements: List<TargetRequirement>,
        counts: List<Int>,
        chosen: List<ChosenTarget>,
        source: EntityId?,
        sourceType: TargetingSourceType,
        xValue: Int?,
        finder: TargetFinder,
        legal: (List<ChosenTarget>) -> Boolean,
    ): String? {
        val types = subtypes(state, controller)
        if (types.isEmpty()) return null
        val projected = state.projectedState
        val starts = counts.runningFold(0, Int::plus)
        val slots = requirements.indices.filter { counts[it] > 0 && requirements[it].chooser == TargetChooser.Controller }
        if (slots.isEmpty()) return null
        fun score(picks: List<ChosenTarget>) = types.count { type ->
            slots.any { i -> (starts[i] until starts[i + 1]).any {
                val target = picks[it]
                target is ChosenTarget.Permanent && projected.hasSubtype(target.entityId, type)
            } }
        }
        val current = score(chosen)
        if (current == types.size) return null
        val matching = state.getBattlefield().filter { id -> types.any { projected.hasSubtype(id, it) } }
        if (matching.isEmpty()) return null
        val message = "Choose at least one ${types.distinct().joinToString(" or ")} if able"
        // A single substitution is sufficient for independent, unconstrained targets. Use the
        // actual validator here so protection, source characteristics and the chosen X all apply.
        for (slot in slots) {
            // "Any other target" may exclude the source or its host, as well as earlier picks.
            val candidates = if (requirements[slot] is TargetOther) {
                val offered = finder.findLegalTargets(state, requirements[slot], controller, source,
                    targetingSourceType = sourceType,
                    pipelineContext = PredicateContext(controllerId = controller, sourceId = source, xValue = xValue))
                matching.filter { it in offered }
            } else matching
            for (i in starts[slot] until starts[slot + 1]) {
                for (id in candidates) {
                    val alternative = chosen.toMutableList().also { it[i] = ChosenTarget.Permanent(id) }
                    if (score(alternative) > current && legal(alternative)) return message
                }
            }
        }
        if (chosen.size == 1) return null

        // Search coupled choices only. Resolve dependent filters against each new prefix, and
        // visit combinations (never permutations) within a single instance of "target".
        val dependent = DependentTargetSelection.isRequired(requirements)
        val context = PredicateContext(controllerId = controller, sourceId = source, xValue = xValue)
        fun candidates(slot: Int, prefix: List<ChosenTarget>): List<EntityId> {
            val bindings = if (!dependent) context else context.copy(
                targets = prefix,
                namedTargets = EffectContext.buildNamedTargets(
                    requirements.take(slot).mapIndexed { i, req -> req.withCount(counts[i]) }, prefix
                ),
                targetPlayerId = prefix.firstNotNullOfOrNull { (it as? ChosenTarget.Player)?.playerId },
            )
            return finder.findLegalTargets(state, requirements[slot], controller, source,
                targetingSourceType = sourceType, pipelineContext = bindings)
                .sortedByDescending { it in matching }
        }
        val pools = if (dependent) null else slots.associateWith { candidates(it, emptyList()) }
        if (pools != null && pools.values.none { pool -> pool.any { it in matching } }) return null
        fun fill(slot: Int, picked: List<ChosenTarget>): Boolean {
            if (slot == requirements.size) return score(picked) > current && legal(picked)
            if (slot !in slots) return fill(slot + 1, picked + chosen.subList(starts[slot], starts[slot + 1]))
            val pool = pools?.getValue(slot) ?: candidates(slot, picked)
            fun group(from: Int, picks: List<ChosenTarget>): Boolean {
                val missing = starts[slot + 1] - picks.size
                if (missing == 0) return fill(slot + 1, picks)
                for (index in from..pool.size - missing) {
                    // The final group can't improve an assignment without a matching permanent.
                    if (slot == slots.last() && pool[index] !in matching &&
                        picks.none { it.toEntityId() in matching }) break
                    if (group(index + 1, picks + entityIdToChosenTarget(state, pool[index]))) return true
                }
                return false
            }
            return group(0, picked)
        }
        return if (fill(0, emptyList())) message else null
    }
}
