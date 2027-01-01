package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.AnswerContinuation
import com.wingedsheep.engine.core.EffectEntryChoiceContinuation
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.EntersWithChoiceOnBattlefieldContinuation
import com.wingedsheep.engine.core.EntersWithChoiceSpellContinuation
import com.wingedsheep.engine.core.EntryModeChoices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.restoreSuspension
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.effects.EffectEntryChoices
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.entryChoices
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice

/**
 * An "as this permanent enters, [a player] chooses …" question whose chooser has left the game
 * (CR 800.4g). The permanent is between zones while it waits, so dropping the question would lose it.
 *
 * - **An opponent chooses** (Callous Oppressor, tribute): the question is asked afresh, of another
 *   opponent. With several left, the controller picks which.
 * - **Each player chooses** (Archangel of Strife): the others still do. If only the leaver's answer
 *   was missing, the permanent enters; what is recorded for a player who is gone applies to nobody.
 */
internal class DepartedEntryChooser(private val services: EngineServices) {

    /**
     * Moves the pending question past [leaver]: the game paused on its replacement, or the finished
     * entry. Somebody else answering a question each player gets keeps it, and the leaver isn't asked
     * after them. Null if there is no such question to move on, or the permanent left with its owner.
     */
    fun moveOn(state: GameState, leaver: EntityId): ExecutionResult? {
        val suspension = state.peekContinuation() as? Suspension ?: return null
        val answer = suspension.answer
        val modes = answer.playerModes()
        val asked = suspension.question.playerId == leaver
        if (!asked && (modes == null || leaver !in modes.remaining)) return null
        val (entityId, controllerId) = when (answer) {
            is EntersWithChoiceSpellContinuation -> answer.spellId to answer.controllerId
            is EntersWithChoiceOnBattlefieldContinuation -> answer.entityId to answer.controllerId
            is EffectEntryChoiceContinuation -> answer.entityId to answer.question.controllerId
            else -> return null
        }
        if (controllerId == leaver || state.getEntity(entityId) == null) return null

        val (_, popped) = state.popContinuation()
        if (modes != null) {
            val next = modes.without(leaver)
            if (!asked) {
                return ExecutionResult.success(
                    popped.restoreSuspension(suspension.copy(answer = answer.withPlayerModes(next))))
            }
            if (next == modes) {
                return services.continuationHandler.resume(state, OptionChosenResponse(suspension.question.id, 0))
            }
            return popped.suspendForDecision({ next.question(popped, it) }, answer.withPlayerModes(next))
        }
        return askAnother(popped, answer, entityId, controllerId, leaver)
    }

    private fun askAnother(
        state: GameState,
        answer: AnswerContinuation,
        entityId: EntityId,
        controllerId: EntityId,
        leaver: EntityId,
    ): ExecutionResult? {
        if (answer is EffectEntryChoiceContinuation) {
            // Replaying the move asks whatever is still unanswered.
            val context = EffectEntryChoices.withoutChooser(answer.context, entityId, leaver)
            val result = services.effectExecutorRegistry.execute(state, answer.effect, context)
            if (result.outcome !is Outcome.Done) return result.toExecutionResult()
            return services.continuationHandler.drainAutomatic(result.stateWithOutputsHandedOn(), result.events)
        }
        val s = state.updateEntity(entityId) { container ->
            val choices = container.get<CastChoicesComponent>()
            val recorded = (choices?.chosen?.get(ChoiceSlot.OPPONENT) as? ChoiceValue.EntityChoice)?.entityId
            if (choices == null || recorded != leaver) container
            else container.with(choices.copy(chosen = choices.chosen - ChoiceSlot.OPPONENT))
        }
        val card = s.getEntity(entityId)?.get<CardComponent>() ?: return null
        fun owed(type: ChoiceType): EntersWithChoice? = services.cardRegistry.getCard(card.cardDefinitionId)
            .entryChoices(s, entityId, controllerId, services.predicateEvaluator.conditions)
            .firstOrNull { it.choiceType == type }
        return when (answer) {
            is EntersWithChoiceSpellContinuation -> owed(answer.choiceType)?.let { choice ->
                services.stackResolver.pauseForEntersWithChoice(s, entityId, controllerId, answer.ownerId, card, choice)
            }
            is EntersWithChoiceOnBattlefieldContinuation -> owed(answer.choiceType)?.let { choice ->
                PermanentEntryReplacements.pauseForEntersWithChoice(
                    s, entityId, controllerId, card, choice, answer.fromZone,
                    cardNameOptions = if (choice.choiceType.isCardName) {
                        PermanentEntryReplacements.cardNameOptions(s, services.cardRegistry, controllerId, choice)
                    } else emptyList(),
                    entryOldObject = answer.entryOldObject,
                    entryNewObject = answer.entryNewObject,
                    copyOfOriginalName = answer.copyOfOriginalName,
                    simultaneousEntryGroup = answer.simultaneousEntryGroup,
                )
            }
            else -> null
        }
    }

    private fun AnswerContinuation.playerModes(): EntryModeChoices? = when (this) {
        is EntersWithChoiceSpellContinuation -> playerModes
        is EntersWithChoiceOnBattlefieldContinuation -> playerModes
        is EffectEntryChoiceContinuation -> question.playerModes
        else -> null
    }

    private fun AnswerContinuation.withPlayerModes(modes: EntryModeChoices): AnswerContinuation = when (this) {
        is EntersWithChoiceSpellContinuation -> copy(playerModes = modes)
        is EntersWithChoiceOnBattlefieldContinuation -> copy(playerModes = modes)
        is EffectEntryChoiceContinuation -> copy(question = question.copy(playerModes = modes))
        else -> this
    }
}
