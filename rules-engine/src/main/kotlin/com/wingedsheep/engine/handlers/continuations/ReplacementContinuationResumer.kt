package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.replacement.*
import com.wingedsheep.engine.state.GameState

/**
 * Continuation resumers for the replacement effect system.
 *
 * Handles:
 * - [ReplacementChoiceContinuation] — player chose between competing replacements
 *   (decision-driven resumer)
 * - [ReplacementResolveContinuation] — after a replacement chain completes,
 *   resume the original context (auto-resumer)
 */
class ReplacementContinuationResumer(
    private val processor: ReplacementEffectProcessor,
    private val services: EngineServices
) : ContinuationResumerModule, AutoResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(ReplacementChoiceContinuation::class, ::resumeReplacementChoice),
        resumer(DamageReplacementContinuation::class, ::resumeDamageReplacement),
        resumer(KeywordActionInsteadContinuation::class, ::resumeKeywordActionInstead)
    )

    private fun resumeDamageReplacement(state: GameState, continuation: DamageReplacementContinuation,
        response: DecisionResponse, checkForMore: CheckForMore): ExecutionResult {
        val answer = if (continuation.numberPrefix != null && continuation.numberMax != null) {
            (response as? NumberChosenResponse)?.number?.takeIf { it in continuation.numberMin..continuation.numberMax }
                ?.let { continuation.numberPrefix + it }
        } else when (response) {
                is OptionChosenResponse -> continuation.optionKeys.getOrNull(response.optionIndex)
                is YesNoResponse -> continuation.optionKeys.getOrNull(if (response.choice) 0 else 1)
                else -> null
            }
        if (answer == null) return ExecutionResult.error(state, "Expected a valid damage replacement answer")
        val recorded = com.wingedsheep.engine.handlers.effects.damage.DamageReplacementChain.record(state, continuation.choiceKey, answer)
        val replay = com.wingedsheep.engine.handlers.effects.damage.DamageReplacementReveals.begin(recorded)
        val result = if (continuation.effect != null && continuation.context != null)
            services.effectExecutorRegistry.execute(replay, continuation.effect, continuation.context)
        else com.wingedsheep.engine.handlers.effects.damage.DamageReplacementChain.deal(
            services.zones, replay, continuation.instances, continuation.causeControllerId, excessToController = continuation.excessToController)
        if (result.outcome is Outcome.Paused) return ExecutionResult.propagatePause(result.state, result.events)
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    override fun autoResumers(): List<AutoResumer<*>> = listOf(
        autoResumer(ReplacementRidersContinuation::class) { state, continuation, events, checkForMore ->
            val result = ReplacementRiders.drain(state.copy(
                pendingReplacementRiders = state.pendingReplacementRiders + continuation.riders),
                services.effectExecutorRegistry::execute)
            if (result.outcome is Outcome.Paused) ExecutionResult.propagatePause(result.state, events + result.events)
            else checkForMore(result.state, events + result.events)
        },
        autoResumer(AssignCombatDamageContinuation::class) { state, continuation, events, checkForMore ->
            val result = services.combatManager.applyCombatDamage(state, firstStrike = continuation.firstStrike)
            if (result.outcome !is Outcome.Done) result.copy(events = events + result.events)
            else checkForMore(result.state, events + result.events)
        },
        autoResumer(PerformLifeGainContinuation::class) { state, continuation, events, checkForMore ->
            val (gained, event) = com.wingedsheep.engine.handlers.effects.DamageUtils.gainLifePrimitive(
                state, continuation.playerId, continuation.amount, continuation.causeControllerId)
            checkForMore(gained, events + listOfNotNull(event))
        },
        autoResumer(RestoreReplacementChainContinuation::class) { state, continuation, events, checkForMore ->
            checkForMore(state.copy(activeReplacementChain = continuation.previous), events)
        },
        autoResumer(ReplacementResolveContinuation::class) { state, continuation, events, checkForMore ->
            resumeReplacementResolve(state, continuation, events, checkForMore)
        }
    )

    /**
     * Resume a keyword action after the player answered an optional "instead" replacement
     * ([KeywordActionInsteadContinuation]). Yes: the replacement's effect runs rooted at its
     * source, and the action doesn't happen. No: the remaining offers are put in turn, and with
     * none left the action runs as printed.
     */
    private fun resumeKeywordActionInstead(
        state: GameState,
        continuation: KeywordActionInsteadContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for a keyword-action replacement")
        }
        val execute = services.effectExecutorRegistry::execute
        val offer = continuation.offers.first()
        val result = if (response.choice) {
            execute(state, offer.replacementEffect,
                com.wingedsheep.engine.handlers.effects.KeywordActionReplacements.replacementContext(state, offer))
        } else {
            com.wingedsheep.engine.handlers.effects.KeywordActionReplacements.offerInstead(
                state, continuation.action, continuation.offers.drop(1),
                continuation.reissue, continuation.actionContext, execute
            )
        }.toExecutionResult()
        if (result.outcome is Outcome.Paused) return result
        return checkForMore(result.state, result.events.toList())
    }

    /**
     * Resume after the player chose one of multiple competing replacement
     * effects (CR 616.1e).
     *
     * Delegates outcome computation to [ReplacementEffectProcessor.applySingle],
     * then manages lifecycle (NextUse shield consumption) before resuming
     * the original context.
     */
    private fun resumeReplacementChoice(
        state: GameState,
        continuation: ReplacementChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for replacement")
        }

        val chosenIndex = response.optionIndex
        if (chosenIndex < 0 || chosenIndex >= continuation.options.size) {
            return ExecutionResult.error(state, "Invalid replacement choice index: $chosenIndex")
        }

        val chosen = continuation.options[chosenIndex]

        // The processor's applySingle() builds the execution context from floating-shield
        // data when applicable, returning it in ProcessorResult.Resolved.executionContext.
        // Pass continuation.context for condition evaluation during recursive processing.
        val context = continuation.context

        // Push domain-specific remainder continuation (e.g. remaining draws
        // in the draw loop) before the replacement resolves, so it sits below
        // any ReplacementResolveContinuation in the stack and can resume after
        // the replacement effect completes.
        val stateWithRemaining = continuation.pendingEvent.remainderContinuation(state)
            ?.let { state.pushContinuation(it) }
            ?: state

        // Compute the outcome.
        val result = processor.applySingle(
            state = stateWithRemaining,
            gathered = chosen,
            event = continuation.pendingEvent,
            alreadyApplied = continuation.alreadyApplied,
            parentOrigin = continuation.context?.programOrigin,
        )

        return when (result) {
            is ProcessorResult.Resolved -> {
                // Consume NextUse floating-effect shield if applicable (caller's lifecycle responsibility).
                val stateAfterLifecycle = if (result.identity is ReplacementEffectIdentity.FloatingIdentity) {
                    processor.consumeFloatingEffect(result.state, result.identity.floatingId)
                } else {
                    result.state
                }
                when (val outcome = result.outcome) {
                    is ReplacementOutcome.Replaced -> {
                        val execCtx = result.executionContext ?: context
                        handleReplacedOutcome(stateAfterLifecycle, outcome, execCtx, checkForMore,
                            drawParentChain = state.activeReplacementChain,
                            restoreDrawChain = continuation.pendingEvent is PendingGameEvent.DrawPending ||
                                continuation.pendingEvent is PendingGameEvent.DrawAmountPending)
                    }
                    is ReplacementOutcome.Consumed -> checkForMore(stateAfterLifecycle, emptyList())
                    is ReplacementOutcome.Modified -> {
                        // Unlike Replaced/Consumed — where the replacement *is* what happens —
                        // a Modified outcome leaves the (modified) event still to be performed.
                        // The call site that would have performed it returned when this paused,
                        // so the event supplies a frame that performs it on resume. Without
                        // this the whole instruction is silently dropped.
                        val performFrame = outcome.modifiedEvent.performContinuation(stateAfterLifecycle)
                        // CR 614.5 is per-event: this event is done being replaced, so the
                        // chain must not leak into the events performing it carries.
                        val cleared = stateAfterLifecycle.copy(activeReplacementChain = null)
                        val stateToResume = performFrame?.let { cleared.pushContinuation(it) } ?: cleared
                        checkForMore(stateToResume, emptyList())
                    }
                }
            }
            is ProcessorResult.Paused -> {
                ExecutionResult.propagatePause(result.state, result.events)
            }
            is ProcessorResult.Pass -> {
                // Shouldn't happen — the chosen effect was matched
                error("resumeReplacementChoice returned a Pass result")
            }
        }
    }

    /**
     * Auto-resume after a replacement chain has fully resolved. Pops the
     * [ReplacementResolveContinuation] and calls checkForMore so the original
     * execution context resumes.
     */
    private fun resumeReplacementResolve(
        state: GameState,
        continuation: ReplacementResolveContinuation,
        events: List<GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        // The new effect has completed executing. Resume the original context
        // by calling checkForMore.
        return checkForMore(state, events)
    }

    /**
     * Execute the replacement effect for a [ReplacementOutcome.Replaced],
     * then push a [ReplacementResolveContinuation] so the original context
     * resumes after the new effect completes.
     */
    private fun handleReplacedOutcome(
        state: GameState,
        outcome: ReplacementOutcome.Replaced,
        context: EffectContext?,
        checkForMore: CheckForMore,
        drawParentChain: Set<ReplacementEffectIdentity>? = null,
        restoreDrawChain: Boolean = false
    ): ExecutionResult {
        val resumeContinuation = ReplacementResolveContinuation

        val stateWithResumeFrame = state.pushContinuation(resumeContinuation).let {
            // `applied` keeps the chain the processor stamped (CR 614.5) in force across a
            // pause inside the replacement effect, scoped to it until the frame pops.
            if (restoreDrawChain) it.pushContinuation(RestoreReplacementChainContinuation(drawParentChain,
                applied = state.activeReplacementChain ?: emptySet())) else it
        }

        // Execute the new effect
        if (context != null) {
            // The processor stamped activeReplacementChain onto stateWithResumeFrame
            // with all effects applied in this chain, so nested effect execution
            // won't re-trigger them. Clear the chain after execution so the
            // ReplacementResolveContinuation and any remaining draws resume fresh.
            val effectResult = services.effectExecutorRegistry.execute(stateWithResumeFrame, outcome.newEffect, context)
            if (effectResult.outcome is Outcome.Paused) {
                // Clear chain on pause so subsequent execution is unaffected.
                val clearedState = if (state.continuationStack.any { it is RestoreReplacementChainContinuation })
                    effectResult.state else effectResult.state.copy(activeReplacementChain = null)
                return ExecutionResult(clearedState, effectResult.events, effectResult.outcome)
            }
            val clearedState = effectResult.state.copy(activeReplacementChain = null)
            return checkForMore(clearedState, effectResult.events)
        }

        return checkForMore(stateWithResumeFrame, emptyList())
    }
}
