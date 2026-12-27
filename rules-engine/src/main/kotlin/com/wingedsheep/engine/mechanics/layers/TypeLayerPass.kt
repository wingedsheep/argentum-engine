package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import java.util.IdentityHashMap

/**
 * Applies Layer 4 (type-changing effects) in timestamp order, except where one effect depends on
 * another (CR 613.8).
 *
 * The dependency is found by trial: effect A depends on effect B when applying B would change which
 * objects A applies to, or whether A exists at all. "All Forests are creatures" waits for "each
 * land is a Forest", "Vehicle creatures you control are the chosen type" for a crew animation, and
 * Urborg, Tomb of Yawgmoth for the Blood Moon that takes its ability away. The order is
 * re-evaluated after each effect applies (CR 613.8c), and effects in a dependency loop ignore the
 * rule and apply in timestamp order (CR 613.8b).
 *
 * The parts of one multi-part ability share a group (CR 613.6) and are ordered as one effect. Parts
 * that name different objects each apply to their own, all chosen as the effect applies.
 */
internal class TypeLayerPass(
    private val filterResolver: AffectsFilterResolver,
    private val effectApplicator: EffectApplicator,
) {
    /**
     * @param effects the Layer-4 effects in timestamp order
     * @param affectedSets the objects of the multi-part abilities that have started to apply (CR 613.6)
     * @param gate narrows a re-resolved affected set to what the effect's controller gates allow
     */
    fun apply(
        effects: List<ContinuousEffect>,
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>,
        affectedSets: AffectedSets,
        gate: (ContinuousEffect) -> ContinuousEffect,
    ) {
        val pending = effects
            .groupBy { effect -> effect.group ?: EffectIdentity(effect) }
            .mapTo(mutableListOf()) { (_, parts) -> TypeEffect(parts) }
        val run = Run(state, projectedValues, affectedSets, gate)
        while (pending.isNotEmpty()) {
            val next = run.nextToApply(pending)
            pending.removeAt(pending.indexOfFirst { it === next })
            run.applyNow(next)
        }
    }

    /** Keeps two equal ungrouped effects apart (two copies of one lord both apply). */
    private class EffectIdentity(private val effect: ContinuousEffect) {
        override fun equals(other: Any?) = other is EffectIdentity && other.effect === effect
        override fun hashCode() = System.identityHashCode(effect)
    }

    /** One continuous effect's Layer-4 parts, with the type information it reads and writes. */
    private class TypeEffect(val parts: List<ContinuousEffect>) {
        val head = parts.first()
        private val filters = parts.map { it.affectsFilter }.distinct()

        /** One part for each set of objects the effect names. */
        val subjects = filters.map { filter -> parts.first { it.affectsFilter == filter } }
        val conditional = head.sourceCondition != null || head.grantCondition != null

        private val filterReadsCardTypes: Boolean = filters.any { it != null && readsCardTypes(it) }
        private val filterReadsSubtypes: Boolean = filters.any { it != null && readsSubtypes(it) }
        // What a condition reads isn't known, so it counts as reading everything.
        val readsCardTypes: Boolean = filterReadsCardTypes || conditional
        val readsSubtypes: Boolean = filterReadsSubtypes || conditional

        val writesCardTypes = parts.any {
            it.modification is Modification.AddType || it.modification is Modification.RemoveType ||
                it.modification is Modification.SetCardTypes
        }
        val writesSubtypes = parts.any {
            it.modification !is Modification.AddType && it.modification !is Modification.RemoveType
        }
        val setsBasicLandTypes = parts.any { it.modification.setsBasicLandTypes() }

        /**
         * Whether the effect comes from its source's own rules text, which setting that source's
         * basic land type removes (CR 305.7). An ability another effect gave it isn't rules text.
         */
        val fromRulesText = head.fromStaticAbility && head.grantedBy == null && head.abilityGainedAt == null
    }

    private inner class Run(
        private val state: GameState,
        private val projectedValues: MutableMap<EntityId, MutableProjectedValues>,
        private val affectedSets: AffectedSets,
        private val gate: (ContinuousEffect) -> ContinuousEffect,
    ) {
        // Both hold for the current projection only; applyNow clears them.
        private val objectsNow = IdentityHashMap<TypeEffect, Map<AffectsFilter?, Set<EntityId>>>()
        private val dependencies = IdentityHashMap<TypeEffect, List<TypeEffect>>()

        /** The earliest effect that waits for nothing outside a dependency loop it is part of. */
        fun nextToApply(pending: List<TypeEffect>): TypeEffect {
            if (pending.size == 1) return pending.single()
            return pending.firstOrNull { candidate ->
                dependenciesOf(candidate, pending).isEmpty() ||
                    reachableFrom(candidate, pending).let { reached ->
                        reached.all { candidate === it || reachableFrom(it, pending).any { back -> back === candidate } }
                    }
            } ?: pending.first()
        }

        fun applyNow(effect: TypeEffect) {
            if (exists(effect, projectedValues)) {
                val affected = effect.subjects.associate { it.affectsFilter to affectedSets.lock(it, matching(it, projectedValues)) }
                applyParts(effect, affected, projectedValues)
            } else {
                affectedSets.lose(effect.head)
            }
            objectsNow.clear()
            dependencies.clear()
        }

        private fun applyParts(
            effect: TypeEffect,
            affected: Map<AffectsFilter?, Set<EntityId>>,
            values: MutableMap<EntityId, MutableProjectedValues>,
        ) = effect.parts.forEach {
            effectApplicator.applyEffect(it.copy(affectedEntities = affected[it.affectsFilter].orEmpty()), state, values)
        }

        private fun reachableFrom(start: TypeEffect, pending: List<TypeEffect>): List<TypeEffect> {
            val reached = mutableListOf<TypeEffect>()
            val queue = ArrayDeque(dependenciesOf(start, pending))
            while (queue.isNotEmpty()) {
                val effect = queue.removeFirst()
                if (reached.any { it === effect }) continue
                reached += effect
                queue += dependenciesOf(effect, pending)
            }
            return reached
        }

        private fun dependenciesOf(effect: TypeEffect, pending: List<TypeEffect>): List<TypeEffect> =
            dependencies.getOrPut(effect) { pending.filter { it !== effect && dependsOn(effect, it) } }

        private fun dependsOn(effect: TypeEffect, other: TypeEffect): Boolean {
            // An effect already applying in an earlier layer keeps its set of objects (CR 613.6).
            if (effect.subjects.all { affectedSets[it] != null }) return false
            val couldLoseAbility = effect.fromRulesText && !affectedSets.hasBegun(effect.head) && other.setsBasicLandTypes
            val readsWhatOtherWrites = (effect.readsCardTypes && other.writesCardTypes) ||
                (effect.readsSubtypes && other.writesSubtypes)
            if (!couldLoseAbility && !readsWhatOtherWrites) return false

            val otherObjects = objectsOf(other)
            val touched = otherObjects.values.flatMapTo(HashSet()) { it }
            if (touched.isEmpty()) return false
            if (couldLoseAbility && !readsWhatOtherWrites && effect.head.sourceId !in touched) return false

            val trial = projectedValues.toMutableMap()
            for (id in touched) {
                val values = projectedValues[id] ?: continue
                trial[id] = values.withTypesToTry()
            }
            applyParts(other, otherObjects, trial)
            return exists(effect, trial) != exists(effect, projectedValues) ||
                objects(effect, trial) != objectsOf(effect)
        }

        private fun objectsOf(effect: TypeEffect): Map<AffectsFilter?, Set<EntityId>> =
            objectsNow.getOrPut(effect) { objects(effect, projectedValues) }

        /** The objects each part of [effect] would apply to over [values]; none while it doesn't exist or its condition is false. */
        private fun objects(
            effect: TypeEffect,
            values: Map<EntityId, MutableProjectedValues>,
        ): Map<AffectsFilter?, Set<EntityId>> {
            val applies = exists(effect, values) &&
                (!effect.conditional || effectApplicator.conditionsHold(effect.head, state, values))
            return effect.subjects.associate { part ->
                part.affectsFilter to (affectedSets[part] ?: if (applies) matching(part, values) else emptySet())
            }
        }

        private fun exists(effect: TypeEffect, values: Map<EntityId, MutableProjectedValues>): Boolean =
            !effect.fromRulesText || affectedSets.hasBegun(effect.head) || values[effect.head.sourceId]?.lostRulesTextToLandType != true

        private fun matching(part: ContinuousEffect, values: Map<EntityId, MutableProjectedValues>): Set<EntityId> {
            val filter = part.affectsFilter
            if (filter == null || !readsCardTypes(filter) && !readsSubtypes(filter)) return part.affectedEntities
            val resolved = filterResolver.resolveAffectedEntities(state, part.sourceId, filter, values, part.controllerId)
            return gate(part.copy(affectedEntities = resolved)).affectedEntities
        }
    }
}

/** Whether this makes a land a basic land type, which takes its rules-text abilities away (CR 305.7). */
private fun Modification.setsBasicLandTypes(): Boolean =
    (this is Modification.SetBasicLandTypes && subtypes.isNotEmpty()) || this is Modification.SetBasicLandTypesFromChosen
