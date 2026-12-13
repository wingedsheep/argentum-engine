package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * The preventable damage spells and abilities waiting on the stack would deal to what they target:
 * a printed or {X} amount (Lightning Bolt, Blaze) or an announced share (Arc Lightning). Anything
 * else — a board-derived amount, a modal spell, a kicked one, damage to a whole group — reads as none.
 */
internal object StackDamage {

    /** The damage everything on the stack would deal to [target], when it can be read. */
    fun aimedAt(state: GameState, target: EntityId): Int =
        state.stack.sumOf { id -> state.getEntity(id)?.let { dealtTo(it, target) } ?: 0 }

    private fun dealtTo(item: ComponentContainer, target: EntityId): Int {
        val chosen = item.get<TargetsComponent>() ?: return 0
        val targets = chosen.targets.map { it.toEntityId() }
        if (target !in targets) return 0
        val spell = item.get<SpellOnStackComponent>()
        val triggered = item.get<TriggeredAbilityOnStackComponent>()
        val activated = item.get<ActivatedAbilityOnStackComponent>()
        val effect: Effect = when {
            spell != null -> item.get<CardComponent>()?.spellEffect
                ?.takeIf { spell.faceIndex == null && spell.declaredCostSlot == null }
            else -> triggered?.effect ?: activated?.effect
        } ?: return 0
        val shares = spell?.damageDistribution ?: triggered?.damageDistribution ?: activated?.damageDistribution
        val x = spell?.xValue ?: triggered?.xValue ?: activated?.xValue

        return EffectWalker.leaves(effect).sumOf { leaf ->
            when (leaf) {
                is DividedDamageEffect -> shares?.get(target) ?: if (targets.size == 1) leaf.totalDamage else 0
                is DealDamageEffect -> {
                    val slot = TargetPolarityAnalyzer.slotOf(leaf.target, chosen.targetRequirements)
                    // One requirement's picks are all its slot's; with several, only a list with one
                    // pick each says which pick is whose.
                    val hit = slot != null && (chosen.targetRequirements.size == 1 ||
                        (targets.size == chosen.targetRequirements.size && targets[slot] == target))
                    if (!hit || leaf.cantBePrevented) 0 else when (val amount = leaf.amount) {
                        is DynamicAmount.Fixed -> amount.amount
                        DynamicAmount.XValue -> x ?: 0
                        else -> 0
                    }
                }
                else -> 0
            }
        }
    }
}
