package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DevourEnteringTokenContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * Raises the Devour question (CR 702.82) for tokens a
 * [com.wingedsheep.sdk.scripting.effects.CreateTokenEffect] creates with
 * [com.wingedsheep.sdk.scripting.effects.CreateTokenEffect.devour] — Dragon Broodmother's Dragons.
 *
 * Devour is an as-enters replacement, so every answer is collected *before* any token exists, one
 * per token in creation order, the way [EnteringAttackDefenderChooser] collects CR 508.4 defenders:
 * a token can't devour another token entering with it, and a 0/0 devourer never sits on the
 * battlefield without its counters. The picks accumulate on [EffectContext.entryDevourPicks]
 * ([DevourEnteringTokenContinuation]) and the creating effect runs again from the top; nothing is
 * sacrificed until the tokens enter, so the board — and the token count a creature doubler sets —
 * stays as it was while questions are open, and a permanent picked for one token is not offered
 * to the next.
 */
internal object DevourTokenChooser {

    /**
     * What each of [count] tokens devours, or null when the controller still owes an answer. Once
     * nothing is left to pick the remaining tokens devour nothing without being asked — choosing
     * zero is what the question would have produced anyway.
     */
    fun devourPicks(
        state: GameState,
        context: EffectContext,
        controllerId: EntityId,
        count: Int,
        devour: EntersWithDevour,
        predicateEvaluator: PredicateEvaluator,
    ): List<List<EntityId>>? {
        val answered = context.entryDevourPicks
        if (answered.size < count &&
            candidates(state, context, controllerId, devour, predicateEvaluator).isNotEmpty()
        ) return null
        return List(count) { answered.getOrElse(it) { emptyList() } }
    }

    /** Ask [controllerId] what token number `entryDevourPicks.size + 1` of [count] devours. */
    fun pause(
        state: GameState,
        effect: Effect,
        context: EffectContext,
        controllerId: EntityId,
        count: Int,
        tokenName: String,
        devour: EntersWithDevour,
        predicateEvaluator: PredicateEvaluator,
    ): EffectResult {
        val options = candidates(state, context, controllerId, devour, predicateEvaluator)
        val ordinal = context.entryDevourPicks.size + 1
        val subject = if (count == 1) tokenName else "$tokenName $ordinal of $count"
        val decision = { decisionId: String ->
            SelectCardsDecision(
                id = decisionId,
                playerId = controllerId,
                prompt = "${devour.description.substringBefore(" (")}: sacrifice any number of " +
                    "${devour.sacrificeFilter.description}s for $subject",
                context = DecisionContext(
                    sourceId = context.sourceId,
                    sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: tokenName,
                    phase = DecisionPhase.RESOLUTION,
                ),
                options = options,
                minSelections = 0,
                maxSelections = options.size,
                useTargetingUI = true,
            )
        }
        return EffectResult.from(
            state.suspendForDecision(decision, DevourEnteringTokenContinuation(effect, context, controllerId), emptyList())
        )
    }

    /**
     * What the next token may devour: [controllerId]'s matching permanents not already picked, nor
     * created alongside it (CR 614.13a).
     */
    fun candidates(
        state: GameState,
        context: EffectContext,
        controllerId: EntityId,
        devour: EntersWithDevour,
        predicateEvaluator: PredicateEvaluator,
    ): List<EntityId> {
        val picked = context.entryDevourPicks.flatten().toSet()
        return PermanentEntryReplacements.devourSacrificeCandidates(
            TokenEntryGroups.choosable(state, context), controllerId, devour, enteringId = null, predicateEvaluator = predicateEvaluator
        ).filter { it !in picked }
    }
}
