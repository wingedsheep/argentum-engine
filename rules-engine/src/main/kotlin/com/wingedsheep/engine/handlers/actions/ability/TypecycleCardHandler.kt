package com.wingedsheep.engine.handlers.actions.ability
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.sdk.dsl.Patterns

import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry
import com.wingedsheep.engine.mechanics.CyclingGrants
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CardsCycledThisGameComponent
import com.wingedsheep.engine.state.components.player.CycledThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.costs.CostAtom
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Handler for the TypecycleCard action.
 *
 * Typecycling (e.g., Swampcycling {2}) allows a player to pay a cost, discard the card,
 * and search their library for a card of the specified type, put it into their hand,
 * then shuffle. Typecycling triggers cycling abilities per MTG rules.
 */
class TypecycleCardHandler(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val manaSolver: ManaSolver,
    private val effectExecutorRegistry: EffectExecutorRegistry,
    private val manaAbilitySideEffectExecutor: com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor,
    costHandler: CostHandler,
    private val castPermissionUtils: com.wingedsheep.engine.legalactions.utils.CastPermissionUtils? = null
) : ActionHandler<TypecycleCard> {
    private val nonManaCosts = CyclingNonManaCost(costHandler)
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
        if (castPermissionUtils?.isActivationForbidden(state, action.cardId, action.playerId) == true) {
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

        val variant = findTypecyclingVariant(state, action, cardDef)
            ?: return "This card doesn't have that typecycling ability"

        if (action.paymentStrategy is PaymentStrategy.Explicit) {
            for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                val sourceContainer = state.getEntity(sourceId)
                    ?: return "Mana source not found: $sourceId"
                if (sourceContainer.has<TappedComponent>()) {
                    return "Mana source is already tapped: $sourceId"
                }
            }
        } else if (!manaSolver.canPay(state, action.playerId, reduced(state, action, variant.cost))) {
            return "Not enough mana to typecycle this card"
        }

        return nonManaCost(state, action, variant.cost)
            ?.let { nonManaCosts.error(state, action.playerId, action.cardId, it, action.costPayment) }
    }

    override fun execute(state: GameState, action: TypecycleCard): ExecutionResult {
        val container = state.getEntity(action.cardId)
            ?: return ExecutionResult.error(state, "Card not found")

        val cardComponent = container.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Not a card")

        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return ExecutionResult.error(state, "Card definition not found")

        val variant = findTypecyclingVariant(state, action, cardDef)
            ?: return ExecutionResult.error(state, "This card doesn't have that typecycling ability")

        val nonManaCost = nonManaCost(state, action, variant.cost)
        nonManaCosts.askForSacrifice(state, action, action.cardId, cardComponent.name, nonManaCost, action.costPayment)
            ?.let { return it }

        var currentState = state
        val events = mutableListOf<GameEvent>()
        val ownerId = cardComponent.ownerId ?: action.playerId

        // Pay the typecycling cost - use floating mana first, then tap lands
        val poolComponent = currentState.getEntity(action.playerId)?.get<ManaPoolComponent>()
            ?: ManaPoolComponent()
        val pool = ManaPool(
            white = poolComponent.white,
            blue = poolComponent.blue,
            black = poolComponent.black,
            red = poolComponent.red,
            green = poolComponent.green,
            colorless = poolComponent.colorless,
            restrictedMana = poolComponent.restrictedMana,
            snowMana = poolComponent.snowMana,
            manaUnits = poolComponent.manaUnits,
            snowColorless = poolComponent.snowColorless
        ).withSpendingColors(currentState, action.playerId)

        val partialResult = pool.payPartial(reduced(state, action, variant.cost))
        val poolAfterPayment = partialResult.newPool
        val remainingCost = partialResult.remainingCost
        val manaSpentFromPool = partialResult.manaSpent

        var whiteSpent = manaSpentFromPool.white
        var blueSpent = manaSpentFromPool.blue
        var blackSpent = manaSpentFromPool.black
        var redSpent = manaSpentFromPool.red
        var greenSpent = manaSpentFromPool.green
        var colorlessSpent = manaSpentFromPool.colorless

        currentState = currentState.updateEntity(action.playerId) { c ->
            c.with(
                ManaPoolComponent(
                    white = poolAfterPayment.white,
                    blue = poolAfterPayment.blue,
                    black = poolAfterPayment.black,
                    red = poolAfterPayment.red,
                    green = poolAfterPayment.green,
                    colorless = poolAfterPayment.colorless,
                    restrictedMana = poolAfterPayment.restrictedMana,
                    snowMana = poolAfterPayment.snowMana,
                    manaUnits = poolAfterPayment.manaUnits,
                    snowColorless = poolAfterPayment.snowColorless
                )
            )
        }

        // Tap lands for remaining cost
        if (!remainingCost.isEmpty()) {
            if (action.paymentStrategy is PaymentStrategy.Explicit) {
                val credited = manaSolver.creditExplicitSources(currentState, action.playerId, action.paymentStrategy.manaAbilitiesToActivate, remainingCost)
                for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                    val (tappedState, tapEvents) = manaAbilitySideEffectExecutor.tapForManaPayingLife(currentState, sourceId, action.playerId, credited[sourceId])
                    currentState = tappedState
                    events.addAll(tapEvents)
                }
            } else {
                val solution = manaSolver.solve(currentState, action.playerId, remainingCost, 0)
                    ?: return ExecutionResult.error(state, "Not enough mana to typecycle")

                val (stateAfterTaps, tapEvents) = manaAbilitySideEffectExecutor
                    .tapSourcesWithSideEffects(currentState, solution, action.playerId)
                currentState = stateAfterTaps
                events.addAll(tapEvents)

                for ((_, production) in solution.manaProduced) {
                    when (production.color) {
                        Color.WHITE -> whiteSpent++
                        Color.BLUE -> blueSpent++
                        Color.BLACK -> blackSpent++
                        Color.RED -> redSpent++
                        Color.GREEN -> greenSpent++
                        null -> colorlessSpent += production.colorless
                    }
                }
            }
        }

        events.add(
            ManaSpentEvent(
                playerId = action.playerId,
                reason = "${variant.description} ${cardComponent.name}",
                white = whiteSpent,
                blue = blueSpent,
                black = blackSpent,
                red = redSpent,
                green = greenSpent,
                colorless = colorlessSpent
            )
        )

        if (nonManaCost != null) {
            val paid = nonManaCosts.pay(currentState, action.playerId, action.cardId, nonManaCost, action.costPayment)
            if (!paid.success) return ExecutionResult.error(state, paid.error ?: "Cannot pay the typecycling cost")
            currentState = paid.newState!!
            events.addAll(paid.events)
        }

        // Discard the card to pay the typecycling cost (CR 702.29a), through the shared discard
        // path so "whenever you discard" payoffs see it (Magmakin Artillerist) *and* a
        // card-intrinsic discard replacement applies (madness, CR 702.35a). Both events land
        // before CardCycledEvent, so a card that triggers on both (CR 702.29d) sees them in the
        // order they happened.
        val discardResult = zones.discardCards(currentState, action.playerId, listOf(action.cardId), asCyclingCost = true)
        currentState = discardResult.state
        events.addAll(discardResult.events)

        // "Cycled a card named X N times this game" (Yidaro, Wandering Monster) — counted before
        // the event so a "when you cycle" trigger already sees this cycle. "For the first time each
        // turn" (Valiant Rescuer) is read before this cycle marks the player.
        val firstCycleThisTurn = currentState.getEntity(action.playerId)?.has<CycledThisTurnComponent>() != true
        currentState = currentState.updateEntity(action.playerId) { player ->
            player.with((player.get<CardsCycledThisGameComponent>() ?: CardsCycledThisGameComponent()).record(cardComponent.name))
                .with(CycledThisTurnComponent((player.get<CycledThisTurnComponent>()?.count ?: 0) + 1))
        }

        // Emit cycling event (typecycling triggers cycling abilities per MTG rules)
        events.add(CardCycledEvent(action.playerId, action.cardId, cardComponent.name, firstThisTurn = firstCycleThisTurn))

        currentState = currentState.tick()

        // Search library for a card matching the typecycling variant's filter
        val searchEffect = Patterns.Library.searchLibrary(
            filter = variant.searchFilter,
            count = 1,
            reveal = true
        )

        val effectContext = EffectContext(
            sourceId = action.cardId,
            controllerId = action.playerId,
            programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(TypecycleCardHandler::class),
        )

        val searchResult = effectExecutorRegistry.execute(currentState, searchEffect, effectContext)
        if (searchResult.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(
                searchResult.state,
                events + searchResult.events
            )
        }
        currentState = searchResult.newState
        events.addAll(searchResult.events)

        // Typecycling doesn't change priority
        return ExecutionResult.success(currentState, events)
    }

    /**
     * Unified view of the typecycling-family keywords, printed or granted in hand. Plain `Cycling`
     * (no search filter) is filtered out — that goes through `CycleCardHandler`. Typed cycling shares the
     * same cost-pay/discard/search pipeline; only the search filter and display prefix differ.
     */
    private data class TypecyclingVariant(
        val cost: com.wingedsheep.sdk.core.ManaCost,
        val searchFilter: GameObjectFilter,
        val description: String
    )

    /** The printed or granted typecycling ability [action] names. */
    private fun findTypecyclingVariant(
        state: GameState,
        action: TypecycleCard,
        cardDef: com.wingedsheep.sdk.model.CardDefinition
    ): TypecyclingVariant? {
        val cycling = CyclingGrants.typecyclingOptions(
            state, action.cardId, cardDef,
            CyclingGrants.handGrants(state, action.playerId, cardRegistry, zones.predicateEvaluator),
            zones.predicateEvaluator
        ).firstOrNull { it.grantedBy == action.grantedBy && it.variantIndex == action.variantIndex }?.ability
            ?: return null
        return TypecyclingVariant(
            cost = cycling.cost,
            searchFilter = cycling.searchFilter!!,
            description = cycling.displayPrefix
        )
    }

    private fun isCyclingPrevented(state: GameState): Boolean {
        for (entityId in state.getBattlefield()) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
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
        val utils = castPermissionUtils ?: return cost
        // Typecycling is cycling (CR 702.29e): a free-cycling grant (New Perspectives) swaps the
        // printed cost for {0} before the reductions apply.
        val base = utils.cyclingBaseCost(cost, null, state, action.playerId, action.payPrintedCost)
        return utils.applyActivatedAbilityCostReduction(base, state, action.cardId, action.playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING)
    }

    /** What the board adds to a typecycling cost besides mana (Drought's Swamps); null when nothing. */
    private fun nonManaCost(state: GameState, action: TypecycleCard, cost: ManaCost): CostAtom? =
        castPermissionUtils?.cyclingNonManaCost(null, state, action.playerId, cost)

    companion object {
        fun create(services: EngineServices): TypecycleCardHandler {
            return TypecycleCardHandler(
                services.zones,
                services.cardRegistry,
                services.manaSolver,
                services.effectExecutorRegistry,
                services.manaAbilitySideEffectExecutor,
                services.costHandler,
                services.castPermissionUtils
            )
        }
    }
}
