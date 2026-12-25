package com.wingedsheep.engine.mechanics.monarch

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.controlExpiryEvents
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.permanent.control.clearRingBearerOnControlChange
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * When a [Duration.WhilePlayerHasDesignation] effect begins and ends. Its player must hold the title
 * as it begins, so every live one belongs to the current holder: when the title moves, they all end,
 * and nothing has to remember whose they were.
 */
internal object DesignationDurations {

    /** Whether an effect of [duration] created in [context] begins at all (CR 611.2b); true for every other duration. */
    fun begins(state: GameState, duration: Duration, context: EffectContext): Boolean {
        if (duration !is Duration.WhilePlayerHasDesignation) return true
        val holder = state.designationHolder(duration.designation) ?: return false
        return holder == context.resolvePlayerTarget(EffectTarget.PlayerRef(duration.player), state)
    }

    /**
     * Ends in [after] what lasted only while [before]'s holder had [designation]. Creatures that go
     * back to another player change control like any other: announced, summoning sick, no longer
     * Ring-bearer.
     */
    fun endOnHandOff(
        before: GameState,
        after: GameState,
        designation: PlayerDesignation,
    ): Pair<GameState, List<GameEvent>> {
        if (before.designationHolder(designation) == after.designationHolder(designation)) return after to emptyList()
        val kept = after.floatingEffects.filterNot {
            (it.duration as? Duration.WhilePlayerHasDesignation)?.designation == designation
        }
        if (kept.size == after.floatingEffects.size) return after to emptyList()
        val ended = after.copy(floatingEffects = kept)
        val returned = controlExpiryEvents(before, ended)
        val settled = returned.filterIsInstance<ControlChangedEvent>().fold(ended) { state, event ->
            clearRingBearerOnControlChange(
                state.updateEntity(event.permanentId) { it.with(SummoningSicknessComponent) },
                event.permanentId, event.newControllerId,
            )
        }
        return settled to returned
    }
}
