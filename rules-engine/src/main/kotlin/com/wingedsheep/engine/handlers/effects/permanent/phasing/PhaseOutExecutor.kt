package com.wingedsheep.engine.handlers.effects.permanent.phasing

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PhasedOutEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.PhaseInLock
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.PhaseOutEffect
import kotlin.reflect.KClass

/**
 * Executor for [PhaseOutEffect] (Rule 702.26).
 *
 * Marks the target permanent — and, by indirect phasing (Rule 702.26g), everything
 * attached to it — with [com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent]. The phased-out permanents are then
 * hidden by [GameState.getBattlefield], so they stop existing for projection, combat,
 * targeting, triggers, and state-based actions until `BeginningPhaseManager` phases
 * them back in before their controller's next untap step.
 *
 * Phasing is not a zone change, so no leaves-the-battlefield triggers fire and the
 * permanents keep their tapped state, counters, and attachments.
 */
class PhaseOutExecutor : EffectExecutor<PhaseOutEffect> {

    override val effectType: KClass<PhaseOutEffect> = PhaseOutEffect::class

    override fun execute(
        state: GameState,
        effect: PhaseOutEffect,
        context: EffectContext
    ): EffectResult {
        val collection = effect.collectionName
        val toPhaseOut = if (collection != null) {
            context.pipeline.storedCollections[collection].orEmpty()
        } else {
            listOfNotNull(context.resolveTarget(effect.target, state))
        }.filter { it in state.getBattlefield() }
        if (toPhaseOut.isEmpty()) return EffectResult.success(state)

        // A window during which the permanent and its indirectly phased attachments (which phase
        // back in with it) can't phase in.
        val lock = when (val window = effect.cantPhaseIn) {
            null -> effect.untilVisitRollAtMost?.let { PhaseInLock.UntilVisitRoll(context.controllerId, it) }
            // "It can't phase in for as long as you control [source]". A source already gone has
            // nothing to lock against, so the permanent phases out normally.
            is Duration.WhileYouControlSource -> context.sourceId
                ?.takeIf { it in state.getBattlefield() }
                ?.let { PhaseInLock.WhileControlsSource(it, context.controllerId) }
            // "Until the end of your next turn, it can't phase in": the current turn never counts,
            // even when the effect resolves on your own turn (see Duration.EndOfYourNextTurn).
            Duration.EndOfYourNextTurn ->
                PhaseInLock.UntilEndOfControllersNextTurn(context.controllerId, state.turnNumber + 1)
            else -> error("PhaseOutEffect.cantPhaseIn does not support $window")
        }

        val events = mutableListOf<GameEvent>()
        var result = Phasing.phaseOut(state, toPhaseOut, events, phaseInLock = lock)
        val source = context.sourceId?.takeUnless { context.sourceReferenceLost }?.let(state::objectRef)
        if (source != null) {
            val remembered = state.phasingHistory.filter { (from, to) ->
                state.isCurrentObject(from) && state.isCurrentObject(to)
            }
            val added = events.filterIsInstance<PhasedOutEvent>()
                .filter { it.entityId in toPhaseOut }
                .mapNotNull { event -> state.objectRef(event.entityId)?.let { source to it } }
            result = result.copy(phasingHistory = (remembered + added).distinct())
        }
        return EffectResult.success(result, events)
    }
}
