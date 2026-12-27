package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.damage.DealDamageExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Deals the adjacent damage steps of one sentence as one damage event: "deals 2 damage to any
 * target and 3 damage to itself" (Psionic Sliver), "2 damage to each creature and each player"
 * (Volcanic Fallout's two loops). Every amount and recipient is read before any of the damage is
 * dealt, one replacement chain covers all of it, and its events are one instruction
 * ([com.wingedsheep.engine.core.DamageDealtEvent.continuesInstruction]), so a lifelink source
 * gains life once and a "whenever this is dealt damage" ability triggers once.
 *
 * Which steps belong together is [damageInstructionAt]'s call.
 */
class DamageInstructionExecutor(
    private val forEachExecutor: ForEachExecutor,
    private val damageExecutor: DealDamageExecutor,
) {
    /** Deal [effect], a composite holding the steps of one instruction and nothing else. */
    fun execute(state: GameState, effect: CompositeEffect, context: EffectContext): EffectResult {
        var prepared = state
        val replaySteps = ArrayList<Effect>(effect.effects.size)
        val steps = effect.effects.map { step ->
            if (step is ForEachEffect) {
                val loop = forEachExecutor.prepareDamageLoop(prepared, step, context)
                prepared = loop.state
                replaySteps += loop.replayEffect
                loop.step
            } else {
                replaySteps += step
                DealDamageExecutor.Step(step as DealDamageEffect, listOf(context))
            }
        }
        return damageExecutor.executeSimultaneously(prepared, steps, effect.copy(effects = replaySteps), context)
    }
}

/**
 * The steps of the damage instruction that opens at [index] of [steps], or an empty list when there
 * is no such step or it isn't damage. "Deals 4 damage to target creature and 2 damage to that creature's controller"
 * is one instruction authored as two adjacent damage steps: a damage step directly after a damage
 * step with the same source in the same sequence continues it. Any other step in between — a
 * condition or a nested sequence included, so `Effects.Sentences` keeps a second sentence ("If this
 * spell was kicked, it also deals …") apart — or a different source opens a new one.
 *
 * A shared storeDamagedAs collects the recipients of the whole instruction. A different output,
 * a stored amount or a split of excess damage starts a separate instruction.
 */
internal fun damageInstructionAt(steps: List<Effect>, index: Int): List<Effect> {
    val first = steps.getOrNull(index)?.let(::simultaneousDamageOf) ?: return emptyList()
    if (first.standsAlone) return listOf(steps[index])
    var end = index + 1
    while (end < steps.size) {
        val next = simultaneousDamageOf(steps[end]) ?: break
        if (next.standsAlone || next.storeDamagedAs != first.storeDamagedAs ||
            (next.damageSource ?: EffectTarget.Self) != (first.damageSource ?: EffectTarget.Self)) break
        end++
    }
    return steps.subList(index, end)
}

private val DealDamageEffect.standsAlone: Boolean
    get() = excessToController || excessDamageVariable != null || damageDealtVariable != null

/** The inner loop of a loop over damage sources, and the steps that name the current source for it. */
internal class NestedDamageLoop(val named: List<GatherCardsEffect>, val loop: ForEachEffect)

/**
 * "They each deal 1 damage to each creature" (The Western Cloud): a loop over the sources whose body
 * names the current one (`storeEntity`) and then loops over the recipients. Every source deals its
 * damage at the same time, so both loops are one step. Null for any other body.
 */
internal fun nestedDamageLoopOf(effect: ForEachEffect): NestedDamageLoop? {
    if (effect.space !is IterationSpace.Collection) return null
    val steps = (effect.body as? CompositeEffect)?.effects ?: return null
    val named = steps.dropLast(1).map { step ->
        (step as? GatherCardsEffect)?.takeIf { it.source is CardSource.Entity } ?: return null
    }
    val loop = steps.lastOrNull() as? ForEachEffect ?: return null
    return NestedDamageLoop(named, loop).takeIf { loop.body is DealDamageEffect }
}

/**
 * The damage effect [effect] deals as one simultaneous step: a bare damage effect, or a loop whose
 * body is one damage effect over a space dealt all at once. Null for anything else.
 */
internal fun simultaneousDamageOf(effect: Effect): DealDamageEffect? = when (effect) {
    is DealDamageEffect -> effect
    is ForEachEffect -> when (effect.space) {
        IterationSpace.Targets, is IterationSpace.TargetsOf,
        is IterationSpace.Group, is IterationSpace.Collection, is IterationSpace.Players ->
            effect.body as? DealDamageEffect ?: nestedDamageLoopOf(effect)?.let { simultaneousDamageOf(it.loop) }
        else -> null
    }
    else -> null
}
