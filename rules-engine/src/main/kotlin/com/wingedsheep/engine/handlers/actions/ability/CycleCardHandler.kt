package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.mechanics.CyclingGrants
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.costs.CostAtom
import kotlin.reflect.KClass

/**
 * Handler for the CycleCard action.
 *
 * Cycling allows a player to pay a cost, discard the card,
 * and draw a new card. It's an activated ability from hand, so the draw waits on the stack
 * ([CyclingActivation]).
 */
class CycleCardHandler(
    services: EngineServices
) : ActionHandler<CycleCard> {
    private val predicateEvaluator = services.predicateEvaluator
    private val cardRegistry = services.cardRegistry
    private val manaSolver = services.manaSolver
    private val castPermissionUtils = services.castPermissionUtils
    private val nonManaCosts = CyclingNonManaCost(services.costHandler)
    private val activation = CyclingActivation(services)
    override val actionType: KClass<CycleCard> = CycleCard::class

    override fun validate(state: GameState, action: CycleCard): String? {
        if (!state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }

        // Check if cycling is prevented by any permanent on the battlefield (e.g., Stabilizer)
        if (isCyclingPrevented(state)) {
            return "Cycling is prevented"
        }

        // Cycling is an activated ability of the card in hand (CR 702.29a): an any-zone
        // "players can't activate abilities" (Yuriko, Blade of the Mighty) or a name lock on
        // "sources" (Pithing Needle) forbids it.
        if (castPermissionUtils.isActivationForbidden(state, action.cardId, action.playerId) == true) {
            return "An effect prevents you from activating that ability right now"
        }

        val container = state.getEntity(action.cardId)
            ?: return "Card not found: ${action.cardId}"

        val cardComponent = container.get<CardComponent>()
            ?: return "Not a card: ${action.cardId}"

        val handZone = ZoneKey(action.playerId, Zone.HAND)
        if (action.cardId !in state.getZone(handZone)) {
            return "Card is not in your hand"
        }

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return "Card definition not found"

        val cyclingAbility = cyclingOption(state, action, cardDef)
            ?: return "This card doesn't have cycling"

        // The action is client-supplied: a negative X would underflow the cost substitution.
        if (action.xValue != null && action.xValue < 0) {
            return "X can't be negative"
        }

        // Affordability is judged against X=0 when the player hasn't announced X yet — the
        // handler raises the choice, and X=0 is always a legal announcement (CR 107.3a).
        val effectiveCost = reduced(state, action, baseCost(state, action, cyclingAbility.cost, action.xValue))

        if (action.paymentStrategy is PaymentStrategy.Explicit) {
            for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                val sourceContainer = state.getEntity(sourceId)
                    ?: return "Mana source not found: $sourceId"
                if (sourceContainer.has<TappedComponent>()) {
                    return "Mana source is already tapped: $sourceId"
                }
            }
        } else if (!manaSolver.canPay(state, action.playerId, effectiveCost)) {
            return "Not enough mana to cycle this card"
        }

        return nonManaCost(state, action, cyclingAbility)
            ?.let { nonManaCosts.error(state, action.playerId, action.cardId, it, action.costPayment) }
    }

    override fun execute(state: GameState, action: CycleCard): ExecutionResult {
        val container = state.getEntity(action.cardId)
            ?: return ExecutionResult.error(state, "Card not found")

        val cardComponent = container.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Not a card")

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return ExecutionResult.error(state, "Card definition not found")

        val cyclingAbility = cyclingOption(state, action, cardDef)
            ?: return ExecutionResult.error(state, "This card doesn't have cycling")

        // ---------------------------------------------------------------------
        // {X} cycling cost — announce X (CR 107.3a).
        //
        // Cycling is an activated ability (CR 702.29a), so its `{X}` is chosen as the ability is
        // activated. The legal-actions submission path sends a bare CycleCard with no xValue; pause
        // for the choice and re-enter with it bound. The engine-direct path (xValue pre-filled,
        // as scenario tests and the AI use) skips this. Mirrors the mana-X pause in
        // ActivateAbilityHandler.
        // ---------------------------------------------------------------------
        if (cyclingAbility.cost.hasX && action.xValue == null) {
            val fixedMana = cyclingAbility.cost.withXAs(0).cmc
            val maxX = ((manaSolver.getAvailableManaCount(state, action.playerId) - fixedMana) /
                cyclingAbility.cost.xCount.coerceAtLeast(1)).coerceAtLeast(0)
            val continuation = com.wingedsheep.engine.core.CycleCardChooseXContinuation(
                action = action
            )
            return state.suspendForDecision(
                question = { decisionId ->
                    com.wingedsheep.engine.core.ChooseNumberDecision(
                        id = decisionId,
                        playerId = action.playerId,
                        prompt = if (!action.payPrintedCost && castPermissionUtils.hasFreeCycling(state, action.playerId) == true) {
                            "Choose X for cycling ${cardComponent.name} (0-$maxX; X = 0 cycles it for {0})"
                        } else {
                            "Choose X for cycling ${cardComponent.name} (0-$maxX)"
                        },
                        context = com.wingedsheep.engine.core.DecisionContext(
                            sourceId = action.cardId,
                            sourceName = cardComponent.name,
                            phase = com.wingedsheep.engine.core.DecisionPhase.CASTING
                        ),
                        minValue = 0,
                        maxValue = maxX
                    )
                },
                answer = continuation
            )
        }

        // A "Cycling—Sacrifice a land" cost (Edge of Autumn) submitted without naming the permanents.
        val nonManaCost = nonManaCost(state, action, cyclingAbility)
        nonManaCosts.askForSacrifice(state, action, action.cardId, cardComponent.name, nonManaCost, action.costPayment)
            ?.let { return it }

        // X is settled from here on. Substituting it into the cost leaves an ordinary X-free cost,
        // so every payment path below (pool, auto-tap, explicit taps) works unchanged.
        val announcedX = action.xValue?.takeIf { cyclingAbility.cost.hasX }
        val cyclingCost = reduced(state, action, baseCost(state, action, cyclingAbility.cost, announcedX))

        return activation.activate(
            state,
            CyclingActivation.Request(
                playerId = action.playerId,
                cardId = action.cardId,
                card = cardComponent,
                ability = cyclingAbility,
                effect = Effects.DrawCards(1),
                manaCost = cyclingCost,
                paymentStrategy = action.paymentStrategy,
                nonManaCost = nonManaCost,
                costPayment = action.costPayment,
                xValue = announcedX,
            )
        )
    }

    /** The printed or granted cycling ability [action] names (`CycleCard.grantedBy`). */
    private fun cyclingOption(
        state: GameState,
        action: CycleCard,
        cardDef: CardDefinition
    ): KeywordAbility.Cycling? = CyclingGrants.plainCyclingOptions(
        state, action.cardId, cardDef,
        CyclingGrants.handGrants(state, action.playerId, cardRegistry, predicateEvaluator),
        predicateEvaluator
    ).firstOrNull { it.grantedBy == action.grantedBy }?.ability

    /**
     * The printed cycling cost with X bound, or {0} under a free-cycling grant (New Perspectives) —
     * see [CastPermissionUtils.cyclingBaseCost].
     */
    private fun baseCost(state: GameState, action: CycleCard, printed: ManaCost, xValue: Int?): ManaCost =
        castPermissionUtils.cyclingBaseCost(printed, xValue, state, action.playerId, action.payPrintedCost)

    /**
     * [cost] after the board's activated-ability cost reductions — cycling is an activated ability
     * of the card in hand (CR 702.29a), so Zirda's "abilities you activate" reaches it. Applied to
     * the X-substituted cost: the total is locked in once X is announced (CR 601.2f via 602.2b).
     */
    private fun reduced(state: GameState, action: CycleCard, cost: ManaCost): ManaCost =
        castPermissionUtils.applyActivatedAbilityCostReduction(cost, state, action.cardId, action.playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING)

    /** The life or sacrifice this cycle owes besides mana; null when none, or under a free-cycling grant. */
    private fun nonManaCost(state: GameState, action: CycleCard, option: KeywordAbility.Cycling): CostAtom? =
        castPermissionUtils.cyclingNonManaCost(option.nonManaCost, state, action.playerId, option.cost, action.payPrintedCost)

    private fun isCyclingPrevented(state: GameState): Boolean {
        for (entityId in state.getBattlefield()) {
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            if (cardDef.script.staticAbilities.any { it is PreventCycling }) {
                return true
            }
        }
        return false
    }

    companion object {
        fun create(services: EngineServices): CycleCardHandler = CycleCardHandler(services)
    }
}
