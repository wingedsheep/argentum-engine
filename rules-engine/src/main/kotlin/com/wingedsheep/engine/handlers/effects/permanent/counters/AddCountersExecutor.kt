package com.wingedsheep.engine.handlers.effects.permanent.counters

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for AddCountersEffect.
 * "Put X +1/+1 counters on target creature"
 */
class AddCountersExecutor(
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<AddCountersEffect> {

    override val effectType: KClass<AddCountersEffect> = AddCountersEffect::class

    override fun execute(
        state: GameState,
        effect: AddCountersEffect,
        context: EffectContext
    ): EffectResult {
        // "Each opponent gets a poison counter" names several players: each gets their own.
        val players = (effect.target as? EffectTarget.PlayerRef)?.let { context.resolvePlayerTargets(it, state) }.orEmpty()
        if (players.size < 2 && context.resolvePlayerTarget(effect.target, state) != null || players.isEmpty()) {
            return place(state, effect, context)
        }
        return players.fold(EffectResult.success(state)) { done, player ->
            val placed = place(done.state, effect.copy(target = EffectTarget.SpecificEntity(player)), context)
            EffectResult.success(placed.state, done.events + placed.events)
        }
    }

    internal fun place(
        state: GameState,
        effect: AddCountersEffect,
        context: EffectContext,
        totalLimit: Int? = null
    ): EffectResult {
        // Counters usually go on a permanent, but "that player gets two poison counters"
        // (Virulent Silencer) puts them on a player — a PlayerRef target only resolves through
        // the player-resolution path, so try it when the target denotes a player.
        val targetId = if (effect.target is EffectTarget.PlayerRef) {
            context.resolvePlayerTarget(effect.target, state)
        } else {
            context.resolveTarget(effect.target, state)
        } ?: return EffectResult.error(state, "No valid target for counters")

        // "Put a counter on this creature" after it was sacrificed to pay for it, or after it traded with
        // the creature it damaged (Vampiric Embrace): its card in the graveyard isn't one.
        if ((effect.target == EffectTarget.Self || effect.target == EffectTarget.DamageSource) &&
            state.logicalZone(targetId)?.zoneType == Zone.GRAVEYARD
        ) {
            return EffectResult.success(state, emptyList())
        }

        // A permanent spell on the stack is given them as it enters, not now (CR 122.6).
        EntersWithReplacements.oweToSpell(state, targetId, effect.counterType, effect.count)
            ?.let { return EffectResult.success(it, emptyList()) }

        if (!state.projectedState.canReceiveCounters(targetId)) {
            return EffectResult.success(state, emptyList())
        }

        val counterType = effect.counterType

        val current = state.getEntity(targetId)?.get<CountersComponent>() ?: CountersComponent()

        // Apply counter placement replacement effects (e.g., Hardened Scales)
        val replacedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
            state, targetId, counterType, effect.count, placerId = context.controllerId,
            predicateEvaluator = predicateEvaluator, byEffect = !effect.asCost
        )

        val modifiedCount = if (totalLimit == null) replacedCount else
            minOf(replacedCount, (totalLimit.toLong() - current.getCount(counterType)).coerceIn(0, Int.MAX_VALUE.toLong()).toInt())

        // Every placement was replaced away (a capped player already locked out this turn, or a
        // negative modifier): nothing is placed, so nothing is recorded or announced.
        if (modifiedCount <= 0) return EffectResult.success(state, emptyList())

        val firstThisTurn = DamageUtils.isFirstCounterThisTurn(state, targetId)
        val firstOfTypeThisTurn = DamageUtils.isFirstCounterOfTypeThisTurn(state, targetId, counterType)

        val newState = state.updateEntity(targetId) { container ->
            container.with(current.withAdded(counterType, modifiedCount))
        }.let { DamageUtils.markCounterPlacedOnCreature(it, context.controllerId, targetId, counterType) }
            .let { ReplacementEffectUtils.recordCounterPlacementLock(it, targetId, counterType, modifiedCount, predicateEvaluator) }

        val entityName = state.getEntity(targetId)?.get<CardComponent>()?.name
            ?: state.getEntity(targetId)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name.orEmpty()

        return EffectResult.success(
            newState,
            listOf(CountersAddedEvent(targetId, effect.counterType, modifiedCount, entityName, firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = context.controllerId, totalCount = current.getCount(counterType) + modifiedCount))
        )
    }
}
