package com.wingedsheep.engine.handlers.effects.damage

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributeDamageContinuation
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.DamageUtils.dealDamageToTarget
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome

/**
 * Executor for DividedDamageEffect.
 *
 * "Deal X damage divided as you choose among N targets"
 *
 * Per MTG rules the division is chosen as the spell is cast / the ability is activated (CR 601.2d),
 * not when it resolves, so this executor prefers the pre-supplied `context.damageDistribution` —
 * dealing each surviving target exactly its announced share and dropping the share of any target
 * that became illegal in the meantime. Only when no division was announced (a single target, or a
 * non-interactive controller) does it deal the whole total or ask for the division at resolution.
 */
class DividedDamageExecutor(
    private val zones: ZoneTransitionService,
    private val decisionHandler: DecisionHandler,
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<DividedDamageEffect> {

    override val effectType: KClass<DividedDamageEffect> = DividedDamageEffect::class

    override fun execute(
        state: GameState,
        effect: DividedDamageEffect,
        context: EffectContext
    ): EffectResult {
        // The targets the damage is divided among: one requirement's when the effect is scoped to
        // it (Magma Opus — never the permanents it taps), else every target of the effect. Named
        // targets are bound from the 608.2b-aligned list, so a dropped target is simply absent.
        val targets = effect.among?.let { id ->
            context.pipeline.namedTargets
                .filterKeys { it == id || it.startsWith("$id[") }
                .values.map { it.toEntityId() }.distinct()
        } ?: context.targets.map { it.toEntityId() }

        // The total is fixed unless a dynamicTotal is supplied, which is evaluated at resolution
        // (e.g. Ureni — "X is the number of lands you control").
        val total = effect.dynamicTotal?.let { amountEvaluator.evaluate(state, it, context) }
            ?: effect.totalDamage

        // "Any number of targets" forms can resolve with zero targets — nothing happens. (A spell
        // whose every required target became illegal never gets here; it doesn't resolve.)
        if (targets.isEmpty()) return storeDamaged(effect, context, EffectResult.success(state))

        val distribution = context.damageDistribution
        if (distribution != null) {
            // The division was locked in when the spell/ability was announced (CR 601.2d), so it is
            // honored verbatim — never re-divided at resolution. `context.targets` has already had
            // targets that became illegal dropped (CR 608.2b); their share is simply not dealt, and
            // the survivors keep exactly what they were assigned. This is why the assigned shares
            // can sum to less than [total] and must not be recomputed from the surviving count.
            val stillLegal = targets.toSet()
            return storeDamaged(effect, context, DamageReplacementChain.deal(zones, state, distribution
                .filter { (targetId, amount) -> amount > 0 && targetId in stillLegal }
                .map { (targetId, amount) -> DamageReplacementChain.Instance(context.sourceId, targetId, amount,
                    sourceRef = context.objectReferences.origin ?: context.sourceId?.let(state::objectRef)) }, effect, context))
        }

        // No division was announced. A single target takes the whole total with nothing to divide;
        // otherwise fall back to asking for the division now (the path non-interactive controllers
        // and engine-direct actions take).
        if (targets.size == 1) {
            return storeDamaged(effect, context, DamageReplacementChain.deal(zones, state,
                listOf(DamageReplacementChain.Instance(context.sourceId, targets.first(), total,
                    sourceRef = context.objectReferences.origin ?: context.sourceId?.let(state::objectRef))), effect, context))
        }

        return createDistributionDecision(state, effect, context, targets, total)
    }

    /**
     * Store what this effect actually dealt damage to under [DividedDamageEffect.storeDamagedAs] —
     * "creatures dealt damage this way": every recipient of a damage event from this source with
     * an amount of at least 1, so a share wholly prevented leaves its target out. A paused result
     * (a replacement choice) is returned as is: the replay runs this executor again.
     */
    private fun storeDamaged(effect: DividedDamageEffect, context: EffectContext, result: EffectResult): EffectResult {
        val key = effect.storeDamagedAs ?: return result
        if (result.outcome is Outcome.Paused) return result
        val damaged = result.events.filterIsInstance<DamageDealtEvent>()
            .filter { it.amount > 0 && it.sourceId == context.sourceId }
            .map { it.targetId }.distinct()
        return result.copy(updatedCollections = result.updatedCollections + (key to damaged))
    }

    /**
     * Legacy behavior: Create a DistributeDecision for backwards compatibility.
     * This should only be used if damageDistribution is not provided in context.
     */
    private fun createDistributionDecision(
        state: GameState,
        effect: DividedDamageEffect,
        context: EffectContext,
        targets: List<com.wingedsheep.sdk.model.EntityId>,
        total: Int
    ): EffectResult {
        val sourceName = context.sourceId?.let { sourceId ->
            state.getEntity(sourceId)?.get<CardComponent>()?.name
        } ?: "Effect"

        val decision = { decisionId: String -> DistributeDecision(
            id = decisionId,
            playerId = context.controllerId,
            prompt = "Divide $total damage among ${targets.size} targets",
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            totalAmount = total,
            targets = targets,
            minPerTarget = 1, // Per MTG rules, must assign at least 1 damage to each target
            dealsDamage = true
        ) }

        val continuation = DistributeDamageContinuation(
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            controllerId = context.controllerId,
            targets = targets,
            effect = effect,
            context = context
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation, eventType = "DISTRIBUTE"))
    }
}
