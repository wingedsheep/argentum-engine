package com.wingedsheep.engine.handlers.effects.damage

import com.wingedsheep.engine.core.CreatureFoughtEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.FightEffect
import kotlin.reflect.KClass

/**
 * Executor for FightEffect.
 * Each creature deals damage equal to its power to the other creature.
 */
class FightEffectExecutor(private val zones: ZoneTransitionService) : EffectExecutor<FightEffect> {

    override val effectType: KClass<FightEffect> = FightEffect::class


    override fun execute(
        state: GameState,
        effect: FightEffect,
        context: EffectContext
    ): EffectResult {
        val pairs = if (effect.pairCollections) {
            val slots = context.pipeline.storedCollections
            fun members(target: EffectTarget) = slots[(target as EffectTarget.PipelineTarget).collectionName].orEmpty()
            members(effect.target1).zip(members(effect.target2))
        } else {
            val first = context.resolveTarget(effect.target1, state)
                ?: return EffectResult.error(state, "No valid first target for fight")
            val second = context.resolveTarget(effect.target2, state)
                ?: return EffectResult.error(state, "No valid second target for fight")
            listOf(first to second)
        }

        // Announce both directions of every fight from one projection, before resolving any
        // damage. Missing or noncreature members invalidate only their own pair.
        val projected = state.projectedState
        val damage = mutableListOf<DamageReplacementChain.Instance>()
        val fought = mutableListOf<GameEvent>()
        var marked = state
        fun announce(fighter: EntityId, opponent: EntityId, second: Boolean = false) {
            marked = marked.updateEntity(fighter) { it.with(com.wingedsheep.engine.state.components.combat.FoughtThisTurnComponent) }
            projected.getController(fighter)?.let {
                fought += CreatureFoughtEvent(fighter, opponent, it, continuesInstruction = fought.isNotEmpty(), second = second)
            }
            damage += DamageReplacementChain.Instance(fighter, opponent, projected.getPower(fighter) ?: 0)
        }
        for ((first, second) in pairs) {
            if (!bothStillCreatures(state, context, effect.target1 to first, effect.target2 to second)) continue
            announce(first, second)
            // A creature fighting itself fights once but deals damage to itself twice.
            if (first == second) damage += damage.last() else announce(second, first, second = true)
        }
        val dealt = if (damage.isEmpty()) EffectResult.success(state)
            else DamageReplacementChain.deal(zones, marked, damage, context.causeControllerId, effect, context)
        val result = dealt.copy(events = fought + dealt.events)
        if (result.outcome is com.wingedsheep.engine.core.Outcome.Paused) return result
        val variable = effect.excessDamageVariable ?: return result
        val excess = result.events.filterIsInstance<DamageDealtEvent>()
            .filter { (it.sourceId to it.targetId) in pairs }.sumOf { it.excessAmount }
        return result.copy(updatedStoredNumbers = mapOf(variable to excess))
    }

    companion object {
        /**
         * Whether both creatures that would deal damage to each other are still creatures on the
         * battlefield — a fight (CR 701.14b) and a fight-shaped exchange ([MutualDamageEffectExecutor])
         * deal no damage at all otherwise. A `Self` reference that left (or left and came back as a new
         * object) before the ability resolves counts as gone.
         */
        internal fun bothStillCreatures(
            state: GameState,
            context: EffectContext,
            vararg creatures: Pair<com.wingedsheep.sdk.scripting.targets.EffectTarget, com.wingedsheep.sdk.model.EntityId>
        ): Boolean {
            val projected = state.projectedState
            val battlefield = state.getBattlefield()
            return creatures.all { (ref, id) ->
                id in battlefield && projected.isCreature(id) && !context.isUnavailableBattlefieldSource(ref, state)
            }
        }
    }
}
