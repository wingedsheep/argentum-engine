package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaProduction
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.SpentMana
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId

/**
 * Pays the fixed mana cost of a **special action** (CR 116.2) — foretell's {2}, the companion's
 * {3} — and of cycling, whose total is locked in before it gets here: floating mana first, then the player's chosen sources ([PaymentStrategy.Explicit]) or the
 * auto-tapper for the remainder, ending in one [ManaSpentEvent] labelled [reason].
 *
 * A special action has no spell context, so there is nothing for a cost reducer to read; that is
 * what keeps this smaller than the cast and activation payers. [spendContext] names the action for
 * spending restrictions that whitelist it ("spend this mana only to foretell a card", CR 702.143a);
 * null leaves restricted mana unspendable, as for the companion's {3}.
 */
internal class SpecialActionManaPayment(
    private val manaSolver: ManaSolver,
    private val manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
    private val spendContext: SpellPaymentContext? = null,
) {
    /** The validation half: an error message, or null when [cost] can be paid as [strategy] says. */
    fun validate(state: GameState, playerId: EntityId, cost: ManaCost, strategy: PaymentStrategy): String? {
        if (strategy is PaymentStrategy.Explicit) {
            for (sourceId in strategy.manaAbilitiesToActivate) {
                val sourceContainer = state.getEntity(sourceId) ?: return "Mana source not found: $sourceId"
                if (sourceContainer.has<TappedComponent>()) return "Mana source is already tapped: $sourceId"
            }
            return null
        }
        return if (manaSolver.canPay(state, playerId, cost, spellContext = spendContext)) null else "Not enough mana to pay $cost"
    }

    /** The outcome of [pay]: the state and events, and which mana was spent. */
    data class Paid(val state: GameState, val events: List<GameEvent>, val manaSpent: SpentMana)

    /** Pays [cost]; null when the auto-tapper can't find the mana after all. */
    fun pay(
        state: GameState,
        playerId: EntityId,
        cost: ManaCost,
        strategy: PaymentStrategy,
        reason: String,
    ): Paid? {
        var currentState = state
        val events = mutableListOf<GameEvent>()

        val poolComponent = currentState.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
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
        ).withSpendingColors(currentState, playerId)
        val partial = pool.payPartial(cost, spendContext)
        val poolAfter = partial.newPool
        val spentFromPool = partial.manaSpent

        var spent = SpentMana(
            white = spentFromPool.white,
            blue = spentFromPool.blue,
            black = spentFromPool.black,
            red = spentFromPool.red,
            green = spentFromPool.green,
            colorless = spentFromPool.colorless,
            provenance = SpentMana.between(pool, poolAfter).provenance,
        )

        currentState = currentState.updateEntity(playerId) { c ->
            c.with(
                ManaPoolComponent(
                    white = poolAfter.white,
                    blue = poolAfter.blue,
                    black = poolAfter.black,
                    red = poolAfter.red,
                    green = poolAfter.green,
                    colorless = poolAfter.colorless,
                    restrictedMana = poolAfter.restrictedMana,
                    snowMana = poolAfter.snowMana,
                    manaUnits = poolAfter.manaUnits,
                    snowColorless = poolAfter.snowColorless
                )
            )
        }

        if (!partial.remainingCost.isEmpty()) {
            if (strategy is PaymentStrategy.Explicit) {
                val credited = manaSolver.creditExplicitSources(currentState, playerId, strategy.manaAbilitiesToActivate, partial.remainingCost, spellContext = spendContext)
                for (sourceId in strategy.manaAbilitiesToActivate) {
                    val (tapped, tapEvents) = manaAbilitySideEffectExecutor
                        .tapForManaPayingLife(currentState, sourceId, playerId, credited[sourceId])
                    currentState = tapped
                    events.addAll(tapEvents)
                }
                credited.values.forEach { spent = spent.plus(it) }
            } else {
                val solution = manaSolver.solve(currentState, playerId, partial.remainingCost, 0, spellContext = spendContext) ?: return null
                val (tapped, tapEvents) = manaAbilitySideEffectExecutor
                    .tapSourcesWithSideEffects(currentState, solution, playerId)
                currentState = tapped
                events.addAll(tapEvents)
                solution.manaProduced.values.forEach { spent = spent.plus(it) }
            }
        }

        events.add(
            ManaSpentEvent(
                playerId = playerId,
                reason = reason,
                white = spent.white,
                blue = spent.blue,
                black = spent.black,
                red = spent.red,
                green = spent.green,
                colorless = spent.colorless
            )
        )
        return Paid(currentState, events, spent)
    }

    /** One mana for a source tapped for a color, as [ManaProduction] doesn't say how much of it was needed. */
    private fun SpentMana.plus(production: ManaProduction): SpentMana =
        plus(production.color, if (production.color != null) 1 else production.colorless)
}
