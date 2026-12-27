package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CardsCycledThisGameComponent
import com.wingedsheep.engine.state.components.player.CycledThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * Pays for a cycling or typecycling activation and puts the ability on the stack (CR 702.29a:
 * "Cycling [cost]" means "[Cost], Discard this card: Draw a card"). [CycleCardHandler] and
 * [TypecycleCardHandler] share it, since typecycling is cycling (CR 702.29f); they differ only in how
 * the cost is priced and in the [Request.effect].
 *
 * The draw or search happens when the ability resolves, so players can respond to it, and "when you
 * cycle this card" and "whenever a player activates an ability" both resolve before it.
 */
internal class CyclingActivation(
    private val zones: ZoneTransitionService,
    private val stackResolver: StackResolver,
    private val manaPayment: SpecialActionManaPayment,
    private val nonManaCosts: CyclingNonManaCost,
) {
    constructor(services: EngineServices) : this(
        services.zones,
        services.stackResolver,
        SpecialActionManaPayment(services.manaSolver, services.manaAbilitySideEffectExecutor),
        CyclingNonManaCost(services.costHandler),
    )

    /**
     * @property ability the printed or granted cycling ability being activated
     * @property manaCost the total mana cost, with X bound and every increase and reduction applied
     * @property nonManaCost the life or sacrifice owed besides mana
     */
    data class Request(
        val playerId: EntityId,
        val cardId: EntityId,
        val card: CardComponent,
        val ability: KeywordAbility.Cycling,
        val effect: Effect,
        val manaCost: ManaCost,
        val paymentStrategy: PaymentStrategy,
        val nonManaCost: CostAtom?,
        val costPayment: AdditionalCostPayment?,
        val xValue: Int? = null,
    )

    fun activate(state: GameState, request: Request): ExecutionResult = with(request) {
        val events = mutableListOf<GameEvent>()

        val mana = manaPayment.pay(state, playerId, manaCost, paymentStrategy, "${ability.displayPrefix} ${card.name}")
            ?: return ExecutionResult.error(state, "Not enough mana to cycle this card")
        var currentState = mana.state
        events.addAll(mana.events)

        // The non-mana half of the cost — life (Street Wraith) or a sacrifice (Edge of Autumn).
        val nonManaEvents = if (nonManaCost == null) emptyList() else {
            val paid = nonManaCosts.pay(currentState, playerId, cardId, nonManaCost, costPayment)
            if (!paid.success) return ExecutionResult.error(state, paid.error ?: "Cannot pay the cycling cost")
            currentState = paid.newState!!
            paid.events
        }
        events.addAll(nonManaEvents)

        // The discard goes through the shared path, so "whenever you discard" payoffs see it (Magmakin
        // Artillerist) and a card-intrinsic discard replacement applies: cycling a madness card exiles it
        // and offers the madness cast (CR 702.35a). It lands before CardCycledEvent, so a card that
        // triggers on both sees them in the order they happened.
        val discarded = zones.discardCards(currentState, playerId, listOf(cardId), asCyclingCost = true)
        currentState = discarded.state
        events.addAll(discarded.events)

        // "Cycled a card named X N times this game" (Yidaro, Wandering Monster) — counted before the
        // event, so a "when you cycle" trigger already sees this cycle. "For the first time each turn"
        // (Valiant Rescuer) is read before this cycle marks the player.
        val firstThisTurn = currentState.getEntity(playerId)?.has<CycledThisTurnComponent>() != true
        currentState = currentState.updateEntity(playerId) { player ->
            player.with((player.get<CardsCycledThisGameComponent>() ?: CardsCycledThisGameComponent()).record(card.name))
                .with(CycledThisTurnComponent((player.get<CycledThisTurnComponent>()?.count ?: 0) + 1))
        }
        events.add(CardCycledEvent(playerId, cardId, card.name, xValue, firstThisTurn = firstThisTurn))

        val source = state.objectRef(cardId)
        val stacked = stackResolver.putActivatedAbility(
            currentState,
            ActivatedAbilityOnStackComponent(
                sourceId = cardId,
                sourceName = card.name,
                controllerId = playerId,
                effect = effect,
                sacrificedPermanents = nonManaEvents.filterIsInstance<ZoneChangeEvent>()
                    .filter { it.isBattlefieldDeparture }.mapNotNull { it.lastKnown },
                xValue = xValue,
                manaSpent = mana.manaSpent,
                discardedAsCostCards = listOf(cardId),
                lifePaid = nonManaEvents.lifePaidBy(playerId),
                activatedFrom = Zone.HAND,
                activatedAbility = asActivatedAbility(ability, effect),
                objectReferences = ObjectReferenceEnvironment(captured = true, origin = source, source = source)
                    .authorize(events),
            ),
            sourceLastKnown = activationSourceLastKnown(state, currentState, cardId, Zone.HAND) { null },
            sourceZone = Zone.HAND,
        )
        // Activating an ability doesn't change who has priority.
        ExecutionResult.success(stacked.newState, events + stacked.events)
    }

    /** The activated ability a cycling keyword stands for (CR 702.29a, 702.29e). */
    private fun asActivatedAbility(cycling: KeywordAbility.Cycling, effect: Effect) = ActivatedAbility(
        id = AbilityId("cycling"),
        cost = AbilityCost.Composite(
            listOfNotNull(
                AbilityCost.Atom(CostAtom.Mana(cycling.cost)),
                cycling.nonManaCost?.let { AbilityCost.Atom(it) },
                AbilityCost.DiscardSelf,
            )
        ),
        effect = effect,
        activateFromZone = Zone.HAND,
        keyword = Keyword.CYCLING,
    )
}
