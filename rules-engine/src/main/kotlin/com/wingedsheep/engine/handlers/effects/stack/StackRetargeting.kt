package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.state.GameState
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
     */
    fun replaceTargets(state: GameState, stackObjectId: EntityId, newTargets: List<ChosenTarget>): GameState {
        val current = state.getEntity(stackObjectId)?.get<TargetsComponent>() ?: return state
        val old = current.targets
        return state.updateEntity(stackObjectId) { container ->
            val retargeted = container.with(current.retargeted(state, newTargets))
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
    private fun resliced(slices: List<List<ChosenTarget>>, targets: List<ChosenTarget>): List<List<ChosenTarget>> {
        var cursor = targets.size - slices.sumOf { it.size }
        if (slices.isEmpty() || cursor < 0) return slices
        return slices.map { slice -> targets.subList(cursor, cursor + slice.size).toList().also { cursor += slice.size } }
    }

    private fun redivided(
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
