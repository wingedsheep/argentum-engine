package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DevourEntersContinuation
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.state.GameState

/**
 * The choices for a permanent spell with devour (CR 702.82), one for each instance it has. A permanent
 * chosen for one instance can't be chosen for the next, and nothing is sacrificed until all are made.
 */
internal object DevourChoices {

    /** Ask for the next instance that has something to sacrifice, or null when none is left. */
    fun askNext(
        state: GameState, pending: DevourEntersContinuation, name: String, predicateEvaluator: PredicateEvaluator
    ): ExecutionResult? {
        val chosen = pending.chosen.flatMapTo(HashSet()) { it.permanents }
        for ((index, devour) in pending.instances.withIndex()) {
            val candidates = PermanentEntryReplacements.devourSacrificeCandidates(
                state, pending.controllerId, devour, enteringId = pending.spellId, predicateEvaluator = predicateEvaluator
            ).filterNot { it in chosen }
            if (candidates.isEmpty()) continue
            return state.suspendForDecision(
                question = { decisionId ->
                    SelectCardsDecision(
                        id = decisionId,
                        playerId = pending.controllerId,
                        prompt = "${devour.description.substringBefore(" (")}: sacrifice any number of " +
                            "${devour.sacrificeFilter.description}s for $name",
                        context = DecisionContext(
                            sourceId = pending.spellId, sourceName = name, phase = DecisionPhase.RESOLUTION
                        ),
                        options = candidates,
                        minSelections = 0,
                        maxSelections = candidates.size,
                        useTargetingUI = true
                    )
                },
                answer = pending.copy(instances = pending.instances.drop(index))
            )
        }
        return null
    }
}
