package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import kotlin.reflect.KClass

/**
 * Executor for CompositeEffect: starts an [com.wingedsheep.engine.core.EffectProgram] whose root
 * is the composite and runs it with [EffectProgramInterpreter]. Nested composites are positions in
 * that one program; if a step pauses for a decision, the program's frame waits beneath it.
 *
 * A composite that is nothing but the steps of one damage instruction ([damageInstructionAt]) has
 * no sequence to run: [damageInstructions] deals all of it at once. One that is nothing but the
 * moves of one instruction runs them remembering every permanent as it was before any of them left
 * ([moveInstructions]).
 *
 * @param interpreter The registry's one interpreter. Each child runs one resolution depth
 *   below the composite, as it did when the composite executor called the registry's recursion for
 *   each child; the program's context carries that depth, so a resumed run keeps it.
 */
class CompositeEffectExecutor(
    private val interpreter: EffectProgramInterpreter,
    private val damageInstructions: DamageInstructionExecutor,
    private val moveInstructions: MoveInstructions,
) : EffectExecutor<CompositeEffect> {

    override val effectType: KClass<CompositeEffect> = CompositeEffect::class

    override fun execute(
        state: GameState,
        effect: CompositeEffect,
        context: EffectContext
    ): EffectResult {
        val steps = damageInstructionAt(effect.effects, 0)
        if (steps.size > 1 && steps.size == effect.effects.size) {
            return damageInstructions.execute(state, effect, context)
        }
        val oneMove = !effect.stopOnError && moveInstructions.at(state, effect.effects, 0, context).size == effect.effects.size &&
            effect.effects.isNotEmpty()
        val inside = if (oneMove) moveInstructions.remembering(state, effect.effects, context) else context
        return interpreter.run(state, effect, inside.copy(resolutionDepth = inside.resolutionDepth + 1))
    }
}
