package com.wingedsheep.engine.handlers.effects.permanent.counters

import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DistributeCountersContinuation
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongTargetsEffect
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for DistributeCountersAmongTargetsEffect.
 * "Distribute N counters among one or more target creatures."
 *
 * The division is the controller's choice, announced as the spell or ability is put on the stack
 * (CR 601.2d; CR 603.3d for triggered abilities), with each target getting at least one. A
 * triggered ability announces it before it reaches the stack (see
 * `EffectAndTriggerContinuationResumer`), and it arrives here as `context.damageDistribution` — the
 * stack object's announced division, shared with divided damage. It is honored verbatim: a target
 * that became illegal loses its share (CR 608.2b) and the survivors keep exactly what they were
 * assigned.
 *
 * With no announced division, a single target takes the whole pool (any number of it, for an
 * "up to" pool) and two or more targets are asked for the division now, through the same [DistributeCountersContinuation] the resolution-time
 * distribute effects use.
 */
class DistributeCountersAmongTargetsExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<DistributeCountersAmongTargetsEffect> {

    override val effectType: KClass<DistributeCountersAmongTargetsEffect> = DistributeCountersAmongTargetsEffect::class

    override fun execute(
        state: GameState,
        effect: DistributeCountersAmongTargetsEffect,
        context: EffectContext
    ): EffectResult {
        val recipients = effect.among?.let { id ->
            context.pipeline.namedTargets.filterKeys { it == id || it.startsWith("$id[") }.values
        } ?: context.targets
        val targetIds = recipients
            .map { it.toEntityId() }
            .filter { state.getEntity(it) != null }

        if (targetIds.isEmpty()) {
            return EffectResult.success(state)
        }

        val announced = context.damageDistribution
        if (announced != null) {
            val stillLegal = targetIds.toSet()
            return placeCounters(state, effect, context, announced.filterKeys { it in stillLegal })
        }

        // The pool is evaluated once, at resolution — an X-scaled pool (Grove's Bounty) reads the
        // X that was paid when the spell went on the stack.
        val totalCounters = amountEvaluator.evaluate(state, effect.totalCounters, context)
        if (totalCounters <= 0) {
            return EffectResult.success(state)
        }

        // An "up to" pool leaves even a lone target's share to the controller.
        if (targetIds.size == 1 && !effect.upTo) {
            return placeCounters(state, effect, context, mapOf(targetIds.single() to totalCounters))
        }

        val sourceId = context.sourceId ?: context.controllerId
        val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Effect"
        val decision = { decisionId: String -> DistributeDecision(
            id = decisionId,
            playerId = context.controllerId,
            prompt = "Distribute ${if (effect.upTo) "up to " else ""}$totalCounters ${effect.counterType.printed} " +
                "counter${if (totalCounters != 1) "s" else ""} among " +
                if (targetIds.size == 1) "1 target" else "${targetIds.size} targets",
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            totalAmount = totalCounters,
            targets = targetIds,
            minPerTarget = effect.minPerTarget,
            allowPartial = effect.upTo
        ) }
        val continuation = DistributeCountersContinuation(
            sourceId = sourceId,
            controllerId = context.controllerId,
            counterType = effect.counterType,
            removeFromSource = false,
            removeAtStep = effect.removeAtStep,
            objectReferences = context.objectReferences
        )
        return EffectResult.from(state.suspendForDecision(decision, continuation, eventType = "DISTRIBUTE"))
    }

    private fun placeCounters(
        state: GameState,
        effect: DistributeCountersAmongTargetsEffect,
        context: EffectContext,
        distribution: Map<EntityId, Int>
    ): EffectResult {
        val counterType = effect.counterType
        var currentState = state
        val events = mutableListOf<GameEvent>()

        for ((targetId, countersForTarget) in distribution) {
            if (countersForTarget <= 0) continue

            val modifiedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
                currentState, targetId, counterType, countersForTarget, placerId = context.controllerId,
                predicateEvaluator = amountEvaluator.predicates, byEffect = true
            )
            // Replaced away, or a kind this recipient can't have: nothing is placed or announced.
            if (modifiedCount <= 0) continue

            val current = currentState.getEntity(targetId)?.get<CountersComponent>() ?: CountersComponent()
            val firstThisTurn = DamageUtils.isFirstCounterThisTurn(currentState, targetId)
            val firstOfTypeThisTurn = DamageUtils.isFirstCounterOfTypeThisTurn(currentState, targetId, counterType)
            currentState = currentState.updateEntity(targetId) { container ->
                container.with(current.withAdded(counterType, modifiedCount))
            }
            currentState = DamageUtils.markCounterPlacedOnCreature(currentState, context.controllerId, targetId, counterType)

            val entityName = state.getEntity(targetId)?.get<CardComponent>()?.name ?: ""
            events.add(CountersAddedEvent(targetId, counterType, modifiedCount, entityName, firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = context.controllerId))
        }

        val scheduled = scheduleCounterRemoval(
            currentState, effect.removeAtStep, context.sourceId ?: context.controllerId, context.controllerId, events
        )
        return EffectResult.success(scheduled, events)
    }
}

/**
 * One trigger for the whole distribution. Use the accepted placements, after prevention or
 * doubling, and bind each battlefield object so a creature that left and returned is untouched.
 * Shared by announced divisions and the decision path for controllers that submit no split.
 */
internal fun scheduleCounterRemoval(
    state: GameState,
    step: Step?,
    source: EntityId,
    controller: EntityId,
    events: List<GameEvent>
): GameState {
    if (step == null) return state
    val placements = events.filterIsInstance<CountersAddedEvent>().filter { it.amount > 0 }
    if (placements.isEmpty()) return state
    val (id, next) = state.newRoutingId()
    val removal = placements.map {
        Effects.RemoveCounters(it.counterType, it.amount, EffectTarget.SpecificEntity(it.entityId))
    }
    return next.addDelayedTrigger(DelayedTriggeredAbility(
        id = id,
        effect = Effects.Composite(removal),
        fireAtStep = step,
        sourceId = source,
        sourceName = state.getEntity(source)?.get<CardComponent>()?.name ?: "Effect",
        controllerId = controller,
        objectReferences = ObjectReferenceEnvironment(
            bound = placements.map { CapturedObjectBinding(it.entityId, state.objectRef(it.entityId)) }
        )
    ))
}
