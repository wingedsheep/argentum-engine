package com.wingedsheep.engine.handlers.actions.ability
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.sdk.dsl.Patterns

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.mechanics.CyclingGrants
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.costs.CostAtom
import kotlin.reflect.KClass

/**
 * Handler for the TypecycleCard action.
 *
 * Typecycling (e.g., Swampcycling {2}) allows a player to pay a cost, discard the card,
 * and search their library for a card of the specified type, put it into their hand,
 * then shuffle. It is a cycling ability (CR 702.29f), so the search waits on the stack
 * ([CyclingActivation]) and it sets off "when you cycle" triggers.
 */
class TypecycleCardHandler(
    services: EngineServices
) : ActionHandler<TypecycleCard> {
    private val predicateEvaluator = services.predicateEvaluator
    private val cardRegistry = services.cardRegistry
    private val manaSolver = services.manaSolver
    private val castPermissionUtils = services.castPermissionUtils
    private val nonManaCosts = CyclingNonManaCost(services.costHandler)
    private val activation = CyclingActivation(services)
    override val actionType: KClass<TypecycleCard> = TypecycleCard::class

    override fun validate(state: GameState, action: TypecycleCard): String? {
        if (!state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }

        // Check if cycling is prevented by any permanent on the battlefield (e.g., Stabilizer)
        if (isCyclingPrevented(state)) {
            return "Cycling is prevented"
        }

        // Typecycling is an activated ability of the card in hand (CR 702.29e): an any-zone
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

        val ability = typecyclingOption(state, action, cardDef)
            ?: return "This card doesn't have that typecycling ability"

        if (action.paymentStrategy is PaymentStrategy.Explicit) {
            for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                val sourceContainer = state.getEntity(sourceId)
                    ?: return "Mana source not found: $sourceId"
                if (sourceContainer.has<TappedComponent>()) {
                    return "Mana source is already tapped: $sourceId"
                }
            }
        } else if (!manaSolver.canPay(state, action.playerId, reduced(state, action, ability.cost))) {
            return "Not enough mana to typecycle this card"
        }

        return nonManaCost(state, action, ability.cost)
            ?.let { nonManaCosts.error(state, action.playerId, action.cardId, it, action.costPayment) }
    }

    override fun execute(state: GameState, action: TypecycleCard): ExecutionResult {
        val container = state.getEntity(action.cardId)
            ?: return ExecutionResult.error(state, "Card not found")

        val cardComponent = container.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Not a card")

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return ExecutionResult.error(state, "Card definition not found")

        val ability = typecyclingOption(state, action, cardDef)
            ?: return ExecutionResult.error(state, "This card doesn't have that typecycling ability")

        val nonManaCost = nonManaCost(state, action, ability.cost)
        nonManaCosts.askForSacrifice(state, action, action.cardId, cardComponent.name, nonManaCost, action.costPayment)
            ?.let { return it }

        return activation.activate(
            state,
            CyclingActivation.Request(
                playerId = action.playerId,
                cardId = action.cardId,
                card = cardComponent,
                ability = ability,
                effect = Patterns.Library.searchLibrary(filter = ability.searchFilter!!, count = 1, reveal = true),
                manaCost = reduced(state, action, ability.cost),
                paymentStrategy = action.paymentStrategy,
                nonManaCost = nonManaCost,
                costPayment = action.costPayment,
            )
        )
    }

    /** The printed or granted typecycling ability [action] names. */
    private fun typecyclingOption(
        state: GameState,
        action: TypecycleCard,
        cardDef: com.wingedsheep.sdk.model.CardDefinition
    ): KeywordAbility.Cycling? = CyclingGrants.typecyclingOptions(
        state, action.cardId, cardDef,
        CyclingGrants.handGrants(state, action.playerId, cardRegistry, predicateEvaluator),
        predicateEvaluator
    ).firstOrNull { it.grantedBy == action.grantedBy && it.variantIndex == action.variantIndex }?.ability

    private fun isCyclingPrevented(state: GameState): Boolean {
        for (entityId in state.getBattlefield()) {
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            if (cardDef.script.staticAbilities.any { it is PreventCycling }) {
                return true
            }
        }
        return false
    }

    /**
     * [cost] after the board's activated-ability cost reductions — typecycling is an activated
     * ability of the card in hand (CR 702.29a), so Zirda's "abilities you activate" reaches it.
     */
    private fun reduced(state: GameState, action: TypecycleCard, cost: ManaCost): ManaCost {
        // Typecycling is cycling (CR 702.29e): a free-cycling grant (New Perspectives) swaps the
        // printed cost for {0} before the reductions apply.
        val base = castPermissionUtils.cyclingBaseCost(cost, null, state, action.playerId, action.payPrintedCost)
        return castPermissionUtils.applyActivatedAbilityCostReduction(base, state, action.cardId, action.playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING)
    }

    /** What the board adds to a typecycling cost besides mana (Drought's Swamps); null when nothing. */
    private fun nonManaCost(state: GameState, action: TypecycleCard, cost: ManaCost): CostAtom? =
        castPermissionUtils.cyclingNonManaCost(null, state, action.playerId, cost)

    companion object {
        fun create(services: EngineServices): TypecycleCardHandler = TypecycleCardHandler(services)
    }
}
