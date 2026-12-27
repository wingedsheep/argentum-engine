package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.sdk.model.EntityId

/** The multi-layer static ability of one permanent that an effect is part of. */
internal data class EffectGroup(val sourceId: EntityId, val groupId: String)

/**
 * The parts of one [EffectGroup] that name the same objects. "This creature gets +2/+2 and creatures
 * you control have vigilance" is one effect with two of these.
 */
internal data class AffectedGroup(val effect: EffectGroup, val filter: AffectsFilter?)

internal val ContinuousEffect.group: EffectGroup?
    get() = groupId?.let { EffectGroup(sourceId, it) }

internal val ContinuousEffect.affectedGroup: AffectedGroup?
    get() = group?.let { AffectedGroup(it, affectsFilter) }

/**
 * The objects each multi-layer effect applies to in one projection. A part keeps the set it had in
 * the first layer it applied in, "even if the ability generating the effect is removed during this
 * process" (CR 613.6), and so do the other parts that name the same objects. A part that names
 * different objects has a set of its own.
 */
internal class AffectedSets {
    private val sets = HashMap<AffectedGroup, Set<EntityId>>()
    private val begun = HashSet<EffectGroup>()
    private val lost = HashSet<EffectGroup>()

    /** The set [effect] is held to, or null while it is free to change. */
    operator fun get(effect: ContinuousEffect): Set<EntityId>? {
        val group = effect.group ?: return null
        return if (group in lost) emptySet() else sets[AffectedGroup(group, effect.affectsFilter)]
    }

    /** Holds [effect] to the set it already has, or else to [resolved]. A single-layer effect is never held. */
    fun lock(effect: ContinuousEffect, resolved: Set<EntityId>): Set<EntityId> {
        val group = effect.group ?: return resolved
        if (group in lost) return emptySet()
        begun += group
        return sets.getOrPut(AffectedGroup(group, effect.affectsFilter)) { resolved }
    }

    /** Whether any part of [effect] has begun to apply. */
    fun hasBegun(effect: ContinuousEffect): Boolean = effect.group?.let { it in begun } == true

    /** The ability behind [effect] was gone before any part of it applied, so none of them ever does. */
    fun lose(effect: ContinuousEffect) {
        effect.group?.let(lost::add)
    }
}
