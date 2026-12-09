package com.wingedsheep.engine.handlers.effects.permanent.protection

import com.wingedsheep.engine.core.ChooseColorThenContinuation
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.ChooserResolution
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect
import kotlin.reflect.KClass

/**
 * Executor for [ChooseColorThenEffect] — generic "choose a color, then run X".
 *
 * Pauses for a color decision and pushes a [ChooseColorThenContinuation] carrying
 * the inner effect plus a snapshot of the current [EffectContext]. The resumer
 * dispatches the inner effect with `chosenColor` set, so atomic per-color grants
 * read the chosen color uniformly via `EffectContext`.
 */
class ChooseColorThenExecutor(
    private val decisionHandler: DecisionHandler
) : EffectExecutor<ChooseColorThenEffect> {

    override val effectType: KClass<ChooseColorThenEffect> = ChooseColorThenEffect::class

    override fun execute(
        state: GameState,
        effect: ChooseColorThenEffect,
        context: EffectContext
    ): EffectResult {
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: "Unknown"

        // "Of its controller's choice" (Pale Wayfarer) hands the pick to another player; the
        // resolving ability's own context is untouched, so `then` still runs as its controller's.
        val chooserId = when (val outcome = ChooserResolution.resolve(state, effect.chooser, context)) {
            is ChooserResolution.Outcome.Resolved -> outcome.playerId
            is ChooserResolution.Outcome.NeedsOpponentPick -> return ChooserResolution.pauseForOpponentPick(
                state, outcome.opponents, effect, context,
                prompt = "Choose which opponent chooses a color"
            )
            is ChooserResolution.Outcome.Unresolvable ->
                return EffectResult.error(state, "ChooseColorThen chooser: ${outcome.reason}")
        }

        val continuation = ChooseColorThenContinuation(
            controllerId = chooserId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            then = effect.then,
            baseContext = context
        )

        val decisionResult = decisionHandler.createColorDecision(
            state = state,
            playerId = chooserId,
            sourceId = context.sourceId,
            sourceName = sourceName,
            prompt = effect.prompt,
            phase = DecisionPhase.RESOLUTION,
            answer = continuation,
            maxColors = effect.maxColors
        )

        return EffectResult.propagatePause(
            decisionResult.state,
            decisionResult.events
        )
    }
}
