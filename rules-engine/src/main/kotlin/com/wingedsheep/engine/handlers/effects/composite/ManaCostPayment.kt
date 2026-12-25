package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.mechanics.mana.ManaAbilityLifeCost
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.mana.withUnspentMana
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.tapForMana
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.TapForManaRiders
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.SpentMana
import com.wingedsheep.engine.mechanics.mana.payPartialRewarding
import com.wingedsheep.engine.mechanics.mana.solveRewarding
import com.wingedsheep.engine.mechanics.mana.spentMana
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ManaSource
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId

/**
 * Non-optional payment of an arbitrary [ManaCost] (colored pips included) shared by
 * [PayManaCostExecutor] (fixed cost) and [PayDynamicManaCostExecutor] (resolution-computed
 * generic amount + cross-player payer): spend whatever [player] already has floating, auto-tap
 * their mana sources for the remainder, and deduct [cost] from their pool. Auto-tapped sources
 * emit [TappedEvent]s, and what they make beyond the cost floats. Insufficient mana is a recoverable [EffectResult.error] — callers that
 * pre-gate affordability (e.g. `Gate.MayPay`) only hit it on genuinely degenerate input.
 *
 * The payment is judged against [paymentContext]: restricted mana pays it only when its restriction
 * admits a cost of these symbols ("costs that contain {C}"). A caller whose printed cost says more than
 * [cost] does — it is a cumulative upkeep, or [cost] is a chosen {X} — passes its own.
 *
 * [rewardedColors] pay the generic part first ([rewardingVariants]). The mana spent is published as
 * [EffectResult.updatedManaPaid].
 */
fun payManaCostFromPool(
    state: GameState,
    player: EntityId,
    cost: ManaCost,
    cardRegistry: CardRegistry,
    predicateEvaluator: PredicateEvaluator,
    effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    paymentContext: SpellPaymentContext = SpellPaymentContext.forResolutionCost(cost),
    rewardedColors: Set<Color> = emptySet(),
): EffectResult {
    val playerEntity = state.getEntity(player)
        ?: return EffectResult.error(state, "Paying player not found")

    val manaPoolComponent = playerEntity.get<ManaPoolComponent>()
        ?: return EffectResult.error(state, "Player has no mana pool")

    val manaPool = ManaPool(
        manaPoolComponent.white,
        manaPoolComponent.blue,
        manaPoolComponent.black,
        manaPoolComponent.red,
        manaPoolComponent.green,
        manaPoolComponent.colorless,
        restrictedMana = manaPoolComponent.restrictedMana,
        snowMana = manaPoolComponent.snowMana,
        manaUnits = manaPoolComponent.manaUnits,
        snowColorless = manaPoolComponent.snowColorless
    ).withSpendingColors(state, player)

    val partialResult = manaPool.payPartialRewarding(cost, paymentContext, rewardedColors)
    val remainingCost = partialResult.remainingCost
    var currentState = state
    val events = mutableListOf<GameEvent>()

    val solution = if (remainingCost.isEmpty()) null else
        ManaSolver(cardRegistry, predicateEvaluator = predicateEvaluator)
            .solveRewarding(currentState, player, remainingCost, paymentContext, rewardedColors)
            ?: return EffectResult.error(state, "Cannot pay mana cost")
    if (solution != null) {
        for (source in solution.sources) {
            val production = solution.manaProduced[source.entityId]
            val (tappedState, tapEvents) = tapForMana(
                currentState, source.entityId, player,
                production?.producedColors.orEmpty(),
                producedAmount = production?.total ?: 1,
            )
                .let { (tapped, tapEvents) ->
                    // The mana ability's life cost (Mana Confluence's printed "Pay 1 life", Thran
                    // Portal's tax). Only a life-costing source needs the zone service (for a
                    // life-payment replacement), so it is built only then.
                    val ability = ManaAbilityLifeCost.activatedManaAbility(
                        cardRegistry, tapped, source.entityId, solution.manaProduced[source.entityId], player, predicateEvaluator
                    )
                    if (tapEvents.isEmpty() || ManaAbilityLifeCost.total(tapped, source.entityId, ability, player, predicateEvaluator) <= 0) tapped to tapEvents
                    else ManaAbilityLifeCost.pay(ZoneTransitionService(cardRegistry, predicateEvaluator), tapped, source.entityId, player, ability)
                        .let { (paid, lifeEvents) -> paid to (tapEvents + lifeEvents) }
                }
            currentState = tappedState
            events.addAll(tapEvents)
            if (tapEvents.isNotEmpty()) {
                val (ridden, riderEvents) = TapForManaRiders.run(
                    currentState, source.entityId, player, production, cardRegistry, predicateEvaluator, effectExecutor
                )
                currentState = ridden
                events.addAll(riderEvents)
            }
        }
    }

    // The solver paid what the floating mana didn't, counting everything its sources make (a land's
    // second mana, an Aura's bonus). Only what it left over still has to reach the pool.
    val newPool = if (solution != null || rewardedColors.isNotEmpty()) partialResult.newPool
        else manaPool.pay(cost, paymentContext) ?: return EffectResult.error(state, "Cannot pay mana cost")
    val spent = SpentMana.between(manaPool, newPool) + (solution?.spentMana(state) ?: SpentMana())

    currentState = currentState.updateEntity(player) { container ->
        container.with(
            ManaPoolComponent(
                white = newPool.white,
                blue = newPool.blue,
                black = newPool.black,
                red = newPool.red,
                green = newPool.green,
                colorless = newPool.colorless,
                restrictedMana = newPool.restrictedMana,
                snowMana = newPool.snowMana,
                manaUnits = newPool.manaUnits,
                snowColorless = newPool.snowColorless
            ).let { if (solution != null) it.withUnspentMana(solution, state) else it }
        )
    }

    return EffectResult.success(currentState, events).copy(updatedManaPaid = spent)
}

/**
 * Whether [player] can pay [cost] *through the path [payManaCostFromPool] actually takes*: floating
 * mana first, then auto-tap for the remainder.
 *
 * Deliberately **not** [ManaSolver.canPay]. `canPay` answers the broader question "is this cost
 * payable at all", counting mana the auto-tap solver refuses to spend on the player's behalf —
 * sacrificing a Treasure, Springleaf Drum's tap-a-creature sub-cost, an explicitly-activated
 * ability (see the extras fallback in `ManaSolver.canPay`, and the matching `requiresSacrifice` /
 * `tapPermanentsSubCost` filters in `ManaSolver.solve`). A caller that *gates* on `canPay` and then
 * *pays* with [payManaCostFromPool] can therefore offer a payment that errors mid-resolution. Gate
 * on this instead whenever the payment is the auto-tapped one.
 *
 * [precomputedSources] is threaded straight to [ManaSolver.solve]; hoist it once with
 * [ManaSolver.findAvailableManaSources] when probing the same state repeatedly.
 */
fun canAutoPayManaCost(
    state: GameState,
    player: EntityId,
    cost: ManaCost,
    cardRegistry: CardRegistry,
    precomputedSources: List<ManaSource>? = null,
    predicateEvaluator: PredicateEvaluator
): Boolean {
    val manaPoolComponent = state.getEntity(player)?.get<ManaPoolComponent>() ?: return false

    val manaPool = ManaPool(
        manaPoolComponent.white,
        manaPoolComponent.blue,
        manaPoolComponent.black,
        manaPoolComponent.red,
        manaPoolComponent.green,
        manaPoolComponent.colorless,
        restrictedMana = manaPoolComponent.restrictedMana,
        snowMana = manaPoolComponent.snowMana,
        manaUnits = manaPoolComponent.manaUnits,
        snowColorless = manaPoolComponent.snowColorless
    ).withSpendingColors(state, player)

    val paymentContext = SpellPaymentContext.forResolutionCost(cost)
    val remainingCost = manaPool.payPartial(cost, paymentContext).remainingCost
    if (remainingCost.isEmpty()) return true

    return ManaSolver(cardRegistry, predicateEvaluator = predicateEvaluator)
        .solve(state, player, remainingCost, precomputedSources = precomputedSources, spellContext = paymentContext) != null
}
