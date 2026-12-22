package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.SkipExtraTurns
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The one reading of which active [SkipExtraTurns] replacement (Ugin's Nexus, Trouble in Pairs)
 * would skip a player's extra turn. [TurnManager] asks as the turn would begin; the AI asks when it
 * prices a turn still waiting.
 */
object ExtraTurnSkips {

    /** The context of the first active replacement whose player scope names one of [takers], or null. */
    fun skipping(state: GameState, takers: List<EntityId>): EffectContext? {
        for (active in ActiveReplacements.all(state) { it is SkipExtraTurns }) {
            if (!active.granted && (state.projectedState.hasLostAllAbilities(active.sourceId) ||
                    state.projectedState.isFaceDown(active.sourceId))) continue
            val printed = active.effect as SkipExtraTurns
            val text = if (active.granted) null else TextChanges.of(state, active.sourceId)
            val replacement = text?.let { printed.applyTextReplacement(it) as SkipExtraTurns } ?: printed
            val event = replacement.appliesTo as? EventPattern.ExtraTurnEvent ?: continue
            val context = EffectContext(sourceId = active.sourceId, controllerId = active.controllerId,
                objectReferences = ObjectReferenceEnvironment(
                    captured = true, origin = state.objectRef(active.sourceId), source = state.objectRef(active.sourceId)))
            val players = context.resolvePlayerTargets(EffectTarget.PlayerRef(event.player), state)
            if (takers.any { it in players }) return context
        }
        return null
    }
}
