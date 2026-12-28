package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.effects.composite.CreateDelayedTriggerExecutor
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.CombatPhaseEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.AnchoredAdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.AnchoredPhase
import com.wingedsheep.engine.state.components.player.MainPhasesEndedThisTurnComponent
import com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.state.components.player.QueuedPhase
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect
import kotlin.reflect.KClass

/**
 * Queue a [kind] phase (optionally carrying an [attackerRestriction] for a COMBAT phase) on the
 * active player's [AdditionalPhasesComponent] (CR 500.8). The queue is drained by the TurnManager
 * as the phase in progress ends, so the phase lands directly after it. Shared by every add-a-phase executor so they stay one insertion.
 *
 * CR 500.8: when several phases are added at the same point, the most recently created one happens
 * first — so a new creation goes to the *front* of the queue. Phases one effect creates in sequence
 * ("an additional combat phase followed by an additional main phase") are one creation, identified
 * by [context]'s source and the current timestamp, and keep their order: the new entry goes after
 * the leading run of entries from that same creation.
 */
internal fun GameState.queueAdditionalPhase(
    player: EntityId,
    kind: ExtraPhaseKind,
    context: EffectContext,
    attackerRestriction: GameObjectFilter? = null,
    beginningTrigger: DelayedTriggeredAbility? = null,
    after: ExtraPhaseAnchor = ExtraPhaseAnchor.ThisPhase
): GameState {
    val entry = QueuedPhase(
        kind, attackerRestriction?.let {
            com.wingedsheep.engine.handlers.effects.ResolutionFilterBaker.bake(it, context, this)
        }, createdBy = context.sourceId, createdAt = timestamp,
        beginningTrigger = beginningTrigger
    )
    return when (after) {
        ExtraPhaseAnchor.ThisPhase -> {
            val existing = getEntity(player)?.get<AdditionalPhasesComponent>()?.phases.orEmpty()
            updateEntity(player) { it.with(AdditionalPhasesComponent(existing.insertCreation(entry) { it })) }
        }
        ExtraPhaseAnchor.FirstCombat -> {
            if (getEntity(player)?.has<CombatPhaseEndedThisTurnComponent>() == true) return this
            val existing = getEntity(player)?.get<AnchoredAdditionalPhasesComponent>()?.entries.orEmpty()
            val held = existing.insertCreation(AnchoredPhase(null, entry)) { it.phase }
            updateEntity(player) { it.with(AnchoredAdditionalPhasesComponent(held)) }
        }
        // "After the Nth main phase this turn": held until that main phase ends. If it already
        // has, the anchor is gone and no phase is added (World at War cast in a third main phase).
        is ExtraPhaseAnchor.MainPhaseOfTurn -> {
            val ended = getEntity(player)?.get<MainPhasesEndedThisTurnComponent>()?.count ?: 0
            if (ended >= after.ordinal) return this
            val existing = getEntity(player)?.get<AnchoredAdditionalPhasesComponent>()?.entries.orEmpty()
            val held = existing.insertCreation(AnchoredPhase(after.ordinal, entry)) { it.phase }
            updateEntity(player) { it.with(AnchoredAdditionalPhasesComponent(held)) }
        }
    }
}

/**
 * Insert [entry] at the front of a most-recent-first list (CR 500.8), after the leading run of
 * entries from the same creation so one effect's phases keep their order.
 */
private fun <T> List<T>.insertCreation(entry: T, phaseOf: (T) -> QueuedPhase): List<T> {
    val insertAt = indexOfFirst { !phaseOf(it).sameCreationAs(phaseOf(entry)) }.let { if (it < 0) size else it }
    return take(insertAt) + entry + drop(insertAt)
}

/**
 * Executor for [AddCombatPhaseEffect] — "After this phase, there is an additional combat phase."
 *
 * Queues a single COMBAT phase on the active player; it is inserted directly after the current phase
 * and is NOT followed by an extra main phase (that requires composing with [AddMainPhaseEffect]).
 *
 * An [AddCombatPhaseEffect.atBeginningOfThatCombat] rider is built as a delayed trigger
 * (CR 603.7) by [CreateDelayedTriggerExecutor] — so its effect is baked exactly like any other
 * delayed trigger's — but stored on the queued phase instead of the global delayed-trigger list.
 * The TurnManager installs it as that phase begins, which links it to that combat alone.
 */
class AddCombatPhaseExecutor(
    private val delayedTriggers: CreateDelayedTriggerExecutor
) : EffectExecutor<AddCombatPhaseEffect> {

    override val effectType: KClass<AddCombatPhaseEffect> = AddCombatPhaseEffect::class

    override fun execute(
        state: GameState,
        effect: AddCombatPhaseEffect,
        context: EffectContext
    ): EffectResult {
        val activePlayer = state.activePlayerId
            ?: return EffectResult.error(state, "No active player for AddCombatPhaseEffect")
        val rider = effect.atBeginningOfThatCombat
            ?: return EffectResult.success(
                state.queueAdditionalPhase(
                    activePlayer, ExtraPhaseKind.COMBAT, context, effect.attackerRestriction, after = effect.after
                )
            )
        return delayedTriggers.schedule(
            state,
            CreateDelayedTriggerEffect(step = Step.BEGIN_COMBAT, effect = rider),
            context
        ) { s, trigger ->
            s.queueAdditionalPhase(activePlayer, ExtraPhaseKind.COMBAT, context, effect.attackerRestriction, trigger, effect.after)
        }
    }
}
