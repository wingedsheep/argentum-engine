package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.mechanics.stack.StackPlacement
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LinkedTargetPlayers
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId

/** Writes changed targets onto a spell or ability already on the stack. */
internal object StackRetargeting {

    /**
     * [stackObjectId] with [newTargets] in place of its current targets, slot for slot. Everything
     * the object recorded per target follows: the per-mode and per-splice slices of the flat list,
     * and a division announced at cast, whose amounts stay with their slots (CR 115.7f).
     *
     * Each object or player that wasn't a target before becomes one now, so ward and every other
     * becomes-target trigger sees the change (CR 603.2e); one that already was doesn't again.
     * Changing targets is neither choosing them as the object goes on the stack nor a crime, so
     * neither of those is announced.
     *
     * [keptSlots] are the slots whose target is unchanged: it stays the object it was, even one
     * that has since left and come back (CR 115.7d). A random reselection keeps none, since it can
     * land on the returned object, which is a new target.
     */
    fun replaceTargets(
        state: GameState,
        stackObjectId: EntityId,
        newTargets: List<ChosenTarget>,
        keptSlots: Set<Int>? = null,
    ): EffectResult {
        val current = state.getEntity(stackObjectId)?.get<TargetsComponent>() ?: return EffectResult.success(state)
        val old = current.targets
        // Identity is recorded per object, not per slot, so an object also chosen for a changed slot
        // is judged as it is now.
        val (keptTargets, changedTargets) = newTargets.withIndex()
            .partition { (slot, target) -> if (keptSlots != null) slot in keptSlots else target == old.getOrNull(slot) }
        val keptIds = keptTargets.mapNotNullTo(HashSet()) { ContestedRetargetLogic.entityIdOf(it.value) }
        changedTargets.mapNotNull { ContestedRetargetLogic.entityIdOf(it.value) }.forEach(keptIds::remove)
        val oldIds = old.mapNotNullTo(HashSet(), ContestedRetargetLogic::entityIdOf)
        val becameTargets = newTargets.distinct().filter { target ->
            val id = ContestedRetargetLogic.entityIdOf(target) ?: return@filter false
            id !in keptIds && (id !in oldIds || current.isDifferentObject(state, id))
        }
        val retargetedState = writeTargets(state, stackObjectId, current, current.retargeted(state, newTargets, keptIds))
        return announce(LinkedTargetPlayers.record(retargetedState, stackObjectId), stackObjectId, becameTargets)
    }

    private fun announce(state: GameState, stackObjectId: EntityId, becameTargets: List<ChosenTarget>): EffectResult {
        val controllerId = TargetResolutionUtils.stackObjectController(state, stackObjectId)
            ?: return EffectResult.success(state)
        val sourceIsSpell = state.getEntity(stackObjectId)?.has<SpellOnStackComponent>() == true
        val events = mutableListOf<GameEvent>()
        val announced = becameTargets.fold(state) { acc, target ->
            StackPlacement.emitBecomesTarget(acc, target, stackObjectId, controllerId, events, sourceIsSpell)
        }
        return EffectResult.success(announced, events)
    }

    private fun writeTargets(
        state: GameState,
        stackObjectId: EntityId,
        current: TargetsComponent,
        replacement: TargetsComponent,
    ): GameState {
        val old = current.targets
        val newTargets = replacement.targets
        return state.updateEntity(stackObjectId) { container ->
            val retargeted = container.with(replacement)
            val spell = container.get<SpellOnStackComponent>()
            val triggered = container.get<TriggeredAbilityOnStackComponent>()
            val activated = container.get<ActivatedAbilityOnStackComponent>()
            when {
                spell != null -> {
                    val spliced = spell.splicedTargetsOrdered
                    val ownTargets = newTargets.dropLast(spliced.sumOf { it.size })
                    retargeted.with(
                        spell.copy(
                            modeTargetsOrdered = resliced(spell.modeTargetsOrdered, ownTargets),
                            splicedTargetsOrdered = resliced(spliced, newTargets),
                            damageDistribution = redivided(spell.damageDistribution, old, newTargets),
                        )
                    )
                }
                triggered != null -> retargeted.with(
                    triggered.copy(
                        modeTargetsOrdered = resliced(triggered.modeTargetsOrdered, newTargets),
                        damageDistribution = redivided(triggered.damageDistribution, old, newTargets),
                    )
                )
                activated != null -> retargeted.with(
                    activated.copy(
                        modeTargetsOrdered = resliced(activated.modeTargetsOrdered, newTargets),
                        damageDistribution = redivided(activated.damageDistribution, old, newTargets),
                    )
                )
                else -> retargeted
            }
        }
    }

    /** The tail of [targets] cut into slices the size of [slices]. */
    fun resliced(slices: List<List<ChosenTarget>>, targets: List<ChosenTarget>): List<List<ChosenTarget>> {
        var cursor = targets.size - slices.sumOf { it.size }
        if (slices.isEmpty() || cursor < 0) return slices
        return slices.map { slice -> targets.subList(cursor, cursor + slice.size).toList().also { cursor += slice.size } }
    }

    /** [division] with each amount moved from its target in [old] to the one in the same slot of [new]. */
    fun redivided(
        division: Map<EntityId, Int>?,
        old: List<ChosenTarget>,
        new: List<ChosenTarget>,
    ): Map<EntityId, Int>? {
        if (division.isNullOrEmpty()) return division
        val moves = old.zip(new)
            .mapNotNull { (from, to) ->
                val fromId = ContestedRetargetLogic.entityIdOf(from) ?: return@mapNotNull null
                val toId = ContestedRetargetLogic.entityIdOf(to) ?: return@mapNotNull null
                fromId to toId
            }
            .distinct()
        return buildMap {
            for ((from, to) in moves) division[from]?.let { put(to, (get(to) ?: 0) + it) }
        }
    }
}

/**
 * What [stackObjectId] says it targets now, for the legality of a new target (CR 115.7a). A spell records
 * the printed words, so its text changes are applied here; an ability's were put in its source's words
 * as it went on the stack.
 */
internal fun TargetsComponent.requirementsAsRead(state: GameState, stackObjectId: EntityId): List<TargetRequirement> =
    if (state.getEntity(stackObjectId)?.has<SpellOnStackComponent>() != true) targetRequirements
    else targetRequirements.applyTextReplacement(TextChanges.forSpell(state, stackObjectId))
