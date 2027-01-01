package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.references.Player
import kotlinx.serialization.Serializable

/**
 * An as-enters choice that each player makes in turn. Keep the earlier answers on the
 * continuation, so a half-chosen permanent never contributes a partial static effect.
 * Spell, token and effect-driven entries all ask the same questions.
 */
@Serializable
data class EntryModeChoices(
    val remaining: List<EntityId>,
    val options: List<ModeOption>,
    val context: DecisionContext,
    val answered: Map<EntityId, String> = emptyMap(),
) {
    fun question(state: GameState, id: String): ChooseOptionDecision {
        val prior = answered.entries.joinToString(". ") { (player, mode) ->
            val name = state.getEntity(player)?.get<PlayerComponent>()?.name ?: "Player"
            "$name chose ${options.first { it.id == mode }.label}"
        }
        return ChooseOptionDecision(
            id = id,
            playerId = remaining.first(),
            prompt = listOf(prior, "Choose for ${context.sourceName}").filter { it.isNotEmpty() }.joinToString(". "),
            context = context,
            options = options.map { it.label },
            optionMetadata = options.map { OptionMetadata(id = it.id, description = it.description, iconKey = it.iconKey) }
        )
    }

    /** A null result hands the last answer back to the original entry path. */
    fun askNext(
        state: GameState,
        response: DecisionResponse,
        resume: (EntryModeChoices) -> AnswerContinuation
    ): ExecutionResult? {
        val mode = (response as? OptionChosenResponse)?.let { options.getOrNull(it.optionIndex) }
            ?: return ExecutionResult.error(state, "Expected a valid mode choice")
        if (remaining.size == 1) return null
        val next = copy(remaining = remaining.drop(1), answered = answered + (remaining.first() to mode.id))
        return state.suspendForDecision({ next.question(state, it) }, resume(next))
    }

    /** [leaver] no longer chooses (CR 800.4a), unless they are the last one still to answer. */
    fun without(leaver: EntityId): EntryModeChoices =
        if (remaining.size == 1) this else copy(remaining = remaining - leaver)

    fun finish(modeId: String): ChoiceValue.ModesByPlayer =
        ChoiceValue.ModesByPlayer(answered + (remaining.single() to modeId))

    companion object {
        fun start(state: GameState, choice: EntersWithChoice, context: DecisionContext): EntryModeChoices? =
            if (choice.chooser == Player.Each) EntryModeChoices(state.apnapOrder, choice.modeOptions, context)
            else null
    }
}
