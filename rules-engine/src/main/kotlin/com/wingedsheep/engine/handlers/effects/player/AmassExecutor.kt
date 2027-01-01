package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.AmassContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AmassEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlin.reflect.KClass

/**
 * Resolves [AmassEffect] — "amass [subtype] N" (CR 701.47).
 *
 * 1. If the controller controls no Army creature, create a 0/0 black [subtype] Army token first.
 * 2. The controller chooses an Army they control (no prompt when they have exactly one, such as
 *    the token just created); [AmassContinuation] handles the choice when several Armies exist.
 * 3. Put N +1/+1 counters on the chosen Army and make it the subtype if it isn't already.
 *
 * Token creation and counter placement compose the existing [CreateTokenEffect] / AddCounters
 * executors via the injected [executeEffect]; the counter/subtype back half lives in
 * [AmassResolution] so the single-army path and the continuation share it.
 */
class AmassExecutor(
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<AmassEffect> {

    override val effectType: KClass<AmassEffect> = AmassEffect::class

    override fun execute(
        state: GameState,
        effect: AmassEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId
        val subtype = effect.subtype
        val amount = amountEvaluator.evaluate(state, effect.amount, context)

        val armies = controlledArmies(state, controllerId)

        // No Army → create one, then amass onto an Army. As steps of one program, so that what the
        // token is asked as it enters (a riot it was given) is answered first, and the Army is still
        // handed on to whatever refers to it. Nothing is amassed if no Army came of it.
        if (armies.isEmpty()) {
            val create = CreateTokenEffect(
                power = 0,
                toughness = 0,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf(subtype, ARMY),
                name = "$subtype Army"
            )
            val amass = Effects.If(
                Conditions.YouControl(GameObjectFilter.Creature.withSubtype(ARMY)),
                then = AmassEffect(DynamicAmount.Fixed(amount), subtype)
            )
            return executeEffect(state, CompositeEffect(listOf(create, amass)), context)
        }

        // Exactly one Army → no choice to make.
        if (armies.size == 1) {
            return AmassResolution.applyToArmy(
                state, armies.single(), controllerId, subtype, amount, context.sourceId, executeEffect
            )
        }

        // Multiple Armies → the controller chooses which one is amassed (CR 701.47a).
        val sourceName = context.sourceId
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            ?: "Amass"

        val decision = { decisionId: String -> SelectCardsDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = "Amass ${subtype}s — choose an Army you control to put the counters on",
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = armies,
            minSelections = 1,
            maxSelections = 1,
            useTargetingUI = true
        ) }

        val continuation = AmassContinuation(
            controllerId = controllerId,
            subtype = subtype,
            amount = amount,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            candidates = armies
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    private fun controlledArmies(state: GameState, controllerId: EntityId): List<EntityId> {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(controllerId)
            .filter { projected.isCreature(it) && projected.hasSubtype(it, ARMY) }
    }

    private companion object {
        const val ARMY = "Army"
    }
}
