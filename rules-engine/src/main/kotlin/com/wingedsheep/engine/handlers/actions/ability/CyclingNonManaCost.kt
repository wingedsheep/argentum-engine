package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.CycleCardSacrificeContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.CostPaymentChoices
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.costs.CostAtom

/**
 * The life or sacrifice a cycling or typecycling activation owes besides mana: printed (Street Wraith,
 * Edge of Autumn) or added by the board (Drought). [CycleCardHandler] and [TypecycleCardHandler] share it,
 * since typecycling is cycling (CR 702.29e).
 */
internal class CyclingNonManaCost(private val costHandler: CostHandler) {

    /** Why [cost] can't be paid with [payment], or null. The submitted permanents are client-supplied. */
    fun error(
        state: GameState, playerId: EntityId, cardId: EntityId, cost: CostAtom, payment: AdditionalCostPayment?
    ): String? {
        if (!costHandler.canPayAbilityCost(state, AbilityCost.Atom(cost), cardId, playerId, ManaPool())) {
            return "You can't ${cost.description} to cycle this card"
        }
        val chosen = payment?.sacrificedPermanents.orEmpty()
        if (cost !is CostAtom.Sacrifice || chosen.isEmpty()) return null
        val candidates = costHandler.findSacrificeCostCandidates(state, playerId, cost.filter, cardId)
        return if (chosen.size == cost.count && chosen.toSet().size == chosen.size && candidates.containsAll(chosen)) null
        else "Those permanents can't pay this card's cycling cost"
    }

    /**
     * The pause asking what to sacrifice when [action] was submitted without naming the permanents and
     * there is a real choice; null otherwise (a forced pick is made by [CostHandler]).
     */
    fun askForSacrifice(
        state: GameState, action: GameAction, cardId: EntityId, cardName: String, cost: CostAtom?,
        payment: AdditionalCostPayment?
    ): ExecutionResult? {
        if (cost !is CostAtom.Sacrifice || !payment?.sacrificedPermanents.isNullOrEmpty()) return null
        val candidates = costHandler.findSacrificeCostCandidates(state, action.playerId, cost.filter, cardId)
        if (candidates.size <= cost.count && !cost.distinctNames) return null
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = "${cost.description.replaceFirstChar { it.uppercase() }} to cycle $cardName",
                    context = DecisionContext(
                        sourceId = cardId,
                        sourceName = cardName,
                        phase = DecisionPhase.CASTING
                    ),
                    options = candidates,
                    minSelections = cost.count,
                    maxSelections = cost.count
                )
            },
            answer = CycleCardSacrificeContinuation(action = action, candidates = candidates, count = cost.count)
        )
    }

    /**
     * Pay [cost]. Called after the mana, so a land tapped for the mana can still be the one sacrificed
     * (mana abilities are activated before costs are paid, CR 601.2g via CR 602.2b).
     */
    fun pay(
        state: GameState, playerId: EntityId, cardId: EntityId, cost: CostAtom, payment: AdditionalCostPayment?
    ) = costHandler.payAbilityCost(
        state, AbilityCost.Atom(cost), cardId, playerId, ManaPool(),
        CostPaymentChoices(sacrificeChoices = payment?.sacrificedPermanents ?: emptyList())
    )
}
