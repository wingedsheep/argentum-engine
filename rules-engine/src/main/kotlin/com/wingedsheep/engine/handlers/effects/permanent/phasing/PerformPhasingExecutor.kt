package com.wingedsheep.engine.handlers.effects.permanent.phasing

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.PerformPhasingEffect
import kotlin.reflect.KClass

class PerformPhasingExecutor(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<PerformPhasingEffect> {

    override val effectType: KClass<PerformPhasingEffect> = PerformPhasingEffect::class

    override fun execute(
        state: GameState,
        effect: PerformPhasingEffect,
        context: EffectContext
    ): EffectResult {
        val events = mutableListOf<GameEvent>()
        val locked = PhaseInLocks.locked(state, cardRegistry, predicateEvaluator)
        val result = Phasing.changeStatus(state, locked = locked, events = events) { current, id ->
            predicateEvaluator.matches(current, state.projectedState, id, effect.filter, PredicateContext.fromEffectContext(context))
        }
        return EffectResult.success(result, events)
    }
}
