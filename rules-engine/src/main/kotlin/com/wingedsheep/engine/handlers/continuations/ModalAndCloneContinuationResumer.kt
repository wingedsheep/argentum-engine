package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.state.components.identity.entryChoices
import com.wingedsheep.engine.core.playerChoice
import com.wingedsheep.engine.core.playerPairs
import com.wingedsheep.engine.mechanics.targeting.withTargetConstraints
import com.wingedsheep.engine.mechanics.targeting.withTotalCap
import com.wingedsheep.engine.state.components.identity.asOnlyFace
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.engine.handlers.effects.permanent.types.withIntrinsicComponentsOf
import com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.mechanics.modal.ChosenModeMemory
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.colorChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.targets.withCount
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.values.DynamicAmount

class ModalAndCloneContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {
    private val dynamicAmountEvaluator = services.dynamicAmountEvaluator

    private fun resumeLandEntryPayment(
        state: GameState,
        continuation: LandEntryPaymentContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.action
        val settled = com.wingedsheep.engine.handlers.effects.EntryPayment.settle(
            state, response, action.playerId, action.cardId, continuation.cost, services.costPaymentService
        ) ?: return ExecutionResult.error(state, "Unexpected response to land entry payment")
        val result = services.playLandHandler.afterEntryPayment(settled.state, action, settled.paid)
        val events = settled.events + result.events
        if (result.outcome !is Outcome.Done) return result.copy(events = events)
        return checkForMore(result.state, events)
    }

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(ModalContinuation::class, ::resumeModal),
        resumer(ModalTargetContinuation::class, ::resumeModalTarget),
        resumer(EffectCopyEntryContinuation::class, ::resumeEffectCopyEntry),
        resumer(GrantedEntryCopyOrderContinuation::class, ::resumeGrantedEntryCopyOrder),
        resumer(EffectEntryChoiceContinuation::class, ::resumeEffectEntryChoice),
        resumer(EffectEntryPaymentContinuation::class, ::resumeEffectEntryPayment),
        resumer(EffectEntryDevourContinuation::class, ::resumeEffectEntryDevour),
        resumer(LandEntryPaymentContinuation::class, ::resumeLandEntryPayment),
        resumer(EntersOnlyIfPaidSpellContinuation::class, ::resumeEntersOnlyIfPaidSpell),
        resumer(EffectDiscardDestinationContinuation::class, ::resumeEffectDiscardDestination),
        resumer(EffectDiscardOrderContinuation::class, ::resumeEffectDiscardOrder),
        resumer(KeywordActionOrderContinuation::class, ::resumeKeywordActionOrder),
        resumer(EffectCopyAuraEntryContinuation::class, ::resumeEffectCopyAuraEntry),
        resumer(EnteringAttackDefenderContinuation::class, ::resumeEnteringAttackDefender),
        resumer(com.wingedsheep.engine.core.DevourEnteringTokenContinuation::class, ::resumeDevourEnteringToken),
        resumer(com.wingedsheep.engine.core.EnteringAttackChoiceContinuation::class, ::resumeEnteringAttackChoice),
        resumer(com.wingedsheep.engine.core.TurnedFaceUpChoiceContinuation::class, ::resumeTurnedFaceUpChoice),
        resumer(com.wingedsheep.engine.core.TurnedFaceUpCopyContinuation::class, ::resumeTurnedFaceUpCopy),
        resumer(CloneAuraEntryContinuation::class, ::resumeCloneAuraEntry),
        resumer(CloneEntersContinuation::class, ::resumeCloneEnters),
        resumer(MutateMergeContinuation::class, ::resumeMutateMerge),
        resumer(CloneEntersOnBattlefieldContinuation::class, ::resumeCloneEntersOnBattlefield),
        resumer(EntersWithChoiceSpellContinuation::class, ::resumeEntersWithChoiceSpell),
        resumer(EntersWithChoiceOnBattlefieldContinuation::class, ::resumeEntersWithChoiceOnBattlefield),
        resumer(PayLifeOrEnterTappedLandContinuation::class, ::resumePayLifeOrEnterTappedLand),
        resumer(PayLifeOrEnterTappedSpellContinuation::class, ::resumePayLifeOrEnterTappedSpell),
        resumer(RevealCountersContinuation::class, ::resumeRevealCounters),
        resumer(ExileCountersContinuation::class, ::resumeExileCounters),
        resumer(DevourEntersContinuation::class, ::resumeDevourEnters),
        resumer(DevourMintedTokenContinuation::class, ::resumeDevourMintedToken),
        resumer(BudgetModalContinuation::class, ::resumeBudgetModal),
        resumer(CreateTokenCopyOfChosenContinuation::class, ::resumeCreateTokenCopyOfChosen),
        resumer(CreateTokenCopyAuraHostContinuation::class, ::resumeCreateTokenCopyAuraHost),
        resumer(ChooseActionContinuation::class, ::resumeChooseAction)
    )

    private fun resumeEffectCopyAuraEntry(
        state: GameState, continuation: EffectCopyAuraEntryContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is TargetsResponse) return ExecutionResult.error(state, "Expected enchant choice")
        val context = continuation.context.copy(entryAuraHosts = continuation.context.entryAuraHosts +
            (continuation.entityId to response.selectedTargets[0]?.firstOrNull()))
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /**
     * Record what the next token entering attacking is attacking (CR 508.4) and run the creating
     * effect again: it asks for the following token, or creates every token once all are answered.
     */
    private fun resumeEnteringAttackDefender(
        state: GameState, continuation: EnteringAttackDefenderContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is TargetsResponse) return ExecutionResult.error(state, "Expected a defender choice")
        val defender = response.selectedTargets[0]?.singleOrNull()
            ?: return ExecutionResult.error(state, "Choose exactly one player, planeswalker or battle to attack")
        val context = continuation.context.copy(
            entryAttackDefenders = continuation.context.entryAttackDefenders + defender
        )
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /**
     * Record what the controller picked for the next devour token (CR 702.82) and run the creating
     * effect again: it asks for the following token, or creates every token once all are answered
     * — sacrificing each token's picks as that token enters, so nothing about the board (the token
     * count a creature doubler sets, the next token's choices) moves while questions are open.
     */
    private fun resumeDevourEnteringToken(
        state: GameState, continuation: com.wingedsheep.engine.core.DevourEnteringTokenContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) return ExecutionResult.error(state, "Expected card selection response for devour")
        val context = continuation.context.copy(
            entryDevourPicks = continuation.context.entryDevourPicks + listOf(response.selectedCards)
        )
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /**
     * Record what a creature that entered tapped and attacking through a global replacement is
     * attacking (CR 508.4) — [com.wingedsheep.engine.handlers.effects.EnteringAttackChoice].
     */
    private fun resumeEnteringAttackChoice(
        state: GameState, continuation: com.wingedsheep.engine.core.EnteringAttackChoiceContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is TargetsResponse) return ExecutionResult.error(state, "Expected a defender choice")
        val defender = response.selectedTargets[0]?.singleOrNull()
            ?: return ExecutionResult.error(state, "Choose exactly one player, planeswalker or battle to attack")
        return checkForMore(
            com.wingedsheep.engine.handlers.effects.EnteringAttackChoice.answer(
                state, continuation.entrantId, continuation.controllerId, defender),
            emptyList(),
        )
    }

    /**
     * Apply the choice a permanent made as it was turned face up —
     * [com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice].
     */
    private fun resumeTurnedFaceUpChoice(
        state: GameState, continuation: com.wingedsheep.engine.core.TurnedFaceUpChoiceContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        val modeId = (response as? OptionChosenResponse)?.let { continuation.modeOptionIds.getOrNull(it.optionIndex) }
            ?: return ExecutionResult.error(state, "Expected one of the offered options")
        return checkForMore(
            com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice.answer(
                state, continuation.entityId, modeId, services.cardRegistry),
            emptyList(),
        )
    }

    /**
     * Make the permanent the copy its controller chose as it was turned face up, or leave it its
     * own card on a decline — [com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice.answerCopy].
     */
    private fun resumeTurnedFaceUpCopy(
        state: GameState, continuation: com.wingedsheep.engine.core.TurnedFaceUpCopyContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) return ExecutionResult.error(state, "Expected a creature to copy")
        val turnUp = listOfNotNull(continuation.heldTurnUp)
        val copiedId = response.selectedCards.firstOrNull() ?: return checkForMore(state, turnUp)
        val (next, events) = com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice.answerCopy(
            state, continuation.entityId, continuation.controllerId, copiedId, continuation.replacement,
            services.cardRegistry,
        ) ?: return checkForMore(state, turnUp)
        return checkForMore(next, events + turnUp)
    }

    private fun resumeCloneAuraEntry(
        state: GameState, continuation: CloneAuraEntryContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is TargetsResponse) return ExecutionResult.error(state, "Expected enchant choice")
        return finishCloneEnters(state, continuation.clone, listOf(continuation.copiedEntityId),
            checkForMore, response.selectedTargets[0]?.firstOrNull())
    }

    fun resumeEffectCopyEntry(
        state: GameState,
        continuation: EffectCopyEntryContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) return ExecutionResult.error(state, "Expected copy selection")
        continuation.exilePair?.advance(services, state, response, { continuation.copy(exilePair = it) }) {
            exiled, copied, counters ->
            val replacement = continuation.replacement.copy(
                additionalExileCounters = null, exileCopiedCard = false,
                entersWithCounters = continuation.replacement.entersWithCounters + counters,
            )
            resumeEffectCopyEntry(exiled, continuation.copy(exilePair = null, replacement = replacement),
                copied, checkForMore)
        }?.let { return it }
        val selected = response.selectedCards.firstOrNull()
        val choice = com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice(
            continuation.replacement, selected?.let { state.getEntity(it)?.copiableCardComponent() }, selected)
        val context = continuation.context.copy(entryCopies = continuation.context.entryCopies +
            (continuation.entityId to choice))
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /**
     * Resume after the entrant's controller chose which granted entry copy applies last. Replayed
     * work finds the answer waiting for its entrant; a resolving permanent spell takes it on and
     * finishes its entry. A replayed answer is re-answered by the continuation handler itself.
     */
    private fun resumeGrantedEntryCopyOrder(
        state: GameState,
        continuation: GrantedEntryCopyOrderContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val chosen = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
            .chosenOption(continuation.options, response)
            ?: return ExecutionResult.error(state, "Expected one of the granted copies to be chosen")
        val answered = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
            .withAnswer(state, continuation.entityId, chosen)
        when (val replay = continuation.replay) {
            is EffectReplay -> {
                val result = services.effectExecutorRegistry.execute(answered, replay.effect, replay.context)
                if (result.outcome !is Outcome.Done) return result.toExecutionResult()
                return checkForMore(result.stateWithOutputsHandedOn(), result.events)
            }
            is PlayLandReplay -> {
                val result = services.playLandHandler.execute(answered, replay.action)
                if (result.outcome !is Outcome.Done) return result
                return checkForMore(result.state, result.events)
            }
            is AnswerReplay -> return ExecutionResult.error(state, "A replayed answer is resumed by the continuation handler")
            null -> Unit
        }
        val spellId = continuation.entityId
        val name = state.getEntity(spellId)?.get<CardComponent>()?.name
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val entry = services.stackResolver.resolvePermanentSpellWithGrantedCopy(state, spellId, chosen)
        if (entry.outcome is Outcome.Paused) return ExecutionResult.propagatePause(entry.state, entry.events)
        if (entry.outcome !is Outcome.Done) return entry
        val resolvedName = entry.state.getEntity(spellId)?.get<CardComponent>()?.name ?: name
        return checkForMore(entry.state, entry.events + ResolvedEvent(spellId, resolvedName))
    }

    private fun resumeEffectEntryChoice(
        state: GameState,
        continuation: EffectEntryChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        continuation.question.playerModes?.askNext(state, response) {
            continuation.copy(question = continuation.question.copy(playerModes = it))
        }?.let { return it }
        val decoded = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
            .decodeEntersChoice(state, continuation.question, response)
        if (decoded == null && !com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                .isDeclinedEntersChoice(continuation.question, response)
        ) {
            return ExecutionResult.error(state, "Unexpected response for ${continuation.question.choiceType} choice")
        }
        val context = if (decoded == null) {
            com.wingedsheep.engine.handlers.effects.EffectEntryChoices.declined(
                continuation.context, continuation.entityId, continuation.question.choiceType)
        } else if (continuation.question.forChoice != null) {
            // Only the opponent who makes the choice was picked; the choice itself is asked next.
            com.wingedsheep.engine.handlers.effects.EffectEntryChoices.answeredChooser(
                continuation.context, continuation.entityId, decoded.second)
        } else if (continuation.question.syntheticRiot) {
            val value = decoded.second
            // A granted-Riot answer (counter or haste) — recorded apart from the printed MODE slot.
            val modeId = (value as? com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice)?.text
                ?: return ExecutionResult.error(state, "Unexpected response for a riot choice")
            com.wingedsheep.engine.handlers.effects.EffectEntryChoices.answeredRiot(
                continuation.context, continuation.entityId, modeId)
        } else {
            com.wingedsheep.engine.handlers.effects.EffectEntryChoices.answered(
                continuation.context, continuation.entityId, continuation.question.choiceType, decoded.first, decoded.second)
        }
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /** Sacrifice what an effect's entrant devours, record it and replay the move that puts it there. */
    private fun resumeEffectEntryDevour(
        state: GameState,
        continuation: EffectEntryDevourContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) return ExecutionResult.error(state, "Expected card selection response for devour")
        val sacrifice = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
            .sacrificeForDevour(state, services.zones, continuation.controllerId, response.selectedCards)
        val context = com.wingedsheep.engine.handlers.effects.EffectEntryChoices.devoured(
            continuation.context, continuation.entityId, sacrifice.devoured)
        val result = services.effectExecutorRegistry.execute(sacrifice.state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) {
            return result.toExecutionResult().let { it.copy(events = sacrifice.events + it.events) }
        }
        return checkForMore(result.stateWithOutputsHandedOn(), sacrifice.events + result.events)
    }

    /**
     * Pay (or don't) an effect entrant's EntersOnlyIfPaid cost, record the answer and replay the
     * move: paid, the card enters; unpaid, the zone transition sends it to the graveyard.
     */
    private fun resumeEffectEntryPayment(
        state: GameState,
        continuation: EffectEntryPaymentContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val settled = com.wingedsheep.engine.handlers.effects.EntryPayment.settle(
            state, response, continuation.payerId, continuation.entityId, continuation.cost, services.costPaymentService
        ) ?: return ExecutionResult.error(state, "Unexpected response for an enter-only-if-paid cost")
        val context = com.wingedsheep.engine.handlers.effects.EffectEntryPayments.recorded(
            continuation.context, continuation.entityId, settled.paid)
        val result = services.effectExecutorRegistry.execute(settled.state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) {
            return result.toExecutionResult().let { it.copy(events = settled.events + it.events) }
        }
        return checkForMore(result.stateWithOutputsHandedOn(), settled.events + result.events)
    }

    /**
     * Pay (or don't) a resolving permanent spell's EntersOnlyIfPaid cost. Paid, the rest of its
     * entry runs — and, like every resumer that finishes a permanent spell's entry, reports it
     * resolved. Unpaid, it goes from the stack to its owner's graveyard without entering.
     */
    private fun resumeEntersOnlyIfPaidSpell(
        state: GameState,
        continuation: EntersOnlyIfPaidSpellContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val settled = com.wingedsheep.engine.handlers.effects.EntryPayment.settle(
            state, response, continuation.payerId, continuation.spellId, continuation.cost, services.costPaymentService
        ) ?: return ExecutionResult.error(state, "Unexpected response for an enter-only-if-paid cost")
        val name = state.getEntity(continuation.spellId)?.get<CardComponent>()?.name ?: "Unknown"
        val entry = services.stackResolver.resolvePermanentSpellAfterEntryPayment(
            settled.state, continuation.spellId, paid = settled.paid
        )
        if (entry.outcome is Outcome.Paused) return ExecutionResult.propagatePause(entry.state, settled.events + entry.events)
        if (entry.outcome !is Outcome.Done) return entry
        return checkForMore(entry.state, settled.events + entry.events + ResolvedEvent(continuation.spellId, name))
    }

    private fun resumeEffectDiscardDestination(
        state: GameState, continuation: EffectDiscardDestinationContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is OptionChosenResponse || response.optionIndex !in 0..continuation.destinations.size)
            return ExecutionResult.error(state, "Expected a discard destination")
        val choice = continuation.destinations.getOrNull(response.optionIndex)
        val context = continuation.context.copy(
            discardDestinations = continuation.context.discardDestinations + (continuation.cardId to choice),
        )
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    private fun resumeEffectDiscardOrder(
        state: GameState, continuation: EffectDiscardOrderContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) return ExecutionResult.error(state, "Expected library ordering")
        val expected = continuation.context.discardDestinations.filterValues { it?.destination?.zone == Zone.LIBRARY }.keys
        if (response.selectedCards.size != expected.size || response.selectedCards.toSet() != expected)
            return ExecutionResult.error(state, "Order each discarded library card once")
        val context = continuation.context.copy(discardLibraryOrder = response.selectedCards)
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    /**
     * The acting player picked which result their mill / scry / surveil replacements give (CR
     * 616.1). Record it for this gather only and re-run the gather, which asks the next player whose
     * order matters or, once everyone has answered, gathers with every chosen count.
     */
    private fun resumeKeywordActionOrder(
        state: GameState, continuation: KeywordActionOrderContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is OptionChosenResponse || response.optionIndex !in continuation.counts.indices)
            return ExecutionResult.error(state, "Expected a replacement-order choice")
        val chosen = continuation.counts[response.optionIndex]
        val context = continuation.context.copy(
            keywordActionCounts = continuation.context.keywordActionCounts + (continuation.playerId to chosen)
        )
        val result = services.effectExecutorRegistry.execute(state, continuation.effect, context)
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events)
    }

    fun resumeModal(
        state: GameState,
        continuation: ModalContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option response for modal spell")
        }

        val availableIndices = continuation.availableIndices ?: continuation.modes.indices.toList()
        val optionIndex = response.optionIndex
        // "Choose up to N" — a synthetic decline option is appended after the
        // mode options when minChooseCount is satisfied. Picking it short-circuits
        // execution with no chosen modes.
        val canDecline = continuation.selectedModeIndices.size >= continuation.minChooseCount &&
            continuation.selectedModeIndices.size < continuation.chooseCount
        val declineIndex = if (canDecline) availableIndices.size else -1
        val maxIndex = if (canDecline) availableIndices.size else availableIndices.size - 1
        if (optionIndex < 0 || optionIndex > maxIndex) {
            return ExecutionResult.error(state, "Invalid mode option index: $optionIndex")
        }
        if (optionIndex == declineIndex) {
            return resolveChosenModes(state, continuation, continuation.selectedModeIndices, checkForMore)
        }
        val originalModeIndex = availableIndices[optionIndex]
        val newSelectedIndices = continuation.selectedModeIndices + originalModeIndex
        // With allowRepeat the same mode stays on the menu for every remaining pick; without it
        // each mode is offered once (the "choose two different modes" default).
        val newAvailableIndices =
            if (continuation.allowRepeat) availableIndices
            else availableIndices.toMutableList().also { it.removeAt(optionIndex) }

        // "Choose one that hasn't been chosen" (Gandalf the Grey): record the chosen mode
        // on the source so later triggers exclude it. Persists for the source's lifetime.
        // Turn-scoped sibling (Breeches, Eager Pillager): record on a component cleared at end
        // of turn instead, so the exclusion resets next turn.
        val stateAfterRecord = ChosenModeMemory.record(
            state, continuation.sourceId, originalModeIndex,
            ever = continuation.recordChosenModesOnSource,
            thisTurn = continuation.recordChosenModesThisTurn
        )

        // More modes still need to be picked — present the next ChooseOptionDecision.
        if (newSelectedIndices.size < continuation.chooseCount && newAvailableIndices.isNotEmpty()) {
            val sourceName = continuation.sourceName ?: "modal spell"
            val prompt = "Choose a mode for $sourceName (${newSelectedIndices.size + 1} of ${continuation.chooseCount})"
            val nextCanDecline = newSelectedIndices.size >= continuation.minChooseCount
            val baseOptions = newAvailableIndices.map { continuation.modes[it].description }
            val decisionOptions = if (nextCanDecline) {
                baseOptions + com.wingedsheep.engine.handlers.effects.composite.ModalEffectExecutor.DECLINE_MODE_LABEL
            } else baseOptions
            val question = { decisionId: String -> ChooseOptionDecision(
                id = decisionId,
                playerId = continuation.controllerId,
                prompt = prompt,
                context = DecisionContext(
                    sourceId = continuation.sourceId,
                    sourceName = continuation.sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                options = decisionOptions
            ) }
            val nextContinuation = continuation.copy(
                selectedModeIndices = newSelectedIndices,
                availableIndices = newAvailableIndices
            )
            return stateAfterRecord.suspendForDecision(
                question = question,
                answer = nextContinuation,
                events = emptyList(),
            )
        }

        return resolveChosenModes(stateAfterRecord, continuation, newSelectedIndices, checkForMore)
    }

    /**
     * Execute the modes selected so far, in pick order. Used both when the player
     * has met `chooseCount` and when they decline a "choose up to N" pick.
     */
    private fun resolveChosenModes(
        state: GameState,
        continuation: ModalContinuation,
        selectedModeIndices: List<Int>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val chosenModes = selectedModeIndices.map { continuation.modes[it] }
        // For single-mode flow, preserve revert-to-mode-selection by passing the full modes list
        // when there's only one chosen mode and it needs targets. For multi-mode, don't allow cancel.
        val allowCancelBackToModes = continuation.chooseCount == 1 && chosenModes.size == 1
        // A mode choice made while an ability resolves is still facing a dilemma; declining every
        // pick of a "choose up to" isn't, and neither is re-picking after cancelling back out of
        // the first pick's target prompt.
        val (stateAfterDilemma, dilemmaEvents) = com.wingedsheep.engine.mechanics.modal.Dilemmas.face(
            state, continuation.controllerId, continuation.sourceName ?: "modal ability",
            if (continuation.dilemmaAlreadyFaced) 0 else chosenModes.size
        )
        return processChosenModeQueue(
            services = services,
            state = stateAfterDilemma,
            queue = chosenModes,
            controllerId = continuation.controllerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            xValue = continuation.xValue,
            triggeringEntityId = continuation.triggeringEntityId,
            allowCancelBackToModesList = if (allowCancelBackToModes) continuation.modes else null,
            outerTargets = continuation.outerTargets,
            outerNamedTargets = continuation.outerNamedTargets,
            pipeline = continuation.pipeline,
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            objectReferences = continuation.objectReferences,
            accumulatedEvents = dilemmaEvents,
            checkForMore = checkForMore
        )
    }

    /**
     * Resume after player selected targets for a modal spell mode.
     * Execute the chosen mode's effect with the selected targets.
     */
    fun resumeModalTarget(
        state: GameState,
        continuation: ModalTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        // Handle cancel: go back to mode selection (single-mode flow only)
        if (response is CancelDecisionResponse && continuation.modes != null) {
            return revertToModeSelection(state, continuation)
        }

        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for modal spell")
        }

        // Convert selected targets to ChosenTargets, sorted by requirement index
        // so buildNamedTargets maps them correctly to each requirement
        val chosenTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, targetIds) ->
                targetIds.map { targetId ->
                    entityIdToChosenTarget(state, targetId)
                }
            }

        // Each requirement owns only the targets picked for it, so a short "up to N" group
        // doesn't absorb a later requirement's targets.
        val boundRequirements = continuation.targetRequirements.mapIndexed { i, req ->
            req.withCount(response.selectedTargets[i]?.size ?: 0)
        }
        val context = EffectContext(
            programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.ModalEffect::class),
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId,
            xValue = continuation.xValue,
            targets = chosenTargets,
            pipeline = continuation.pipeline.copy(namedTargets = continuation.pipeline.namedTargets + EffectContext.buildNamedTargets(boundRequirements, chosenTargets)),
            triggeringEntityId = continuation.triggeringEntityId
        )

        // Execute this mode's effect with the picked targets. The helper pre-pushes a
        // tail frame carrying any remaining chosen modes so that if this effect itself
        // pauses (e.g. a targeted Scry's reorder decision), the rest of the queue
        // (choose-N modal) still resumes afterward instead of being dropped.
        return executeChosenModeWithTail(
            services = services,
            state = state,
            effect = continuation.effect,
            context = context,
            tail = continuation.remainingChosenModes,
            controllerId = continuation.controllerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            xValue = continuation.xValue,
            triggeringEntityId = continuation.triggeringEntityId,
            outerTargets = continuation.outerTargets,
            outerNamedTargets = continuation.outerNamedTargets,
            accumulatedEvents = emptyList(),
            checkForMore = checkForMore
        )
    }

    /**
     * Apply an `EntersAsCopy` copy onto [entityId] in place (CR 707.2): overwrite its
     * [CardComponent] with [targetCardComponent]'s copiable characteristics (re-homed to [newOwnerId]),
     * add any [additionalSubtypes] / [additionalColors] / [additionalKeywords] and name / P-T overrides (via
     * [CopyExceptionApplier], the same arithmetic every other copy path runs), and snapshot a
     * [com.wingedsheep.engine.state.components.identity.CopyOfComponent] so the permanent reverts to
     * its printed identity when it leaves the battlefield (CR 400.7 / 707.2).
     *
     * Shared by both copy-enters paths — the spell resolution ([resumeCloneEnters], where the entity
     * is still a spell on the stack) and the already-on-battlefield direct entry
     * ([resumeCloneEntersOnBattlefield], a land played / token). Returns the updated state; callers
     * read the copied [CardComponent] back off it.
     */
    private fun applyCopyToEntity(
        state: GameState,
        entityId: EntityId,
        originalCardComponent: CardComponent,
        targetCardComponent: CardComponent,
        newOwnerId: EntityId?,
        additionalSubtypes: List<String>,
        additionalColors: Set<com.wingedsheep.sdk.core.Color>,
        additionalKeywords: List<com.wingedsheep.sdk.core.Keyword>,
        copyExceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions,
        nameOverride: String?,
        powerOverride: Int?,
        toughnessOverride: Int?,
        duration: com.wingedsheep.sdk.scripting.Duration,
    ): GameState {
        // The riders are the same "except …" clause every other copy path carries (CR 707.9b), so
        // they go through the one engine-side implementation rather than a fourth hand-rolled copy.
        val exceptions = copyExceptions.over(com.wingedsheep.sdk.scripting.effects.CopyExceptions(
            nameOverride = nameOverride,
            addedKeywords = additionalKeywords.toSet(),
            addedSubtypes = additionalSubtypes.map { com.wingedsheep.sdk.core.Subtype(it) }.toSet(),
            addedColors = additionalColors,
            powerOverride = powerOverride,
            toughnessOverride = toughnessOverride,
        ))
        val copiedCardComponent = CopyExceptionApplier.apply(
            targetCardComponent.asOnlyFace().copy(
                ownerId = newOwnerId,
                // Which physical card this object is printed on doesn't change when it copies
                // something: layout isn't a copiable value (CR 707.2). CR 712.9's example is exactly
                // this — "a Clone enters as a copy of Wildblood Pack … because the Clone is itself
                // not a double-faced card, it can't transform" — and its converse, a Kruin Outlaw
                // copying Elite Vanguard that transforms anyway. So keep the copier's own flag.
                isDoubleFaced = originalCardComponent.isDoubleFaced,
            ),
            exceptions,
            copierColors = originalCardComponent.colors,
            copierStats = originalCardComponent.baseStats,
        )
        return state.updateEntity(entityId) { c ->
            c.with(copiedCardComponent)
                .withIntrinsicComponentsOf(copiedCardComponent, services.cardRegistry)
                .with(com.wingedsheep.engine.state.components.identity.CopyOfComponent(
                    originalCardDefinitionId = originalCardComponent.cardDefinitionId,
                    copiedCardDefinitionId = targetCardComponent.cardDefinitionId,
                    originalCardComponent = originalCardComponent
                ))
                .let { EffectCopyEntry.tagCopyDuration(it, duration) }
        }
    }

    /**
     * Apply an `EntersAsCopy.entersWithCounters` rider — "except it enters with N additional +1/+1
     * counters on it" (Altered Ego), "… with a shield counter on it if you control that creature"
     * (Undercover Operative). Only ever called when a copy was actually made:
     * the rider is part of the copy effect, so declining the copy declines the counters (printed
     * ruling). Routes through [EntersWithReplacements.placeEntryCounters] so Hardened Scales-style
     * counter-placement modifiers and the "counter placed this turn" tracker behave exactly as they
     * do for a printed "enters with counters".
     *
     * @param copiedId the object that was copied, for the rider's `ifCopiedMatches` condition.
     * @param xValue the value chosen for X while casting, for a [DynamicAmount.XValue] amount; null
     *   on the non-spell entry path (a land/token copy has no cast X).
     */
    private fun applyCopyEntryCounters(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        rider: com.wingedsheep.sdk.scripting.CopyEntryCounters,
        copiedId: EntityId,
        xValue: Int?,
    ): Pair<GameState, List<GameEvent>> {
        val kinds = EntersWithReplacements.copyEntryCounters(
            state, rider, entityId, copiedId, controllerId, xValue, services.predicateEvaluator
        )
        val entityName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: ""
        var newState = state
        val events = mutableListOf<GameEvent>()
        for ((kind, count) in kinds) {
            val (afterKind, kindEvents) = EntersWithReplacements.placeEntryCounters(
                newState, entityId, kind, count, controllerId, entityName,
                predicateEvaluator = services.predicateEvaluator
            )
            newState = afterKind
            events.addAll(kindEvents)
        }
        return newState to events
    }

    /**
     * Finish a mutating creature spell once its controller chose over (yes) or under (no): it merges
     * with the creature and leaves the stack without entering the battlefield (CR 702.140c).
     */
    private fun resumeMutateMerge(
        state: GameState, continuation: MutateMergeContinuation,
        response: DecisionResponse, checkForMore: CheckForMore,
    ): ExecutionResult {
        if (response !is YesNoResponse) return ExecutionResult.error(state, "Expected over/under choice for mutate")
        val spellName = state.getEntity(continuation.spellId)?.get<CardComponent>()?.name ?: "Unknown"
        val (merged, mutated) = com.wingedsheep.engine.mechanics.MutateCasts.merge(
            state, services.cardRegistry, continuation.spellId, continuation.targetId, onTop = response.choice
        )
        return checkForMore(merged, listOf(mutated, ResolvedEvent(continuation.spellId, spellName)))
    }

    /**
     * Resume after player selects a creature to copy for Clone-style effects.
     */
    fun resumeCloneEnters(
        state: GameState,
        continuation: CloneEntersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for clone")
        }
        continuation.exilePair?.advance(services, state, response, { continuation.copy(exilePair = it) }) {
            exiled, copied, counters ->
            resumeCloneEnters(exiled, continuation.copy(
                exilePair = null, exileCopiedCard = false,
                entersWithCounters = continuation.entersWithCounters + counters,
            ), copied, checkForMore)
        }?.let { return it }

        return finishCloneEnters(state, continuation, response.selectedCards, checkForMore)
    }

    private fun finishCloneEnters(
        state: GameState, continuation: CloneEntersContinuation, selectedCards: List<EntityId>,
        checkForMore: CheckForMore, auraHost: EntityId? = null,
    ): ExecutionResult {
        val spellId = continuation.spellId
        val controllerId = continuation.controllerId
        val ownerId = continuation.ownerId
        val events = mutableListOf<GameEvent>()

        val spellContainer = state.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Clone spell entity not found: $spellId")

        val originalCardComponent = spellContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Clone spell has no CardComponent")

        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Clone spell has no SpellOnStackComponent")

        var newState = state

        // If a creature was selected, copy its CardComponent
        val selectedCreatureId = selectedCards.firstOrNull()
        var copyApplied = false

        if (selectedCreatureId != null) {
            val targetContainer = newState.getEntity(selectedCreatureId)
            val targetCardComponent = targetContainer?.copiableCardComponent()

            if (targetCardComponent != null) {
                copyApplied = true
                // Copy the target's copiable characteristics onto the spell (keeping Clone's own
                // ownerId), plus any Mockingbird/Superior-Spider-Man overrides — shared with the
                // land-copy path via applyCopyToEntity.
                newState = applyCopyToEntity(
                    state = newState,
                    entityId = spellId,
                    originalCardComponent = originalCardComponent,
                    targetCardComponent = targetCardComponent,
                    newOwnerId = ownerId,
                    additionalSubtypes = continuation.additionalSubtypes,
                    additionalColors = continuation.additionalColors,
                    additionalKeywords = continuation.additionalKeywords,
                    copyExceptions = continuation.exceptions,
                    nameOverride = continuation.nameOverride,
                    powerOverride = continuation.powerOverride,
                    toughnessOverride = continuation.toughnessOverride,
                    duration = continuation.duration,
                )

                // "except it enters with X additional +1/+1 counters on it" (Altered Ego) — part of
                // the copy effect, so it only applies when a copy was actually made. Stamped before
                // the permanent enters so it is genuinely *entering* with them: state-based actions
                // never see the 0/0, and enters-with-counters triggers read the final total.
                for (rider in continuation.entersWithCounters) {
                    val (afterCounters, counterEvents) = applyCopyEntryCounters(
                        newState, spellId, controllerId, rider, selectedCreatureId, spellComponent.xValue
                    )
                    newState = afterCounters
                    events.addAll(counterEvents)
                }
            }
            // Otherwise the chosen object is gone — enter as itself, like a declined copy.
        }

        // Get the (possibly updated) card component for event names
        val finalCardComponent = newState.getEntity(spellId)?.get<CardComponent>() ?: originalCardComponent

        if (copyApplied && finalCardComponent.isAura && !originalCardComponent.isAura) {
            val hosts = com.wingedsheep.engine.handlers.effects.copy.CopyAuraEntry.legalHosts(
                state, spellId, finalCardComponent, controllerId, services.cardRegistry, services.targetFinder,
                services.predicateEvaluator)
            if (hosts.isEmpty() || (auraHost != null && auraHost !in hosts)) {
                // No legal enchant choice: the original card goes from stack to graveyard, never enters.
                val moved = services.zones.moveToZone(state, spellId, Zone.GRAVEYARD)
                return checkForMore(moved.state, moved.events + ResolvedEvent(spellId, originalCardComponent.name))
            }
            if (auraHost == null) {
                return state.suspendForDecision(
                    com.wingedsheep.engine.handlers.effects.copy.CopyAuraEntry.question(
                        spellId, finalCardComponent.name, controllerId, hosts),
                    CloneAuraEntryContinuation(continuation, selectedCreatureId!!))
            }
            // PermanentEntry consumes this attachment choice without targeting or ward triggers.
            newState = newState.updateEntity(spellId) {
                it.with(com.wingedsheep.engine.state.components.stack.TargetsComponent(
                    listOf(entityIdToChosenTarget(newState, auraHost))))
            }
        }

        // "When you do, exile that card." (Superior Spider-Man) — exile the copied graveyard card
        // once the copy has been applied. Done before the rest of entry, which may pause for the
        // copied identity's own as-enters choices.
        if (continuation.exileCopiedCard && copyApplied && selectedCreatureId != null) {
            val exileResult = services.zones.moveToZone(newState, selectedCreatureId, Zone.EXILE)
            newState = exileResult.state
            events.addAll(exileResult.events)
        }

        // The rest of entry runs from the copied identity (CR 614.12): its "as this enters" choices,
        // amplify / devour / pay-life-or-tapped, then the move itself and any OnEnterRun. Each
        // of those resumers completes entry — and emits the resolved event — if it pauses.
        var entry = services.stackResolver.resolvePermanentSpellAfterEntryCopy(newState, spellId)
        if (copyApplied && selectedCreatureId != null) {
            // A copy that couldn't enter (a kindred instant, CR 608.3e) gains nothing.
            val entering = entry.outcome is Outcome.Paused || spellId in entry.state.getBattlefield()
            if (entering && continuation.grantedUntilEndOfTurn.isNotEmpty()) {
                entry = entry.copy(state = EffectCopyEntry.grantUntilEndOfTurn(
                    entry.state, spellId, controllerId, continuation.grantedUntilEndOfTurn
                ))
            }
            continuation.whenCopied?.let { effect ->
                events += com.wingedsheep.engine.handlers.effects.copy.copyChosenEvent(
                    entry.state, spellId, finalCardComponent.name, controllerId, selectedCreatureId, effect
                )
            }
        }
        if (entry.outcome is Outcome.Paused) return ExecutionResult.propagatePause(entry.state, events + entry.events)
        if (entry.outcome !is Outcome.Done) return entry
        events.addAll(entry.events)
        events.add(ResolvedEvent(spellId, finalCardComponent.name))
        return checkForMore(entry.state, events)
    }

    /**
     * Resume after a player chooses (or declines) a card/permanent to copy for an
     * [com.wingedsheep.sdk.scripting.EntersAsCopy] replacement on a permanent that has already been
     * placed on the battlefield **directly** (a land played — Echoing Deeps / Vesuva / Thespian's
     * Stage — or a token). Unlike [resumeCloneEnters], the entity is already a battlefield permanent,
     * so we copy onto it in place, tap it if [CloneEntersOnBattlefieldContinuation.tappedIfCopied]
     * and a copy was made, then fire the entry's ETB triggers off a synthesized [ZoneChangeEvent].
     */
    fun resumeCloneEntersOnBattlefield(
        state: GameState,
        continuation: CloneEntersOnBattlefieldContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for clone-enters-on-battlefield")
        }
        continuation.exilePair?.advance(services, state, response, { continuation.copy(exilePair = it) }) {
            exiled, copied, counters ->
            resumeCloneEntersOnBattlefield(exiled, continuation.copy(
                exilePair = null, exileCopiedCard = false,
                entersWithCounters = continuation.entersWithCounters + counters,
            ), copied, checkForMore)
        }?.let { return it }

        val entityId = continuation.entityId
        val entityContainer = state.getEntity(entityId)
            ?: return ExecutionResult.error(state, "Clone-enters entity not found: $entityId")
        val originalCardComponent = entityContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Clone-enters entity has no CardComponent")

        var newState = state
        var copyApplied = false
        val outEvents = mutableListOf<GameEvent>()
        val selectedId = response.selectedCards.firstOrNull()

        if (selectedId != null) {
            val targetCardComponent = newState.getEntity(selectedId)?.copiableCardComponent()
            if (targetCardComponent != null) {
                copyApplied = true
                // Copy the chosen object's copiable characteristics (CR 707.2) onto this permanent,
                // keeping its own owner — shared with the spell-resolution path via applyCopyToEntity.
                newState = applyCopyToEntity(
                    state = newState,
                    entityId = entityId,
                    originalCardComponent = originalCardComponent,
                    targetCardComponent = targetCardComponent,
                    newOwnerId = originalCardComponent.ownerId,
                    additionalSubtypes = continuation.additionalSubtypes,
                    additionalColors = continuation.additionalColors,
                    additionalKeywords = continuation.additionalKeywords,
                    copyExceptions = continuation.exceptions,
                    nameOverride = continuation.nameOverride,
                    powerOverride = continuation.powerOverride,
                    toughnessOverride = continuation.toughnessOverride,
                    duration = continuation.duration,
                )
            }
        }

        // "enter tapped as a copy" — only tap when a copy was actually made.
        if (copyApplied && continuation.tappedIfCopied) {
            newState = newState.updateEntity(entityId) { c ->
                c.with(com.wingedsheep.engine.state.components.battlefield.TappedComponent)
            }
        }

        // "except it enters with N additional +1/+1 counters on it" — likewise only when a copy
        // was actually made.
        if (copyApplied && selectedId != null) {
            for (rider in continuation.entersWithCounters) {
                val (afterCounters, counterEvents) = applyCopyEntryCounters(
                    newState, entityId, continuation.controllerId, rider, selectedId, xValue = null
                )
                newState = afterCounters
                outEvents.addAll(counterEvents)
            }
        }

        // "When you do, exile that card." (graveyard copies) — exile the copied card afterward.
        if (copyApplied && continuation.exileCopiedCard && selectedId != null) {
            val exileResult = services.zones.moveToZone(newState, selectedId, Zone.EXILE)
            newState = exileResult.state
            outEvents.addAll(exileResult.events)
        }

        val finalCardComponent = newState.getEntity(entityId)?.get<CardComponent>() ?: originalCardComponent
        if (copyApplied && selectedId != null) {
            newState = EffectCopyEntry.grantUntilEndOfTurn(
                newState, entityId, continuation.controllerId, continuation.grantedUntilEndOfTurn
            )
            continuation.whenCopied?.let { effect ->
                outEvents += com.wingedsheep.engine.handlers.effects.copy.copyChosenEvent(
                    newState, entityId, finalCardComponent.name, continuation.controllerId, selectedId, effect
                )
            }
        }
        val copyOfOriginalName = if (copyApplied && finalCardComponent.name != originalCardComponent.name) {
            originalCardComponent.name
        } else null

        // The copied land's own "as this enters, choose …" (CR 614.12) — a Vesuva copying a land
        // that names a creature type makes that choice itself; the original's is not copiable.
        // The choice resumer emits the entry event once the last choice is made. A choice that
        // can't be presented is skipped for the next one.
        if (copyApplied) {
            val choices = services.cardRegistry.getCard(finalCardComponent.cardDefinitionId)
                .entryChoices(newState, entityId, continuation.controllerId, services.predicateEvaluator.conditions)
                .sortedBy { it.choiceType.ordinal }
            for (choice in choices) {
                com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.pauseForEntersWithChoice(
                    newState, entityId, continuation.controllerId, finalCardComponent, choice,
                    continuation.fromZone,
                    carryEvents = outEvents,
                    cardNameOptions = if (choice.choiceType.isCardName) {
                        com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.cardNameOptions(newState, services.cardRegistry, continuation.controllerId, choice)
                    } else emptyList(),
                    entryOldObject = continuation.entryOldObject, entryNewObject = continuation.entryNewObject,
                    copyOfOriginalName = copyOfOriginalName,
                )?.let { return it }
            }
        }

        // Likewise the copied land's own "as this enters, …": a Vesuva copying a reveal land asks for
        // the reveal.
        if (copyApplied) {
            newState = com.wingedsheep.engine.handlers.effects.EntryRiderReplacements
                .queueOnEnterRun(newState, entityId, services.cardRegistry, services.predicateEvaluator)
        }

        // Emit the entry event now that the final (copied) identity is in place — this is the
        // single ZoneChangeEvent the client sees for this land play (PlayLandHandler deliberately
        // does not carry one), so it carries the copied name and `copyOfOriginalName`. It also
        // drives ETB triggers (landfall / "when ~ enters"), mirroring resumeCloneEnters.
        val zoneChangeEvent = ZoneChangeEvent(
            entityId,
            finalCardComponent.name,
            continuation.fromZone,
            Zone.BATTLEFIELD,
            continuation.controllerId,
            copyOfOriginalName = copyOfOriginalName,
            oldObject = continuation.entryOldObject, newObject = continuation.entryNewObject,
        )
        return checkForMore(newState, outEvents + zoneChangeEvent)
    }

    /**
     * Resume after player makes an "as enters" choice for a spell being resolved.
     * Dispatches on choiceType to store the right component, then checks for chained
     * choices before completing the permanent entry.
     */
    fun resumeEntersWithChoiceSpell(
        state: GameState,
        continuation: EntersWithChoiceSpellContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val spellId = continuation.spellId
        val controllerId = continuation.controllerId
        val ownerId = continuation.ownerId

        // Store the chosen value based on choice type — into the unified cast-choices bag.
        var newState = when (continuation.choiceType) {
            com.wingedsheep.sdk.scripting.ChoiceType.COLOR -> {
                if (response !is ColorChosenResponse) {
                    return ExecutionResult.error(state, "Expected color choice response")
                }
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.COLOR, colorChoiceValue(response.color, response.colors))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.CREATURE_TYPE -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for creature type choice")
                }
                val chosenType = continuation.creatureTypes.getOrNull(response.optionIndex)
                    ?: return ExecutionResult.error(state, "Invalid creature type index: ${response.optionIndex}")
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.CREATURE_TYPE, ChoiceValue.TextChoice(chosenType))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.PLANESWALKER_TYPE -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for planeswalker type choice")
                }
                val chosenType = continuation.planeswalkerTypes.getOrNull(response.optionIndex)
                    ?: return ExecutionResult.error(state, "Invalid planeswalker type index: ${response.optionIndex}")
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.PLANESWALKER_TYPE, ChoiceValue.TextChoice(chosenType))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.CREATURE_ON_BATTLEFIELD -> {
                if (response !is CardsSelectedResponse) {
                    return ExecutionResult.error(state, "Expected cards selected response for creature choice")
                }
                // An empty pick is an optional choice declined ("you may choose", Scheming Fence) —
                // the minimum the decision allowed — so the permanent enters with nothing chosen.
                if (response.selectedCards.isEmpty()) state else state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.CREATURE,
                        com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                            .permanentChoice(state, response.selectedCards))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.MODE -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for mode choice")
                }
                val modeId = continuation.modeOptionIds.getOrNull(response.optionIndex)
                    ?: return ExecutionResult.error(state, "Invalid mode option index: ${response.optionIndex}")
                // A granted-riot answer is applied directly below; recording it would overwrite the
                // printed MODE choice (printed riot's counter/haste) that the card's statics read.
                val playerModes = continuation.playerModes
                if (playerModes != null) {
                    playerModes.askNext(state, response) { continuation.copy(playerModes = it) }?.let { return it }
                    state.updateEntity(spellId) { it.withCastChoice(ChoiceSlot.MODE, playerModes.finish(modeId)) }
                } else if (continuation.syntheticRiot) state else state.updateEntity(spellId) { c ->
                    com.wingedsheep.engine.state.components.identity.EntryCharacteristicsBaking.bake(
                        c.withCastChoice(ChoiceSlot.MODE, ChoiceValue.TextChoice(modeId)), modeId, services.cardRegistry
                    )
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.BASIC_LAND_TYPE,
            com.wingedsheep.sdk.scripting.ChoiceType.LAND_TYPE -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for land type choice")
                }
                val chosenType = continuation.landTypes.getOrNull(response.optionIndex)
                    ?: return ExecutionResult.error(state, "Invalid land type index: ${response.optionIndex}")
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.LAND_TYPE, ChoiceValue.TextChoice(chosenType))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.OPPONENT -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for opponent choice")
                }
                val chosenOpponent = continuation.playerIds.getOrNull(response.optionIndex)
                    ?: return ExecutionResult.error(state, "Invalid opponent index: ${response.optionIndex}")
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.OPPONENT, ChoiceValue.EntityChoice(chosenOpponent))
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.PLAYER -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for player choice")
                }
                val answer = if (continuation.playerPairs.isNotEmpty()) {
                    continuation.playerPairs.getOrNull(response.optionIndex)?.playerChoice()
                } else {
                    continuation.playerIds.getOrNull(response.optionIndex)?.let { ChoiceValue.EntityChoice(it) }
                } ?: return ExecutionResult.error(state, "Invalid player index: ${response.optionIndex}")
                state.updateEntity(spellId) { c -> c.withCastChoice(ChoiceSlot.PLAYER, answer) }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.CARD_NAME,
            com.wingedsheep.sdk.scripting.ChoiceType.SECOND_CARD_NAME -> {
                if (response !is OptionChosenResponse) {
                    return ExecutionResult.error(state, "Expected option chosen response for card name choice")
                }
                // A revealed-hands choice with nothing to name only asked to acknowledge the reveal.
                if (continuation.cardNames.isEmpty()) {
                    if (response.optionIndex != 0) {
                        return ExecutionResult.error(state, "Invalid acknowledgement index: ${response.optionIndex}")
                    }
                    state
                } else {
                    val chosenName = continuation.cardNames.getOrNull(response.optionIndex)
                        ?: return ExecutionResult.error(state, "Invalid card name index: ${response.optionIndex}")
                    state.updateEntity(spellId) { c ->
                        c.withCastChoice(continuation.choiceType.cardNameSlot, ChoiceValue.TextChoice(chosenName))
                    }
                }
            }
            com.wingedsheep.sdk.scripting.ChoiceType.NUMBER -> {
                if (response !is NumberChosenResponse) {
                    return ExecutionResult.error(state, "Expected number chosen response for number choice")
                }
                state.updateEntity(spellId) { c ->
                    c.withCastChoice(ChoiceSlot.CHOSEN_NUMBER, ChoiceValue.NumberChoice(response.number))
                }
            }
        }

        // Granted-Riot synthesis: apply the chosen +1/+1-counter / haste branch now — a granted
        // permanent has no printed EntersWithCounters/haste static — before it enters the battlefield.
        val syntheticRiotEvents = mutableListOf<GameEvent>()
        if (continuation.syntheticRiot && response is OptionChosenResponse) {
            val modeId = continuation.modeOptionIds.getOrNull(response.optionIndex)
            if (modeId != null) {
                val nm = newState.getEntity(spellId)?.get<CardComponent>()?.name ?: "Unknown"
                val (rs, re) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                    .applyGrantedRiotBranch(newState, spellId, controllerId, modeId, nm, predicateEvaluator = services.predicateEvaluator)
                newState = rs
                syntheticRiotEvents.addAll(re)
            }
            // CR 702.136b — each granted riot instance is a separate choice; re-pause for the next
            // one (a permanent granted riot by two lords chooses counter/haste twice).
            if (continuation.syntheticRiotRemaining > 0) {
                val cc = newState.getEntity(spellId)?.get<CardComponent>()
                if (cc != null) {
                    val repause = services.stackResolver.pauseForEntersWithChoice(
                        newState, spellId, controllerId, ownerId, cc,
                        com.wingedsheep.engine.mechanics.RiotSynthesis.grantedChoice(
                            newState, spellId, services.cardRegistry, services.predicateEvaluator, continuation.syntheticRiotRemaining
                        ),
                        syntheticRiot = true,
                        syntheticRiotRemaining = continuation.syntheticRiotRemaining - 1
                    )
                    if (repause != null && repause.outcome is Outcome.Paused) {
                        return ExecutionResult.propagatePause(
                            repause.state, syntheticRiotEvents + repause.events
                        )
                    }
                }
            }
        }

        // Check if the card has remaining choices to chain to
        val spellContainer = newState.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val cardComponent = spellContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Spell has no CardComponent")
        val cardDef = services.cardRegistry.getCard(cardComponent.cardDefinitionId)

        // The choices still owed follow the one just answered — or, when the answer only picked the
        // opponent to make a choice ([EntersWithChoiceSpellContinuation.forChoice]), include it.
        val answeredOrdinal = continuation.forChoice?.let { it.ordinal - 1 } ?: continuation.choiceType.ordinal

        // A granted read-ahead choice isn't printed, so it is synthesized here too in case an
        // earlier choice (a printed one, or granted riot) paused first.
        val nextChoice = (cardDef.entryChoices(newState, spellId, continuation.controllerId, services.predicateEvaluator.conditions) +
            listOfNotNull(com.wingedsheep.engine.mechanics.ReadAheadSynthesis.grantedChoice(
                newState, spellId, cardDef, services.cardRegistry, services.predicateEvaluator
            )))
            .sortedBy { it.choiceType.ordinal }
            .firstOrNull { it.choiceType.ordinal > answeredOrdinal }

        // Granted riot (a lord's, or one frozen onto the spell by a mana rider) sits in the MODE
        // slot. When a printed choice was asked first — printed riot itself, or an earlier
        // creature-type choice — the granted instances are still owed (CR 702.136b): ask them once
        // the printed chain has passed MODE, before any later printed choice.
        val riotOrdinal = com.wingedsheep.engine.mechanics.RiotSynthesis.RIOT_CHOICE.choiceType.ordinal
        if (!continuation.syntheticRiot &&
            answeredOrdinal <= riotOrdinal &&
            (nextChoice == null || nextChoice.choiceType.ordinal > riotOrdinal)
        ) {
            val grantedRiot = com.wingedsheep.engine.mechanics.RiotSynthesis.grantedRiotInstanceCount(
                newState, spellId, services.cardRegistry, services.predicateEvaluator
            )
            if (grantedRiot > 0) {
                val pause = services.stackResolver.pauseForEntersWithChoice(
                    newState, spellId, controllerId, ownerId, cardComponent,
                    com.wingedsheep.engine.mechanics.RiotSynthesis.grantedChoice(
                            newState, spellId, services.cardRegistry, services.predicateEvaluator, grantedRiot
                        ),
                    syntheticRiot = true,
                    syntheticRiotRemaining = grantedRiot - 1
                )
                if (pause != null && pause.outcome is Outcome.Paused) {
                    return ExecutionResult.propagatePause(pause.state, syntheticRiotEvents + pause.events)
                }
            }
        }

        if (nextChoice != null) {
            val result = services.stackResolver.pauseForEntersWithChoice(
                newState, spellId, controllerId, ownerId, cardComponent, nextChoice
            )
            if (result != null) return result
        }

        // No more choices — complete the permanent entry
        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")

        val (enterState, enterEvents) = services.stackResolver.enterPermanentOnBattlefield(
            newState, spellId, spellComponent, cardComponent, cardDef
        )
        newState = enterState

        val events = mutableListOf<GameEvent>()
        events.addAll(syntheticRiotEvents)
        events.addAll(enterEvents)

        // The generic "as this permanent enters, …" replacement ([OnEnterRun]) — the same
        // call `StackResolver.resolvePermanentSpell` makes just after `enterPermanentOnBattlefield`.
        // It lives at both call sites because `enterPermanentOnBattlefield` returns a
        // `(GameState, events)` pair and this replacement may *pause*, which that signature can't
        // express. Without it here, a card carrying an `EntersWithChoice` **and** an
        // `OnEnterRun` silently loses the second one: the choice pauses before the permanent
        // enters, and this resume path is where entry is completed (Grifter's Blade — "choose a
        // creature you control it could be attached to. If you do, it enters attached to that
        // creature", which is the CREATURE_ON_BATTLEFIELD choice plus an attach).
        val onEnterResult = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
            .runOnEnterRunEffect(
                newState, spellId, controllerId, services.cardRegistry,
                { s, e, ctx -> services.effectExecutorRegistry.execute(s, e, ctx) },
                xValue = spellComponent.xValue,
                parentOrigin = newState.objectRef(spellId)?.let { com.wingedsheep.engine.core.ProgramOrigin.Resolving(it) },
            )
        if (onEnterResult != null) {
            // A pause carries the entry events with it so the ETB triggers are deferred to the
            // resume path rather than lost — exactly as the spell path documents.
            if (onEnterResult.outcome is Outcome.Paused) {
                return ExecutionResult.propagatePause(
                    onEnterResult.state, events + onEnterResult.events
                )
            }
            newState = onEnterResult.state
            events.addAll(onEnterResult.events)
        }

        events.add(ResolvedEvent(spellId, cardComponent.name))

        return checkForMore(newState, events)
    }

    /**
     * Resume after player makes an "as enters" choice for a land played directly to the battlefield.
     * The land is already on the battlefield — just store the chosen value and check for chained choices.
     */
    fun resumeEntersWithChoiceOnBattlefield(
        state: GameState,
        continuation: EntersWithChoiceOnBattlefieldContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val entityId = continuation.entityId
        continuation.playerModes?.askNext(state, response) { continuation.copy(playerModes = it) }?.let { return it }
        // Store the chosen value into the unified cast-choices bag.
        val decoded = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
            .decodeEntersChoice(state, continuation, response)
        if (decoded == null && !com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                .isDeclinedEntersChoice(continuation, response)
        ) {
            return ExecutionResult.error(state, "Unexpected response for ${continuation.choiceType} choice")
        }
        // A declined optional choice ("you may choose") records nothing.
        var newState = if (decoded == null) state else state.updateEntity(entityId) { c ->
            val (slot, value) = decoded
            val recorded = c.withCastChoice(slot, value)
            if (slot == ChoiceSlot.MODE && value is ChoiceValue.TextChoice) {
                com.wingedsheep.engine.state.components.identity.EntryCharacteristicsBaking
                    .bake(recorded, value.text, services.cardRegistry)
            } else recorded
        }

        // A token of a "for each …" loop enters with the others: only what stood before any of them
        // changes how (CR 614.12).
        val beforeEntry = continuation.simultaneousEntryGroup?.let { group ->
            com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.boardBefore(newState, group)
        }

        // Granted-Riot synthesis: apply the chosen +1/+1-counter / haste branch to the (already
        // on-battlefield) permanent — it has no printed EntersWithCounters/haste static — before ETB
        // triggers fire.
        val syntheticRiotEvents = mutableListOf<GameEvent>()
        if (continuation.syntheticRiot && response is OptionChosenResponse) {
            val modeId = continuation.modeOptionIds.getOrNull(response.optionIndex)
            if (modeId != null) {
                val nm = newState.getEntity(entityId)?.get<CardComponent>()?.name ?: "Unknown"
                val (rs, re) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                    .applyGrantedRiotBranch(newState, entityId, continuation.controllerId, modeId, nm, predicateEvaluator = services.predicateEvaluator, replacementSourceState = beforeEntry)
                newState = rs
                syntheticRiotEvents.addAll(re)
            }
            // CR 702.136b — each granted riot instance is a separate choice; re-pause for the next
            // one, carrying the events already applied so they aren't lost across the pause.
            if (continuation.syntheticRiotRemaining > 0) {
                val cc = newState.getEntity(entityId)?.get<CardComponent>()
                if (cc != null) {
                    val repause = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
                        .pauseForEntersWithChoice(
                            newState, entityId, continuation.controllerId, cc,
                            com.wingedsheep.engine.mechanics.RiotSynthesis.grantedChoice(
                            newState, entityId, services.cardRegistry, services.predicateEvaluator, continuation.syntheticRiotRemaining
                        ),
                            continuation.fromZone,
                            carryEvents = syntheticRiotEvents,
                            syntheticRiot = true,
                            syntheticRiotRemaining = continuation.syntheticRiotRemaining - 1,
                            entryOldObject = continuation.entryOldObject, entryNewObject = continuation.entryNewObject,
                            copyOfOriginalName = continuation.copyOfOriginalName,
                            simultaneousEntryGroup = continuation.simultaneousEntryGroup,
                        )
                    if (repause != null) return repause
                }
            }
        }

        // Check if the permanent has remaining choices to chain to (e.g. color + creature type).
        val entityContainer = newState.getEntity(entityId)
        val cardComponent = entityContainer?.get<CardComponent>()
        val cardDef = cardComponent?.let { services.cardRegistry.getCard(it.cardDefinitionId) }

        val nextChoices = (cardDef.entryChoices(newState, entityId, continuation.controllerId, services.predicateEvaluator.conditions) +
            listOfNotNull(com.wingedsheep.engine.mechanics.ReadAheadSynthesis.grantedChoice(
                newState, entityId, cardDef, services.cardRegistry, services.predicateEvaluator
            )))
            .sortedBy { it.choiceType.ordinal }
            // An answer that only picked the opponent to make a choice leaves that choice owed.
            .filter { it.choiceType.ordinal > (continuation.forChoice?.let { f -> f.ordinal - 1 } ?: continuation.choiceType.ordinal) }

        // A chained choice that can't be presented (null) is skipped for the next one.
        for (nextChoice in nextChoices) {
            com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.pauseForEntersWithChoice(
                newState, entityId, continuation.controllerId, cardComponent!!, nextChoice, continuation.fromZone,
                cardNameOptions = if (nextChoice.choiceType.isCardName) {
                    com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.cardNameOptions(newState, services.cardRegistry, continuation.controllerId, nextChoice)
                } else emptyList(),
                entryOldObject = continuation.entryOldObject, entryNewObject = continuation.entryNewObject,
                copyOfOriginalName = continuation.copyOfOriginalName,
                simultaneousEntryGroup = continuation.simultaneousEntryGroup,
            )?.let { return it }
        }

        // Counters that hang on what was just chosen (riot's, tribute's): a token was given its other
        // counters as it was placed, before the question could be asked.
        val chosenCounterEvents = if (continuation.fromZone != null || cardDef == null) emptyList() else {
            val (countered, counterEvents) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                .applyChosenCounters(newState, entityId, cardDef, continuation.controllerId, services.predicateEvaluator, beforeEntry)
            newState = countered
            counterEvents
        }

        // Final choice resolved — the Saga's entry lore counters (CR 714.3a / 714.3b). A token that
        // paused for an as-enters choice left them to us: a read-ahead Saga's count *is* the number
        // just chosen (CR 702.155b), so they can only be placed now. No-op for a non-Saga, and for a
        // Saga whose entry already placed them (a land played or moved through the zone pipeline).
        val (sagaState, sagaEvents) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
            .applySagaEntryIfNeeded(newState, entityId, services.predicateEvaluator, replacementSourceState = beforeEntry)
        newState = sagaState

        // "Enters under the control of an opponent of your choice": it was placed before the
        // question could be asked, so it moves to the chosen player's battlefield now — still
        // part of the entry, which nothing has seen yet.
        com.wingedsheep.engine.handlers.effects.ChosenEntryController.of(
            cardDef, newState.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()?.chosen,
        )?.let { chosen ->
            newState = com.wingedsheep.engine.handlers.effects.ChosenEntryController
                .enterUnder(newState, entityId, chosen)
        }

        // Its own "as this enters, …" clause, which can read the choice (a token copy of Grifter's
        // Blade attaches to the creature just chosen). Only for an entry this resumer finishes: a
        // token, or a played land that became a copy. A land played as itself and a card the zone
        // pipeline moved have dealt with theirs already.
        if (continuation.fromZone == null || continuation.copyOfOriginalName != null) {
            newState = com.wingedsheep.engine.handlers.effects.EntryRiderReplacements
                .queueOnEnterRun(newState, entityId, services.cardRegistry, services.predicateEvaluator)
        }

        // Emit the entry event, so the permanent's enters triggers (landfall, "when ~ enters") fire
        // now that the chosen value is recorded. The permanent already moved to the battlefield when
        // it was placed; the caller deliberately left this event to us.
        val zoneChangeEvent = ZoneChangeEvent(
            entityId,
            cardComponent?.name ?: "Unknown",
            continuation.fromZone,
            Zone.BATTLEFIELD,
            continuation.controllerId,
            copyOfOriginalName = continuation.copyOfOriginalName,
            simultaneousEntryGroup = continuation.simultaneousEntryGroup,
            oldObject = continuation.entryOldObject, newObject = continuation.entryNewObject,
        )
        return checkForMore(newState, syntheticRiotEvents + chosenCounterEvents + zoneChangeEvent + sagaEvents)
    }

    /**
     * Resume after player answers yes/no to "pay life or enter tapped" for a land played directly.
     *
     * The land is already on the battlefield. If yes -> pay life, land stays untapped.
     * If no -> land gets tapped. Then emit the land's entry event, which its enters triggers
     * (landfall) fire from.
     */
    fun resumePayLifeOrEnterTappedLand(
        state: GameState,
        continuation: PayLifeOrEnterTappedLandContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay life or enter tapped")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        if (response.choice) {
            // Player chose to pay life
            val (afterPayment, paymentEvents) = LifePaymentService
                .pay(services.zones, newState, continuation.controllerId, continuation.lifeCost)
                ?: return ExecutionResult.error(state, "Player has no life total")
            newState = afterPayment
            events.addAll(paymentEvents)
        } else {
            // Player chose not to pay — land enters tapped
            newState = newState.updateEntity(continuation.landId) { c ->
                c.with(com.wingedsheep.engine.state.components.battlefield.TappedComponent)
            }
        }

        // The land's entry event, which PlayLandHandler left to this resumer (landfall, etc.)
        val landContainer = newState.getEntity(continuation.landId)
        val cardComponent = landContainer?.get<CardComponent>()
        val zoneChangeEvent = ZoneChangeEvent(
            continuation.landId,
            cardComponent?.name ?: "Unknown",
            continuation.fromZone,
            Zone.BATTLEFIELD,
            continuation.controllerId,
            oldObject = continuation.entryOldObject, newObject = continuation.entryNewObject,
        )
        return checkForMore(newState, events + zoneChangeEvent)
    }

    /**
     * Resume after player answers yes/no to "pay life or enter tapped" for a spell resolving.
     *
     * If yes -> pay life, permanent enters untapped. If no -> permanent enters tapped.
     * Then completes the permanent entry to the battlefield.
     */
    fun resumePayLifeOrEnterTappedSpell(
        state: GameState,
        continuation: PayLifeOrEnterTappedSpellContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for pay life or enter tapped")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        if (response.choice) {
            // Player chose to pay life
            val (afterPayment, paymentEvents) = LifePaymentService
                .pay(services.zones, newState, continuation.controllerId, continuation.lifeCost)
                ?: return ExecutionResult.error(state, "Player has no life total")
            newState = afterPayment
            events.addAll(paymentEvents)
        }

        // Complete the permanent entry
        val spellContainer = newState.getEntity(continuation.spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: ${continuation.spellId}")

        val cardComponent = spellContainer.get<CardComponent>()
        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")

        val cardDef = cardComponent?.let { services.cardRegistry.getCard(it.cardDefinitionId) }
        val (enterState, enterEvents) = services.stackResolver.enterPermanentOnBattlefield(
            newState, continuation.spellId, spellComponent, cardComponent, cardDef
        )
        newState = enterState
        events.addAll(enterEvents)

        // If player declined to pay life, tap the permanent
        if (!response.choice) {
            newState = newState.updateEntity(continuation.spellId) { c ->
                c.with(com.wingedsheep.engine.state.components.battlefield.TappedComponent)
            }
        }

        events.add(ResolvedEvent(continuation.spellId, cardComponent?.name ?: "Unknown"))

        return checkForMore(newState, events)
    }

    /**
     * Resume after player reveals cards for enters-with-reveal-counters.
     *
     * Adds counters based on how many cards were revealed, then completes
     * the permanent entry to the battlefield.
     */
    fun resumeRevealCounters(
        state: GameState,
        continuation: RevealCountersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for reveal counters")
        }

        val spellId = continuation.spellId
        val controllerId = continuation.controllerId
        val ownerId = continuation.ownerId
        val revealedCards = response.selectedCards

        var newState = state

        // Add counters based on revealed cards
        val revealEvents = mutableListOf<GameEvent>()
        if (revealedCards.isNotEmpty()) {
            val counterCount = revealedCards.size * continuation.countersPerReveal
            // "Enters with a +1/+1 counter for each card revealed" — entering with counters is a
            // placement (CR 122.6), so it runs through the shared entry-counter path and the
            // counter-placement replacements (Hardened Scales, Corpsejack Menace) apply.
            val (placedState, placedEvents) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                .placeEntryCounters(
                    newState, spellId, continuation.counterType, counterCount, controllerId,
                    newState.getEntity(spellId)?.get<CardComponent>()?.name ?: "",
                    predicateEvaluator = services.predicateEvaluator
                )
            newState = placedState

            // Emit reveal event so opponent can see the revealed cards
            val cardNames = revealedCards.mapNotNull { cardId ->
                newState.getEntity(cardId)?.get<CardComponent>()?.name
            }
            val imageUris = revealedCards.mapNotNull { cardId ->
                newState.getEntity(cardId)?.get<CardComponent>()?.imageUri
            }
            val spellName = newState.getEntity(spellId)?.get<CardComponent>()?.name
            revealEvents.add(
                CardsRevealedEvent(
                    revealingPlayerId = controllerId,
                    cardIds = revealedCards,
                    cardNames = cardNames,
                    imageUris = imageUris,
                    source = spellName
                )
            )
            revealEvents.addAll(placedEvents)
        }

        // Complete the permanent entry
        val spellContainer = newState.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")

        val cardComponent = spellContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Spell has no CardComponent")

        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")

        val cardDef = services.cardRegistry.getCard(cardComponent.cardDefinitionId)
        val (enterState4, enterEvents4) = services.stackResolver.enterPermanentOnBattlefield(
            newState, spellId, spellComponent, cardComponent, cardDef
        )
        newState = enterState4

        val events = mutableListOf<GameEvent>()
        events.addAll(enterEvents4)
        events.addAll(revealEvents)
        events.add(ResolvedEvent(spellId, cardComponent.name))

        return checkForMore(newState, events)
    }

    fun resumeExileCounters(
        state: GameState,
        continuation: ExileCountersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val exactCount = continuation.exactCount
        val selected: List<EntityId> = when (response) {
            // The all-or-none form asks yes/no first; "yes" then needs exactly that many cards.
            is YesNoResponse -> when {
                exactCount == null -> return ExecutionResult.error(state, "Expected card selection response for exile counters")
                !response.choice -> emptyList()
                continuation.candidates.size <= exactCount -> continuation.candidates
                else -> {
                    val sourceName = state.getEntity(continuation.spellId)?.get<CardComponent>()?.name ?: ""
                    return state.suspendForDecision(
                        question = { decisionId ->
                            SelectCardsDecision(
                                id = decisionId,
                                playerId = continuation.controllerId,
                                prompt = continuation.selectPrompt,
                                context = DecisionContext(
                                    sourceId = continuation.spellId,
                                    sourceName = sourceName,
                                    phase = DecisionPhase.RESOLUTION
                                ),
                                options = continuation.candidates,
                                minSelections = exactCount,
                                maxSelections = exactCount
                            )
                        },
                        answer = continuation,
                        events = emptyList(),
                    )
                }
            }
            is CardsSelectedResponse -> {
                if (exactCount != null && response.selectedCards.size != exactCount) {
                    return ExecutionResult.error(state, "Choose exactly $exactCount cards")
                }
                response.selectedCards
            }
            else -> return ExecutionResult.error(state, "Expected card selection response for exile counters")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()
        val moved = mutableListOf<EntityId>()
        val lookBack = services.zones.freezeLookBack(newState, selected)
        for (cardId in selected) {
            val transition = services.zones.moveToZone(
                newState, cardId, continuation.destination,
                com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(lookBackGrants = lookBack[cardId])
            )
            newState = transition.state
            events.addAll(transition.events)
            val owner = newState.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: continuation.controllerId
            if (newState.getZone(com.wingedsheep.engine.state.ZoneKey(owner, continuation.destination)).contains(cardId)) {
                moved.add(cardId)
            }
        }
        // A linked exile counts only the cards that reached exile. Putting a card into a graveyard
        // is done even when a replacement effect exiles it instead (BFZ processor rulings), so every
        // chosen card counts — and for the all-or-none form "if you do" holds exactly then.
        val countedCards = (if (continuation.destination == Zone.EXILE) moved.size else selected.size)
            .let { if (exactCount != null && it < exactCount) 0 else it }

        if (continuation.destination == Zone.EXILE && moved.isNotEmpty()) {
            val linked = newState.getEntity(continuation.spellId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
                ?.exiledIds.orEmpty()
            newState = newState.updateEntity(continuation.spellId) { container ->
                container.with(com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent(linked + moved))
            }
        }
        if (countedCards > 0) {
            val counterCount = countedCards * continuation.countersPerCard
            val (counterState, counterEvents) = EntersWithReplacements.placeEntryCounters(
                newState,
                continuation.spellId,
                continuation.counterType,
                counterCount,
                continuation.controllerId,
                newState.getEntity(continuation.spellId)?.get<CardComponent>()?.name ?: "",
                predicateEvaluator = services.predicateEvaluator
            )
            newState = counterState
            events.addAll(counterEvents)
        }

        val spellContainer = newState.getEntity(continuation.spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: ${continuation.spellId}")
        val cardComponent = spellContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Spell has no CardComponent")
        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")
        val cardDef = services.cardRegistry.getCard(cardComponent.cardDefinitionId)
        val (enteredState, enterEvents) = services.stackResolver.enterPermanentOnBattlefield(
            newState, continuation.spellId, spellComponent, cardComponent, cardDef
        )
        events.addAll(enterEvents)
        events.add(ResolvedEvent(continuation.spellId, cardComponent.name))
        return checkForMore(enteredState, events)
    }

    /**
     * Resume after the player selects permanents to sacrifice for Devour.
     *
     * Sacrifices the chosen permanents (Rule 701.21 — owner of each goes to graveyard),
     * places `multiplier × count` counters of the saved counter type on the entering
     * spell entity, then completes the permanent entry to the battlefield.
     */
    fun resumeDevourEnters(
        state: GameState,
        continuation: DevourEntersContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for devour")
        }

        val spellId = continuation.spellId
        val controllerId = continuation.controllerId
        val ownerId = continuation.ownerId
        val name = state.getEntity(spellId)?.get<CardComponent>()?.name ?: ""
        val choices = continuation.chosen + DevourChoice(continuation.instances.first(), response.selectedCards)
        com.wingedsheep.engine.mechanics.stack.DevourChoices.askNext(
            state, continuation.copy(instances = continuation.instances.drop(1), chosen = choices),
            name, services.predicateEvaluator
        )?.let { return it }
        val sacrificed = choices.flatMap { it.permanents }

        var newState = state
        val events = mutableListOf<GameEvent>()

        // Sacrifice the chosen permanents.
        val devour = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.sacrificeForDevour(newState, services.zones, controllerId, sacrificed)
        newState = devour.state
        events.addAll(devour.events)

        // Place counters on the still-resolving spell entity. Devour counters go on the object
        // *as it enters* the battlefield (CR 702.82a), a placement under CR 122.6 — so the shared
        // entry-counter path applies the counter-placement replacements (Hardened Scales, Corpsejack
        // Menace) and CR 122.6a makes the entering permanent's controller the placer.
        for ((counterType, counted) in choices.groupBy { it.devour.counterType }) {
            val counterCount = counted.sumOf { it.devour.counterCount(it.permanents.size) }
            if (counterCount == 0) continue
            val (placedState, placedEvents) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements
                .placeEntryCounters(
                    newState, spellId, counterType, counterCount, controllerId, name,
                    predicateEvaluator = services.predicateEvaluator
                )
            newState = placedState
            events.addAll(placedEvents)
        }
        // What it devoured (CR 702.82b) — "for each creature it devoured" (Marrow Chomper).
        if (devour.devoured.isNotEmpty()) {
            newState = newState.updateEntity(spellId) {
                it.with(com.wingedsheep.engine.state.components.battlefield.DevouredComponent(devour.devoured))
            }
        }

        // Complete the permanent entry.
        val spellContainer = newState.getEntity(spellId)
            ?: return ExecutionResult.error(state, "Spell entity not found: $spellId")
        val cardComponent = spellContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Spell has no CardComponent")
        val spellComponent = spellContainer.get<SpellOnStackComponent>()
            ?: return ExecutionResult.error(state, "Spell has no SpellOnStackComponent")
        val cardDef = services.cardRegistry.getCard(cardComponent.cardDefinitionId)

        val (afterEnter, enterEvents) = services.stackResolver.enterPermanentOnBattlefield(
            newState, spellId, spellComponent, cardComponent, cardDef
        )
        newState = afterEnter
        events.addAll(enterEvents)
        events.add(ResolvedEvent(spellId, cardComponent.name))

        return checkForMore(newState, events)
    }

    /**
     * Resume after the player selects permanents to sacrifice for Devour on a token minted from a
     * bare card definition — the Momir Basic avatar's random-creature token.
     *
     * The token does not exist yet: devour is an as-enters replacement (CR 614), and a devour
     * creature is usually a 0/0, so the decision was raised *before* the mint rather than after.
     * Sacrifices the picks, then re-enters
     * [com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition.mint] with the earned
     * counter count so the token enters already carrying it — and its ETB triggers, fired by the
     * caller off the mint's zone-change event, see the final power.
     */
    fun resumeDevourMintedToken(
        state: GameState,
        continuation: DevourMintedTokenContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for devour")
        }
        val cardDef = services.cardRegistry.getCard(continuation.cardDefinitionId)
            ?: return ExecutionResult.error(
                state, "Card definition not found: ${continuation.cardDefinitionId}"
            )

        val devour = com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.sacrificeForDevour(
            state, services.zones, continuation.controllerId, response.selectedCards
        )

        val minted = com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.finishEntries(
            com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition.mint(
            state = devour.state,
            cardDef = cardDef,
            controllerId = continuation.controllerId,
            cardRegistry = services.cardRegistry,
            staticAbilityHandler = com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler(
                services.cardRegistry
            ),
            devoured = devour.devoured,
            predicateEvaluator = services.predicateEvaluator,
            entryGroup = continuation.entryGroup
        ), group = continuation.entryGroup, services.cardRegistry, services.predicateEvaluator).toExecutionResult()

        // The mint can pause again (a devour creature that also has an as-enters choice); carry the
        // sacrifice events across that pause so they are not lost.
        if (minted.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(
                minted.state,
                devour.events + minted.events
            )
        }
        return checkForMore(minted.state, devour.events + minted.events)
    }


    /**
     * Resume after player chose budget modal modes (Season cycle pawprints).
     * Receives a BudgetModalResponse with all selected mode indices at once.
     * Validates the total cost fits the budget, then executes in printed order.
     */
    fun resumeBudgetModal(
        state: GameState,
        continuation: BudgetModalContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is BudgetModalResponse) {
            return ExecutionResult.error(state, "Expected budget modal response")
        }

        val selectedIndices = response.selectedModeIndices

        // Validate all indices are in range
        for (idx in selectedIndices) {
            if (idx < 0 || idx >= continuation.modes.size) {
                return ExecutionResult.error(state, "Invalid mode index: $idx")
            }
        }

        // Validate total cost doesn't exceed budget
        val totalCost = selectedIndices.sumOf { continuation.modes[it].cost }
        if (totalCost > continuation.remainingBudget) {
            return ExecutionResult.error(state, "Total cost $totalCost exceeds budget ${continuation.remainingBudget}")
        }

        // No modes chosen → no-op
        if (selectedIndices.isEmpty()) {
            return checkForMore(state, emptyList())
        }

        // Sort by mode index for printed-order execution
        val sortedIndices = selectedIndices.sorted()

        val effects = sortedIndices.map { continuation.modes[it].effect }

        val context = EffectContext(
            programOrigin = continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.BudgetModalEffect::class),
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId,
        )

        // Picking a budget modal's modes ("choose up to five {P} worth of modes") is facing a dilemma.
        val (stateAfterDilemma, dilemmaEvents) = com.wingedsheep.engine.mechanics.modal.Dilemmas.face(
            state, continuation.controllerId, continuation.sourceName ?: "modal spell", sortedIndices.size
        )
        val executed = services.effectExecutorRegistry.execute(stateAfterDilemma, CompositeEffect(effects), context).toExecutionResult()
        val result = executed.copy(events = dilemmaEvents + executed.events)
        if (result.outcome is Outcome.Paused) return result
        return checkForMore(result.state, result.events.toList())
    }

    /**
     * Resume after player chose a permanent to create a token copy of.
     */
    fun resumeCreateTokenCopyOfChosen(
        state: GameState,
        continuation: CreateTokenCopyOfChosenContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected cards selected response for token copy")
        }

        if (response.selectedCards.isEmpty()) {
            return checkForMore(state, emptyList())
        }

        val chosenId = response.selectedCards.first()
        val staticAbilityHandler = com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler(services.cardRegistry)
        val created = com.wingedsheep.engine.handlers.effects.token.CreateTokenCopyOfChosenPermanentExecutor.createTokenCopy(
            state, chosenId, continuation.controllerId,
            staticAbilityHandler, services.cardRegistry,
            predicateEvaluator = services.predicateEvaluator,
            effect = continuation.effect, context = continuation.effectContext,
        )
        val result = com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.finishEntries(
            created, com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.group(continuation.effectContext),
            services.cardRegistry, services.predicateEvaluator).toExecutionResult()
        if (result.outcome is Outcome.Paused) return result
        return checkForMore(result.state, result.events.toList())
    }

    /**
     * Resume after the controller chose what an Aura token copy enchants (CR 303.4h).
     *
     * Creates exactly one token, already attached to the chosen host, then asks again for the
     * next one when the effect owes more than one Aura copy. An empty pick (or a host that left
     * the battlefield while the decision was outstanding) means no legal attachment, so that
     * token isn't created — CR 303.4g.
     */
    fun resumeCreateTokenCopyAuraHost(
        state: GameState,
        continuation: CreateTokenCopyAuraHostContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for Aura token host selection")
        }

        // The host is a permanent, or a player for a copy of a Curse (CR 303.4f).
        val hostId = response.selectedTargets[0]?.firstOrNull()
        if (hostId == null || (hostId !in state.getBattlefield() && hostId !in state.activePlayers)) {
            return checkForMore(state, emptyList())
        }

        val executor = com.wingedsheep.engine.handlers.effects.token.CreateTokenCopyOfTargetExecutor(
            staticAbilityHandler = com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler(services.cardRegistry),
            cardRegistry = services.cardRegistry,
            amountEvaluator = dynamicAmountEvaluator,
            targetFinder = services.targetFinder
        )
        val created = com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.finishEntries(executor.createTokens(
            state = state,
            effect = continuation.effect,
            context = continuation.context,
            controllerId = continuation.controllerId,
            count = 1,
            auraHostId = hostId,
        ), com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.group(continuation.context),
            services.cardRegistry, services.predicateEvaluator)

        val remaining = continuation.remaining - 1
        if (remaining <= 0) {
            return checkForMore(created.state, created.events.toList())
        }

        // The token copy can open a question of its own — a printed "choose ... as this enters"
        // (CR 614.12) or granted riot. Only one suspension may be installed at a time, so the next
        // host prompt cannot be stacked on top of it; asking anyway trips the guard in
        // `suspendForDecision`. Report it rather than throwing out of the action processor.
        // Chaining the remaining prompts underneath that choice needs a continuation of its own.
        if (created.outcome is Outcome.Paused) {
            return ExecutionResult.error(
                created.state,
                "Cannot ask for the next Aura token host while the previous copy owes an as-enters choice"
            )
        }

        // More Aura copies owed — each gets its own host choice, judged on the same copied values
        // (the copied Aura may have left the battlefield, or ceased to exist, since).
        val prospective = executor.prospectiveCopy(
            created.state, continuation.effect, continuation.context, continuation.controllerId
        ) ?: return checkForMore(created.state, created.events.toList())
        val next = com.wingedsheep.engine.handlers.effects.token.AuraTokenHostChooser.pause(
            state = created.state,
            effect = continuation.effect,
            context = continuation.context,
            prospective = prospective,
            controllerId = continuation.controllerId,
            remaining = remaining,
            cardRegistry = services.cardRegistry,
            targetFinder = services.targetFinder
        )
        val events = created.events.toList() + next.events.toList()
        if (next.pendingDecision == null) return checkForMore(next.state, events)
        return ExecutionResult.propagatePause(next.state, events)
    }

    /**
     * Revert from target selection back to mode selection for a modal spell.
     */
    private fun revertToModeSelection(
        state: GameState,
        continuation: ModalTargetContinuation
    ): ExecutionResult {
        val modes = continuation.modes!!
        val sourceName = continuation.sourceName ?: "modal spell"

        val modeDescriptions = modes.map { it.description }

        val question = { decisionId: String -> ChooseOptionDecision(
            id = decisionId,
            playerId = continuation.controllerId,
            prompt = "Choose a mode for $sourceName",
            context = DecisionContext(
                sourceId = continuation.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = modeDescriptions
        ) }

        val modalContinuation = ModalContinuation(
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            controllerId = continuation.controllerId,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            sourceName = continuation.sourceName,
            modes = modes,
            xValue = continuation.xValue,
            triggeringEntityId = continuation.triggeringEntityId,
            outerTargets = continuation.outerTargets,
            outerNamedTargets = continuation.outerNamedTargets,
            pipeline = continuation.pipeline,
            dilemmaAlreadyFaced = true
        )

        return state.suspendForDecision(
            question = question,
            answer = modalContinuation,
            events = emptyList(),
        )
    }

    // =========================================================================
    // ChooseAction
    // =========================================================================

    private fun resumeChooseAction(
        state: GameState,
        continuation: ChooseActionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option response for ChooseActionEffect")
        }

        val choiceIndex = response.optionIndex
        if (choiceIndex < 0 || choiceIndex >= continuation.choices.size) {
            return ExecutionResult.error(state, "Invalid choice index: $choiceIndex")
        }

        val chosenEffect = continuation.choices[choiceIndex].effect

        // The context the choice paused in, whole — targets, X, pipeline state and all.
        val context = continuation.context.let {
            if (it.programOrigin != null) it
            else it.copy(programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.ChooseActionEffect::class))
        }

        val result = services.effectExecutorRegistry.execute(state, chosenEffect, context)
        // A chosen branch may produce a collection for an enclosing loop or later step.
        // Hand it on just as the automatic single-option path does.
        if (result.outcome is Outcome.Paused) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events.toList())
    }

}

/**
 * Sequentially resolve a queue of chosen modal-ability modes (resolution-time modal
 * triggered / activated abilities — rule 603.3c).
 *
 * - Modes that need no targets execute immediately; their events accumulate.
 * - A mode requiring targets auto-selects a lone player target, silently fizzles when
 *   all its targets have become illegal (Rule 608.2b), or pauses with a
 *   [ChooseTargetsDecision] otherwise; the remaining modes ride along on the
 *   [ModalTargetContinuation].
 * - **Every** mode is executed through [executeChosenModeWithTail], which pushes a
 *   [ModalChosenModeTailContinuation] beneath the mode's effect first, so a *nested*
 *   pause inside a mode (a targeted Scry's reorder prompt, a ChooseAction, …) resumes
 *   the rest of the queue afterward instead of dropping it.
 *
 * Top-level so both the resumer and the [CoreAutoResumerModule] auto-resumer for
 * [ModalChosenModeTailContinuation] can drive it — the resolution-time twin of
 * [com.wingedsheep.engine.handlers.effects.composite.processPreTargetedEffectQueue].
 */
internal fun processChosenModeQueue(
    services: EngineServices,
    state: GameState,
    queue: List<Mode>,
    controllerId: EntityId,
    sourceId: EntityId?,
    sourceName: String?,
    xValue: Int?,
    triggeringEntityId: EntityId?,
    allowCancelBackToModesList: List<Mode>?,
    outerTargets: List<com.wingedsheep.engine.state.components.stack.ChosenTarget>,
    outerNamedTargets: Map<String, com.wingedsheep.engine.state.components.stack.ChosenTarget>,
    accumulatedEvents: List<GameEvent>,
    checkForMore: CheckForMore,
    pipeline: PipelineState = PipelineState.EMPTY,
    objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null
): ExecutionResult {
    if (queue.isEmpty()) return checkForMore(state, accumulatedEvents)

    val head = queue.first()
    val tail = queue.drop(1)
    val displayName = sourceName ?: "modal spell"

    if (head.targetRequirements.isEmpty()) {
        // No targets — execute directly, inheriting outer-scope targets so
        // EffectTarget.ContextTarget references in the inner effect resolve to the
        // targets chosen by the enclosing spell/ability.
        val context = EffectContext(
            programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.ModalEffect::class),
            resolvingTriggeredAbility = resolvingTriggeredAbility,
            sourceId = sourceId,
            objectReferences = objectReferences,
            controllerId = controllerId,
            xValue = xValue,
            targets = outerTargets,
            pipeline = pipeline.copy(namedTargets = pipeline.namedTargets + outerNamedTargets),
            triggeringEntityId = triggeringEntityId
        )
        return executeChosenModeWithTail(
            services, state, head.effect, context, tail,
            controllerId, sourceId, sourceName, xValue, triggeringEntityId,
            outerTargets, outerNamedTargets, accumulatedEvents, checkForMore
        )
    }

    // Targets required — find legal targets, auto-select / skip / pause as needed.
    val legalTargetsMap = mutableMapOf<Int, List<EntityId>>()
    val requirementInfos = head.targetRequirements.mapIndexed { index, req ->
        val legalTargets = services.targetFinder.findLegalTargets(
            state = state,
            requirement = req,
            controllerId = controllerId,
            sourceId = sourceId
        )
        val compatible = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legalTargets, req)
        legalTargetsMap[index] = compatible
        val targetContext = {
            EffectContext(
                sourceId = sourceId,
                objectReferences = objectReferences,
                controllerId = controllerId,
                xValue = xValue,
                triggeringEntityId = triggeringEntityId,
                pipeline = pipeline
            )
        }
        TargetRequirementInfo(
            index = index,
            description = req.description,
            mustDifferFromEarlier = req is com.wingedsheep.sdk.scripting.targets.TargetOther,
            minTargets = req.effectiveMinCount,
            maxTargets = if (req.unlimited) compatible.size else req.count,
        ).withTargetConstraints(state, req, compatible)
            .withTotalCap(state, req, compatible, services.dynamicAmountEvaluator, targetContext)
    }

    val allSatisfied = requirementInfos.all { info ->
        info.minTargets == 0 || (legalTargetsMap[info.index].orEmpty().size >= info.minTargets && info.maxTargets >= info.minTargets)
    }
    if (!allSatisfied) {
        // Fizzle just this mode; continue with the rest.
        return processChosenModeQueue(
            services, state, tail, controllerId, sourceId, sourceName, xValue,
            triggeringEntityId, allowCancelBackToModesList, outerTargets, outerNamedTargets,
            accumulatedEvents, checkForMore, pipeline, objectReferences, resolvingTriggeredAbility
        )
    }

    // Auto-select a single mandatory player target.
    if (head.targetRequirements.size == 1) {
        val req = head.targetRequirements[0]
        val targets = legalTargetsMap[0] ?: emptyList()
        if (TargetEnumerationUtils.shouldAutoSelectPlayerTarget(req, targets)) {
            val chosenTargets = listOf(entityIdToChosenTarget(state, targets[0]))
            val context = EffectContext(
                programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.ModalEffect::class),
                resolvingTriggeredAbility = resolvingTriggeredAbility,
                sourceId = sourceId,
                objectReferences = objectReferences,
                controllerId = controllerId,
                xValue = xValue,
                targets = chosenTargets,
                pipeline = pipeline.copy(namedTargets = pipeline.namedTargets + EffectContext.buildNamedTargets(head.targetRequirements, chosenTargets)),
                triggeringEntityId = triggeringEntityId
            )
            return executeChosenModeWithTail(
                services, state, head.effect, context, tail,
                controllerId, sourceId, sourceName, xValue, triggeringEntityId,
                outerTargets, outerNamedTargets, accumulatedEvents, checkForMore
            )
        }
    }

    // Pause for target selection. Always surface the mode description so the player
    // knows which mode of a Choose-N modal ability they are targeting for. The tail
    // rides on the ModalTargetContinuation; resumeModalTarget re-enters via
    // executeChosenModeWithTail so a nested pause inside this mode still survives.
    val prompt = "Choose targets for $displayName — ${head.description}"
    val question = { decisionId: String -> ChooseTargetsDecision(
        id = decisionId,
        playerId = controllerId,
        prompt = prompt,
        context = DecisionContext(
            sourceId = sourceId,
            sourceName = sourceName,
            phase = DecisionPhase.RESOLUTION
        ),
        targetRequirements = requirementInfos,
        legalTargets = legalTargetsMap,
        canCancel = allowCancelBackToModesList != null && tail.isEmpty()
    ) }

    val modalTargetContinuation = ModalTargetContinuation(
        resolvingTriggeredAbility = resolvingTriggeredAbility,
        controllerId = controllerId,
        sourceId = sourceId,
        sourceName = sourceName,
        effect = head.effect,
        xValue = xValue,
        targetRequirements = head.targetRequirements,
        modes = if (tail.isEmpty()) allowCancelBackToModesList else null,
        triggeringEntityId = triggeringEntityId,
        remainingChosenModes = tail,
        outerTargets = outerTargets,
        outerNamedTargets = outerNamedTargets,
        pipeline = pipeline,
        objectReferences = objectReferences
    )

    return state.suspendForDecision(question, modalTargetContinuation, accumulatedEvents)
}

/**
 * Execute one chosen mode's effect, keeping the rest of the choose-N queue alive across
 * a nested pause.
 *
 * Before running [effect], a [ModalChosenModeTailContinuation] carrying [tail] is pushed
 * so that if the effect pauses for its own decision, that decision's continuation lands
 * ON TOP and the tail frame sits beneath — the [CoreAutoResumerModule] auto-resumer then
 * drains [tail] once the inner chain finishes. On synchronous success the pre-pushed
 * frame is popped and the tail drains immediately. Mirrors
 * [com.wingedsheep.engine.handlers.effects.composite.processPreTargetedEffectQueue]'s
 * pre-push-tail discipline.
 */
private fun executeChosenModeWithTail(
    services: EngineServices,
    state: GameState,
    effect: com.wingedsheep.sdk.scripting.effects.Effect,
    context: EffectContext,
    tail: List<Mode>,
    controllerId: EntityId,
    sourceId: EntityId?,
    sourceName: String?,
    xValue: Int?,
    triggeringEntityId: EntityId?,
    outerTargets: List<com.wingedsheep.engine.state.components.stack.ChosenTarget>,
    outerNamedTargets: Map<String, com.wingedsheep.engine.state.components.stack.ChosenTarget>,
    accumulatedEvents: List<GameEvent>,
    checkForMore: CheckForMore
): ExecutionResult {
    val stateForExecution = if (tail.isNotEmpty()) {
        state.pushContinuation(
            ModalChosenModeTailContinuation(
                resolvingTriggeredAbility = context.resolvingTriggeredAbility,
                controllerId = controllerId,
                sourceId = sourceId,
                sourceName = sourceName,
                xValue = xValue,
                triggeringEntityId = triggeringEntityId,
                remainingChosenModes = tail,
                outerTargets = outerTargets,
                outerNamedTargets = outerNamedTargets,
                pipeline = context.pipeline,
                objectReferences = context.objectReferences
            )
        )
    } else state

    val result = services.effectExecutorRegistry.execute(stateForExecution, effect, context).orNothing().toExecutionResult()
    val events = accumulatedEvents + result.events

    if (result.outcome is Outcome.Paused) {
        return ExecutionResult.propagatePause(result.state, events)
    }

    // Done, as far as it could be — pop the pre-pushed tail frame and drain the rest synchronously.
    val nextState = if (tail.isNotEmpty()) result.state.popContinuation().second else result.state
    return processChosenModeQueue(
        services, nextState, tail, controllerId, sourceId, sourceName, xValue,
        triggeringEntityId, allowCancelBackToModesList = null,
        outerTargets, outerNamedTargets, events, checkForMore,
        context.pipeline, context.objectReferences.authorize(result.events), context.resolvingTriggeredAbility
    )
}
