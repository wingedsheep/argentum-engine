package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.core.StaticEffectIgnoredEvent
import com.wingedsheep.engine.event.canTakePlayerActionAtPriority
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import kotlin.reflect.KClass

/**
 * Handler for the CR 116.2d special action: a player pays a static ability's opt-out cost to
 * ignore that permanent's effect until end of turn — "Any player may pay {2} for that player to
 * ignore this effect until end of turn" (Leonin Arbiter).
 *
 * - **Timing** (CR 116.2d): any time the player has priority.
 * - **No stack** (CR 116.1): it can't be responded to, and the player keeps priority, so they may
 *   cast their search spell next.
 * - **Only the payer**, only this object, only this turn (rulings): the payment is stamped on the
 *   payer as the source's [com.wingedsheep.engine.state.ObjectRef] in
 *   [IgnoresStaticEffectsComponent], which cleanup removes.
 */
class IgnoreStaticEffectHandler(
    manaSolver: ManaSolver,
    manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
) : ActionHandler<IgnoreStaticEffect> {
    override val actionType: KClass<IgnoreStaticEffect> = IgnoreStaticEffect::class

    private val payment = SpecialActionManaPayment(manaSolver, manaAbilitySideEffectExecutor)

    override fun validate(state: GameState, action: IgnoreStaticEffect): String? {
        if (state.pendingDecision != null) return "A decision must be completed first"
        if (!canTakePlayerActionAtPriority(state, action.playerId)) return "You don't have priority"
        val cost = LibrarySearchRestrictions.ignoreCost(state, action.playerId, action.sourceId)
            ?: return "There is no effect of that permanent you can pay to ignore"
        return payment.validate(state, action.playerId, cost, action.paymentStrategy)
    }

    override fun execute(state: GameState, action: IgnoreStaticEffect): ExecutionResult {
        val cost = LibrarySearchRestrictions.ignoreCost(state, action.playerId, action.sourceId)
            ?: return ExecutionResult.error(state, "There is no effect of that permanent you can pay to ignore")
        val sourceName = state.getEntity(action.sourceId)?.get<CardComponent>()?.name ?: "permanent"
        val ref = state.objectRef(action.sourceId)
            ?: return ExecutionResult.error(state, "Permanent not found")

        val (paidState, paymentEvents) = payment.pay(
            state, action.playerId, cost, action.paymentStrategy, "Ignore $sourceName"
        ) ?: return ExecutionResult.error(state, "Not enough mana to pay $cost")

        val stamped = paidState.updateEntity(action.playerId) { c ->
            val existing = c.get<IgnoresStaticEffectsComponent>()?.sources ?: emptySet()
            c.with(IgnoresStaticEffectsComponent(existing + ref))
        }
        val events = paymentEvents + StaticEffectIgnoredEvent(action.playerId, action.sourceId, sourceName, cost.toString())

        // A special action: no stack, and priority stays with the player (CR 116.1).
        return ExecutionResult.success(stamped.tick(), events)
    }

    companion object {
        fun create(services: EngineServices): IgnoreStaticEffectHandler =
            IgnoreStaticEffectHandler(services.manaSolver, services.manaAbilitySideEffectExecutor)
    }
}
