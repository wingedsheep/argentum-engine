package com.wingedsheep.engine.handlers.effects.permanent.counters

import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for AddDynamicCountersEffect.
 * "Put N counters on target, where N is a dynamic amount"
 */
class AddDynamicCountersExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<AddDynamicCountersEffect> {

    override val effectType: KClass<AddDynamicCountersEffect> = AddDynamicCountersEffect::class

    override fun execute(
        state: GameState,
        effect: AddDynamicCountersEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for counters")

        // As in [AddCountersExecutor]: a source that was sacrificed to pay for this is a card in the
        // graveyard, not the creature the counters go on (Krav, the Unredeemed).
        if ((effect.target == EffectTarget.Self || effect.target == EffectTarget.DamageSource) &&
            state.logicalZone(targetId)?.zoneType == Zone.GRAVEYARD
        ) {
            return EffectResult.success(state, emptyList())
        }

        val evaluator = amountEvaluator
        val count = evaluator.evaluate(state, effect.amount, context)

        if (count <= 0) {
            return EffectResult.success(state, emptyList())
        }

        val counterType = effect.counterType

        // A permanent spell on the stack is given them as it enters, not now (CR 122.6).
        EntersWithReplacements.oweToSpell(state, targetId, counterType, count)
            ?.let { return EffectResult.success(it, emptyList()) }

        val current = state.getEntity(targetId)?.get<CountersComponent>() ?: CountersComponent()

        val modifiedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
            state, targetId, counterType, count, placerId = context.controllerId,
            predicateEvaluator = amountEvaluator.predicates, byEffect = !effect.asCost,
            fromKeyword = effect.fromKeyword
        )

        // Every placement was replaced away (a capped player already locked out this turn, or a
        // negative modifier): nothing is placed, so nothing is recorded or announced.
        if (modifiedCount <= 0) return EffectResult.success(state, emptyList())

        val firstThisTurn = DamageUtils.isFirstCounterThisTurn(state, targetId)
        val firstOfTypeThisTurn = DamageUtils.isFirstCounterOfTypeThisTurn(state, targetId, counterType)

        val newState = state.updateEntity(targetId) { container ->
            container.with(current.withAdded(counterType, modifiedCount))
        }.let { DamageUtils.markCounterPlacedOnCreature(it, context.controllerId, targetId, counterType) }
            .let { ReplacementEffectUtils.recordCounterPlacementLock(it, targetId, counterType, modifiedCount, amountEvaluator.predicates) }

        val entityName = state.getEntity(targetId)?.get<CardComponent>()?.name
            ?: state.getEntity(targetId)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name.orEmpty()

        return EffectResult.success(
            newState,
            listOf(CountersAddedEvent(targetId, effect.counterType, modifiedCount, entityName, firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = context.controllerId, totalCount = current.getCount(counterType) + modifiedCount))
        )
    }
}
