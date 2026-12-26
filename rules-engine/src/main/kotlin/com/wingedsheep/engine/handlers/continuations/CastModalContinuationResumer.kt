package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.CancelDecisionResponse
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CastAssistContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.engine.core.CastGiftRecipientContinuation
import com.wingedsheep.engine.core.CastModalModeSelectionContinuation
import com.wingedsheep.engine.core.CastModalTargetSelectionContinuation
import com.wingedsheep.engine.core.CastSpellAdditionalCostContinuation
import com.wingedsheep.engine.core.CastWithCreatureTypeContinuation
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.handlers.actions.spell.Assist
import com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent

/**
 * Resumes the cast-time mode and target selection flow for choose-N modal spells
 * (rules 601.2b–c, 700.2). Works together with the modal-pause emitted by
 * [CastSpellHandler.execute]:
 *
 * 1. Mode selection ([CastModalModeSelectionContinuation]) iterates until the player
 *    has picked `chooseCount` modes or chosen "Done" after `minChooseCount`.
 * 2. Target selection ([CastModalTargetSelectionContinuation]) iterates per chosen
 *    mode that has target requirements.
 * 3. Once complete, delegates back into [CastSpellHandler] with a fully populated
 *    [com.wingedsheep.engine.core.CastSpell] so cost payment and stack placement run
 *    exactly once (no partial state is persisted during the pauses).
 *
 * Cancellation pops the continuation and restores priority with no side effects —
 * this is safe because the pause happens before any cost is paid.
 */
class CastModalContinuationResumer(
    private val services: EngineServices
) : ContinuationResumerModule {

    private val castSpellHandler: CastSpellHandler get() = services.castSpellHandler

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(CastAssistContinuation::class, ::resumeAssist),
        resumer(CastGiftRecipientContinuation::class, ::resumeGiftRecipient),
        resumer(CastWithCreatureTypeContinuation::class, ::resumeCreatureType),
        resumer(CastModalModeSelectionContinuation::class, ::resumeCastModalModeSelection),
        resumer(CastModalTargetSelectionContinuation::class, ::resumeCastModalTargetSelection),
        resumer(CastSpellAdditionalCostContinuation::class, ::resumeCastSpellAdditionalCost),
        resumer(com.wingedsheep.engine.core.CastCostChoiceContinuation::class, ::resumeCostChoice),
        resumer(com.wingedsheep.engine.core.CastCostLegContinuation::class, ::resumeCostLeg),
        resumer(com.wingedsheep.engine.core.CastChooseXContinuation::class, ::resumeChooseX),
        resumer(com.wingedsheep.engine.core.CastDivideDamageContinuation::class, ::resumeDivideDamage)
    )

    /**
     * A cast-time picker answered mid-resolution — a free cast of a modal, X or extra-cost spell
     * from Cascade, Etali or a "cast any number" loop — must hand control back to the resolution
     * that started the cast once the cast is done (or cancelled), or the rest of that effect never
     * runs. A cast that pauses again keeps its own question; a cast from hand has nothing beneath.
     *
     * A cast made mid-resolution that turns out illegal — a cost its caster can't pay — is undone
     * (CR 734.1) and takes its "if you don't cast it" branch. Rejecting the answer instead would
     * leave the player on a question no answer satisfies. [state] is from before anything was paid.
     */
    private inline fun finishCast(state: GameState, checkForMore: CheckForMore, cast: () -> ExecutionResult): ExecutionResult {
        val result = cast()
        return when {
            result.outcome is com.wingedsheep.engine.core.Outcome.Done -> checkForMore(result.state, result.events)
            result.error != null && state.peekContinuation() is com.wingedsheep.engine.core.FinishFreeCastContinuation ->
                checkForMore(state, emptyList())
            else -> result
        }
    }

    private fun resumeChooseX(
        state: GameState,
        continuation: com.wingedsheep.engine.core.CastChooseXContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.baseCastAction
        val x = (response as? com.wingedsheep.engine.core.NumberChosenResponse)?.number?.coerceAtLeast(0)
            ?: return ExecutionResult.error(state, "Expected a number for X")
        castSpellHandler.announcedXError(state, action, x)?.let { return ExecutionResult.error(state, it) }
        return finishCast(state, checkForMore) { castSpellHandler.execute(state.withPriority(action.playerId), action.copy(xValue = x)) }
    }

    private fun resumeDivideDamage(
        state: GameState,
        continuation: com.wingedsheep.engine.core.CastDivideDamageContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.baseCastAction
        val split = (response as? com.wingedsheep.engine.core.DistributionResponse)?.distribution
            ?: return ExecutionResult.error(state, "Expected a damage division")
        return finishCast(state, checkForMore) {
            castSpellHandler.execute(state.withPriority(action.playerId), action.copy(damageDistribution = split))
        }
    }

    private fun resumeAssist(
        state: GameState,
        frame: CastAssistContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = frame.action
        val caster = action.playerId
        val helper = frame.helper
        if (helper == null && response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(state.withPriority(caster)) }
        }
        val index = (response as? OptionChosenResponse)?.optionIndex
            ?: return ExecutionResult.error(state, "Invalid assist choice")
        if (index == 0) return finishCast(state, checkForMore) {
            val result = castSpellHandler.resumeAssist(state, frame, null)
            if (result.error == null) result else ExecutionResult.success(state.withPriority(caster))
        }
        fun cost(n: Int) = PayCost.Atom(CostAtom.Mana(ManaCost.parse("{$n}")))
        if (helper == null) {
            val chosen = frame.candidates.getOrNull(index - 1)
                ?: return ExecutionResult.error(state, "Invalid assist player")
            val limit = minOf(frame.cost.genericAmount, services.manaSolver.getAvailableManaCount(state, chosen))
            val amounts = (1..limit).filter { services.costPaymentService.canAfford(state, chosen, cost(it), action.cardId) }
            return state.withPriority(chosen).suspendForDecision(
                question = { id -> ChooseOptionDecision(
                    id = id, playerId = chosen, prompt = "Help pay for ${frame.sourceName}?",
                    context = DecisionContext(action.cardId, frame.sourceName, DecisionPhase.CASTING),
                    options = listOf("Decline") + amounts.map { "Pay {$it}" }
                ) },
                answer = frame.copy(helper = chosen, amounts = amounts)
            )
        }
        val amount = frame.amounts.getOrNull(index - 1) ?: return ExecutionResult.error(state, "Invalid assist amount")
        return finishCast(state, checkForMore) {
            val result = castSpellHandler.resumeAssist(
                state, frame, assistPayment(services, Assist.Share(helper, amount), action.cardId)
            )
            // An announcement that still cannot be completed is undone.
            if (result.error != null) ExecutionResult.success(state.withPriority(caster)) else result
        }
    }

    private fun resumeGiftRecipient(
        state: GameState,
        continuation: CastGiftRecipientContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.baseCastAction
        val casting = state.withPriority(action.playerId)
        if (response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(casting) }
        }
        val recipient = (response as? OptionChosenResponse)?.optionIndex
            ?.let { continuation.opponents.getOrNull(it) }
            ?: return ExecutionResult.error(state, "Invalid opponent")
        return finishCast(state, checkForMore) {
            val bound = if (continuation.choosingMode) action.copy(modeChooserId = recipient)
                else action.copy(giftRecipient = recipient)
            castSpellHandler.execute(casting, bound)
        }
    }

    /** The creature type is chosen before anything is paid, so cancelling just takes the cast back. */
    private fun resumeCreatureType(
        state: GameState,
        continuation: CastWithCreatureTypeContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.action
        val casting = state.withPriority(action.playerId)
        if (response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(casting) }
        }
        val type = (response as? OptionChosenResponse)?.optionIndex
            ?.let { continuation.creatureTypes.getOrNull(it) }
            ?: return ExecutionResult.error(state, "Invalid creature type")
        return finishCast(state, checkForMore) {
            castSpellHandler.execute(casting, action.copy(chosenCreatureType = type))
        }
    }

    private fun resumeCostChoice(
        state: GameState,
        continuation: com.wingedsheep.engine.core.CastCostChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.baseCastAction
        if (response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(state.withPriority(action.playerId)) }
        }
        val index = (response as? OptionChosenResponse)?.optionIndex
            ?.let { continuation.offeredIndices.getOrNull(it) }
            ?: return ExecutionResult.error(state, "Invalid additional-cost branch")
        return finishCast(state, checkForMore) { castSpellHandler.execute(state.withPriority(action.playerId), action.copy(
            additionalCostChoices = action.additionalCostChoices + (continuation.slot to index)
        )) }
    }

    /** The way of paying an either/or additional cost a resolution-time cast announced. */
    private fun resumeCostLeg(
        state: GameState,
        continuation: com.wingedsheep.engine.core.CastCostLegContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore,
    ): ExecutionResult {
        val action = continuation.baseCastAction
        val leg = (response as? OptionChosenResponse)?.optionIndex
            ?.let { continuation.offeredLegs.getOrNull(it) }
            ?: return ExecutionResult.error(state, "Invalid additional-cost choice")
        return finishCast(state, checkForMore) { castSpellHandler.execute(state.withPriority(action.playerId), action.copy(costLeg = leg)) }
    }

    /**
     * Resume after the caster picks how to pay one selection-requiring additional cost on a free
     * cast (Roving Actuator / Shiko / Cascade). Merges the chosen entities into the action's
     * payment and re-enters [CastSpellHandler.execute], which then either pauses for the next
     * unpaid cost or proceeds. The pause carried no side effects, so cancellation safely aborts
     * the cast without rollback.
     */
    fun resumeCastSpellAdditionalCost(
        state: GameState,
        continuation: CastSpellAdditionalCostContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(state.withPriority(continuation.casterId)) }
        }
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for additional-cost payment")
        }
        val finalAction = castSpellHandler.withAdditionalCostSelection(
            continuation.baseCastAction,
            continuation.costKind,
            response.selectedCards,
            continuation.counters,
        )
        return finishCast(state, checkForMore) { castSpellHandler.execute(state.withPriority(continuation.casterId), finalAction) }
    }

    fun resumeCastModalModeSelection(
        state: GameState,
        continuation: CastModalModeSelectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response is CancelDecisionResponse) {
            if (continuation.baseCastAction.modeChooserId != null) {
                return ExecutionResult.error(state, "The opponent must choose a mode")
            }
            // Pause happened before any cost was paid — safe to bail without mutations.
            return finishCast(state, checkForMore) { ExecutionResult.success(state.withPriority(continuation.casterId)) }
        }
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option response for modal cast-time mode selection")
        }

        val totalOptions = continuation.offeredIndices.size + (if (continuation.doneOptionOffered) 1 else 0)
        if (response.optionIndex < 0 || response.optionIndex >= totalOptions) {
            return ExecutionResult.error(state, "Invalid mode option index: ${response.optionIndex}")
        }

        val chooseDone = continuation.doneOptionOffered &&
            response.optionIndex == continuation.offeredIndices.size

        val newSelected = if (chooseDone) continuation.selectedModeIndices
        else continuation.selectedModeIndices + continuation.offeredIndices[response.optionIndex]

        val cardName = state.getEntity(continuation.cardId)?.get<CardComponent>()?.name ?: "modal spell"

        // More modes still needed?
        val reachedMax = newSelected.size >= continuation.chooseCount
        if (!chooseDone && !reachedMax) {
            val nextAvailable: List<Int>? = if (continuation.allowRepeat) {
                null
            } else {
                val chosenIndex = continuation.offeredIndices[response.optionIndex]
                (continuation.availableIndices ?: continuation.offeredIndices).filter { it != chosenIndex }
            }
            val repeatAvailable = if (continuation.allowRepeat) continuation.offeredIndices else null

            // Rebuild a fresh ModalEffect shim for the next pause. We can recover the
            // effect shape from the continuation's carried [modes] list + counts.
            val modalShim = com.wingedsheep.sdk.scripting.effects.ModalEffect(
                modes = continuation.modes,
                chooseCount = continuation.chooseCount,
                minChooseCount = continuation.minChooseCount,
                allowRepeat = continuation.allowRepeat
            )
            return finishCast(state, checkForMore) { castSpellHandler.presentCastModalModeDecision(
                state = state,
                cardId = continuation.cardId,
                casterId = continuation.casterId,
                cardName = cardName,
                baseCastAction = continuation.baseCastAction,
                modalEffect = modalShim,
                selectedModeIndices = newSelected,
                availableIndices = nextAvailable,
                repeatAvailableIndices = repeatAvailable
            ) }
        }

        // All modes picked — transition to target selection (skipping modes with no
        // target requirements) or finalize directly.
        return finishCast(state, checkForMore) { castSpellHandler.presentCastModalTargetDecision(
            state = state.withPriority(continuation.casterId),
            cardId = continuation.cardId,
            casterId = continuation.casterId,
            cardName = cardName,
            baseCastAction = continuation.baseCastAction,
            modes = continuation.modes,
            chosenModeIndices = newSelected,
            resolvedModeTargets = emptyList(),
            currentOrdinal = 0
        ) }
    }

    fun resumeCastModalTargetSelection(
        state: GameState,
        continuation: CastModalTargetSelectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response is CancelDecisionResponse) {
            return finishCast(state, checkForMore) { ExecutionResult.success(state.withPriority(continuation.casterId)) }
        }
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for modal cast-time target selection")
        }

        // Flatten selected targets, preserving per-requirement order so buildNamedTargets
        // maps them to the right requirement on resolution.
        val chosenTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, ids) -> ids.map { entityIdToChosenTarget(state, it) } }

        val newResolvedTargets = continuation.resolvedModeTargets + listOf(chosenTargets)
        val nextOrdinal = continuation.currentOrdinal + 1

        val cardName = state.getEntity(continuation.cardId)?.get<CardComponent>()?.name ?: "modal spell"

        return finishCast(state, checkForMore) { castSpellHandler.presentCastModalTargetDecision(
            state = state.withPriority(continuation.casterId),
            cardId = continuation.cardId,
            casterId = continuation.casterId,
            cardName = cardName,
            baseCastAction = continuation.baseCastAction,
            modes = continuation.modes,
            chosenModeIndices = continuation.chosenModeIndices,
            resolvedModeTargets = newResolvedTargets,
            currentOrdinal = nextOrdinal
        ) }
    }
}

/** Charges [share] to the player who agreed to it, when the spell [spellId] is paid for. */
internal fun assistPayment(
    services: EngineServices,
    share: Assist.Share,
    spellId: EntityId,
) = CastSpellHandler.AssistPayment(share) { state ->
    val paid = services.costPaymentService.performPayment(state, share.helper, share.cost, spellId, emptyMap())
    if (paid.success) ExecutionResult.success(paid.state, paid.events)
    else ExecutionResult.error(state, "Unable to pay for assist")
}
