package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GatedEffectContinuation
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.MayPayManaSelectionContinuation
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.composite.PayDynamicManaCostExecutor
import com.wingedsheep.engine.handlers.effects.composite.payManaCostFromPool
import com.wingedsheep.engine.handlers.mergeOutputs
import com.wingedsheep.engine.handlers.outputsFoldedInto
import com.wingedsheep.engine.handlers.pipelineOutputs
import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.paysGeneric
import com.wingedsheep.engine.mechanics.mana.rewardingVariants
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * After "yes" to a may-pay whose payoff counts colors ([PayDynamicManaCostEffect.rewardedColors]),
 * ask which sources to tap. Null when there is nothing to ask: another kind of gate, a zero cost, or
 * floating mana that already pays every generic mana with those colors.
 */
internal fun openRewardedManaPayment(
    services: EngineServices,
    state: GameState,
    gated: GatedEffectContinuation,
): ExecutionResult? {
    val payment = (gated.gate as? Gate.MayPay)?.cost as? PayDynamicManaCostEffect ?: return null
    if (payment.rewardedColors.isEmpty()) return null
    val context = gated.effectContext
    val amount = services.dynamicAmountEvaluator.evaluate(state, payment.amount, context)
    if (amount <= 0) return null
    val payer = TargetResolutionUtils
        .resolvePlayerTarget(EffectTarget.PlayerRef(payment.payer), context, state) ?: context.controllerId
    val cost = PayDynamicManaCostExecutor.dynamicManaCost(amount, payment)
    val paymentContext = SpellPaymentContext.forResolutionCost(cost, payment.cumulativeUpkeep)
    if (ManaPaymentWindow.floatingManaCovers(
            state.withPool(payer) { it.genericPayers() }, payer,
            cost.rewardingVariants(payment.rewardedColors).first(), paymentContext)) {
        return null
    }

    val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
    val counted = payment.rewardedColors.joinToString(" and ") { "{${it.symbol}}" }
    val window = ManaPaymentWindow.buildDecision(
        state, payer, cost, decisionId = "", prompt = "Pay $cost ($counted count)",
        context = DecisionContext(
            sourceId = context.sourceId,
            sourceName = sourceName ?: "You may pay",
            phase = DecisionPhase.RESOLUTION,
        ),
        canDecline = true, manaSolver = services.manaSolver,
        spellContext = paymentContext, rewardedColors = payment.rewardedColors,
    )
    return state.suspendForDecision(
        question = { decisionId -> window.copy(id = decisionId) },
        answer = MayPayManaSelectionContinuation(
            playerId = payer,
            sourceName = sourceName,
            manaCost = cost,
            effect = gated.then,
            effectContext = context,
            availableSources = window.availableSources,
            autoPaySuggestion = window.autoPaySuggestion,
            otherwise = gated.otherwise,
            rewardedColors = payment.rewardedColors,
            cumulativeUpkeep = payment.cumulativeUpkeep,
        ),
    )
}

/** Pay [continuation]'s cost as [response] says, then run its effect knowing what mana was spent. */
internal fun payRewardedMana(
    services: EngineServices,
    state: GameState,
    continuation: MayPayManaSelectionContinuation,
    response: ManaSourcesSelectedResponse,
    checkForMore: CheckForMore,
): ExecutionResult {
    val payer = continuation.playerId
    val cost = continuation.manaCost
    val paymentContext = SpellPaymentContext.forResolutionCost(cost, continuation.cumulativeUpkeep)

    // The rewarded pips stand for generic mana, so floating mana that can't pay generic sits this out.
    val pool = state.getEntity(payer)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    val setAside = pool.restrictedMana.filter { !it.restriction.paysGeneric }
    // Sources picked by hand are tapped even when floating mana could pay instead, and one that makes
    // several colors makes a rewarded one.
    val floated = if (response.autoPay || response.selectedSources.isEmpty()) ManaPaymentWindow.FloatResult(state, emptyList(), paid = true)
        else ManaPaymentWindow.floatSelectedMana(
            services.zones, state.withPool(payer) { it.genericPayers() }, payer, cost.rewardingVariants(continuation.rewardedColors).first(),
            response, continuation.availableSources, services, spellContext = paymentContext,
        ).let { result ->
            result.copy(state = result.state.withPool(payer) { it.copy(restrictedMana = setAside + it.restrictedMana) })
        }
    if (!floated.paid || (!response.autoPay &&
            !ManaPaymentWindow.floatingManaCovers(floated.state, payer, cost, paymentContext))) {
        return ExecutionResult.error(state, "Selected sources cannot pay the cost")
    }

    val paid = payManaCostFromPool(
        floated.state, payer, cost, services.cardRegistry, services.predicateEvaluator,
        services.effectExecutorRegistry::execute, paymentContext, continuation.rewardedColors,
    )
    paid.error?.let { return ExecutionResult.error(state, it) }

    val paidContext = continuation.effectContext.mergeOutputs(paid.pipelineOutputs, dedupSnapshots = false)
    val branch = services.effectExecutorRegistry.execute(paid.state, continuation.effect, paidContext)
    val events = floated.events + paid.events + branch.events
    val result = branch.toExecutionResult().copy(events = events)
    if (result.error != null || result.outcome is Outcome.Paused) return result
    return checkForMore(exposeOutputsToNextFrame(result.state, branch.outputsFoldedInto(paidContext)), events)
}

private fun ManaPoolComponent.genericPayers() =
    copy(restrictedMana = restrictedMana.filter { it.restriction.paysGeneric })

private fun GameState.withPool(playerId: EntityId, change: (ManaPoolComponent) -> ManaPoolComponent): GameState =
    updateEntity(playerId) { it.with(change(it.get<ManaPoolComponent>() ?: ManaPoolComponent())) }
