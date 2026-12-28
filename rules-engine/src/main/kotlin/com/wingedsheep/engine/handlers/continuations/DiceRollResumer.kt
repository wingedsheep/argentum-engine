package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.composite.RollDiceExecutor
import com.wingedsheep.engine.state.GameState

class DiceRollResumer(private val services: EngineServices) : ContinuationResumerModule {
    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(DiceRollContinuation::class, ::resume)
    )

    private fun resume(
        state: GameState,
        cursor: DiceRollContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val choice = (response as? OptionChosenResponse)?.optionIndex?.let(cursor.choices::getOrNull)
            ?: return ExecutionResult.error(state, "Choose one of the listed die options")
        val executor = RollDiceExecutor(services.dynamicAmountEvaluator, services.cardRegistry)
        val result = executor.resume(state, cursor, choice, services.effectExecutorRegistry::execute)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }
}
