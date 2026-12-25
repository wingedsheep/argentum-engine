package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ResolutionFilterBaker
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [MustAttackGroupEffect] — "[filter] attack each combat if able" for a duration.
 *
 * Mirrors [CantAttackGroupExecutor]: one floating effect over a dynamic group, so creatures that
 * arrive later are bound too (CR 611.2c). Everything the requirement names is baked in now, so it
 * stays fixed if the source later changes hands or leaves: the player a
 * [MustAttackDefender.PlayerOtherThanYou] requirement steers attacks away from (this effect's
 * controller), the object a [MustAttackDefender.Source] requirement sends them at (the source as
 * it is now — gone from the battlefield, it names nothing and the effect isn't created), and the
 * player whose next turn a [Duration.DuringAffectedPlayersNextTurn] window waits for (the one
 * player the baked filter's controller predicate names).
 */
class MustAttackGroupExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<MustAttackGroupEffect> {

    override val effectType: KClass<MustAttackGroupEffect> = MustAttackGroupEffect::class

    override fun execute(
        state: GameState,
        effect: MustAttackGroupEffect,
        context: EffectContext
    ): EffectResult {
        val otherThan = context.controllerId.takeIf { effect.defender == MustAttackDefender.PlayerOtherThanYou }
        val player = effect.namedPlayer?.let {
            context.resolvePlayerTarget(it, state) ?: return EffectResult.success(state)
        }
        val defenderRef = if (effect.defender == MustAttackDefender.Source && player == null) {
            val sourceId = context.sourceId?.takeIf { it in state.getBattlefield() }
                ?: return EffectResult.success(state)
            state.objectRef(sourceId) ?: return EffectResult.success(state)
        } else {
            null
        }
        val group = ResolutionFilterBaker.bake(effect.filter, context, state, amountEvaluator)
        val duringTurnOf = if (effect.duration == Duration.DuringAffectedPlayersNextTurn) {
            namedPlayer(group) ?: return EffectResult.success(state)
        } else {
            null
        }
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.SetMustAttack(effect.defender, otherThan, defenderRef, namedPlayer = player),
            affectedEntities = emptySet(),
            duration = effect.duration,
            context = context,
            dynamicGroupFilter = group,
            duringTurnOf = duringTurnOf
        )
        return EffectResult.success(newState)
    }

    /** The player a baked "creatures that player controls" filter pins, if it pins one. */
    private fun namedPlayer(group: GroupFilter): EntityId? =
        ((group.baseFilter.controllerPredicate as? ControllerPredicate.ControlledByReferencedPlayer)
            ?.target as? EffectTarget.SpecificEntity)?.entityId
}
