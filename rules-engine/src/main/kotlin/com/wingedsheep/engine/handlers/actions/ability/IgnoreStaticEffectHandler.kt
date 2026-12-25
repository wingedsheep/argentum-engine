package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.StaticEffectIgnoredEvent
import com.wingedsheep.engine.event.canTakePlayerActionAtPriority
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.sdk.core.Zone
import kotlin.reflect.KClass

/**
 * Handler for the CR 116.2d special action: a player pays a static ability's opt-out cost to
 * ignore that permanent's effect until end of turn — "Any player may pay {2} for that player to
 * ignore this effect until end of turn" (Leonin Arbiter).
 *
 * - **Timing** (CR 116.2d): any time the player has priority.
 * - **No stack** (CR 116.1): it can't be responded to, and the player keeps priority (CR 117.3c),
 *   so they may cast their search spell next.
 * - **Only the payer**, only this object, only this turn (rulings): the payment is stamped on the
 *   payer as the source's [com.wingedsheep.engine.state.ObjectRef] in
 *   [IgnoresStaticEffectsComponent], which cleanup removes.
 */
class IgnoreStaticEffectHandler(
    manaSolver: ManaSolver,
    manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
    private val cardRegistry: CardRegistry,
    private val zones: ZoneTransitionService,
    private val conditionEvaluator: ConditionEvaluator,
) : ActionHandler<IgnoreStaticEffect> {
    override val actionType: KClass<IgnoreStaticEffect> = IgnoreStaticEffect::class

    private val payment = SpecialActionManaPayment(manaSolver, manaAbilitySideEffectExecutor)

    override fun validate(state: GameState, action: IgnoreStaticEffect): String? {
        if (state.pendingDecision != null) return "A decision must be completed first"
        if (!canTakePlayerActionAtPriority(state, action.playerId)) return "You don't have priority"
        val cards = action.exiledCards
        if (action.sacrificeId != null || cards.isNotEmpty()) {
            val options = StaticEffectOptOuts.cardPayment(
                state, action.playerId, action.sourceId, cardRegistry, conditionEvaluator
            ) ?: return "You cannot pay cards to ignore this effect"
            if (action.sacrificeId != null) {
                return if (cards.isEmpty() && action.sacrificeId in options.validSacrificeTargets) null
                    else "Cannot sacrifice that permanent to ignore this effect"
            }
            if (cards.size != options.exileMinCount || cards.distinct().size != cards.size ||
                cards.any { it !in options.validExileTargets }
            ) return "Choose exactly ${options.exileMinCount} different cards from your graveyard"
            return null
        }
        val cost = StaticEffectOptOuts.ignoreCost(state, action.playerId, action.sourceId)
            ?: return "There is no effect of that permanent you can pay to ignore"
        return payment.validate(state, action.playerId, cost, action.paymentStrategy)
    }

    override fun execute(state: GameState, action: IgnoreStaticEffect): ExecutionResult {
        val sourceName = state.getEntity(action.sourceId)?.get<CardComponent>()?.name ?: "permanent"
        val ref = state.objectRef(action.sourceId)
            ?: return ExecutionResult.error(state, "Permanent not found")

        // A special action keeps priority. Only the payer ignores this instance until cleanup.
        fun ignore(paid: GameState, events: List<GameEvent>, cost: String): ExecutionResult {
            val stamped = paid.updateEntity(action.playerId) {
                val previous = it.get<IgnoresStaticEffectsComponent>()?.sources.orEmpty()
                it.with(IgnoresStaticEffectsComponent(previous + ref))
            }
            return ExecutionResult.success(stamped.tick(),
                events + StaticEffectIgnoredEvent(action.playerId, action.sourceId, sourceName, cost))
        }

        val sacrifice = action.sacrificeId
        if (sacrifice != null || action.exiledCards.isNotEmpty()) {
            validate(state, action)?.let { return ExecutionResult.error(state, it) }
            if (sacrifice == null) {
                val moved = zones.moveToZoneBatch(state, action.exiledCards, Zone.EXILE)
                val count = action.exiledCards.size
                return ignore(moved.state, moved.events, if (count == 1) "Exile a card" else "Exile $count cards")
            }
            val name = state.getEntity(sacrifice)?.get<CardComponent>()?.name ?: "permanent"
            val tracked = ZoneTransitionService.trackPermanentSacrifice(state, listOf(sacrifice), action.playerId)
            val moved = zones.moveToZone(tracked, sacrifice, Zone.GRAVEYARD)
            val event = PermanentsSacrificedEvent(action.playerId, listOf(sacrifice), listOf(name))
            return ignore(moved.state, listOf(event) + moved.events, "Sacrifice $name")
        }
        val cost = StaticEffectOptOuts.ignoreCost(state, action.playerId, action.sourceId)
            ?: return ExecutionResult.error(state, "There is no effect of that permanent you can pay to ignore")
        val (paidState, paymentEvents) = payment.pay(
            state, action.playerId, cost, action.paymentStrategy, "Ignore $sourceName"
        ) ?: return ExecutionResult.error(state, "Not enough mana to pay $cost")

        val aura = paidState.getEntity(action.sourceId)?.get<GainedEnchantRestrictionComponent>()
        if (aura?.endCost != null) {
            val (detached, events) = ZoneMovementUtils.unattachEmittingEvent(paidState, action.sourceId)
            val reverted = detached.copy(
                floatingEffects = detached.floatingEffects.filterNot { it.id in aura.retypeEffects }
            ).updateEntity(action.sourceId) { it.without<GainedEnchantRestrictionComponent>() }
            return ExecutionResult.success(reverted.tick(), paymentEvents + events)
        }

        return ignore(paidState, paymentEvents, cost.toString())
    }

    companion object {
        fun create(services: EngineServices): IgnoreStaticEffectHandler =
            IgnoreStaticEffectHandler(services.manaSolver, services.manaAbilitySideEffectExecutor, services.cardRegistry, services.zones, services.conditionEvaluator)
    }
}
