package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.outputsFoldedInto
import com.wingedsheep.engine.handlers.effects.CoinFlipService
import com.wingedsheep.engine.handlers.effects.permanent.counters.scheduleCounterRemoval
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.composite.FlipCoinExecutor
import com.wingedsheep.engine.handlers.effects.composite.FlipTwoCoinsExecutor
import com.wingedsheep.engine.handlers.effects.composite.RepeatWhileExecutor
import com.wingedsheep.sdk.scripting.effects.FlipCoinEffect
import com.wingedsheep.sdk.scripting.effects.FlipCoinsEffect
import com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect
import com.wingedsheep.sdk.scripting.effects.FlipTwoCoinsEffect
import com.wingedsheep.sdk.scripting.effects.PossibleTargetCopies
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.handlers.effects.permanent.counters.ProliferateExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.MoveChosenCountersFlow
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveAnyNumberOfCountersFlow
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId

/**
 * Handles miscellaneous continuation types:
 * - StormCopyTargetContinuation
 * - DistributeCountersContinuation
 * - DrawUpToContinuation
 * - RepeatWhileContinuation
 * - ReturnFromLinkedExileContinuation
 * - AddDynamicManaContinuation
 */
class MiscContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices,
    private val effectRunner: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter
) : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(TurnStartReplacementContinuation::class) { state, continuation, response, checkForMore ->
            val result = services.turnManager.resumeTurnStartReplacement(state, continuation, response)
            if (result.outcome is Outcome.Done) checkForMore(result.state, result.events) else result
        },
        resumer(DrawUpToContinuation::class, ::resumeDrawUpTo),
        resumer(RepeatWhileDecisionContinuation::class, ::resumeRepeatWhile),
        resumer(FlipCoinsUntilLossContinuation::class, ::resumeFlipCoinsUntilLoss),
        resumer(CoinFlipChoiceContinuation::class, ::resumeCoinFlipChoice),
        resumer(FlipOntoBattlefieldContinuation::class, ::resumeFlipOntoBattlefield),
        resumer(StormCopyTargetContinuation::class, ::resumeStormCopyTarget),
        resumer(StormCopyModalTargetContinuation::class, ::resumeStormCopyModalTarget),
        resumer(CopyEachSpellContinuation::class, ::resumeCopyEachSpell),
        resumer(CopyForPossibleTargetsContinuation::class, ::resumeCopyForPossibleTargets),
        resumer(CopyTriggeredAbilityTargetContinuation::class, ::resumeCopyTriggeredAbilityTarget),
        resumer(CopyActivatedAbilityTargetContinuation::class, ::resumeCopyActivatedAbilityTarget),
        resumer(CopyAbilityTargetContinuation::class, ::resumeCopyAbilityTarget),
        resumer(DistributeCountersContinuation::class, ::resumeDistributeCounters),
        resumer(RemoveAnyNumberOfCountersContinuation::class, ::resumeRemoveAnyNumberOfCounters),
        resumer(AddCountersUpToContinuation::class, ::resumeAddCountersUpTo),
        resumer(AddCountersOfChosenKindContinuation::class, ::resumeAddCountersOfChosenKind),
        resumer(com.wingedsheep.engine.core.PayAnyAmountOfLifeAsEntersContinuation::class, ::resumePayAnyAmountOfLifeAsEnters),
        resumer(MayPayLifeXContinuation::class, ::resumeMayPayLifeX),
        resumer(PayCountersContinuation::class, ::resumePayCounters),
        resumer(RemoveCountersFromAmongContinuation::class, ::resumeRemoveCountersFromAmong),
        resumer(ChooseSpellCastThisTurnContinuation::class, ::resumeChooseSpellCastThisTurn),
        resumer(ConvertCountersToTokensContinuation::class, ::resumeConvertCountersToTokens),
        resumer(MoveChosenCountersToTargetContinuation::class, ::resumeMoveChosenCountersToTarget),
        resumer(ProliferateContinuation::class, ::resumeProliferate),
        resumer(AddDynamicManaContinuation::class, ::resumeAddDynamicMana),
        resumer(AddManaPipsContinuation::class, ::resumeAddManaPip),
        resumer(ReturnFromLinkedExileContinuation::class) { state, continuation, response, checkForMore ->
            resumeReturnFromLinkedExile(state, continuation, response, checkForMore)
        }
    )

    /**
     * The player let go of a [com.wingedsheep.sdk.scripting.effects.FlipOntoBattlefieldEffect]
     * flip: roll where it lands, report the flight, and hand the permanents it counts to the next
     * pipeline step — none unless it turned over completely.
     */
    private fun resumeFlipOntoBattlefield(
        state: GameState,
        continuation: FlipOntoBattlefieldContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is FlipThrowResponse) {
            return ExecutionResult.error(state, "Expected a flip throw response")
        }
        val table = continuation.table
        val (landing, rolled) = state.nextRandom {
            com.wingedsheep.engine.mechanics.dexterity.FlipPhysics.land(
                table, response.velocityX, response.velocityY, response.spin, this
            )
        }
        val touched = com.wingedsheep.engine.mechanics.dexterity.FlipPhysics.touched(table, landing)
        val eligible = table.cards.filter { it.eligible }.map { it.entityId }.toSet()
        // The decision froze the game, so the table's permanents are still on the battlefield.
        val affected = if (landing.turnedOver) touched.filter { it in eligible } else emptyList()
        val event = CardFlippedOntoBattlefieldEvent(
            playerId = continuation.playerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            sourceImageUri = continuation.sourceImageUri,
            table = table,
            landing = landing,
            touched = touched,
            affected = affected,
        )
        val newState = exposeCollectionsToNextFrame(rolled, mapOf(continuation.storeTouchedAs to affected))
        return checkForMore(newState, listOf(event))
    }

    private fun resumeCopyTriggeredAbilityTarget(
        state: GameState,
        continuation: CopyTriggeredAbilityTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for triggered ability copy")
        }

        val selectedTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, targetIds) ->
                targetIds.map { entityId -> entityIdToChosenTarget(state, entityId) }
            }

        val sourceAbility = state.getEntity(continuation.abilityEntityId)
            ?.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()
            ?: return ExecutionResult.error(state, "Source triggered ability no longer on stack")

        val copy = com.wingedsheep.engine.handlers.effects.stack.CopyTargetTriggeredAbilityExecutor
            .cloneAbility(sourceAbility, continuation.controllerId)

        val stackResult = services.stackResolver.putTriggeredAbility(
            state = state,
            ability = copy,
            targets = selectedTargets,
            targetRequirements = continuation.targetRequirements
        )
        if (stackResult.outcome !is Outcome.Done) return stackResult

        return checkForMore(stackResult.newState, stackResult.events)
    }

    private fun resumeCopyActivatedAbilityTarget(
        state: GameState,
        continuation: CopyActivatedAbilityTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for activated ability copy")
        }

        val selectedTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, targetIds) ->
                targetIds.map { entityId -> entityIdToChosenTarget(state, entityId) }
            }

        val sourceAbility = state.getEntity(continuation.abilityEntityId)
            ?.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>()
            ?: return ExecutionResult.error(state, "Source activated ability no longer on stack")

        // CR 707.10: the copy inherits every cast-time value (X, sacrificed/tapped permanents) and
        // is controlled by the copier.
        val copy = sourceAbility.copy(controllerId = continuation.controllerId)

        val stackResult = services.stackResolver.putActivatedAbility(
            state = state,
            ability = copy,
            targets = selectedTargets,
            targetRequirements = continuation.targetRequirements,
            // CR 707.10: a copy isn't activated — suppress the AbilityActivatedEvent so the copy
            // doesn't itself re-trigger "whenever you activate an ability" abilities.
            emitActivationEvent = false
        )
        if (stackResult.outcome !is Outcome.Done) return stackResult

        return checkForMore(stackResult.newState, stackResult.events)
    }

    /**
     * Resume the "copy target activated or triggered ability X times" loop (Gogo, Master of
     * Mimicry) after the copier chooses new targets for one copy. Pushes that copy, then drives the
     * remaining copies — which may pause again for the next copy's targets.
     */
    private fun resumeCopyAbilityTarget(
        state: GameState,
        continuation: CopyAbilityTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for ability copy")
        }

        val selectedTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, targetIds) ->
                targetIds.map { entityId -> entityIdToChosenTarget(state, entityId) }
            }

        // Push the copy whose targets were just chosen.
        val push = com.wingedsheep.engine.handlers.effects.stack.CopyTargetSpellOrAbilityExecutor
            .cloneAndPush(
                state = state,
                abilityEntityId = continuation.abilityEntityId,
                controllerId = continuation.controllerId,
                targets = selectedTargets,
                targetRequirements = continuation.targetRequirements
            )
        if (push.outcome !is Outcome.Done) return push

        // Continue the loop for the remaining copies (may pause again for the next copy's targets).
        val driveResult = com.wingedsheep.engine.handlers.effects.stack.CopyTargetSpellOrAbilityExecutor
            .driveAbilityCopies(
                state = push.newState,
                targetFinder = services.targetFinder,
                abilityEntityId = continuation.abilityEntityId,
                controllerId = continuation.controllerId,
                copierSourceId = continuation.copierSourceId,
                remainingCopies = continuation.remainingCopies - 1,
                totalCopies = continuation.totalCopies,
                priorEvents = push.events
            )
        return if (driveResult.outcome is Outcome.Paused) driveResult
        else checkForMore(driveResult.newState, driveResult.events)
    }

    private fun resumeAddCountersUpTo(
        state: GameState,
        continuation: AddCountersUpToContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number chosen response for AddCountersUpTo")
        }

        val chosen = response.number
        if (chosen <= 0) {
            return checkForMore(state, emptyList())
        }

        // Place the chosen counters through the standard AddCountersEffect path so
        // counter-placement replacement effects and downstream (Saga chapter) triggers fire.
        val addEffect = com.wingedsheep.sdk.scripting.effects.AddCountersEffect(
            counterType = continuation.counterType,
            count = chosen,
            target = com.wingedsheep.sdk.scripting.targets.EffectTarget.SpecificEntity(continuation.targetId)
        )
        val addContext = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId,
        )
        val result = services.effectExecutorRegistry.execute(state, addEffect, addContext).toExecutionResult()

        if (result.outcome is Outcome.Paused) {
            return result
        }

        return checkForMore(result.state, result.events.toList())
    }

    private fun resumeAddCountersOfChosenKind(
        state: GameState,
        continuation: AddCountersOfChosenKindContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option chosen response for AddCountersOfChosenKind")
        }
        val kind = continuation.counterKinds.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid counter kind index: ${response.optionIndex}")

        val addContext = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId,
        )
        val result = com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersOfChosenKindExecutor(
            services.predicateEvaluator
        ).placeChosenKind(
            state, continuation.recipients, kind, continuation.count, continuation.onlyIfMissing, addContext
        ).toExecutionResult()
        if (result.outcome is Outcome.Paused) return result

        return checkForMore(result.state, result.events.toList())
    }

    /**
     * Pay the chosen amount of life and stamp it on the entering permanent (Nameless Race). The
     * stamp happens even when the player chose 0, because "entered having paid 0" is a real answer
     * its characteristic-defining P/T has to read as 0/0 rather than as "no record".
     */
    private fun resumePayAnyAmountOfLifeAsEnters(
        state: GameState,
        continuation: com.wingedsheep.engine.core.PayAnyAmountOfLifeAsEntersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for pay-any-amount-of-life")
        }
        val chosen = response.number.coerceAtLeast(0)

        var newState = com.wingedsheep.engine.handlers.effects.player
            .PayAnyAmountOfLifeAsEntersExecutor.recordValue(state, continuation.permanentId, chosen)

        if (chosen > 0) {
            val payEffect = com.wingedsheep.sdk.scripting.effects.PayLifeEffect(amount = chosen)
            val payContext = EffectContext(
                sourceId = continuation.permanentId,
                controllerId = continuation.controllerId,
            )
            val result = services.effectExecutorRegistry.execute(newState, payEffect, payContext)
                .toExecutionResult()
            if (result.outcome is Outcome.Paused) return result
            return checkForMore(result.state, result.events.toList())
        }

        return checkForMore(newState, emptyList())
    }

    /**
     * Pay the chosen amount of life for a "you may pay any amount of life. If you do, …" gate and
     * run the gated effect with that amount as X. Choosing 0 is the decline and runs the gate's
     * `otherwise`. The payment goes through [LifePaymentService], so life-payment replacements apply,
     * and a lock that appeared since the prompt makes the payment fail — which is also "you don't".
     */
    private fun resumeMayPayLifeX(
        state: GameState,
        continuation: MayPayLifeXContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for pay-any-amount-of-life")
        }
        val chosen = response.number
        if (chosen !in 0..continuation.maxX) {
            return ExecutionResult.error(state, "Life payment $chosen is outside 0..${continuation.maxX}")
        }

        val paid = if (chosen > 0 && state.canPayLife(continuation.playerId, chosen, LifePaymentPurpose.OTHER)) {
            LifePaymentService.pay(services.zones, state, continuation.playerId, chosen)
        } else null

        val (afterPayment, payEvents) = paid ?: (state to emptyList())
        val branch = if (paid != null) continuation.effect else continuation.otherwise
            ?: return checkForMore(state, emptyList())
        val context = if (paid != null) continuation.effectContext.copy(xValue = chosen) else continuation.effectContext

        val branchResult = services.effectExecutorRegistry.execute(afterPayment, branch, context).orNothing()
        val effectResult = branchResult.toExecutionResult()
        if (effectResult.outcome is Outcome.Paused) {
            return effectResult.copy(events = payEvents + effectResult.events)
        }
        // The branch's pipeline storage belongs to the frame beneath, as for the yes/no gates: a
        // gate inside a per-player loop or composite feeds the steps after it ("each player may pay
        // any amount of life … for each 1 life they paid this way" — Plague of Vermin's tally).
        val handedOn = exposeOutputsToNextFrame(effectResult.state, branchResult.outputsFoldedInto(context))
        return checkForMore(handedOn, payEvents + effectResult.events)
    }

    private fun resumeChooseSpellCastThisTurn(
        state: GameState,
        continuation: ChooseSpellCastThisTurnContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for choosing a spell cast this turn")
        }
        val damage = continuation.damageByOption.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid spell index: ${response.optionIndex}")
        val stored = com.wingedsheep.engine.handlers.effects.drawing.DrawUpToExecutor
            .injectStoredNumber(state, continuation.storeAs, damage)
        return checkForMore(stored.newState, emptyList())
    }

    private fun resumePayCounters(
        state: GameState,
        continuation: PayCountersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for pay-counters")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        val chosen = response.number.coerceAtLeast(0)
        val counterType = continuation.counterType

        if (chosen > 0) {
            val current = newState.getEntity(continuation.playerId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                ?: com.wingedsheep.engine.state.components.battlefield.CountersComponent()
            newState = newState.updateEntity(continuation.playerId) { container ->
                container.with(current.withRemoved(counterType, chosen))
            }
            events.add(
                CountersRemovedEvent(continuation.playerId, continuation.counterType, chosen, removedBy = continuation.playerId)
            )
        }

        // Store the paid amount for a composed follow-up effect (e.g. DealDamage) to read via
        // DynamicAmount.VariableReference — same mechanism DrawUpToEffect.storeAs uses.
        val storeResult = com.wingedsheep.engine.handlers.effects.drawing.DrawUpToExecutor
            .injectStoredNumber(newState, continuation.storeAmountAs, chosen)
        newState = storeResult.newState

        return checkForMore(newState, events)
    }

    private fun resumeRemoveCountersFromAmong(
        state: GameState,
        continuation: RemoveCountersFromAmongContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is DistributionResponse) {
            return ExecutionResult.error(state, "Expected distribution response for remove-counters-from-among")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()
        var totalRemoved = 0

        for ((entityId, requested) in response.distribution) {
            if (requested <= 0) continue
            val container = newState.getEntity(entityId) ?: continue
            val counters = container.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                ?: continue
            // Only what is actually there comes off (the validator already caps each share at the
            // permanent's count when the decision was made).
            val removed = minOf(requested, counters.getCount(continuation.counterType))
            if (removed <= 0) continue
            newState = newState.updateEntity(entityId) { c ->
                c.with(counters.withRemoved(continuation.counterType, removed))
            }
            val name = container.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name ?: ""
            events.add(
                CountersRemovedEvent(entityId, continuation.counterType, removed, name, removedBy = continuation.controllerId)
            )
            totalRemoved += removed
        }

        newState = com.wingedsheep.engine.handlers.effects.drawing.DrawUpToExecutor
            .injectStoredNumber(newState, continuation.storeAmountAs, totalRemoved).newState

        return checkForMore(newState, events)
    }

    private fun resumeDrawUpTo(
        state: GameState,
        continuation: DrawUpToContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number chosen response for DrawUpTo")
        }

        val chosenCount = response.number

        // Store cards-not-drawn count in the program frame beneath, if requested
        var currentState = state
        if (continuation.storeNotDrawnAs != null) {
            val cardsNotDrawn = continuation.originalMaxCards - chosenCount
            val injectResult = com.wingedsheep.engine.handlers.effects.drawing.DrawUpToExecutor.injectStoredNumber(
                currentState, continuation.storeNotDrawnAs, cardsNotDrawn
            )
            currentState = injectResult.state
        }

        if (chosenCount <= 0) {
            return checkForMore(currentState, emptyList())
        }

        // Draw through the registry so draw replacement effects (Words of Wind, etc.) work
        val drawEffect = com.wingedsheep.sdk.scripting.effects.DrawCardsEffect(chosenCount, com.wingedsheep.sdk.scripting.targets.EffectTarget.Controller)
        val drawContext = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.playerId,
            programOrigin = continuation.programOrigin,
        )
        val result = services.effectExecutorRegistry.execute(currentState, drawEffect, drawContext).toExecutionResult()

        if (result.outcome is Outcome.Paused) {
            return result
        }

        return checkForMore(result.state, result.events.toList())
    }

    private fun resumeRepeatWhile(
        state: GameState,
        answer: RepeatWhileDecisionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val continuation = answer.loop
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for RepeatWhile")
        }

        val repeatWhile = RepeatWhileExecutor
        if (!response.choice) {
            // Player chose not to repeat — done; publish what the loop collected.
            return checkForMore(exposeCollectionsToNextFrame(state, repeatWhile.published(continuation)), emptyList())
        }

        // Player chose to repeat — execute another iteration
        val result = repeatWhile.executeIteration(
            state = state,
            loop = continuation,
            effectExecutor = services.effectExecutorRegistry::execute,
            priorEvents = emptyList(),
            conditionEvaluator = services.conditionEvaluator
        )

        if (result.outcome is Outcome.Paused) {
            return result.toExecutionResult()
        }

        return checkForMore(exposeCollectionsToNextFrame(result.state, result.updatedCollections), result.events.toList())
    }

    /**
     * Resume a "flip a coin until you lose a flip or choose to stop flipping" run after the flipper
     * answers whether to keep going (Fiery Gambit).
     *
     * "Stop" ends the run and publishes the tally the frame has been carrying; "continue" hands the
     * tally back to [FlipCoinsUntilLossExecutor.flipOnce], which flips exactly one more coin and
     * either finishes or pauses again.
     *
     * The tally is published with [exposeCollectionsToNextFrame], not with the resumer's own return
     * value: the consumer is the sibling effect beneath this one in the same composite (the payoff
     * tiers gating on "if you win N or more flips"), and that frame is where a pipeline number has to
     * land to be read after the stack round-trip.
     */
    private fun resumeFlipCoinsUntilLoss(
        state: GameState,
        continuation: FlipCoinsUntilLossContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for flip-until-loss")
        }

        if (!response.choice) {
            val published = exposeCollectionsToNextFrame(
                state,
                collections = emptyMap(),
                numbers = mapOf(continuation.storeWinsAs to continuation.winsSoFar)
            )
            return checkForMore(published, emptyList())
        }

        val result = com.wingedsheep.engine.handlers.effects.composite.FlipCoinsUntilLossExecutor.flipOnce(
            state = state,
            effect = com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect(continuation.storeWinsAs),
            context = com.wingedsheep.engine.handlers.effects.composite.FlipCoinsUntilLossExecutor
                .contextFor(continuation.flipperId, continuation.sourceId),
            winsSoFar = continuation.winsSoFar,
            cardRegistry = services.cardRegistry,
            decisionHandler = com.wingedsheep.engine.handlers.DecisionHandler(),
            priorEvents = emptyList()
        )

        if (result.outcome is Outcome.Paused) return result.toExecutionResult()

        val published = exposeCollectionsToNextFrame(
            result.state,
            collections = emptyMap(),
            numbers = result.updatedStoredNumbers
        )
        return checkForMore(published, result.events.toList())
    }

    /**
     * Resume a coin flip after the flipper says which coin to keep — the pause a
     * [com.wingedsheep.sdk.scripting.FlipAdditionalCoins] replacement (Krark's Thumb) puts inside
     * every flip.
     *
     * A batch can owe more than one answer (one per coin that came up mixed), so
     * [CoinFlipService.advanceAfterAnswer] may hand back another question; only once it reports the
     * whole batch settled does the flip effect get to act on its results. What "act on its results"
     * means is read off the frame's own [CoinFlipChoiceContinuation.effect], which is why all four
     * flip effects share this one resumer.
     */
    private fun resumeCoinFlipChoice(
        state: GameState,
        continuation: CoinFlipChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected keep-heads/keep-tails response for a coin flip")
        }

        val decisionHandler = com.wingedsheep.engine.handlers.DecisionHandler()
        val resolution = CoinFlipService.advanceAfterAnswer(
            state = state,
            pending = continuation.pending,
            keepHeads = response.choice,
        )

        // Still coins left to choose between: park the same frame again with the batch advanced.
        if (resolution is CoinFlipService.Resolution.NeedsChoice) {
            return resolution.state.suspendForDecision(
                question = resolution.question,
                answer = continuation.copy(pending = resolution.pending),
                events = resolution.events,
            )
        }

        val settled = resolution as CoinFlipService.Resolution.Resolved
        val context = continuation.effectContext

        return when (val effect = continuation.effect) {
            is FlipCoinEffect -> {
                val subEffect = FlipCoinExecutor.subEffectFor(effect, settled.results)
                runSubEffect(settled.state, subEffect, context, settled.events, checkForMore)
            }

            is FlipTwoCoinsEffect -> {
                val subEffect = FlipTwoCoinsExecutor.subEffectFor(effect, settled.results)
                runSubEffect(settled.state, subEffect, context, settled.events, checkForMore)
            }

            is FlipCoinsEffect -> {
                // The heads tally goes to the frame beneath, not this resumer's return value: its
                // consumer is the sibling effect in the same composite, and that is where a pipeline
                // number has to land to survive the stack round-trip.
                val published = exposeCollectionsToNextFrame(
                    settled.state,
                    collections = emptyMap(),
                    numbers = mapOf(effect.storeHeadsAs to settled.results.count { it })
                )
                checkForMore(published, settled.events)
            }

            is FlipCoinsUntilLossEffect -> {
                val result = com.wingedsheep.engine.handlers.effects.composite.FlipCoinsUntilLossExecutor
                    .afterFlip(
                        state = settled.state,
                        effect = effect,
                        context = context,
                        won = settled.results.firstOrNull() == true,
                        winsSoFar = continuation.winsSoFar,
                        cardRegistry = services.cardRegistry,
                        decisionHandler = decisionHandler,
                        priorEvents = settled.events
                    )
                if (result.outcome is Outcome.Paused) return result.toExecutionResult()
                val published = exposeCollectionsToNextFrame(
                    result.state,
                    collections = emptyMap(),
                    numbers = result.updatedStoredNumbers
                )
                checkForMore(published, result.events.toList())
            }

            else -> ExecutionResult.error(
                settled.state,
                "Coin-flip choice resumed for an effect that does not flip coins: " +
                    effect::class.simpleName
            )
        }
    }

    /**
     * Run the branch a settled flip selected, or finish with just the flip events when that branch
     * is empty ("flip a coin. If you win the flip, …" with no losing half).
     */
    private fun runSubEffect(
        state: GameState,
        subEffect: com.wingedsheep.sdk.scripting.effects.Effect?,
        context: EffectContext,
        flipEvents: List<com.wingedsheep.engine.core.GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (subEffect == null) return checkForMore(state, flipEvents)
        val result = effectRunner.runBuilt(state, listOf(subEffect), context)
        if (result.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(
                result.state,
                flipEvents + result.events
            )
        }
        return checkForMore(result.stateWithOutputsHandedOn(), flipEvents + result.events)
    }

    /**
     * The copier picked which candidate Beamsplitter Mage's single copy targets, or the order the
     * copies resolve in (CR 707.10d). The last copy put on the stack resolves first, so the chosen
     * resolution order is stacked from its end.
     */
    private fun resumeCopyForPossibleTargets(
        state: GameState,
        continuation: CopyForPossibleTargetsContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val copyTargets = when (continuation.effect.selection) {
            PossibleTargetCopies.ONE_CHOSEN -> (response as? CardsSelectedResponse)?.selectedCards
                ?.takeIf { it.size == 1 && it.single() in continuation.candidates }
                ?: return ExecutionResult.error(state, "Choose exactly one of the offered creatures for the copy")
            PossibleTargetCopies.EACH -> (response as? OrderedResponse)?.orderedObjects?.asReversed()
                ?: return ExecutionResult.error(state, "Expected an order for the copies")
        }
        val result = com.wingedsheep.engine.handlers.effects.stack.CopyForOtherPossibleTargetsExecutor(
            services.targetFinder, services.predicateEvaluator
        ).copyOnto(
            state, continuation.effect, continuation.effectContext,
            continuation.originalId, continuation.copierId, copyTargets
        )
        // A copy-count replacement's extra copy may itself pause for new targets.
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.state, result.events)
    }

    private fun resumeCopyEachSpell(
        state: GameState,
        continuation: CopyEachSpellContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for spell copy")
        }

        val selectedTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, targetIds) ->
                targetIds.map { entityId -> entityIdToChosenTarget(state, entityId) }
            }

        // Copy the head spell (the one just retargeted) with its new targets.
        val headSpellId = continuation.remainingSpellIds.first()
        val copyResult = services.stackResolver.putSpellCopy(
            state = state,
            sourceSpellId = headSpellId,
            targets = selectedTargets,
            targetRequirements = continuation.targetRequirements,
            controllerId = continuation.controllerId
        )
        if (copyResult.outcome !is Outcome.Done) return copyResult
        val mutated = com.wingedsheep.engine.handlers.effects.stack.StormCopyEffectExecutor
            .applyCopyMutations(
                copyResult.newState, copyResult.events,
                continuation.keywordsForCopy, continuation.removeLegendary
            )

        // Process the remaining spells in the queue.
        val result = com.wingedsheep.engine.handlers.effects.stack.CopyEachTargetSpellExecutor
            .driveCopyEachSpell(
                state = mutated,
                targetFinder = services.targetFinder,
                controllerId = continuation.controllerId,
                remainingSpellIds = continuation.remainingSpellIds.drop(1),
                keywordsForCopy = continuation.keywordsForCopy,
                removeLegendary = continuation.removeLegendary,
                priorEvents = copyResult.events
            )
        // Propagate a further pause (another copy needs retargeting) or an error as-is;
        // otherwise let the engine continue resolving the stack.
        if (result.outcome is Outcome.Paused || result.error != null) return result
        return checkForMore(result.newState, result.events)
    }

    private fun resumeStormCopyTarget(
        state: GameState,
        continuation: StormCopyTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for Storm copy")
        }

        val selection = com.wingedsheep.engine.handlers.effects.stack.SpellCopyTargets.selection(
            state, continuation.sourceId, response)
        val selectedTargets = selection.targets

        val allEvents = mutableListOf<GameEvent>()
        var currentState = state

        // Put the copy on the stack as a spell (CR 707.10).
        val copyIndex = continuation.totalCopies - continuation.remainingCopies + 1
        val stackResult = services.stackResolver.putSpellCopy(
            state = currentState,
            sourceSpellId = continuation.sourceId,
            targets = selectedTargets,
            retainedTargetIndices = selection.retained,
            targetRequirements = continuation.spellTargetRequirements,
            copyIndex = copyIndex,
            copyTotal = continuation.totalCopies,
            controllerId = continuation.controllerId,
            exceptions = continuation.exceptions
        )
        if (stackResult.outcome !is Outcome.Done) return stackResult
        currentState = com.wingedsheep.engine.handlers.effects.stack.StormCopyEffectExecutor
            .applyCopyMutations(
                stackResult.newState, stackResult.events,
                continuation.keywordsForCopy, continuation.removeLegendary, continuation.tokenRiders
            )
        allEvents.addAll(stackResult.events)

        val remainingAfterThis = continuation.remainingCopies - 1
        if (remainingAfterThis <= 0) {
            return checkForMore(currentState, allEvents)
        }

        // Prompt for next copy's targets
        val prompt = com.wingedsheep.engine.handlers.effects.stack.SpellCopyTargets.prompt(
            currentState, services.targetFinder, continuation.sourceId, continuation.controllerId,
            continuation.spellTargetRequirements, continuation.exceptions
        )
        val legalTargetsMap = prompt.legal

        // 707.10c: if no legal replacement exists for any remaining copy, still put
        // each copy on the stack inheriting the source's (illegal) targets so it
        // fizzles on resolution per 608.2b / 112.3b. The battlefield doesn't change
        // between copy creations, so legality is the same for all remaining copies.
        val hasNoLegalTargets = legalTargetsMap.values.all { it.isEmpty() }
        if (hasNoLegalTargets) {
            var loopState = currentState
            val loopEvents = allEvents
            var copiesLeft = remainingAfterThis
            while (copiesLeft > 0) {
                val nextCopyIndex = continuation.totalCopies - copiesLeft + 1
                val res = services.stackResolver.putSpellCopy(
                    state = loopState,
                    sourceSpellId = continuation.sourceId,
                    copyIndex = nextCopyIndex,
                    copyTotal = continuation.totalCopies,
                    controllerId = continuation.controllerId,
                    exceptions = continuation.exceptions
                )
                if (res.outcome !is Outcome.Done) return res
                loopState = com.wingedsheep.engine.handlers.effects.stack.StormCopyEffectExecutor
                    .applyCopyMutations(
                        res.newState, res.events,
                        continuation.keywordsForCopy, continuation.removeLegendary, continuation.tokenRiders
                    )
                loopEvents.addAll(res.events)
                copiesLeft--
            }
            return checkForMore(loopState, loopEvents)
        }

        val nextContinuation = StormCopyTargetContinuation(
            remainingCopies = remainingAfterThis,
            spellEffect = continuation.spellEffect,
            spellTargetRequirements = continuation.spellTargetRequirements,
            spellName = continuation.spellName,
            controllerId = continuation.controllerId,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            totalCopies = continuation.totalCopies,
            keywordsForCopy = continuation.keywordsForCopy,
            removeLegendary = continuation.removeLegendary,
            tokenRiders = continuation.tokenRiders,
            exceptions = continuation.exceptions
        )
        val targetReqInfos = prompt.requirements

        val totalCopies = continuation.totalCopies
        val copyNumber = totalCopies - remainingAfterThis + 1
        val copyLabel = if (totalCopies > 1)
            "copy $copyNumber of $totalCopies of ${continuation.spellName}"
            else "copy of ${continuation.spellName}"
        val question = { decisionId: String -> ChooseTargetsDecision(
            id = decisionId,
            playerId = continuation.controllerId,
            prompt = "Choose new targets for $copyLabel",
            context = DecisionContext(
                phase = DecisionPhase.CASTING,
                sourceName = continuation.spellName,
                effectHint = "Copy of ${continuation.spellName}"
            ),
            targetRequirements = targetReqInfos,
            legalTargets = legalTargetsMap
        ) }

        return currentState.suspendForDecision(question, nextContinuation, allEvents)
    }

    private fun resumeStormCopyModalTarget(
        state: GameState,
        continuation: StormCopyModalTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected target selection response for Storm modal copy")
        }

        val selection = com.wingedsheep.engine.handlers.effects.stack.SpellCopyTargets.selection(
            state, continuation.sourceId, response, continuation.currentOrdinal)
        val selectedTargets = selection.targets

        val updatedAccumulated = continuation.accumulatedOrdinalTargets + listOf(selectedTargets)
        val nextOrdinal = continuation.currentOrdinal + 1

        val result = com.wingedsheep.engine.handlers.effects.stack.StormCopyEffectExecutor.driveStormModalCopies(
            state = state,
            targetFinder = services.targetFinder,
            sourceId = continuation.sourceId,
            controllerId = continuation.controllerId,
            spellName = continuation.spellName,
            chosenModes = continuation.chosenModes,
            modeTargetRequirements = continuation.modeTargetRequirements,
            accumulatedOrdinalTargets = updatedAccumulated,
            retainedTargetIndices = continuation.retainedTargetIndices +
                selection.retained.map { it + continuation.accumulatedOrdinalTargets.sumOf { targets -> targets.size } },
            currentOrdinal = nextOrdinal,
            remainingCopies = continuation.remainingCopies,
            totalCopies = continuation.totalCopies,
            priorEvents = emptyList(),
            keywordsForCopy = continuation.keywordsForCopy,
            removeLegendary = continuation.removeLegendary,
            exceptions = continuation.exceptions
        )

        if (result.outcome is Outcome.Paused) {
            return result
        }

        return checkForMore(result.state, result.events.toList())
    }

    private fun resumeDistributeCounters(
        state: GameState,
        continuation: DistributeCountersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is DistributionResponse) {
            return ExecutionResult.error(state, "Expected distribution response for counter distribution")
        }

        val counterType = continuation.counterType

        val distribution = response.distribution
        val totalMoved = distribution.values.sum()

        if (totalMoved <= 0) {
            return checkForMore(state, emptyList())
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        // Remove counters from the source — only for the "move counters from this creature" shape.
        // The "distribute N new counters among …" shape (removeFromSource = false) creates the
        // counters on the recipients without taking any from the source.
        if (continuation.removeFromSource) {
            val sourceCounters = newState.getEntity(continuation.sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                ?: com.wingedsheep.engine.state.components.battlefield.CountersComponent()

            newState = newState.updateEntity(continuation.sourceId) { container ->
                container.with(sourceCounters.withRemoved(counterType, totalMoved))
            }

            val sourceName = newState.getEntity(continuation.sourceId)
                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name ?: ""
            events.add(CountersRemovedEvent(continuation.sourceId, continuation.counterType, totalMoved, sourceName, removedBy = continuation.controllerId))
        }

        // Add counters to each target (applying replacement effects like Hardened Scales)
        for ((targetId, amount) in distribution) {
            if (amount > 0) {
                val modifiedAmount = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    newState, targetId, counterType, amount, placerId = continuation.controllerId,
                    predicateEvaluator = services.predicateEvaluator, byEffect = true
                )
                val targetCounters = newState.getEntity(targetId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                    ?: com.wingedsheep.engine.state.components.battlefield.CountersComponent()

                newState = newState.updateEntity(targetId) { container ->
                    container.with(targetCounters.withAdded(counterType, modifiedAmount))
                }
                // The distributing effect's controller is the placer (CR 122.5 for the "move"
                // shape, plain placement for the "distribute N new counters" one). Stamp every
                // recipient with the kind and placer for the scoped readings of
                // ReceivedCounterThisTurn, and credit "you put a counter on a creature this turn"
                // when the recipient is a creature.
                val (afterMark, firstThisTurn, firstOfTypeThisTurn) = com.wingedsheep.engine.handlers.effects.DamageUtils
                    .recordCounterPlacement(newState, targetId, counterType, placerId = continuation.controllerId)
                newState = com.wingedsheep.engine.handlers.effects.DamageUtils
                    .markCounterPlacedOnCreature(afterMark, continuation.controllerId, targetId, counterType)

                val targetName = newState.getEntity(targetId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name ?: ""
                events.add(CountersAddedEvent(targetId, continuation.counterType, modifiedAmount, targetName, firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = continuation.controllerId))
            }
        }

        val scheduled = scheduleCounterRemoval(
            newState, continuation.removeAtStep, continuation.sourceId, continuation.controllerId, events
        )
        return checkForMore(scheduled, events)
    }

    private fun resumeConvertCountersToTokens(
        state: GameState,
        continuation: ConvertCountersToTokensContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for convert-counters-to-tokens")
        }

        val counterType = continuation.counterType
        val available = state.getEntity(continuation.sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
            ?.getCount(counterType) ?: 0
        val chosen = response.number.coerceIn(0, available)
        if (chosen <= 0) return checkForMore(state, emptyList())

        // Remove the chosen counters from the source...
        val current = state.getEntity(continuation.sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
            ?: com.wingedsheep.engine.state.components.battlefield.CountersComponent()
        var newState = state.updateEntity(continuation.sourceId) { container ->
            container.with(current.withRemoved(counterType, chosen))
        }
        val events = mutableListOf<GameEvent>(
            com.wingedsheep.engine.core.CountersRemovedEvent(
                continuation.sourceId,
                continuation.counterType,
                chosen,
                state.getEntity(continuation.sourceId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name ?: "",
                removedBy = continuation.controllerId
            )
        )

        // ...then mint exactly that many tokens from the factory (count overridden to the number removed).
        val tokenEffect = continuation.tokenFactory.copy(
            count = com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed(chosen)
        )
        val tokenContext = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId
        )
        val tokenResult = effectRunner.runBuilt(newState, listOf(tokenEffect), tokenContext.copy(
            programOrigin = continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.ConvertCountersToTokensEffect::class)))
        if (tokenResult.outcome is Outcome.Paused) return tokenResult.toExecutionResult()
        newState = tokenResult.stateWithOutputsHandedOn()
        events.addAll(tokenResult.events)

        return checkForMore(newState, events)
    }

    private fun resumeRemoveAnyNumberOfCounters(
        state: GameState,
        continuation: RemoveAnyNumberOfCountersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for remove-any-counters")
        }

        // Coerce into the prompt's own bounds, not just its ceiling: `currentMinAmount` is the
        // share of the effect's `minTotal` that the kinds after this one can no longer cover, so
        // honoring it here is what actually makes "remove a counter" mandatory. A client that sends
        // 0 under a floor of 1 must not be able to talk its way out of the removal.
        val chosen = response.number.coerceIn(continuation.currentMinAmount, continuation.currentMaxAmount)

        var newState = state
        val events = mutableListOf<GameEvent>()

        val (afterRemoval, removalEvent) = RemoveAnyNumberOfCountersFlow.removeCounters(
            newState,
            continuation.targetId,
            continuation.currentCounterType,
            chosen,
            continuation.targetName,
            continuation.controllerId
        )
        newState = afterRemoval
        removalEvent?.let { events.add(it) }

        // Carry the walk on over the kinds still to come, with the budget and the floor both
        // decremented by what just came off.
        val outcome = RemoveAnyNumberOfCountersFlow.advance(
            state = newState,
            targetId = continuation.targetId,
            controllerId = continuation.controllerId,
            targetName = continuation.targetName,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            order = continuation.remainingCounterTypes,
            budget = continuation.remainingBudget?.minus(chosen),
            floor = (continuation.remainingFloor - chosen).coerceAtLeast(0),
            priorEvents = events
        )
        return when (outcome) {
            is RemoveAnyNumberOfCountersFlow.Outcome.Done ->
                checkForMore(outcome.state, outcome.events)
            is RemoveAnyNumberOfCountersFlow.Outcome.Prompt ->
                ExecutionResult.propagatePause(outcome.state, outcome.events)
        }
    }

    private fun resumeMoveChosenCountersToTarget(
        state: GameState,
        continuation: MoveChosenCountersToTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for move-chosen-counters")
        }

        // Coerce into the prompt's own bounds, floor included — the floor is what makes "move a
        // counter" mandatory, so a client answering 0 under a floor of 1 can't skip the move.
        val chosen = response.number.coerceIn(continuation.currentMinAmount, continuation.currentMaxAmount)
        val move = MoveChosenCountersFlow.Move(
            destinationId = continuation.destinationId,
            controllerId = continuation.controllerId,
            destinationName = continuation.destinationName,
            drawCardOnMove = continuation.drawCardOnMove,
            objectReferences = continuation.objectReferences
        )
        val taken = MoveChosenCountersFlow.take(
            state, move, continuation.sourceId, continuation.currentCounterType, chosen
        )

        val outcome = with(MoveChosenCountersFlow) {
            advance(
                state = taken.state,
                move = move,
                steps = continuation.remainingSteps,
                budget = continuation.remainingBudget?.minus(chosen),
                floor = (continuation.remainingFloor - chosen).coerceAtLeast(0),
                pending = continuation.pendingPlacements.plusCount(continuation.currentCounterType, taken.count),
                anyMovedSoFar = continuation.anyMovedSoFar || taken.count > 0,
                predicates = services.predicateEvaluator,
                priorEvents = taken.events
            )
        }
        return when (outcome) {
            is MoveChosenCountersFlow.Outcome.Prompt ->
                ExecutionResult.propagatePause(outcome.state, outcome.events)
            is MoveChosenCountersFlow.Outcome.Done -> {
                // All kinds processed. Draw a card if requested and at least one counter moved.
                if (continuation.drawCardOnMove && outcome.anyMoved) {
                    val drawResult = services.turnManager.drawCards(outcome.state, continuation.controllerId, 1)
                    checkForMore(drawResult.state, outcome.events + drawResult.events)
                } else {
                    checkForMore(outcome.state, outcome.events)
                }
            }
        }
    }

    private fun resumeReturnFromLinkedExile(
        state: GameState,
        continuation: ReturnFromLinkedExileContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected cards selected response for linked exile return")
        }

        val selectedCard = response.selectedCards.firstOrNull()
            ?: return checkForMore(state, emptyList())

        // Validate that the selected card is in the eligible list
        if (selectedCard !in continuation.eligibleCards) {
            return ExecutionResult.error(state, "Selected card is not in the eligible linked exile cards")
        }

        val result = com.wingedsheep.engine.handlers.effects.linkedexile.ReturnOneFromLinkedExileExecutor
            .returnCardToBattlefield(state, selectedCard, continuation.sourceId, services.effectExecutorRegistry::execute)
        if (result.outcome is Outcome.Paused) return result.toExecutionResult()

        return checkForMore(result.state, result.events)
    }

    private fun resumeProliferate(
        state: GameState,
        continuation: ProliferateContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected cards-selected response for Proliferate")
        }

        val chosen = response.selectedCards.filter { it in continuation.eligibleEntities }
        // Choosing nothing is still proliferating: "whenever you proliferate" fires either way.
        val proliferated = ProliferatedEvent(continuation.controllerId, continuation.sourceName)

        // Same placement rule as the targeted form of the effect (Powerful Broker) — only the
        // way the recipients were chosen differs.
        val (newState, events) = if (chosen.isEmpty()) state to emptyList() else
            ProliferateExecutor.addOneOfEachKind(state, chosen, continuation.controllerId, predicateEvaluator = services.predicateEvaluator)

        // Under "proliferate twice instead" the next proliferate starts only now, so it sees the
        // counters this one just placed.
        val result = ProliferateExecutor.proliferate(
            newState,
            continuation.controllerId,
            continuation.sourceId,
            continuation.sourceName,
            continuation.proliferatesRemaining,
            events + proliferated,
            storeAs = continuation.storeAs,
            countered = (continuation.countered + ProliferateExecutor.permanentsGivenCounters(newState, events)).distinct()
        )
        if (result.outcome is Outcome.Paused) return result.toExecutionResult()
        return checkForMore(exposeCollectionsToNextFrame(result.state, result.updatedCollections), result.events)
    }

    private fun resumeAddDynamicMana(
        state: GameState,
        continuation: AddDynamicManaContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number chosen response for AddDynamicMana")
        }

        val firstAmount = response.number.coerceIn(0, continuation.totalAmount)
        val secondAmount = continuation.totalAmount - firstAmount

        val newState = com.wingedsheep.engine.handlers.effects.mana.AddDynamicManaExecutor.addMana(
            state, continuation.playerId,
            mapOf(
                continuation.firstColor to firstAmount * continuation.unitMultiplier,
                continuation.secondColor to secondAmount * continuation.unitMultiplier,
            ),
            continuation.restriction,
            continuation.expiry
        ).let { ManaProvenanceTracker.markSnowProduction(state, it, continuation.sourceId, continuation.playerId) }

        return checkForMore(newState, emptyList())
    }

    /**
     * Per-pip resumer for "Add N mana in any combination of [3+ colors]". Each fire:
     *  1. Adds one mana of the chosen color (carrying any [ManaRestriction] from the continuation).
     *  2. Emits one [ManaAddedEvent] so the client log / animations are accurate per pip.
     *  3. If pips remain, re-pauses with a fresh [ChooseColorDecision]; otherwise completes.
     */
    private fun resumeAddManaPip(
        state: GameState,
        continuation: AddManaPipsContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is ColorChosenResponse) {
            return ExecutionResult.error(state, "Expected color chosen response for AddManaPips")
        }

        val color = response.color
        val unit = continuation.unitMultiplier
        val newState = com.wingedsheep.engine.handlers.effects.mana.AddDynamicManaExecutor.addMana(
            state, continuation.playerId,
            mapOf(color to unit),
            continuation.restriction,
            continuation.expiry
        ).let { ManaProvenanceTracker.markSnowProduction(state, it, continuation.sourceId, continuation.playerId) }

        val event = ManaAddedEvent(
            playerId = continuation.playerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            white = if (color == com.wingedsheep.sdk.core.Color.WHITE) unit else 0,
            blue = if (color == com.wingedsheep.sdk.core.Color.BLUE) unit else 0,
            black = if (color == com.wingedsheep.sdk.core.Color.BLACK) unit else 0,
            red = if (color == com.wingedsheep.sdk.core.Color.RED) unit else 0,
            green = if (color == com.wingedsheep.sdk.core.Color.GREEN) unit else 0,
            colorless = 0
        )

        // "Of different colors": the color just made is off the next pip's palette.
        val nextColors = if (continuation.differentColors) continuation.allowedColors - color
            else continuation.allowedColors
        val remaining = if (continuation.differentColors) minOf(continuation.remainingPips - 1, nextColors.size)
            else continuation.remainingPips - 1
        if (remaining <= 0) {
            return checkForMore(newState, listOf(event))
        }

        // Pause for the next pip's color choice by re-using the executor's helper, so the
        // prompt format and continuation shape stay in one place.
        val nextResult = com.wingedsheep.engine.handlers.effects.mana.AddDynamicManaExecutor.pausePipDecision(
            state = newState,
            playerId = continuation.playerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            remainingPips = remaining,
            allowedColors = nextColors,
            restriction = continuation.restriction,
            expiry = continuation.expiry,
            unitMultiplier = unit,
            differentColors = continuation.differentColors,
        )

        return ExecutionResult.propagatePause(
            nextResult.state,
            listOf(event) + nextResult.events
        )
    }
}
