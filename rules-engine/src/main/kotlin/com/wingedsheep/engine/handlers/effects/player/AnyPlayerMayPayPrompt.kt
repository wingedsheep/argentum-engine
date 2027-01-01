package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.CompelledActionImmunity
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.handlers.effects.SourceReferenceText
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * What an "any player may [cost]" offer puts to each player. [candidates] is the pool they may pay
 * with. The rest is the prompt text ([com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect]),
 * built from the effect's own data rather than a fixed sentence: what the payment is, then what
 * paying does and what happens if nobody pays.
 *
 * Shared by the executor (first player asked) and the continuation resumer (every later player),
 * so both prompts read the same.
 *
 * - Innocent Traveler: "You may sacrifice a creature. If no one does, transform Innocent Traveler."
 * - Prowling Pangolin: "You may sacrifice two creatures. If you do, sacrifice Prowling Pangolin."
 * - Reservoir Kraken: "You may tap an untapped creature you control. If you do, tap Reservoir Kraken and …"
 */
object AnyPlayerMayPayPrompt {

    /**
     * The permanents [playerId] may pay [cost] with: the cost's own pool, or none when the effect's
     * controller can't make them pay it ([CompelledActionImmunity], Sigarda against Desecration Demon).
     */
    fun candidates(
        state: GameState,
        playerId: EntityId,
        cost: PayCost,
        sourceId: EntityId,
        effectControllerId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> =
        if (CompelledActionImmunity.forbidsPayment(state, playerId, cost, effectControllerId, predicateEvaluator)) emptyList()
        else CostPaymentService.selectionCandidates(state, playerId, cost, sourceId, predicateEvaluator).orEmpty()

    fun selection(
        cost: CostAtom,
        sourceName: String,
        consequence: Effect?,
        consequenceIfNonePaid: Effect?
    ): String = buildString {
        append("You may ${cost.description}.")
        if (consequence != null) append(" If you do, ${consequenceText(consequence, sourceName)}.")
        if (consequenceIfNonePaid != null) append(" If no one does, ${consequenceText(consequenceIfNonePaid, sourceName)}.")
    }

    /**
     * The yes/no a free choice (null cost) puts to [playerId] — the effect's own [prompt], answered
     * "Yes" / "No". Built here so the first player and every later one see the same question.
     */
    fun freeChoice(
        prompt: String,
        playerId: EntityId,
        sourceId: EntityId,
        sourceName: String
    ): (String) -> YesNoDecision = { decisionId ->
        YesNoDecision(
            id = decisionId,
            playerId = playerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            yesText = "Yes",
            noText = "No"
        )
    }

    /** [effect]'s text as a clause, the source permanent named — see [SourceReferenceText.clause]. */
    private fun consequenceText(effect: Effect, sourceName: String): String =
        SourceReferenceText.clause(effect, sourceName)
}
